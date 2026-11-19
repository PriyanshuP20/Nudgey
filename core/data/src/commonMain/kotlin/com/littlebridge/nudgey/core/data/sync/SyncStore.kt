package com.littlebridge.nudgey.core.data.sync

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlin.math.max
import kotlin.random.Random

data class OutboxOperation(
    val operationId: String,
    val type: String,
    val schemaVersion: Int,
    val occurredAtEpochMillis: Long,
    val payload: String,
    val attempts: Long,
)

class SyncStore(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
    private val clock: ActivityClock,
    private val json: Json,
) {
    private val queries get() = database.syncQueries

    suspend fun enqueueFocus(session: CompletedFocusSession, timezone: String) = withContext(dispatchers.io) {
        insert(
            type = "FOCUS_SESSION_COMPLETED",
            occurredAt = session.completedAtEpochMillis,
            payload = buildJsonObject {
                put("sessionId", session.id)
                put("startedAtEpochMillis", session.startedAtEpochMillis)
                put("completedAtEpochMillis", session.completedAtEpochMillis)
                put("timezone", timezone)
                put("durationSeconds", max(1L, session.durationMillis / 1000L))
                put("completedEpochDay", session.completedEpochDay)
            },
        )
    }

    suspend fun enqueueActivity(session: CompletedActivitySession, timezone: String) = withContext(dispatchers.io) {
        insert(
            type = "ACTIVITY_SESSION_COMPLETED",
            occurredAt = session.completedAtEpochMillis,
            payload = buildJsonObject {
                put("sessionId", session.id)
                put("activityId", session.activityId)
                put("startedAtEpochMillis", session.startedAtEpochMillis)
                put("completedAtEpochMillis", session.completedAtEpochMillis)
                put("timezone", timezone)
                put("durationSeconds", max(1L, session.durationMillis / 1000L))
                put("completedEpochDay", session.completedEpochDay)
            },
        )
    }

    suspend fun enqueuePreferences(
        preferences: FocusPreferences,
        occurredAtEpochMillis: Long,
        baseRowVersion: Long?,
    ) = withContext(dispatchers.io) {
        insert(
            type = "PREFERENCES_UPDATED",
            occurredAt = occurredAtEpochMillis,
            payload = buildJsonObject {
                put("preferences", preferencesPayload(preferences))
                if (baseRowVersion != null) put("baseRowVersion", baseRowVersion)
            },
        )
    }

    suspend fun enqueuePreferencesJson(
        preferences: JsonObject,
        occurredAtEpochMillis: Long,
        baseRowVersion: Long?,
    ) = withContext(dispatchers.io) {
        insert(
            type = "PREFERENCES_UPDATED",
            occurredAt = occurredAtEpochMillis,
            payload = buildJsonObject {
                put("preferences", preferences)
                if (baseRowVersion != null) put("baseRowVersion", baseRowVersion)
            },
        )
    }

    suspend fun enqueueMissionClaim(
        missionSlug: String,
        occurredAtEpochMillis: Long,
        timezone: String,
    ) = withContext(dispatchers.io) {
        insert(
            type = "MISSION_CLAIM",
            occurredAt = occurredAtEpochMillis,
            payload = buildJsonObject {
                put("missionId", missionSlug)
                put("timezone", timezone)
            },
        )
    }

    suspend fun enqueueProfile(
        displayName: String,
        occurredAtEpochMillis: Long,
    ) = withContext(dispatchers.io) {
        insert(
            type = "PROFILE_UPDATED",
            occurredAt = occurredAtEpochMillis,
            payload = buildJsonObject {
                put("displayName", displayName)
            },
        )
    }

    suspend fun pending(limit: Int): List<OutboxOperation> = withContext(dispatchers.io) {
        queries.selectPendingOutbox(limit.toLong()).executeAsList().map { row ->
            OutboxOperation(
                operationId = row.operation_id,
                type = row.type,
                schemaVersion = row.schema_version.toInt(),
                occurredAtEpochMillis = row.occurred_at_epoch_ms,
                payload = row.payload,
                attempts = row.attempts,
            )
        }
    }

    suspend fun delete(operationId: String) = withContext(dispatchers.io) {
        queries.deleteOutboxOperation(operationId)
    }

    suspend fun recordFailure(operationId: String, reason: String, nowEpochMillis: Long) =
        withContext(dispatchers.io) {
            queries.recordOutboxFailure(reason, nowEpochMillis, operationId)
        }

    suspend fun markDead(operationId: String, reason: String) = withContext(dispatchers.io) {
        queries.markOutboxDead(reason, operationId)
    }

    suspend fun pendingCount(): Int = withContext(dispatchers.io) {
        queries.countPendingOutbox().executeAsOne().toInt()
    }

    suspend fun state(key: String): String? = withContext(dispatchers.io) {
        queries.selectSyncState(key).executeAsOneOrNull()
    }

    suspend fun putState(key: String, value: String) = withContext(dispatchers.io) {
        queries.upsertSyncState(key, value)
    }

    /** Removes all queued operations and sync metadata (account deletion). */
    suspend fun clear() = withContext(dispatchers.io) {
        queries.deleteAllOutboxOperations()
        queries.deleteAllSyncState()
    }

    /**
     * Resets account-scoped sync metadata so the next sync backfills local
     * sessions into the newly selected account. Queued operations, user data
     * and the device client id are kept.
     */
    suspend fun clearSyncState() = withContext(dispatchers.io) {
        queries.deleteSyncStateExcept(KEY_CLIENT_ID)
    }

    fun parsePayload(raw: String): JsonObject = json.parseToJsonElement(raw).jsonObject

    private fun insert(type: String, occurredAt: Long, payload: JsonObject) {
        val now = clock.epochMillis()
        queries.insertOutboxOperation(
            operation_id = randomUuid(),
            type = type,
            schema_version = 1,
            occurred_at_epoch_ms = occurredAt,
            payload = payload.toString(),
            created_at_epoch_ms = now,
        )
    }

    private fun preferencesPayload(preferences: FocusPreferences): JsonObject = buildJsonObject {
        put("defaultDurationMinutes", preferences.defaultDurationMinutes)
        put("keepMeInFocus", preferences.keepMeInFocus)
        put("shortBreakMinutes", preferences.shortBreakMinutes)
        put("longBreakIntervalSessions", preferences.longBreakIntervalSessions)
        put("autoStartBreak", preferences.autoStartBreak)
        put("focusSound", preferences.focusSound.name)
        put("showMotivationalQuotes", preferences.showMotivationalQuotes)
        put("ambientAnimation", preferences.ambientAnimation)
        put("screenStayAwake", preferences.screenStayAwake)
        put("autoStartScheduledSession", preferences.autoStartScheduledSession)
        put("schedule", preferences.schedule.name)
        put("endSessionOnAppExit", preferences.endSessionOnAppExit)
        put("dailyGoalSessions", preferences.dailyGoalSessions)
    }

    companion object {
        const val KEY_CLIENT_ID = "client_id"
        const val KEY_USER_ID = "user_id"
        const val KEY_CURSOR = "cursor"
        const val KEY_PREFERENCES_ROW_VERSION = "preferences_row_version"
        const val KEY_DEVICE_VERSION = "device_version"
        const val KEY_BACKFILL_DONE = "backfill_done"
        const val KEY_FCM_TOKEN = "fcm_token"
        const val KEY_EXPORT_IDEMPOTENCY = "export_idempotency_key"

        fun randomUuid(): String {
            val hex = "0123456789abcdef"
            val chars = CharArray(36)
            for (i in chars.indices) {
                chars[i] = when (i) {
                    8, 13, 18, 23 -> '-'
                    14 -> '4'
                    19 -> "89ab"[Random.nextInt(4)]
                    else -> hex[Random.nextInt(hex.length)]
                }
            }
            return String(chars)
        }
    }
}
