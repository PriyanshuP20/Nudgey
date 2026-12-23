package com.littlebridge.nudgey.core.auth.provider

import com.littlebridge.nudgey.core.auth.model.AuthError
import com.littlebridge.nudgey.core.auth.model.AuthSession
import com.littlebridge.nudgey.core.auth.model.GoogleLinkOutcome

/**
 * The **plug-in seam**. Implement this once per auth vendor and bind it in DI:
 *
 *  - Firebase   → wrap `FirebaseAuth`
 *  - Cognito    → wrap Amplify / AWS SDK
 *  - Supabase   → wrap `supabase-kt` Auth
 *  - Custom API → a Ktor provider hitting your custom auth endpoints
 *
 * Implementations should throw [AuthProviderException] for expected auth failures
 * (invalid credentials, email in use, …); the repository maps everything else to
 * [AuthError.Network]/[AuthError.Unknown].
 */
interface AuthProvider {
    /** Stable id of the provider, e.g. "firebase", "cognito", "supabase", "custom". */
    val id: String

    suspend fun signIn(email: String, password: String): AuthSession

    suspend fun signUp(displayName: String, email: String, password: String): AuthSession

    /** Optional silent guest sign-in for providers that support anonymous accounts. */
    suspend fun signInAnonymously(): AuthSession? = null

    /** Optional federated sign-in using a Google ID token. */
    suspend fun signInWithGoogle(idToken: String): AuthSession? = null

    /** Sends a password-reset email when the provider supports it. */
    suspend fun sendPasswordReset(email: String): Boolean = false

    /**
     * Resolves a Google/password collision: signs in with the existing
     * email/password identity, then links the Google credential to that same
     * account so both sign-in methods work from then on.
     */
    suspend fun connectGoogle(email: String, password: String, idToken: String): GoogleLinkOutcome? = null

    /** Updates the current account's display name. */
    suspend fun updateDisplayName(displayName: String): AuthSession? = null

    /** Links an email/password credential to the current guest account. */
    suspend fun linkWithEmail(displayName: String, email: String, password: String): AuthSession? = null

    /** Links a Google credential to the current guest account. */
    suspend fun linkWithGoogle(idToken: String): AuthSession? = null

    /** Refreshes/validates a session. May be a no-op for providers without refresh. */
    suspend fun refresh(session: AuthSession): AuthSession

    suspend fun signOut(session: AuthSession?)
}

/** Thrown by [AuthProvider] implementations for expected, typed auth failures. */
class AuthProviderException(
    val error: AuthError,
) : Exception(error.message)
