package com.littlebridge.samplecodebase.core.auth.repository

import com.littlebridge.samplecodebase.core.auth.model.AuthError
import com.littlebridge.samplecodebase.core.auth.model.AuthSession
import com.littlebridge.samplecodebase.core.auth.model.AuthState
import com.littlebridge.samplecodebase.core.auth.provider.AuthProvider
import com.littlebridge.samplecodebase.core.auth.provider.AuthProviderException
import com.littlebridge.samplecodebase.core.auth.session.SessionStore
import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.common.AppDispatchers
import com.littlebridge.samplecodebase.core.common.asError
import com.littlebridge.samplecodebase.core.common.asSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
) : AuthRepository {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unknown)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun restore() {
        val session = withContext(dispatchers.io) { runCatching { sessionStore.load() }.getOrNull() }
        _authState.value = session?.let(AuthState::Authenticated) ?: AuthState.Unauthenticated
    }

    override suspend fun signIn(email: String, password: String): ApiState<AuthSession> =
        authenticate { provider.signIn(email.trim(), password) }

    override suspend fun signUp(displayName: String, email: String, password: String): ApiState<AuthSession> =
        authenticate { provider.signUp(displayName.trim(), email.trim(), password) }

    override suspend fun signOut() {
        val current = (_authState.value as? AuthState.Authenticated)?.session
        withContext(dispatchers.io) {
            runCatching { provider.signOut(current) }
            runCatching { sessionStore.clear() }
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

    private suspend fun authenticate(block: suspend () -> AuthSession): ApiState<AuthSession> =
        withContext(dispatchers.io) {
            try {
                val session = block()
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
