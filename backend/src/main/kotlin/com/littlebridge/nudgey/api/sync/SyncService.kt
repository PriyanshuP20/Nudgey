package com.littlebridge.nudgey.api.sync

import com.littlebridge.nudgey.api.account.AccountRepository
import com.littlebridge.nudgey.api.account.PreferenceWriteResult
import com.littlebridge.nudgey.api.account.Preferences
import com.littlebridge.nudgey.api.content.ContentRepository
import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.missions.MissionService
import com.littlebridge.nudgey.api.util.ApiTime
import com.littlebridge.nudgey.api.util.Validation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.sql.Connection
import java.util.UUID

class SyncService(
    private val database: Database,
    private val json: Json,
    private val syncRepository: SyncRepository = SyncRepository(),
    private val feedRepository: FeedRepository = FeedRepository(),
    private val accountRepository: AccountRepository = AccountRepository(),
    private val contentRepository: ContentRepository = ContentRepository(json),
    private val missionService: MissionService,
) {
    fun push(userId: UUID, operations: List<SyncOperation>): List<PushResult> {
        database.requireOperational()
        return operations.mapIndexed { index, operation ->
            val hasLaterSessionOps = operations.drop(index + 1).any {
                it.type == "FOCUS_SESSION_COMPLETED" || it.type == "ACTIVITY_SESSION_COMPLETED"
            }
            process(userId, operation, hasLaterSessionOps)
        }
    }

    fun pull(userId: UUID, cursor: Long, limit: Int): PullPage =
        database.withConnection { connection ->
            database.requireOperational()
            val lastSeq = syncRepository.lastFeedSeq(connection, userId)
            if (cursor > lastSeq) badRequest("cursor is ahead of the feed")
            val oldestSeq = syncRepository.oldestFeedSeq(connection, userId)
            if (cursor > 0 && oldestSeq != null && cursor < oldestSeq - 1) {
                throw ApiException(
                    io.ktor.http.HttpStatusCode.Gone,
                    "E-SYNC-CURSOR-GONE",
                    "Sync cursor expired",
                    "The cursor is older than the retained feed; re-pull from the start.",
                )
            }
            val entries = feedRepository.read(connection, userId, cursor, limit)
            val results = mutableListOf<JsonObject>()
            val tombstones = mutableListOf<TombstoneEntry>()
            for (entry in entries) {
                val payload = json.parseToJsonElement(entry.payload).jsonObject
                if (entry.kind == "tombstone") {
                    tombstones += TombstoneEntry(
                        kind = payload.string("kind") ?: "focus_session",
                        targetId = payload.string("targetId") ?: "",
                        deletedAtEpochMillis = payload.long("deletedAtEpochMillis") ?: 0,
                        seq = entry.seq,
                    )
                    continue
                }
                val type = when (entry.kind) {
                    "focus_session" -> "FOCUS_SESSION"
                    "activity_session" -> "ACTIVITY_SESSION"
                    "mission_claim_result" -> "MISSION_CLAIM_RESULT"
                    "preferences" -> "PREFERENCES"
                    "profile" -> "PROFILE"
                    else -> continue
                }
                val objectValue = buildJsonObject {
                    put("type", type)
                    put("seq", entry.seq)
                    if (entry.kind == "focus_session" || entry.kind == "activity_session") {
                        put("session", payload)
                    } else {
                        payload.forEach { (key, value) -> put(key, value) }
                    }
                }
                results += objectValue
            }
            PullPage(
                data = PullResponseData(results = results, tombstones = tombstones),
                nextCursor = (entries.lastOrNull()?.seq ?: cursor).toString(),
                retentionFloorEpochMillis = feedRepository.retentionFloor(connection, userId).toEpochMilli(),
                appliedLimit = limit,
            )
        }

    private fun process(
        userId: UUID,
        operation: SyncOperation,
        hasLaterSessionOps: Boolean,
    ): PushResult {
        val operationId = try {
            UUID.fromString(operation.operationId)
        } catch (_: Exception) {
            return PushResult(
                operationId = operation.operationId,
                status = "rejected",
                reason = "E-VALIDATION",
                retryable = false,
            )
        }

        val existing = database.withConnection { connection ->
            syncRepository.findOperation(connection, userId, operationId)
        }
        if (existing != null) return existingResult(operation, existing)

        if (operation.schemaVersion != ApiTime.SCHEMA_VERSION) {
            database.transaction { connection ->
                syncRepository.insertRejected(
                    connection, userId, operationId, operation.type, operation.schemaVersion, "E-UNSUPPORTED-SCHEMA",
                )
            }
            return PushResult(operation.operationId, "rejected", "E-UNSUPPORTED-SCHEMA", false)
        }

        return try {
            val outcome = database.transaction { connection ->
                when (val applied = apply(connection, userId, operation, hasLaterSessionOps)) {
                    is ApplyResult.Applied -> {
                        syncRepository.insertApplied(
                            connection,
                            userId,
                            operationId,
                            operation.type,
                            operation.schemaVersion,
                            applied.result,
                        )
                        applied
                    }
                    is ApplyResult.Terminal -> {
                        syncRepository.insertRejected(
                            connection, userId, operationId, operation.type, operation.schemaVersion, applied.reason,
                        )
                        applied
                    }
                    is ApplyResult.Retryable -> applied
                }
            }
            when (outcome) {
                is ApplyResult.Applied -> PushResult(
                    operationId = operation.operationId,
                    status = "applied",
                    rowVersion = outcome.result.long("rowVersion"),
                    xpDelta = outcome.result.int("xpDelta"),
                    balance = outcome.result.int("balance"),
                )
                is ApplyResult.Retryable -> PushResult(
                    operationId = operation.operationId,
                    status = "rejected",
                    reason = outcome.reason,
                    retryable = true,
                )
                is ApplyResult.Terminal -> PushResult(
                    operationId = operation.operationId,
                    status = "rejected",
                    reason = outcome.reason,
                    retryable = false,
                )
            }
        } catch (e: ApiException) {
            val retryable = e.code == "E-PREFERENCE-VERSION" || e.code == "E-MISSION-NOT-ELIGIBLE"
            if (!retryable) {
                database.transaction { connection ->
                    syncRepository.insertRejected(
                        connection, userId, operationId, operation.type, operation.schemaVersion, e.code,
                    )
                }
            }
            PushResult(
                operationId = operation.operationId,
                status = "rejected",
                reason = e.code,
                retryable = retryable,
            )
        }
    }

    private fun apply(
        connection: Connection,
        userId: UUID,
        operation: SyncOperation,
        hasLaterSessionOps: Boolean,
    ): ApplyResult = when (operation.type) {
        "FOCUS_SESSION_COMPLETED" -> applyFocus(connection, userId, operation)
        "ACTIVITY_SESSION_COMPLETED" -> applyActivity(connection, userId, operation)
        "MISSION_CLAIM" -> applyClaim(connection, userId, operation, hasLaterSessionOps)
        "PREFERENCES_UPDATED" -> applyPreferences(connection, userId, operation)
        "PROFILE_UPDATED" -> applyProfile(connection, userId, operation)
        "TOMBSTONE" -> applyTombstone(connection, userId, operation)
        else -> ApplyResult.Terminal("E-VALIDATION")
    }

    private fun applyFocus(connection: Connection, userId: UUID, operation: SyncOperation): ApplyResult {
        val payload = json.decodeFromJsonElement(FocusSessionPayload.serializer(), operation.payload)
        val sessionId = Validation.sessionId(payload.sessionId, "sessionId")
        ApiTime.zone(payload.timezone)
        ApiTime.requireSaneInstant(payload.completedAtEpochMillis)
        if (payload.startedAtEpochMillis > payload.completedAtEpochMillis) {
            badRequest("startedAtEpochMillis must not exceed completedAtEpochMillis")
        }
        if (payload.durationSeconds !in 1..86400) badRequest("durationSeconds is out of bounds")
        if (payload.breakSeconds != null && (payload.breakSeconds < 0 || payload.breakSeconds > payload.durationSeconds)) {
            badRequest("breakSeconds is out of bounds")
        }
        val day = ApiTime.epochDay(payload.completedAtEpochMillis, ApiTime.zone(payload.timezone))
        val normalized = payload.copy(sessionId = sessionId)
        val inserted = syncRepository.insertFocusSession(connection, userId, normalized, day)
        if (inserted) {
            syncRepository.addFocusProgress(connection, userId, day, payload.durationSeconds / 60)
            feedRepository.append(
                connection,
                userId,
                "focus_session",
                buildJsonObject {
                    put("sessionId", sessionId)
                    put("startedAtEpochMillis", payload.startedAtEpochMillis)
                    put("completedAtEpochMillis", payload.completedAtEpochMillis)
                    put("timezone", payload.timezone)
                    put("durationSeconds", payload.durationSeconds)
                    put("completedEpochDay", day)
                    if (payload.breakSeconds != null) put("breakSeconds", payload.breakSeconds)
                },
            )
        }
        return ApplyResult.Applied()
    }

    private fun applyActivity(connection: Connection, userId: UUID, operation: SyncOperation): ApplyResult {
        val payload = json.decodeFromJsonElement(ActivitySessionPayload.serializer(), operation.payload)
        val sessionId = Validation.sessionId(payload.sessionId, "sessionId")
        ApiTime.zone(payload.timezone)
        ApiTime.requireSaneInstant(payload.completedAtEpochMillis)
        if (payload.startedAtEpochMillis > payload.completedAtEpochMillis) {
            badRequest("startedAtEpochMillis must not exceed completedAtEpochMillis")
        }
        if (payload.durationSeconds !in 1..86400) badRequest("durationSeconds is out of bounds")
        if (!contentRepository.hasActivity(connection, payload.activityId)) {
            return ApplyResult.Terminal("E-VALIDATION")
        }
        val day = ApiTime.epochDay(payload.completedAtEpochMillis, ApiTime.zone(payload.timezone))
        val normalized = payload.copy(sessionId = sessionId)
        val inserted = syncRepository.insertActivitySession(connection, userId, normalized, day)
        if (inserted) {
            syncRepository.addActivityProgress(connection, userId, day)
            feedRepository.append(
                connection,
                userId,
                "activity_session",
                buildJsonObject {
                    put("sessionId", sessionId)
                    put("activityId", payload.activityId)
                    put("startedAtEpochMillis", payload.startedAtEpochMillis)
                    put("completedAtEpochMillis", payload.completedAtEpochMillis)
                    put("timezone", payload.timezone)
                    put("durationSeconds", payload.durationSeconds)
                    put("completedEpochDay", day)
                },
            )
        }
        return ApplyResult.Applied()
    }

    private fun applyClaim(
        connection: Connection,
        userId: UUID,
        operation: SyncOperation,
        hasLaterSessionOps: Boolean,
    ): ApplyResult {
        val payload = json.decodeFromJsonElement(MissionClaimPayload.serializer(), operation.payload)
        val outcome = missionService.claim(
            connection = connection,
            userId = userId,
            missionId = payload.missionId,
            occurredAtEpochMillis = operation.occurredAtEpochMillis,
            timezone = payload.timezone,
        )
        return when (outcome.status) {
            "claimed", "already_claimed" -> ApplyResult.Applied(
                buildJsonObject {
                    if (outcome.xpDelta != null) put("xpDelta", outcome.xpDelta)
                    put("balance", outcome.balance)
                },
            )
            else -> if (hasLaterSessionOps) {
                ApplyResult.Retryable("E-MISSION-NOT-ELIGIBLE")
            } else {
                ApplyResult.Terminal("E-MISSION-NOT-ELIGIBLE")
            }
        }
    }

    private fun applyPreferences(connection: Connection, userId: UUID, operation: SyncOperation): ApplyResult {
        val payload = json.decodeFromJsonElement(PreferencesUpdatedPayload.serializer(), operation.payload)
        val preferences = Preferences.fromJson(payload.preferences)
        return when (val result = accountRepository.updatePreferences(connection, userId, preferences, payload.baseRowVersion)) {
            is PreferenceWriteResult.Applied -> {
                feedRepository.append(
                    connection,
                    userId,
                    "preferences",
                    buildJsonObject {
                        put("preferences", preferences.toJson())
                        put("rowVersion", result.rowVersion)
                    },
                )
                ApplyResult.Applied(buildJsonObject { put("rowVersion", result.rowVersion) })
            }
            PreferenceWriteResult.Conflict -> ApplyResult.Retryable("E-PREFERENCE-VERSION")
        }
    }

    private fun applyProfile(connection: Connection, userId: UUID, operation: SyncOperation): ApplyResult {
        val payload = json.decodeFromJsonElement(ProfileUpdatedPayload.serializer(), operation.payload)
        val name = Validation.displayName(payload.displayName)
        accountRepository.updateDisplayName(connection, userId, name)
        feedRepository.append(
            connection,
            userId,
            "profile",
            buildJsonObject { put("displayName", name) },
        )
        return ApplyResult.Applied()
    }

    private fun applyTombstone(connection: Connection, userId: UUID, operation: SyncOperation): ApplyResult {
        val payload = json.decodeFromJsonElement(TombstonePayload.serializer(), operation.payload)
        if (payload.kind !in setOf("focus_session", "activity_session")) {
            return ApplyResult.Terminal("E-VALIDATION")
        }
        val targetId = Validation.sessionId(payload.targetId, "targetId")
        val targetUuid = Validation.sessionUuid(targetId)
        ApiTime.requireSaneInstant(payload.deletedAtEpochMillis)
        val day = if (payload.kind == "focus_session") {
            syncRepository.deleteFocusSession(connection, userId, targetUuid)
        } else {
            syncRepository.deleteActivitySession(connection, userId, targetUuid)
        }
        if (day != null) {
            if (payload.kind == "focus_session") {
                syncRepository.recomputeFocusDay(connection, userId, day)
            } else {
                syncRepository.recomputeActivityDay(connection, userId, day)
            }
        }
        feedRepository.append(
            connection,
            userId,
            "tombstone",
            buildJsonObject {
                put("kind", payload.kind)
                put("targetId", targetId)
                put("deletedAtEpochMillis", payload.deletedAtEpochMillis)
            },
        )
        return ApplyResult.Applied()
    }

    private fun existingResult(operation: SyncOperation, existing: StoredOperation): PushResult {
        if (existing.status == "applied") {
            val result = existing.result?.let {
                runCatching { json.parseToJsonElement(it).jsonObject }.getOrNull()
            }
            return PushResult(
                operationId = operation.operationId,
                status = "duplicate",
                rowVersion = result?.long("rowVersion"),
                xpDelta = result?.int("xpDelta"),
                balance = result?.int("balance"),
            )
        }
        return PushResult(
            operationId = operation.operationId,
            status = "rejected",
            reason = existing.reason,
            retryable = false,
        )
    }

    private fun JsonObject.string(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull

    private fun JsonObject.long(key: String): Long? =
        this[key]?.jsonPrimitive?.longOrNull

    private fun JsonObject.int(key: String): Int? =
        this[key]?.jsonPrimitive?.intOrNull
}

private sealed interface ApplyResult {
    data class Applied(val result: JsonObject = JsonObject(emptyMap())) : ApplyResult
    data class Retryable(val reason: String) : ApplyResult
    data class Terminal(val reason: String) : ApplyResult
}
