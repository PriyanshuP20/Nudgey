package com.littlebridge.nudgey.core.auth.model

import kotlinx.serialization.Serializable

/** Authenticated user identity. Provider-agnostic. */
@Serializable
data class AuthUser(
    val id: String,
    val email: String,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val providerIds: List<String> = emptyList(),
    val isGuest: Boolean = false,
)
