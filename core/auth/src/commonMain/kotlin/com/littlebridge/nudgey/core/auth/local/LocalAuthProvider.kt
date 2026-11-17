package com.littlebridge.nudgey.core.auth.local

import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.provider.AuthProvider
import com.littlebridge.nudgey.core.auth.provider.AuthProviderException
import com.littlebridge.nudgey.core.auth.AuthIds

/**
 * Fully local, offline authentication. The first sign-up stores a salted hash of
 * the credential on the device; subsequent sign-ins verify against it. No network,
 * no backend — ideal for on-device / privacy-first apps and demos.
 */
class LocalAuthProvider(
    private val store: LocalCredentialsStore,
    private val hasher: PasswordHasher = Sha256PasswordHasher,
) : AuthProvider {

    override val id: String = "on_device"

    override suspend fun signIn(email: String, password: String): AuthSession {
        val credentials = store.load() ?: throw AuthProviderException(AuthError.UserNotFound)
        if (!credentials.email.equals(email.trim(), ignoreCase = true)) {
            throw AuthProviderException(AuthError.UserNotFound)
        }
        if (!hasher.verify(password, credentials.salt, credentials.passwordHash)) {
            throw AuthProviderException(AuthError.InvalidCredentials)
        }
        if (hasher.needsUpgrade(credentials.passwordHash)) {
            val salt = hasher.createSalt()
            val upgraded = credentials.copy(
                salt = salt,
                passwordHash = hasher.hash(password, salt),
            )
            store.save(upgraded)
            return sessionFor(upgraded)
        }
        return sessionFor(credentials)
    }

    override suspend fun signUp(displayName: String, email: String, password: String): AuthSession {
        val normalized = email.trim().lowercase()
        if (normalized.isBlank()) throw AuthProviderException(AuthError.InvalidCredentials)
        if (password.length < MIN_PASSWORD_LENGTH) throw AuthProviderException(AuthError.WeakPassword)
        if (store.load() != null) throw AuthProviderException(AuthError.EmailInUse)

        val salt = hasher.createSalt()
        val credentials = LocalCredentials(
            email = normalized,
            displayName = displayName.trim().ifBlank { normalized.substringBefore('@') },
            salt = salt,
            passwordHash = hasher.hash(password, salt),
        )
        store.save(credentials)
        return sessionFor(credentials)
    }

    override suspend fun refresh(session: AuthSession): AuthSession = session

    override suspend fun updateDisplayName(displayName: String): AuthSession? {
        val credentials = store.load() ?: throw AuthProviderException(AuthError.UserNotFound)
        val updated = credentials.copy(displayName = displayName.trim())
        store.save(updated)
        return sessionFor(updated)
    }

    override suspend fun signOut(session: AuthSession?) = Unit

    private fun sessionFor(credentials: LocalCredentials) = AuthSession(
        user = AuthUser(
            id = AuthIds.opaque(credentials.email),
            email = credentials.email,
            displayName = credentials.displayName,
            providerIds = listOf("on_device"),
        ),
        accessToken = "",
        refreshToken = null,
        expiresAtEpochSeconds = null,
    )

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
