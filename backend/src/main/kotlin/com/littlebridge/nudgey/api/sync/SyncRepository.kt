package com.littlebridge.nudgey.api.sync

import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.json
import com.littlebridge.nudgey.api.db.jsonOrNull
import com.littlebridge.nudgey.api.db.jsonb
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.util.ApiTime
import com.littlebridge.nudgey.api.util.Validation
import kotlinx.serialization.json.JsonObject
import java.sql.Connection
import java.time.Instant
import java.util.UUID

data class StoredOperation(
    val status: String,
    val reason: String?,
    val result: String?,
)

class SyncRepository {
    fun findOperation(connection: Connection, userId: UUID, operationId: UUID): StoredOperation? =
        connection.prepareStatement(
            "SELECT status, reject_reason, result FROM sync_operations WHERE user_id = ? AND operation_id = ?",
        ).bind(userId, operationId).queryOne { rs ->
            StoredOperation(
                status = rs.getString("status"),
                reason = rs.getString("reject_reason"),
                result = rs.jsonOrNull("result"),
            )
        }

    fun insertApplied(
        connection: Connection,
        userId: UUID,
        operationId: UUID,
        opType: String,
        schemaVersion: Int,
        result: JsonObject,
    ) {
        connection.prepareStatement(
            """
            INSERT INTO sync_operations (
                user_id, operation_id, op_type, schema_version, status, result
            ) VALUES (?, ?, ?, ?, 'applied', ?)
            """.trimIndent(),
        ).bind(
            userId, operationId, opType, schemaVersion, connection.jsonb(result.toString()),
        ).update()
    }

    fun insertRejected(
        connection: Connection,
        userId: UUID,
        operationId: UUID,
        opType: String,
        schemaVersion: Int,
        reason: String,
    ) {
        connection.prepareStatement(
            """
            INSERT INTO sync_operations (
                user_id, operation_id, op_type, schema_version, status, reject_reason
            ) VALUES (?, ?, ?, ?, 'rejected', ?)
            """.trimIndent(),
        ).bind(userId, operationId, opType, schemaVersion, reason).update()
    }

    fun insertFocusSession(
        connection: Connection,
        userId: UUID,
        payload: FocusSessionPayload,
        completedDay: Int,
    ): Boolean {
        val inserted = connection.prepareStatement(
            """
            INSERT INTO focus_sessions (
                user_id, id, started_at, completed_at, timezone,
                duration_seconds, completed_day, break_seconds
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (user_id, id) DO NOTHING
            """.trimIndent(),
        ).bind(
            userId,
            Validation.sessionUuid(payload.sessionId),
            ApiTime.offset(payload.startedAtEpochMillis),
            ApiTime.offset(payload.completedAtEpochMillis),
            payload.timezone,
            payload.durationSeconds,
            completedDay,
            payload.breakSeconds,
        ).update()
        return inserted > 0
    }

    fun addFocusProgress(connection: Connection, userId: UUID, day: Int, minutes: Int) {
        connection.prepareStatement(
            """
            INSERT INTO daily_progress (
                user_id, progress_day, focus_sessions_count, focus_minutes
            ) VALUES (?, ?, 1, ?)
            ON CONFLICT (user_id, progress_day) DO UPDATE SET
                focus_sessions_count = daily_progress.focus_sessions_count + 1,
                focus_minutes = daily_progress.focus_minutes + EXCLUDED.focus_minutes,
                updated_at = now()
            """.trimIndent(),
        ).bind(userId, day, minutes).update()
    }

    fun insertActivitySession(
        connection: Connection,
        userId: UUID,
        payload: ActivitySessionPayload,
        completedDay: Int,
    ): Boolean {
        val inserted = connection.prepareStatement(
            """
            INSERT INTO activity_sessions (
                user_id, id, activity_id, started_at, completed_at,
                timezone, duration_seconds, completed_day
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (user_id, id) DO NOTHING
            """.trimIndent(),
        ).bind(
            userId,
            Validation.sessionUuid(payload.sessionId),
            payload.activityId,
            ApiTime.offset(payload.startedAtEpochMillis),
            ApiTime.offset(payload.completedAtEpochMillis),
            payload.timezone,
            payload.durationSeconds,
            completedDay,
        ).update()
        return inserted > 0
    }

    fun addActivityProgress(connection: Connection, userId: UUID, day: Int) {
        connection.prepareStatement(
            """
            INSERT INTO daily_progress (
                user_id, progress_day, activity_count
            ) VALUES (?, ?, 1)
            ON CONFLICT (user_id, progress_day) DO UPDATE SET
                activity_count = daily_progress.activity_count + 1,
                updated_at = now()
            """.trimIndent(),
        ).bind(userId, day).update()
    }

    fun deleteFocusSession(connection: Connection, userId: UUID, sessionId: UUID): Int? =
        connection.prepareStatement(
            "DELETE FROM focus_sessions WHERE user_id = ? AND id = ? RETURNING completed_day",
        ).bind(userId, sessionId).queryOne { it.getInt("completed_day") }

    fun deleteActivitySession(connection: Connection, userId: UUID, sessionId: UUID): Int? =
        connection.prepareStatement(
            "DELETE FROM activity_sessions WHERE user_id = ? AND id = ? RETURNING completed_day",
        ).bind(userId, sessionId).queryOne { it.getInt("completed_day") }

    fun recomputeFocusDay(connection: Connection, userId: UUID, day: Int) {
        connection.prepareStatement(
            """
            UPDATE daily_progress SET
                focus_sessions_count = (
                    SELECT count(*) FROM focus_sessions WHERE user_id = ? AND completed_day = ?
                ),
                focus_minutes = (
                    SELECT coalesce(sum(duration_seconds / 60), 0) FROM focus_sessions
                    WHERE user_id = ? AND completed_day = ?
                ),
                updated_at = now()
            WHERE user_id = ? AND progress_day = ?
            """.trimIndent(),
        ).bind(userId, day, userId, day, userId, day).update()
    }

    fun recomputeActivityDay(connection: Connection, userId: UUID, day: Int) {
        connection.prepareStatement(
            """
            UPDATE daily_progress SET
                activity_count = (
                    SELECT count(*) FROM activity_sessions WHERE user_id = ? AND completed_day = ?
                ),
                updated_at = now()
            WHERE user_id = ? AND progress_day = ?
            """.trimIndent(),
        ).bind(userId, day, userId, day).update()
    }

    fun totalSessions(connection: Connection, userId: UUID): Int =
        connection.prepareStatement(
            "SELECT count(*) AS n FROM focus_sessions WHERE user_id = ?",
        ).bind(userId).queryOne { it.getInt("n") } ?: 0

    fun lastFeedSeq(connection: Connection, userId: UUID): Long =
        connection.prepareStatement("SELECT last_seq FROM user_feed_state WHERE user_id = ?")
            .bind(userId).queryOne { it.getLong("last_seq") } ?: 0

    fun oldestFeedSeq(connection: Connection, userId: UUID): Long? =
        connection.prepareStatement("SELECT min(seq) AS oldest FROM change_feed WHERE user_id = ?")
            .bind(userId).queryOne { rs -> rs.getObject("oldest")?.let { rs.getLong("oldest") } }
}
