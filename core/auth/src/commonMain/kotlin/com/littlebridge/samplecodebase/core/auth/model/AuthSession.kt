package com.littlebridge.samplecodebase.core.auth.model

import kotlinx.serialization.Serializable

/**
 * A provider-agnostic session. Whatever the backing provider (Firebase, Cognito,
 * Supabase, custom API), adapters normalize their tokens into this shape so the
 * rest of the app never depends on a vendor type.
 */
@Serializable
data class AuthSession(
    val user: AuthUser,
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresAtEpochSeconds: Long? = null,
) {
    fun isExpired(nowEpochSeconds: Long): Boolean =
        expiresAtEpochSeconds != null && nowEpochSeconds >= expiresAtEpochSeconds
}
