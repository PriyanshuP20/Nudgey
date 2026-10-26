package com.littlebridge.samplecodebase.core.common

/**
 * Provides the current access token and can refresh it on demand. Implemented by
 * the auth layer and consumed by the network layer (Ktor Bearer auth) so the two
 * never depend on each other concretely.
 */
interface TokenProvider {

    /** Current access token, or null when unauthenticated / open mode. */
    fun accessToken(): String?

    /**
     * Attempts to refresh the token. Returns the new access token on success, or
     * null when it cannot be refreshed (callers should treat this as auth loss).
     */
    suspend fun refreshAccessToken(): String?

    /** Invoked when authentication is irrecoverably lost (e.g. refresh failed). */
    suspend fun onAuthenticationLost()
}
