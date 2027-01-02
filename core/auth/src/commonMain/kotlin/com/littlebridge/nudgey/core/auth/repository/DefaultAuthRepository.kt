package com.littlebridge.nudgey.core.auth.repository

import com.littlebridge.nudgey.core.auth.AuthIds
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.AuthUser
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
            val normalized = if (session.user.isGuest) {
                // Guest mode is local-only: never refresh or send a provider
                // (legacy Firebase anonymous) token again.
                runCatching { provider.signOut(session) }
                session.copy(
                    accessToken = "",
                    refreshToken = null,
                    expiresAtEpochSeconds = null,
                )
            } else {
                runCatching { provider.refresh(session) }.getOrDefault(session)
            }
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
        if (currentSession()?.user?.isGuest == true) {
            authenticate(GuestProgressPolicy.MERGE) {
                provider.signUp(displayName.trim(), email.trim(), password)
            }
        } else {
            authenticate { provider.signUp(displayName.trim(), email.trim(), password) }
        }

    override suspend fun signInAsGuest(): ApiState<AuthSession> =
        withContext(dispatchers.io) {
            try {
                // Guest mode is local-only: never create a Firebase anonymous
                // account or any other cloud identity.
                val session = localGuestSession()
                runCatching { sessionStore.save(session) }
                runCatching {
                    sessionDataCleaner?.onAuthenticated(session.user.id, GuestProgressPolicy.DISCARD)
                }
                _authState.value = AuthState.Authenticated(session)
                session.asSuccess()
            } catch (e: AuthProviderException) {
                e.error.asError()
            } catch (t: Throwable) {
                AuthError.Unknown(t).asError()
            }
        }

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
        if (currentSession()?.user?.isGuest == true) {
            // Local guests have no provider identity to link. Create the real
            // account and merge their local progress into it.
            authenticate(GuestProgressPolicy.MERGE) {
                provider.signUp(displayName.trim(), email.trim(), password)
            }
        } else {
            authenticate {
                provider.linkWithEmail(displayName.trim(), email.trim(), password)
                    ?: error("Account linking is unavailable")
            }
        }

    override suspend fun updateDisplayName(displayName: String): ApiState<AuthSession> {
        val guest = currentSession()?.takeIf { it.user.isGuest }
        if (guest != null) {
            return withContext(dispatchers.io) {
                try {
                    val updated = guest.copy(user = guest.user.copy(displayName = displayName.trim()))
                    runCatching { sessionStore.save(updated) }
                    _authState.value = AuthState.Authenticated(updated)
                    updated.asSuccess()
                } catch (e: AuthProviderException) {
                    e.error.asError()
                } catch (t: Throwable) {
                    AuthError.Unknown(t).asError()
                }
            }
        }
        return withContext(dispatchers.io) {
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
    }

    override suspend fun linkWithGoogle(idToken: String): ApiState<AuthSession> =
        if (currentSession()?.user?.isGuest == true) {
            authenticate(GuestProgressPolicy.MERGE) {
                provider.signInWithGoogle(idToken) ?: error("Google sign-in is unavailable")
            }
        } else {
            authenticate { provider.linkWithGoogle(idToken) ?: error("Google linking is unavailable") }
        }

    override suspend fun signOut() {
        val current = (_authState.value as? AuthState.Authenticated)?.session
        withContext(dispatchers.io) {
            runCatching { provider.signOut(current) }
            runCatching { sessionStore.markSignedOut() }
        }
        _authState.value = AuthState.Unauthenticated
    }

    override fun accessToken(): String? {
        val session = currentSession() ?: return null
        if (session.user.isGuest) return null
        return session.accessToken.takeIf { it.isNotBlank() }
    }

    override suspend fun refreshAccessToken(): String? {
        val session = currentSession() ?: return null
        if (session.user.isGuest) return null
        return try {
            val refreshed = provider.refresh(session)
            withContext(dispatchers.io) { runCatching { sessionStore.save(refreshed) } }
            _authState.value = AuthState.Authenticated(refreshed)
            refreshed.accessToken
        } catch (_: Throwable) {
            null
        }
    }

    override fun isGuestSession(): Boolean = currentSession()?.user?.isGuest == true

    override suspend fun onAuthenticationLost() {
        signOut()
    }

    private fun currentSession(): AuthSession? =
        (_authState.value as? AuthState.Authenticated)?.session

    private fun localGuestSession(): AuthSession = AuthSession(
        user = AuthUser(
            id = AuthIds.opaque(LOCAL_GUEST_EMAIL),
            email = LOCAL_GUEST_EMAIL,
            displayName = null,
            isGuest = true,
        ),
        accessToken = "",
        refreshToken = null,
        expiresAtEpochSeconds = null,
    )

    private companion object {
        const val LOCAL_GUEST_EMAIL = "guest@local"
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
