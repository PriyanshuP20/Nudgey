package com.littlebridge.nudgey.auth

import com.littlebridge.nudgey.core.auth.AuthIds
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.provider.AuthProvider
import com.littlebridge.nudgey.core.auth.provider.AuthProviderException
import kotlinx.coroutines.delay

/**
 * In-memory, demo-only provider so the app runs end-to-end with no backend.
 * Replace it in DI with a real provider (Firebase / Cognito / Supabase / custom).
 *
 * Demo account: `demo@sample.dev` / `password`.
 */
class StubAuthProvider : AuthProvider {

    override val id: String = "stub"

    private val users = mutableMapOf(
        DEMO_EMAIL to (DEMO_PASSWORD to userFor(DEMO_EMAIL, "Demo User")),
    )

    override suspend fun signIn(email: String, password: String): AuthSession {
        delay(NETWORK_DELAY_MS)
        val entry = users[email.trim().lowercase()]
            ?: throw AuthProviderException(AuthError.UserNotFound)
        if (entry.first != password) throw AuthProviderException(AuthError.InvalidCredentials)
        return sessionFor(entry.second)
    }

    override suspend fun signUp(displayName: String, email: String, password: String): AuthSession {
        delay(NETWORK_DELAY_MS)
        val normalized = email.trim().lowercase()
        if (normalized.isBlank()) throw AuthProviderException(AuthError.InvalidCredentials)
        if (password.length < MIN_PASSWORD_LENGTH) throw AuthProviderException(AuthError.WeakPassword)
        if (users.containsKey(normalized)) throw AuthProviderException(AuthError.EmailInUse)

        val name = displayName.trim().ifBlank { normalized.substringBefore('@') }
        val user = userFor(normalized, name)
        users[normalized] = password to user
        return sessionFor(user)
    }

    override suspend fun refresh(session: AuthSession): AuthSession = session

    override suspend fun signOut(session: AuthSession?) = Unit

    private fun userFor(email: String, name: String) =
        AuthUser(
            id = AuthIds.opaque(email),
            email = email,
            displayName = name,
            providerIds = listOf("demo"),
        )

    private fun sessionFor(user: AuthUser) = AuthSession(
        user = user,
        accessToken = "stub-access-${user.id}",
        refreshToken = "stub-refresh-${user.id}",
        expiresAtEpochSeconds = null,
    )

    private companion object {
        const val NETWORK_DELAY_MS = 600L
        const val MIN_PASSWORD_LENGTH = 6
        const val DEMO_EMAIL = "demo@sample.dev"
        const val DEMO_PASSWORD = "password"
    }
}
