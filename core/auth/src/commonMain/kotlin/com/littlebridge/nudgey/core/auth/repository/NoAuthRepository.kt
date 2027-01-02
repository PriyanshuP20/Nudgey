package com.littlebridge.nudgey.core.auth.repository

import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.asError
import com.littlebridge.nudgey.core.common.asSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Auth repository for [com.littlebridge.nudgey.core.auth.AuthMode.OPEN].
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

    override suspend fun signIn(
        email: String,
        password: String,
        guestProgressPolicy: GuestProgressPolicy,
    ): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun signUp(displayName: String, email: String, password: String): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun signInAsGuest(): ApiState<AuthSession> = guestSession.asSuccess()

    override suspend fun sendPasswordReset(email: String): ApiState<Unit> =
        AuthError.Unknown().asError()

    override suspend fun signInWithGoogle(
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy,
    ): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun connectGoogle(
        email: String,
        password: String,
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy,
    ): ApiState<GoogleLinkOutcome> =
        AuthError.Unknown().asError()

    override suspend fun updateDisplayName(displayName: String): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun linkWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun linkWithGoogle(idToken: String): ApiState<AuthSession> =
        AuthError.Unknown().asError()

    override suspend fun signOut() = Unit

    // Open mode: do not attach an Authorization header.
    override fun accessToken(): String? = null

    override suspend fun refreshAccessToken(): String? = null

    override fun isGuestSession(): Boolean = true

    override suspend fun onAuthenticationLost() = Unit
}
