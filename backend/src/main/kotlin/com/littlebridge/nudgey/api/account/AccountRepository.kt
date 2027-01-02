package com.littlebridge.nudgey.api.account

import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.epochMillis
import com.littlebridge.nudgey.api.db.jsonb
import com.littlebridge.nudgey.api.db.instant
import com.littlebridge.nudgey.api.db.instantOrNull
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.db.uuid
import java.sql.Connection
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

class AccountRepository {
    fun findByFirebaseUid(connection: Connection, firebaseUid: String): UserRow? =
        connection.prepareStatement(
            """
            SELECT id, firebase_uid, is_guest, display_name, created_at, deletion_requested_at
            FROM app_users WHERE firebase_uid = ?
            """.trimIndent(),
        ).bind(firebaseUid).queryOne(::mapUser)

    fun findById(connection: Connection, id: UUID): UserRow? =
        connection.prepareStatement(
            """
            SELECT id, firebase_uid, is_guest, display_name, created_at, deletion_requested_at
            FROM app_users WHERE id = ?
            """.trimIndent(),
        ).bind(id).queryOne(::mapUser)

    fun upsertUser(
        connection: Connection,
        firebaseUid: String,
        isGuest: Boolean,
        displayName: String?,
    ): UserRow =
        connection.prepareStatement(
            """
            INSERT INTO app_users (id, firebase_uid, is_guest, display_name)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (firebase_uid) DO UPDATE SET
                is_guest = EXCLUDED.is_guest,
                display_name = COALESCE(app_users.display_name, EXCLUDED.display_name),
                updated_at = now()
            RETURNING id, firebase_uid, is_guest, display_name, created_at, deletion_requested_at
            """.trimIndent(),
        ).bind(UUID.randomUUID(), firebaseUid, isGuest, displayName).queryOne(::mapUser)
            ?: error("upsertUser returned no row")

    fun ensurePreferences(connection: Connection, userId: UUID): PreferencesRow {
        connection.prepareStatement(
            "INSERT INTO user_preferences (user_id) VALUES (?) ON CONFLICT (user_id) DO NOTHING",
        ).bind(userId).update()
        return preferences(connection, userId) ?: error("preferences row missing")
    }

    fun preferences(connection: Connection, userId: UUID): PreferencesRow? =
        connection.prepareStatement(
            """
            SELECT default_duration_minutes, keep_me_in_focus, short_break_minutes,
                   long_break_interval_sessions, auto_start_break, focus_sound,
                   show_motivational_quotes, ambient_animation, screen_stay_awake,
                   auto_start_scheduled_session, schedule, end_session_on_app_exit,
                   daily_goal_sessions, row_version
            FROM user_preferences WHERE user_id = ?
            """.trimIndent(),
        ).bind(userId).queryOne { rs ->
            PreferencesRow(
                preferences = Preferences(
                    defaultDurationMinutes = rs.getInt("default_duration_minutes"),
                    keepMeInFocus = rs.getBoolean("keep_me_in_focus"),
                    shortBreakMinutes = rs.getInt("short_break_minutes"),
                    longBreakIntervalSessions = rs.getInt("long_break_interval_sessions"),
                    autoStartBreak = rs.getBoolean("auto_start_break"),
                    focusSound = rs.getString("focus_sound"),
                    showMotivationalQuotes = rs.getBoolean("show_motivational_quotes"),
                    ambientAnimation = rs.getBoolean("ambient_animation"),
                    screenStayAwake = rs.getBoolean("screen_stay_awake"),
                    autoStartScheduledSession = rs.getBoolean("auto_start_scheduled_session"),
                    schedule = rs.getString("schedule"),
                    endSessionOnAppExit = rs.getBoolean("end_session_on_app_exit"),
                    dailyGoalSessions = rs.getInt("daily_goal_sessions"),
                ),
                rowVersion = rs.getLong("row_version"),
            )
        }

