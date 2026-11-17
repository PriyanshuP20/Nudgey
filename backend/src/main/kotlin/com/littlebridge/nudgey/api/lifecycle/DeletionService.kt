package com.littlebridge.nudgey.api.lifecycle

import com.littlebridge.nudgey.api.account.AccountRepository
import com.littlebridge.nudgey.api.account.DeletionStatusResponse
import com.littlebridge.nudgey.api.auth.AuthPrincipal
import com.littlebridge.nudgey.api.auth.AuthService
import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.db.uuid
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.notFound
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import java.util.UUID

class DeletionService(
    private val database: Database,
    private val auth: AuthService,
    private val scope: CoroutineScope,
    private val repository: AccountRepository = AccountRepository(),
    private val storage: SupabaseStorage? = null,
) {
    private val log = LoggerFactory.getLogger(DeletionService::class.java)

    fun resumePending() {
        if (!database.operational) return
        // `pending` jobs have not deleted the Firebase account yet and need the
        // caller's ID token; those are resumed by the next DELETE request.
        val pending = database.withConnection { connection ->
            connection.prepareStatement(
                """
                SELECT id, firebase_uid FROM account_deletion_jobs
                WHERE status IN ('purging_db','deleting_firebase')
                  AND (next_retry_at IS NULL OR next_retry_at <= now())
                LIMIT 100
                """.trimIndent(),
            ).queryList { rs -> rs.uuid("id") to rs.getString("firebase_uid") }
        }
        pending.forEach { (jobId, _) ->
            scope.launch(Dispatchers.IO) { processDbPurge(jobId) }
        }
    }

    fun request(principal: AuthPrincipal, idToken: String?): UUID {
        database.requireOperational()
        val (jobId, deleteFirebase, created) = database.transaction { connection ->
            val existing = repository.deletionJobByUid(connection, principal.uid)
            if (existing != null) {
                when (existing.status) {
                    "done" -> throw ApiException(
                        HttpStatusCode.Gone,
                        "E-ACCOUNT-GONE",
                        "Account deleted",
                        "This account has already been deleted.",
                    )
                    "failed" -> throw ApiException(
                        HttpStatusCode.Forbidden,
                        "E-ACCOUNT-DELETION-PENDING",
                        "Account deletion pending",
                        "Account deletion requires operator attention.",
                    )
                    "pending" -> return@transaction Triple(existing.id, true, false)
                    else -> return@transaction Triple(existing.id, false, false)
                }
            }
            val user = repository.findByFirebaseUid(connection, principal.uid)
                ?: throw ApiException(
                    HttpStatusCode.Gone,
                    "E-ACCOUNT-GONE",
                    "Account deleted",
                    "This account has already been deleted.",
                )
            Triple(repository.insertDeletionJob(connection, user.id, principal.uid), true, true)
        }

        if (deleteFirebase) {
            try {
                auth.deleteAccount(principal.uid, idToken)
            } catch (t: Throwable) {
                if (created) {
                    // No data was deleted yet; remove the job so the user can retry.
                    database.transaction { connection ->
                        connection.prepareStatement(
                            "DELETE FROM account_deletion_jobs WHERE id = ? AND status = 'pending'",
                        ).bind(jobId).update()
                        connection.prepareStatement(
                            "UPDATE app_users SET deletion_requested_at = NULL WHERE firebase_uid = ?",
                        ).bind(principal.uid).update()
                    }
                }
                throw t
            }
            update(jobId, "deleting_firebase")
        }
        scope.launch(Dispatchers.IO) { processDbPurge(jobId) }
        return jobId
    }

    fun status(principal: AuthPrincipal, jobId: UUID): DeletionStatusResponse {
        database.requireOperational()
        val job = database.withConnection { connection -> repository.deletionJobById(connection, jobId) }
            ?: notFound("Deletion job not found")
        if (job.firebaseUid != principal.uid) notFound("Deletion job not found")
        return DeletionStatusResponse(
            status = job.status,
            requestedAtEpochMillis = job.createdAt.toEpochMilli(),
            completedAtEpochMillis = job.terminalAt?.toEpochMilli(),
            error = job.error,
        )
    }

    private fun processDbPurge(jobId: UUID) {
        try {
            update(jobId, "purging_db")
            val artifactPaths = database.transaction { connection ->
                val job = repository.deletionJobById(connection, jobId)
                val userId = job?.userId
                if (userId != null) {
                    val paths = connection.prepareStatement(
                        "SELECT artifact_path FROM export_jobs WHERE user_id = ? AND artifact_path IS NOT NULL",
                    ).bind(userId).queryList { it.getString("artifact_path") }.filterNotNull()
                    connection.prepareStatement(
                        """
                        UPDATE export_jobs
                        SET status = 'failed', completed_at = now(), error = 'account_deleted',
                            artifact_json = NULL, artifact_path = NULL
                        WHERE user_id = ?
                        """.trimIndent(),
                    ).bind(userId).update()
                    connection.prepareStatement("DELETE FROM app_users WHERE id = ?")
                        .bind(userId).update()
                    paths
                } else {
                    emptyList()
                }
            }
            artifactPaths.forEach { path -> storage?.delete(path) }
            database.withConnection { connection ->
                connection.prepareStatement(
                    """
                    UPDATE account_deletion_jobs
                    SET status = 'done', terminal_at = now(), next_retry_at = NULL, error = NULL
                    WHERE id = ?
                    """.trimIndent(),
                ).bind(jobId).update()
            }
        } catch (t: Throwable) {
            log.error("Deletion job {} failed during DB purge: {}", jobId, t.message)
            runCatching {
                database.withConnection { connection ->
                    connection.prepareStatement(
                        """
                        UPDATE account_deletion_jobs SET
                            attempts = attempts + 1,
                            status = CASE WHEN attempts + 1 >= ? THEN 'failed' ELSE status END,
                            next_retry_at = CASE
                                WHEN attempts + 1 >= ? THEN NULL
                                ELSE now() + (LEAST(attempts + 1, 30) * interval '1 minute')
                            END,
                            terminal_at = CASE WHEN attempts + 1 >= ? THEN now() ELSE NULL END,
                            error = ?
                        WHERE id = ?
                        """.trimIndent(),
                    ).bind(MAX_ATTEMPTS, MAX_ATTEMPTS, MAX_ATTEMPTS, t.message?.take(500), jobId).update()
                }
            }
        }
    }

    private fun update(jobId: UUID, status: String) {
        database.withConnection { connection ->
            connection.prepareStatement(
                "UPDATE account_deletion_jobs SET status = ? WHERE id = ?",
            ).bind(status, jobId).update()
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 5
    }
}
