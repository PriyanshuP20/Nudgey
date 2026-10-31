package com.littlebridge.nudgey.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.provider.AuthProvider
import com.littlebridge.nudgey.core.auth.provider.AuthProviderException
import kotlinx.coroutines.tasks.await

class FirebaseAuthProvider : AuthProvider {
    override val id: String = "firebase"

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    override suspend fun signIn(email: String, password: String): AuthSession {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        return requireUser(result.user).toSession()
    }

    override suspend fun signUp(displayName: String, email: String, password: String): AuthSession {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = requireUser(result.user)
        if (displayName.isNotBlank()) {
            user.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName.trim())
                    .build(),
            ).await()
        }
        return user.toSession()
    }

    override suspend fun signInAnonymously(): AuthSession? {
        auth.currentUser?.let { return it.toSession() }
        val result = auth.signInAnonymously().await()
        return result.user?.toSession()
    }

    override suspend fun refresh(session: AuthSession): AuthSession {
        val user = auth.currentUser ?: throw AuthProviderException(AuthError.SessionExpired)
        val token = user.getIdToken(false).await()
        val value = token.token ?: throw AuthProviderException(AuthError.SessionExpired)
        return session.copy(
            user = user.toAuthUser(),
            accessToken = value,
            expiresAtEpochSeconds = token.expirationTimestamp / 1000,
        )
    }

    override suspend fun signOut(session: AuthSession?) {
        auth.signOut()
    }

    private fun requireUser(user: FirebaseUser?): FirebaseUser =
        user ?: throw AuthProviderException(AuthError.SessionExpired)

    private suspend fun FirebaseUser.toSession(): AuthSession {
        val token = getIdToken(false).await()
        val value = token.token ?: throw AuthProviderException(AuthError.SessionExpired)
        return AuthSession(
            user = toAuthUser(),
            accessToken = value,
            refreshToken = null,
            expiresAtEpochSeconds = token.expirationTimestamp / 1000,
        )
    }

    private fun FirebaseUser.toAuthUser(): AuthUser =
        AuthUser(
            id = uid,
            email = email.orEmpty(),
            displayName = displayName,
        )
}
