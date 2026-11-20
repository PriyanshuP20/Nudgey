package com.littlebridge.nudgey.api.admin

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class AdminConfigResponse(
    val revision: Int,
    val env: String,
    val state: String,
    val authorUid: String? = null,
    val notes: String? = null,
    val publishedAtEpochMillis: Long? = null,
    val payload: JsonObject,
)

@Serializable
data class ConfigVersionSummary(
    val revision: Int,
    val env: String,
    val state: String,
    val authorUid: String? = null,
    val notes: String? = null,
    val createdAtEpochMillis: Long? = null,
    val publishedAtEpochMillis: Long? = null,
    val supersededAtEpochMillis: Long? = null,
)

@Serializable
data class ConfigHistoryResponse(
    val items: List<ConfigVersionSummary> = emptyList(),
)

@Serializable
data class PublishConfigRequest(
    val expectedRevision: Int,
    val notes: String? = null,
    val payload: JsonObject,
)

@Serializable
data class RollbackConfigRequest(
    val expectedRevision: Int,
    val targetRevision: Int,
    val notes: String? = null,
)

@Serializable
data class AuditEntry(
    val id: String,
    val actorUid: String,
    val action: String,
    val entity: String,
    val entityId: String? = null,
    val before: JsonElement? = null,
    val after: JsonElement? = null,
    val createdAtEpochMillis: Long? = null,
)

@Serializable
data class AuditResponse(
    val items: List<AuditEntry> = emptyList(),
)
