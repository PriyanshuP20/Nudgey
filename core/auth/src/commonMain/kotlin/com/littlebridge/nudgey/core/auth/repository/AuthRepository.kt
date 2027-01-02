package com.littlebridge.nudgey.core.auth.repository

import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.common.GuestProgressPolicy
import com.littlebridge.nudgey.core.common.TokenProvider
import kotlinx.coroutines.flow.StateFlow

/**
 * Single entry point for authentication used by the UI. It also implements
 * [TokenProvider] so the network layer can obtain/refresh the access token and
 * trigger auto-logout — without either module depending on the other concretely.
 */
interface AuthRepository : TokenProvider {
    val authState: StateFlow<AuthState>

    /** Loads any persisted session. Call once at app start. */
    suspend fun restore()

    suspend fun signIn(
        email: String,
        password: String,
        guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD,
    ): ApiState<AuthSession>

    suspend fun signUp(displayName: String, email: String, password: String): ApiState<AuthSession>

    suspend fun signInAsGuest(): ApiState<AuthSession>

    suspend fun sendPasswordReset(email: String): ApiState<Unit>

    suspend fun signInWithGoogle(
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD,
    ): ApiState<AuthSession>

    /**
     * Connects Google to an existing email/password account. This is the
     * recovery path when Google sign-in reports that the email already uses a
     * password: the user proves the password once and both methods then work.
     */
    suspend fun connectGoogle(
        email: String,
        password: String,
        idToken: String,
        guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD,
    ): ApiState<GoogleLinkOutcome>

    /** Updates the current account's display name. */
    suspend fun updateDisplayName(displayName: String): ApiState<AuthSession>

    /** Upgrades the current local guest by creating an email/password account and carrying progress over. */
    suspend fun linkWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): ApiState<AuthSession>

    /** Upgrades the current local guest by signing in with Google and carrying progress over. */
    suspend fun linkWithGoogle(idToken: String): ApiState<AuthSession>

    suspend fun signOut()
}
