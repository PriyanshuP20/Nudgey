package com.littlebridge.samplecodebase.core.network.dto

import kotlinx.serialization.Serializable

/** Network DTO mirroring the JSON contract of the remote API. */
@Serializable
data class PostDto(
    val id: Long,
    val userId: Long,
    val title: String,
    val body: String,
)
