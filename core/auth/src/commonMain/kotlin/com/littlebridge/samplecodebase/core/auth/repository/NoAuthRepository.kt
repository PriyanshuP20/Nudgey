package com.littlebridge.samplecodebase.core.auth.repository

import com.littlebridge.samplecodebase.core.auth.model.AuthError
import com.littlebridge.samplecodebase.core.auth.model.AuthSession
import com.littlebridge.samplecodebase.core.auth.model.AuthState
import com.littlebridge.samplecodebase.core.auth.model.AuthUser
import com.littlebridge.samplecodebase.core.common.ApiState
import com.littlebridge.samplecodebase.core.common.asError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Auth repository for [com.littlebridge.samplecodebase.core.auth.AuthMode.OPEN].
 * The app is always "signed in" as an anonymous guest so the root renders the
 * main UI directly and deep links are never gated behind login. No token is sent
 * on the wire in open mode.
 */
class NoAuthRepository : AuthRepository {

    private val guestSession = AuthSession(
        user = AuthUser(id = "guest", email = "guest@local", displayName = "Guest"),
        accessToken = "open-access",
    )

    private val _authState = MutableStateFlow<AuthState>(AuthState.Authenticated(guestSession))
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun restore() = Unit

    override suspend fun signIn(email: String, password: String): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun signUp(displayName: String, email: String, password: String): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun signOut() = Unit

    // Open mode: do not attach an Authorization header.
    override fun accessToken(): String? = null

    override suspend fun refreshAccessToken(): String? = null

    override suspend fun onAuthenticationLost() = Unit
}
