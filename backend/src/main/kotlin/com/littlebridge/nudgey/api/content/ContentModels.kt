package com.littlebridge.nudgey.api.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class RevisionBundle(
    val activities: Int,
    val missions: Int,
    val quotes: Int,
    val reminderTemplates: Int,
    val config: Int,
)

@Serializable
data class BootstrapResponse(
    val revisions: RevisionBundle,
    val serverTimeEpochMillis: Long,
)

@Serializable
data class ContentListResponse(
    val revision: Int,
    val items: List<JsonObject>,
)
