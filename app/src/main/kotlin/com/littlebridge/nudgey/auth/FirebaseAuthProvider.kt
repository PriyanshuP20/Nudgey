package com.littlebridge.nudgey.auth

import android.util.Base64
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.AuthUser
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome
import com.littlebridge.nudgey.core.auth.provider.AuthProvider
import com.littlebridge.nudgey.core.auth.provider.AuthProviderException
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

class FirebaseAuthProvider : AuthProvider {
    override val id: String = "firebase"

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    override suspend fun signIn(email: String, password: String): AuthSession = mapped {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        requireUser(result.user).toSession()
    }

    override suspend fun sendPasswordReset(email: String): Boolean = mapped {
        auth.sendPasswordResetEmail(email.trim()).await()
        true
    }

    override suspend fun signUp(displayName: String, email: String, password: String): AuthSession = mapped {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = requireUser(result.user)
        if (displayName.isNotBlank()) {
            user.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName.trim())
                    .build(),
            ).await()
        }
        requireUser(auth.currentUser).toSession(forceRefresh = displayName.isNotBlank())
    }

    override suspend fun signInAnonymously(): AuthSession? = mapped {
        auth.currentUser?.let { return@mapped it.toSession() }
        auth.signInAnonymously().await().user?.toSession()
    }

    /**
     * Google and email/password accounts are separate Firebase identities by
     * default. When the Google email already belongs to a password account,
     * keep the token in the error so the login screen can verify the password
     * once and link Google to that same account.
     */
    override suspend fun signInWithGoogle(idToken: String): AuthSession? {
        val googleEmail = tokenClaims(idToken)
            ?.optString("email")
            ?.takeIf { it.isNotBlank() }
        return try {
            mapped {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                requireUser(result.user).toSession()
            }
        } catch (e: AuthProviderException) {
            val error = e.error
            if (error is AuthError.DifferentSignInMethod && googleEmail != null) {
                throw AuthProviderException(AuthError.DifferentSignInMethod(googleEmail))
            }
            throw e
        }
    }

    /**
     * Signs in with the existing password and links Google to that same account.
     * The password sign-in and the link are one provider operation so the
     * repository does not publish an authenticated session until linking has
     * been attempted.
     */
    override suspend fun connectGoogle(
        email: String,
        password: String,
        idToken: String,
    ): GoogleLinkOutcome? = mapped {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val passwordUser = requireUser(result.user)
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val googleLinked = try {
            passwordUser.linkWithCredential(credential).await()
            true
        } catch (_: FirebaseException) {
            // The password identity is valid and already signed in. Preserve it
            // instead of trapping the user on the login screen; the link can be
            // retried the next time Google sign-in is attempted.
            false
        }
        GoogleLinkOutcome(
            session = requireUser(auth.currentUser).toSession(forceRefresh = googleLinked),
            googleLinked = googleLinked,
        )
    }

    override suspend fun linkWithEmail(displayName: String, email: String, password: String): AuthSession? = mapped {
        val user = auth.currentUser ?: throw AuthProviderException(AuthError.SessionExpired)
        val credential = EmailAuthProvider.getCredential(email.trim(), password)
        val result = user.linkWithCredential(credential).await()
        val linked = requireUser(result.user)
        if (displayName.isNotBlank()) {
            linked.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setDisplayName(displayName.trim())
                    .build(),
            ).await()
        }
        requireUser(auth.currentUser).toSession(forceRefresh = displayName.isNotBlank())
    }

    override suspend fun updateDisplayName(displayName: String): AuthSession? = mapped {
        val user = auth.currentUser ?: throw AuthProviderException(AuthError.SessionExpired)
        user.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(displayName.trim())
                .build(),
        ).await()
        requireUser(auth.currentUser).toSession(forceRefresh = true)
    }

    override suspend fun linkWithGoogle(idToken: String): AuthSession? = mapped {
        val user = auth.currentUser ?: throw AuthProviderException(AuthError.SessionExpired)
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        user.linkWithCredential(credential).await()
        requireUser(auth.currentUser).toSession(forceRefresh = true)
    }

    override suspend fun refresh(session: AuthSession): AuthSession = mapped {
        val user = auth.currentUser ?: throw AuthProviderException(AuthError.SessionExpired)
        val token = user.getIdToken(false).await()
        val value = token.token ?: throw AuthProviderException(AuthError.SessionExpired)
        session.copy(
            user = user.toAuthUser(value),
            accessToken = value,
            expiresAtEpochSeconds = token.expirationTimestamp / 1000,
        )
    }

    override suspend fun signOut(session: AuthSession?) {
        auth.signOut()
    }

    private suspend fun <T> mapped(block: suspend () -> T): T =
        try {
            block()
        } catch (e: FirebaseException) {
            throw AuthProviderException(e.toAuthError())
        }

    private fun requireUser(user: FirebaseUser?): FirebaseUser =
        user ?: throw AuthProviderException(AuthError.SessionExpired)

    private suspend fun FirebaseUser.toSession(forceRefresh: Boolean = false): AuthSession {
        val token = getIdToken(forceRefresh).await()
        val value = token.token ?: throw AuthProviderException(AuthError.SessionExpired)
        return AuthSession(
            user = toAuthUser(value),
            accessToken = value,
            refreshToken = null,
            expiresAtEpochSeconds = token.expirationTimestamp / 1000,
        )
    }

    private fun FirebaseUser.toAuthUser(token: String): AuthUser {
        val claims = tokenClaims(token)
        return AuthUser(
            id = uid,
            email = email.orEmpty().ifBlank {
                claims?.optString("email").orEmpty()
            },
            displayName = displayName?.takeIf { it.isNotBlank() }
                ?: claims?.optString("name")?.takeIf { it.isNotBlank() },
            photoUrl = photoUrl?.toString()?.takeIf { it.isNotBlank() }
                ?: claims?.optString("picture")?.takeIf { it.isNotBlank() },
            providerIds = providerData.mapNotNull { it.providerId }.distinct(),
            isGuest = isAnonymous,
        )
    }

    private fun tokenClaims(token: String): JSONObject? {
        val payload = token.split('.').getOrNull(1) ?: return null
        return runCatching {
            val decoded = Base64.decode(
                payload,
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING,
            )
            JSONObject(decoded.decodeToString())
        }.getOrNull()
    }

    private fun FirebaseException.toAuthError(): AuthError {
        val code = (this as? FirebaseAuthException)?.errorCode
        if (code == "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ||
            code == "ERROR_CREDENTIAL_ALREADY_IN_USE"
        ) {
            return AuthError.DifferentSignInMethod()
        }
        return when (this) {
            is FirebaseAuthInvalidUserException -> AuthError.UserNotFound
            is FirebaseAuthInvalidCredentialsException -> AuthError.InvalidCredentials
            is FirebaseAuthUserCollisionException -> AuthError.EmailInUse
            is FirebaseAuthWeakPasswordException -> AuthError.WeakPassword
            is FirebaseAuthRecentLoginRequiredException -> AuthError.SessionExpired
            is FirebaseNetworkException -> AuthError.Network(this)
            else -> AuthError.Unknown(this)
        }
    }
}