    fun updatePreferences(
        connection: Connection,
        userId: UUID,
        preferences: Preferences,
        baseRowVersion: Long?,
    ): PreferenceWriteResult {
        val current = connection.prepareStatement(
            "SELECT row_version FROM user_preferences WHERE user_id = ? FOR UPDATE",
        ).bind(userId).queryOne { it.getLong("row_version") }

        if (current == null) {
            if (baseRowVersion != null) return PreferenceWriteResult.Conflict
            connection.prepareStatement(
                """
                INSERT INTO user_preferences (
                    user_id, default_duration_minutes, keep_me_in_focus, short_break_minutes,
                    long_break_interval_sessions, auto_start_break, focus_sound,
                    show_motivational_quotes, ambient_animation, screen_stay_awake,
                    auto_start_scheduled_session, schedule, end_session_on_app_exit,
                    daily_goal_sessions, row_version
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
                """.trimIndent(),
            ).bind(
                userId,
                preferences.defaultDurationMinutes,
                preferences.keepMeInFocus,
                preferences.shortBreakMinutes,
                preferences.longBreakIntervalSessions,
                preferences.autoStartBreak,
                preferences.focusSound,
                preferences.showMotivationalQuotes,
                preferences.ambientAnimation,
                preferences.screenStayAwake,
                preferences.autoStartScheduledSession,
                preferences.schedule,
                preferences.endSessionOnAppExit,
                preferences.dailyGoalSessions,
            ).update()
            return PreferenceWriteResult.Applied(1)
        }

        if (baseRowVersion == null || baseRowVersion != current) return PreferenceWriteResult.Conflict

        val next = connection.prepareStatement(
            """
            UPDATE user_preferences SET
                default_duration_minutes = ?, keep_me_in_focus = ?, short_break_minutes = ?,
                long_break_interval_sessions = ?, auto_start_break = ?, focus_sound = ?,
                show_motivational_quotes = ?, ambient_animation = ?, screen_stay_awake = ?,
                auto_start_scheduled_session = ?, schedule = ?, end_session_on_app_exit = ?,
                daily_goal_sessions = ?, row_version = row_version + 1, updated_at = now()
            WHERE user_id = ?
            RETURNING row_version
            """.trimIndent(),
        ).bind(
            preferences.defaultDurationMinutes,
            preferences.keepMeInFocus,
            preferences.shortBreakMinutes,
            preferences.longBreakIntervalSessions,
            preferences.autoStartBreak,
            preferences.focusSound,
            preferences.showMotivationalQuotes,
            preferences.ambientAnimation,
            preferences.screenStayAwake,
            preferences.autoStartScheduledSession,
            preferences.schedule,
            preferences.endSessionOnAppExit,
            preferences.dailyGoalSessions,
            userId,
        ).queryOne { it.getLong("row_version") } ?: return PreferenceWriteResult.Conflict
        return PreferenceWriteResult.Applied(next)
    }

    fun updateDisplayName(connection: Connection, userId: UUID, displayName: String?): UserRow {
        connection.prepareStatement(
            "UPDATE app_users SET display_name = ?, updated_at = now() WHERE id = ?",
        ).bind(displayName, userId).update()
        return findById(connection, userId) ?: error("user missing after profile update")
    }

    fun upsertDevice(
        connection: Connection,
        userId: UUID,
        request: DeviceRegistrationRequest,
    ): DeviceResponse =
        connection.prepareStatement(
            """
            INSERT INTO user_devices (
                user_id, client_id, platform, app_version, locale, timezone, device_model
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (user_id, client_id) DO UPDATE SET
                platform = EXCLUDED.platform,
                app_version = EXCLUDED.app_version,
                locale = EXCLUDED.locale,
                timezone = EXCLUDED.timezone,
                device_model = EXCLUDED.device_model,
                last_seen_at = now()
            RETURNING first_seen_at, last_seen_at
            """.trimIndent(),
        ).bind(
            userId,
            UUID.fromString(request.clientId),
            request.platform,
            request.appVersion,
            request.locale,
            request.timezone,
            request.deviceModel,
        ).queryOne { rs ->
            DeviceResponse(
                clientId = request.clientId,
                firstSeenAtEpochMillis = rs.epochMillis("first_seen_at"),
                lastSeenAtEpochMillis = rs.epochMillis("last_seen_at"),
            )
        } ?: error("device upsert returned no row")

