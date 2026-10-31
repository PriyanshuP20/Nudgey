package com.littlebridge.nudgey.api.sync

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class SyncOperation(
    val operationId: String,
    val type: String,
    val schemaVersion: Int = 1,
    val occurredAtEpochMillis: Long,
    val payload: JsonObject,
)

@Serializable
data class PushRequest(val operations: List<SyncOperation>)

@Serializable
data class PushResult(
    val operationId: String,
    val status: String,
    val reason: String? = null,
    val retryable: Boolean = false,
    val rowVersion: Long? = null,
    val xpDelta: Int? = null,
    val balance: Int? = null,
)

@Serializable
data class PushResponseData(val results: List<PushResult>)

@Serializable
data class FocusSessionPayload(
    val sessionId: String,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long,
    val timezone: String,
    val durationSeconds: Int,
    val completedEpochDay: Int? = null,
    val breakSeconds: Int? = null,
)

@Serializable
data class ActivitySessionPayload(
    val sessionId: String,
    val activityId: String,
    val startedAtEpochMillis: Long,
    val completedAtEpochMillis: Long,
    val timezone: String,
    val durationSeconds: Int,
    val completedEpochDay: Int? = null,
)

@Serializable
data class MissionClaimPayload(
    val missionId: String,
    val timezone: String,
)

@Serializable
data class PreferencesUpdatedPayload(
    val preferences: JsonObject,
    val baseRowVersion: Long? = null,
)

@Serializable
data class ProfileUpdatedPayload(
    val displayName: String? = null,
)

@Serializable
data class TombstonePayload(
    val kind: String,
    val targetId: String,
    val deletedAtEpochMillis: Long,
)

@Serializable
data class TombstoneEntry(
    val kind: String,
    val targetId: String,
    val deletedAtEpochMillis: Long,
    val seq: Long,
)

@Serializable
data class PullResponseData(
    val results: List<JsonObject>,
    val tombstones: List<TombstoneEntry>,
)

data class PullPage(
    val data: PullResponseData,
    val nextCursor: String,
    val retentionFloorEpochMillis: Long,
    val appliedLimit: Int,
)

data class OpResult(
    val status: String,
    val reason: String? = null,
    val retryable: Boolean = false,
    val rowVersion: Long? = null,
    val xpDelta: Int? = null,
    val balance: Int? = null,
)
