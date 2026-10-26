package com.littlebridge.samplecodebase.core.domain.model

/** Domain entity. Free of any framework or serialization annotation. */
data class Post(
    val id: Long,
    val userId: Long,
    val title: String,
    val body: String,
)
