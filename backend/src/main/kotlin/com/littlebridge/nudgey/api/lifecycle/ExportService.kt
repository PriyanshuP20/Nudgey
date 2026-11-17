package com.littlebridge.nudgey.api.lifecycle

import com.littlebridge.nudgey.api.account.AccountRepository
import com.littlebridge.nudgey.api.account.ExportJobRow
import com.littlebridge.nudgey.api.account.ExportStatusResponse
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.epochMillis
import com.littlebridge.nudgey.api.db.epochMillisOrNull
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.db.uuid
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.notFound
import com.littlebridge.nudgey.api.util.ApiTime
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.slf4j.LoggerFactory
import java.sql.Connection
import java.util.UUID

class ExportService(
    private val database: Database,
    private val config: AppConfig,
    private val json: Json,
    private val scope: CoroutineScope,
    private val accountRepository: AccountRepository = AccountRepository(),
    private val storage: SupabaseStorage = SupabaseStorage(config),
) {
    private val log = LoggerFactory.getLogger(ExportService::class.java)

    fun resumeQueued() {
        if (!database.operational) return
        val queued = database.withConnection { connection ->
            connection.prepareStatement(
                """
                SELECT id, user_id FROM export_jobs
                WHERE status = 'queued'
                  AND (next_retry_at IS NULL OR next_retry_at <= now())
                  AND user_id IS NOT NULL
                LIMIT 100
                """.trimIndent(),
            ).queryList { rs -> rs.uuid("id") to rs.uuid("user_id") }
        }
        queued.forEach { (jobId, userId) ->
            scope.launch(Dispatchers.IO) { process(jobId, userId) }
        }
    }

    fun request(userId: UUID): UUID {
        database.requireOperational()
        val jobId = database.transaction { connection -> accountRepository.insertExportJob(connection, userId) }
        scope.launch(Dispatchers.IO) { process(jobId, userId) }
        return jobId
    }

    fun status(userId: UUID, jobId: UUID): ExportStatusResponse {
        database.requireOperational()
        val job = database.withConnection { connection -> accountRepository.exportJobById(connection, jobId) }
            ?: notFound("Export job not found")
        if (job.userId != userId) notFound("Export job not found")
        if (job.status == "done" && job.expiresAt != null && job.expiresAt.toEpochMilli() <= ApiTime.nowMillis()) {
            job.artifactPath?.let { storage.delete(it) }
            database.withConnection { connection ->
                connection.prepareStatement(
                    "UPDATE export_jobs SET status = 'expired', artifact_json = NULL, artifact_path = NULL WHERE id = ?",
                ).bind(jobId).update()
            }
            return ExportStatusResponse(status = "expired")
        }
        val downloadUrl = if (job.status == "done") {
            job.artifactPath?.let { storage.signedUrl(it) }
                ?: "${config.publicBaseUrl}/v1/me/export/${job.id}/download"
        } else {
            null
        }
        return ExportStatusResponse(
            status = job.status,
            downloadUrl = downloadUrl,
            expiresAtEpochMillis = job.expiresAt?.toEpochMilli(),
        )
    }

    fun download(userId: UUID, jobId: UUID): String {
        database.requireOperational()
        val job = database.withConnection { connection -> accountRepository.exportJobById(connection, jobId) }
            ?: notFound("Export job not found")
        if (job.userId != userId) notFound("Export job not found")
        if (job.status != "done") notFound("Export is not ready")
        if (job.expiresAt != null && job.expiresAt.toEpochMilli() <= ApiTime.nowMillis()) {
            throw ApiException(HttpStatusCode.Gone, "E-NOT-FOUND", "Export expired", "The export artifact has expired.")
        }
        return job.artifactJson ?: notFound("Export artifact not found")
    }

    private fun process(jobId: UUID, userId: UUID) {
        try {
            val artifact = database.withConnection { connection -> buildArtifact(connection, userId) }
            val body = json.encodeToString(JsonObject.serializer(), artifact)
            val path = "exports/$userId/$jobId.json"
            val uploaded = storage.configured && storage.upload(path, body.toByteArray(Charsets.UTF_8))
            val expiresAt = ApiTime.offset(ApiTime.nowMillis() + 24L * 60 * 60 * 1000)
            database.withConnection { connection ->
                connection.prepareStatement(
                    """
                    UPDATE export_jobs SET
                        status = 'done', completed_at = now(), expires_at = ?,
                        artifact_path = ?, artifact_json = ?, error = NULL
                    WHERE id = ?
                    """.trimIndent(),
                ).bind(expiresAt, if (uploaded) path else null, body, jobId).update()
            }
        } catch (t: Throwable) {
            log.error("Export job {} failed: {}", jobId, t.message)
            runCatching {
                database.withConnection { connection ->
                    connection.prepareStatement(
                        """
                        UPDATE export_jobs SET
                            attempts = attempts + 1,
                            status = CASE WHEN attempts + 1 >= ? THEN 'failed' ELSE 'queued' END,
                            next_retry_at = CASE
                                WHEN attempts + 1 >= ? THEN NULL
                                ELSE now() + (LEAST(attempts + 1, 30) * interval '1 minute')
                            END,
                            completed_at = CASE WHEN attempts + 1 >= ? THEN now() ELSE NULL END,
                            error = ?
                        WHERE id = ?
                        """.trimIndent(),
                    ).bind(MAX_ATTEMPTS, MAX_ATTEMPTS, MAX_ATTEMPTS, t.message?.take(500), jobId).update()
                }
            }
        }
    }

    private fun buildArtifact(connection: Connection, userId: UUID): JsonObject = buildJsonObject {
        put("exportedAtEpochMillis", ApiTime.nowMillis())
        put("profile", profile(connection, userId))
        put("preferences", preferences(connection, userId))
        put("devices", devices(connection, userId))
        put("focusSessions", focusSessions(connection, userId))
        put("activitySessions", activitySessions(connection, userId))
        put("progress", progress(connection, userId))
        put("missionClaims", claims(connection, userId))
        put("xpLedger", ledger(connection, userId))
        put("feedback", feedback(connection, userId))
    }

    private fun profile(connection: Connection, userId: UUID): JsonObject =
        connection.prepareStatement(
            """
            SELECT id, firebase_uid, is_guest, display_name, created_at
            FROM app_users WHERE id = ?
            """.trimIndent(),
        ).bind(userId).queryOne { rs ->
            buildJsonObject {
                put("userId", rs.getString("id"))
                put("isGuest", rs.getBoolean("is_guest"))
                put("displayName", rs.getString("display_name"))
                put("createdAtEpochMillis", rs.epochMillis("created_at"))
            }
        } ?: JsonObject(emptyMap())

    private fun preferences(connection: Connection, userId: UUID): JsonObject =
        accountRepository.preferences(connection, userId)?.preferences?.toJson() ?: JsonObject(emptyMap())

    private fun devices(connection: Connection, userId: UUID) =
        buildJsonArray {
            connection.prepareStatement(
                """
                SELECT client_id, platform, app_version, locale, timezone, device_model,
                       first_seen_at, last_seen_at
                FROM user_devices WHERE user_id = ? ORDER BY first_seen_at
                """.trimIndent(),
            ).bind(userId).queryList { rs ->
                buildJsonObject {
                    put("clientId", rs.getString("client_id"))
                    put("platform", rs.getString("platform"))
                    put("appVersion", rs.getString("app_version"))
                    put("locale", rs.getString("locale"))
                    put("timezone", rs.getString("timezone"))
                    put("deviceModel", rs.getString("device_model"))
                    put("firstSeenAtEpochMillis", rs.epochMillis("first_seen_at"))
                    put("lastSeenAtEpochMillis", rs.epochMillis("last_seen_at"))
                }
            }.forEach(::add)
        }

    private fun focusSessions(connection: Connection, userId: UUID) =
        buildJsonArray {
            connection.prepareStatement(
                """
                SELECT id, started_at, completed_at, timezone, duration_seconds,
                       completed_day, break_seconds
                FROM focus_sessions WHERE user_id = ? ORDER BY completed_at
                """.trimIndent(),
            ).bind(userId).queryList { rs ->
                buildJsonObject {
                    put("sessionId", rs.getString("id"))
                    put("startedAtEpochMillis", rs.epochMillis("started_at"))
                    put("completedAtEpochMillis", rs.epochMillis("completed_at"))
                    put("timezone", rs.getString("timezone"))
                    put("durationSeconds", rs.getInt("duration_seconds"))
                    put("completedEpochDay", rs.getInt("completed_day"))
                    val breaks = rs.getObject("break_seconds")
                    if (breaks != null) put("breakSeconds", rs.getInt("break_seconds"))
                }
            }.forEach(::add)
        }

    private fun activitySessions(connection: Connection, userId: UUID) =
        buildJsonArray {
            connection.prepareStatement(
                """
                SELECT id, activity_id, started_at, completed_at, timezone,
                       duration_seconds, completed_day
                FROM activity_sessions WHERE user_id = ? ORDER BY completed_at
                """.trimIndent(),
            ).bind(userId).queryList { rs ->
                buildJsonObject {
                    put("sessionId", rs.getString("id"))
                    put("activityId", rs.getString("activity_id"))
                    put("startedAtEpochMillis", rs.epochMillis("started_at"))
                    put("completedAtEpochMillis", rs.epochMillis("completed_at"))
                    put("timezone", rs.getString("timezone"))
                    put("durationSeconds", rs.getInt("duration_seconds"))
                    put("completedEpochDay", rs.getInt("completed_day"))
                }
            }.forEach(::add)
        }

    private fun progress(connection: Connection, userId: UUID) =
        buildJsonArray {
            connection.prepareStatement(
                """
                SELECT progress_day, focus_sessions_count, focus_minutes, activity_count
                FROM daily_progress WHERE user_id = ? ORDER BY progress_day
                """.trimIndent(),
            ).bind(userId).queryList { rs ->
                buildJsonObject {
                    put("epochDay", rs.getInt("progress_day"))
                    put("focusSessions", rs.getInt("focus_sessions_count"))
                    put("focusMinutes", rs.getInt("focus_minutes"))
                    put("activityCount", rs.getInt("activity_count"))
                }
            }.forEach(::add)
        }

    private fun claims(connection: Connection, userId: UUID) =
        buildJsonArray {
            connection.prepareStatement(
                """
                SELECT mission_id, period_key, claim_timezone, xp_delta, claimed_at
                FROM mission_claims WHERE user_id = ? ORDER BY claimed_at
                """.trimIndent(),
            ).bind(userId).queryList { rs ->
                buildJsonObject {
                    put("missionId", rs.getString("mission_id"))
                    put("periodKey", rs.getString("period_key"))
                    put("timezone", rs.getString("claim_timezone"))
                    put("xpDelta", rs.getInt("xp_delta"))
                    put("claimedAtEpochMillis", rs.epochMillis("claimed_at"))
                }
            }.forEach(::add)
        }

    private fun ledger(connection: Connection, userId: UUID) =
        buildJsonArray {
            connection.prepareStatement(
                """
                SELECT id, delta, reason, claim_mission, claim_period, balance_after, created_at
                FROM xp_ledger WHERE user_id = ? ORDER BY created_at
                """.trimIndent(),
            ).bind(userId).queryList { rs ->
                buildJsonObject {
                    put("id", rs.getString("id"))
                    put("delta", rs.getInt("delta"))
                    put("reason", rs.getString("reason"))
                    put("missionId", rs.getString("claim_mission"))
                    put("periodKey", rs.getString("claim_period"))
                    put("balanceAfter", rs.getInt("balance_after"))
                    put("createdAtEpochMillis", rs.epochMillis("created_at"))
                }
            }.forEach(::add)
        }

    private fun feedback(connection: Connection, userId: UUID) =
        buildJsonArray {
            connection.prepareStatement(
                """
                SELECT id, message, category, consent_diagnostics, app_version, platform, locale, created_at
                FROM feedback WHERE user_id = ? ORDER BY created_at
                """.trimIndent(),
            ).bind(userId).queryList { rs ->
                buildJsonObject {
                    put("feedbackId", rs.getString("id"))
                    put("message", rs.getString("message"))
                    put("category", rs.getString("category"))
                    put("consentDiagnostics", rs.getBoolean("consent_diagnostics"))
                    put("appVersion", rs.getString("app_version"))
                    put("platform", rs.getString("platform"))
                    put("locale", rs.getString("locale"))
                    put("createdAtEpochMillis", rs.epochMillis("created_at"))
                }
            }.forEach(::add)
        }

    private companion object {
        const val MAX_ATTEMPTS = 5
    }
}