    fun updateDeviceFcm(
        connection: Connection,
        userId: UUID,
        clientId: UUID,
        fcmToken: String?,
        topics: List<String>?,
    ): Instant? {
        val exists = connection.prepareStatement(
            "SELECT 1 FROM user_devices WHERE user_id = ? AND client_id = ?",
        ).bind(userId, clientId).queryOne { true } != null
        if (!exists) return null
        if (fcmToken != null) {
            // One token belongs to one app installation. Legacy reinstall rows
            // for this user are duplicates of the same install, and a token
            // bound to another account must be released so a sign-in switch
            // cannot deliver the previous user's notifications here.
            connection.prepareStatement(
                """
                DELETE FROM user_devices
                WHERE user_id = ? AND client_id <> ? AND fcm_token = ?
                """.trimIndent(),
            ).bind(userId, clientId, fcmToken).update()
            connection.prepareStatement(
                "UPDATE user_devices SET fcm_token = NULL WHERE fcm_token = ? AND user_id <> ?",
            ).bind(fcmToken, userId).update()
        }
        val token = fcmToken ?: connection.prepareStatement(
            "SELECT fcm_token FROM user_devices WHERE user_id = ? AND client_id = ?",
        ).bind(userId, clientId).queryOne { it.getString("fcm_token") }
        val topicsJson = topics?.let { values ->
            kotlinx.serialization.json.buildJsonArray { values.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) } }.toString()
        }
        connection.prepareStatement(
            """
            UPDATE user_devices
            SET fcm_token = ?, topics = COALESCE(?, topics), last_seen_at = now()
            WHERE user_id = ? AND client_id = ?
            """.trimIndent(),
        ).bind(token, topicsJson?.let { connection.jsonb(it) }, userId, clientId).update()
        return connection.prepareStatement(
            "SELECT last_seen_at FROM user_devices WHERE user_id = ? AND client_id = ?",
        ).bind(userId, clientId).queryOne { it.instant("last_seen_at") }
    }

    fun latestDeviceTimezone(connection: Connection, userId: UUID): String? =
        connection.prepareStatement(
            "SELECT timezone FROM user_devices WHERE user_id = ? ORDER BY last_seen_at DESC LIMIT 1",
        ).bind(userId).queryOne { it.getString("timezone") }

    fun deviceForFeedback(connection: Connection, userId: UUID): DeviceFeedbackRow? =
        connection.prepareStatement(
            """
            SELECT app_version, platform, locale FROM user_devices
            WHERE user_id = ? ORDER BY last_seen_at DESC LIMIT 1
            """.trimIndent(),
        ).bind(userId).queryOne { rs ->
            DeviceFeedbackRow(
                appVersion = rs.getString("app_version"),
                platform = rs.getString("platform"),
                locale = rs.getString("locale"),
            )
        }

    fun insertFeedback(
        connection: Connection,
        userId: UUID,
        request: FeedbackRequest,
        device: DeviceFeedbackRow,
    ): UUID {
        val id = UUID.randomUUID()
        connection.prepareStatement(
            """
            INSERT INTO feedback (
                id, user_id, message, category, consent_diagnostics, app_version, platform, locale
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
        ).bind(
            id,
            userId,
            request.message.trim(),
            request.category,
            request.consentDiagnostics,
            device.appVersion,
            device.platform,
            device.locale,
        ).update()
        return id
    }

    fun deletionJobByUid(connection: Connection, firebaseUid: String): DeletionJobRow? =
        connection.prepareStatement(
            """
            SELECT id, user_id, firebase_uid, status, status_token_hash, created_at, terminal_at, error
            FROM account_deletion_jobs WHERE firebase_uid = ?
            """.trimIndent(),
        ).bind(firebaseUid).queryOne(::mapDeletion)

    fun deletionJobById(connection: Connection, id: UUID): DeletionJobRow? =
        connection.prepareStatement(
            """
            SELECT id, user_id, firebase_uid, status, status_token_hash, created_at, terminal_at, error
            FROM account_deletion_jobs WHERE id = ?
            """.trimIndent(),
        ).bind(id).queryOne(::mapDeletion)

    fun updateDeletionStatusTokenHash(connection: Connection, id: UUID, statusTokenHash: String) {
        connection.prepareStatement(
            "UPDATE account_deletion_jobs SET status_token_hash = ? WHERE id = ?",
        ).bind(statusTokenHash, id).update()
    }

    fun insertDeletionJob(
        connection: Connection,
        userId: UUID,
        firebaseUid: String,
        statusTokenHash: String,
    ): UUID {
        val id = UUID.randomUUID()
        connection.prepareStatement(
            """
            INSERT INTO account_deletion_jobs (id, user_id, firebase_uid, status, status_token_hash)
            VALUES (?, ?, ?, 'pending', ?)
            """.trimIndent(),
        ).bind(id, userId, firebaseUid, statusTokenHash).update()
        connection.prepareStatement(
            "UPDATE app_users SET deletion_requested_at = now(), updated_at = now() WHERE id = ?",
        ).bind(userId).update()
        return id
    }

    fun exportJobById(connection: Connection, id: UUID): ExportJobRow? =
        connection.prepareStatement(
            """
            SELECT id, user_id, status, requested_at, completed_at, expires_at,
                   artifact_path, artifact_json, error
            FROM export_jobs WHERE id = ?
            """.trimIndent(),
        ).bind(id).queryOne(::mapExport)

    fun insertExportJob(connection: Connection, userId: UUID): UUID {
        val id = UUID.randomUUID()
        connection.prepareStatement(
            "INSERT INTO export_jobs (id, user_id, status) VALUES (?, ?, 'queued')",
        ).bind(id, userId).update()
        return id
    }

    fun listExportJobs(connection: Connection, userId: UUID, limit: Int = 20): List<ExportJobRow> =
        connection.prepareStatement(
            """
            SELECT id, user_id, status, requested_at, completed_at, expires_at,
                   artifact_path, artifact_json, error
            FROM export_jobs WHERE user_id = ? ORDER BY requested_at DESC LIMIT ?
            """.trimIndent(),
        ).bind(userId, limit).queryList(::mapExport)

    private fun mapUser(rs: ResultSet): UserRow = UserRow(
        id = rs.uuid("id"),
        firebaseUid = rs.getString("firebase_uid"),
        isGuest = rs.getBoolean("is_guest"),
        displayName = rs.getString("display_name"),
        createdAt = rs.instant("created_at"),
        deletionRequestedAt = rs.instantOrNull("deletion_requested_at"),
    )

    private fun mapDeletion(rs: ResultSet): DeletionJobRow = DeletionJobRow(
        id = rs.uuid("id"),
        userId = rs.getObject("user_id", UUID::class.java),
        firebaseUid = rs.getString("firebase_uid"),
        status = rs.getString("status"),
        statusTokenHash = rs.getString("status_token_hash"),
        createdAt = rs.instant("created_at"),
        terminalAt = rs.instantOrNull("terminal_at"),
        error = rs.getString("error"),
    )

    private fun mapExport(rs: ResultSet): ExportJobRow = ExportJobRow(
        id = rs.uuid("id"),
        userId = rs.getObject("user_id", UUID::class.java),
        status = rs.getString("status"),
        requestedAt = rs.instant("requested_at"),
        completedAt = rs.instantOrNull("completed_at"),
        expiresAt = rs.instantOrNull("expires_at"),
        artifactPath = rs.getString("artifact_path"),
        artifactJson = rs.getString("artifact_json"),
        error = rs.getString("error"),
    )
}

sealed interface PreferenceWriteResult {
    data class Applied(val rowVersion: Long) : PreferenceWriteResult
    data object Conflict : PreferenceWriteResult
}

data class DeviceFeedbackRow(
    val appVersion: String,
    val platform: String,
    val locale: String,
)
