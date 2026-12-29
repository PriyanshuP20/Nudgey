package com.littlebridge.nudgey.core.auth.repository

import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome
import com.littlebridge.nudgey.core.auth.provider.AuthProvider
import com.littlebridge.nudgey.core.auth.provider.AuthProviderException
import com.littlebridge.nudgey.core.auth.session.SessionStore
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.SessionDataCleaner
import com.littlebridge.nudgey.core.common.asError
import com.littlebridge.nudgey.core.common.asSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Default authentication orchestration: delegates to the bound [AuthProvider],
 * persists successful sessions via [SessionStore], and exposes the token surface
 * consumed by the network layer.
 */
class DefaultAuthRepository(
    private val provider: AuthProvider,
    private val sessionStore: SessionStore,
    private val dispatchers: AppDispatchers,
    private val sessionDataCleaner: SessionDataCleaner? = null,
) : AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unknown)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()
    private val restoreMutex = Mutex()

    override suspend fun restore() = restoreMutex.withLock {
        // Application startup and the first composition can both call this.
        if (_authState.value is AuthState.Authenticated) return@withLock
        val session = withContext(dispatchers.io) { runCatching { sessionStore.load() }.getOrNull() }
        val explicitlySignedOut = withContext(dispatchers.io) {
            runCatching { sessionStore.isSignedOut() }.getOrDefault(false)
        }
        if (session != null) {
            // Refresh at startup so anonymous/guest state and tokens are current.
            val normalized = runCatching { provider.refresh(session) }.getOrDefault(session)
            runCatching { sessionStore.save(normalized) }
            runCatching { sessionDataCleaner?.onAuthenticated(normalized.user.id) }
            _authState.value = AuthState.Authenticated(normalized)
            return@withLock
        }
        if (explicitlySignedOut) {
            _authState.value = AuthState.Unauthenticated
            return@withLock
        }
        // Product rule (local-first): a first launch stays local. No cloud
        // identity is created implicitly and no sync starts until the user
        // explicitly opts in via signInAsGuest() (the Login screen's Guest
        // button) or signs in with a real account. This keeps guest data local
        // and makes offline first launch a normal, usable state.
        _authState.value = AuthState.Unauthenticated
    }

    override suspend fun signIn(
        email: String,
        password: String,
        guestProgressPolicy: GuestProgressPolicy,
    ): ApiState<AuthSession> =
        authenticate(guestProgressPolicy) { provider.signIn(email.trim(), password) }

    override suspend fun signUp(displayName: String, email: String, password: String): ApiState<AuthSession> =
        authenticate { provider.signUp(displayName.trim(), email.trim(), password) }

    override suspend fun signInAsGuest(): ApiState<AuthSession> =
        authenticate { provider.signInAnonymously() ?: error("Guest sign-in is unavailable") }

    override suspend fun sendPasswordReset(email: String): ApiState<Unit> =
        withContext(dispatchers.io) {
            try {
                if (!provider.sendPasswordReset(email.trim())) {
                    ApiState.Error(AuthError.Unknown())
                } else {
                    ApiState.Success(Unit)
                }
            } catch (e: AuthProviderException) {
                e.error.asError()
            } catch (t: Throwable) {
                AuthError.Unknown(t).asError()
            }
        }

    override suspend fun signInWithGoogle(
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy,
    ): ApiState<AuthSession> =
        authenticate(guestProgressPolicy) {
            provider.signInWithGoogle(idToken) ?: error("Google sign-in is unavailable")
        }

    override suspend fun connectGoogle(
        email: String,
        password: String,
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy,
    ): ApiState<GoogleLinkOutcome> =
        authenticateOutcome(guestProgressPolicy, GoogleLinkOutcome::session) {
            provider.connectGoogle(email.trim(), password, idToken)
                ?: error("Google linking is unavailable")
        }

    override suspend fun linkWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): ApiState<AuthSession> =
        authenticate {
            provider.linkWithEmail(displayName.trim(), email.trim(), password)
                ?: error("Account linking is unavailable")
        }

    override suspend fun updateDisplayName(displayName: String): ApiState<AuthSession> =
        withContext(dispatchers.io) {
            try {
                val session = provider.updateDisplayName(displayName.trim())
                    ?: error("Profile updates are unavailable")
                runCatching { sessionStore.save(session) }
                _authState.value = AuthState.Authenticated(session)
                session.asSuccess()
            } catch (e: AuthProviderException) {
                e.error.asError()
            } catch (t: Throwable) {
                AuthError.Unknown(t).asError()
            }
        }

    override suspend fun linkWithGoogle(idToken: String): ApiState<AuthSession> =
        authenticate { provider.linkWithGoogle(idToken) ?: error("Google linking is unavailable") }

    override suspend fun signOut() {
        val current = (_authState.value as? AuthState.Authenticated)?.session
        withContext(dispatchers.io) {
            runCatching { provider.signOut(current) }
            runCatching { sessionStore.markSignedOut() }
        }
        _authState.value = AuthState.Unauthenticated
    }

    override fun accessToken(): String? =
        (_authState.value as? AuthState.Authenticated)?.session?.accessToken

    override suspend fun refreshAccessToken(): String? {
        val session = (_authState.value as? AuthState.Authenticated)?.session ?: return null
        return try {
            val refreshed = provider.refresh(session)
            withContext(dispatchers.io) { runCatching { sessionStore.save(refreshed) } }
            _authState.value = AuthState.Authenticated(refreshed)
            refreshed.accessToken
        } catch (_: Throwable) {
            null
        }
    }

    override suspend fun onAuthenticationLost() {
        signOut()
    }

    private suspend fun authenticate(
        guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD,
        block: suspend () -> AuthSession,
    ): ApiState<AuthSession> =
        authenticateOutcome(guestProgressPolicy, { it }, block)

    private suspend fun <T> authenticateOutcome(
        guestProgressPolicy: GuestProgressPolicy,
        sessionOf: (T) -> AuthSession,
        block: suspend () -> T,
    ): ApiState<T> =
        withContext(dispatchers.io) {
            try {
                val value = block()
                val session = sessionOf(value)
                runCatching { sessionStore.save(session) }
                runCatching {
                    sessionDataCleaner?.onAuthenticated(session.user.id, guestProgressPolicy)
                }
                _authState.value = AuthState.Authenticated(session)
                value.asSuccess()
            } catch (e: AuthProviderException) {
                e.error.asError()
            } catch (t: Throwable) {
                AuthError.Unknown(t).asError()
            }
        }
}
