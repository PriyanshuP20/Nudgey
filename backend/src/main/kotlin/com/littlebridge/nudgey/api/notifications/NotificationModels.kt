package com.littlebridge.nudgey.api.notifications

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class NotificationItem(
    val id: String,
    val category: String,
    val copy: JsonObject,
    val action: JsonObject,
    val publishedAtEpochMillis: Long,
    val expiresAtEpochMillis: Long? = null,
)

@Serializable
data class NotificationListResponse(val items: List<NotificationItem>)

@Serializable
data class NotificationReadResponse(val readAtEpochMillis: Long)

@Serializable
data class TestNotificationResponse(val messageId: String)
