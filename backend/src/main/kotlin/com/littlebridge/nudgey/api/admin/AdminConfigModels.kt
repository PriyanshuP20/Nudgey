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
data class ConfigDraftResponse(
    val env: String,
    val baseRevision: Int,
    val updatedBy: String,
    val updatedAtEpochMillis: Long? = null,
    val payload: JsonObject,
)

@Serializable
data class ConfigDraftEnvelope(
    val draft: ConfigDraftResponse? = null,
)

@Serializable
data class SaveConfigDraftRequest(
    val expectedRevision: Int,
    val payload: JsonObject,
)

@Serializable
data class PreviewConfigRequest(
    val payload: JsonObject,
    val baseRevision: Int? = null,
)

@Serializable
data class ConfigDiffEntry(
    val path: String,
    val kind: String,
    val before: JsonElement? = null,
    val after: JsonElement? = null,
)

@Serializable
data class ConfigPreviewResponse(
    val valid: Boolean,
    val baseRevision: Int,
    val proposedRevision: Int,
    val errors: List<String> = emptyList(),
    val diff: List<ConfigDiffEntry> = emptyList(),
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

@Serializable
data class RegistryEntryResponse(
    val key: String,
    val kind: String,
    val type: String,
    val description: String? = null,
    val platform: String? = null,
    val introducedIn: String? = null,
    val removedIn: String? = null,
    val owner: String? = null,
    val constraints: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class UpsertRegistryEntryRequest(
    val kind: String,
    val type: String,
    val description: String? = null,
    val platform: String? = null,
    val introducedIn: String? = null,
    val removedIn: String? = null,
    val owner: String? = null,
    val constraints: JsonObject = JsonObject(emptyMap()),
)

@Serializable
data class RegistryResponse(
    val items: List<RegistryEntryResponse> = emptyList(),
)

@Serializable
data class AdminRoleResponse(
    val uid: String,
    val role: String,
    val grantedBy: String? = null,
    val grantedAtEpochMillis: Long? = null,
    val revokedAtEpochMillis: Long? = null,
)

@Serializable
data class GrantAdminRoleRequest(
    val uid: String,
)

@Serializable
data class RolesResponse(
    val items: List<AdminRoleResponse> = emptyList(),
)
