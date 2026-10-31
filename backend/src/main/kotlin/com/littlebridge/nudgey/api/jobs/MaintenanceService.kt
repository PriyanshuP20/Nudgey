package com.littlebridge.nudgey.api.jobs

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.lifecycle.SupabaseStorage
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.sql.Connection

class MaintenanceService(
    private val database: Database,
    private val storage: SupabaseStorage?,
) {
    fun run(): JsonObject {
        database.requireOperational()
        val artifactPaths = mutableListOf<String>()
        val counts = database.transaction { connection ->
            val syncOps = delete(connection, "DELETE FROM sync_operations WHERE created_at < now() - interval '180 days'")
            val idem = delete(connection, "DELETE FROM idempotency_keys WHERE (status = 'completed' AND completed_at < now() - interval '90 days') OR (status = 'in_progress' AND created_at < now() - interval '10 minutes')")
            val feed = delete(connection, "DELETE FROM change_feed WHERE created_at < now() - interval '180 days'")
            val expiredExports = expireExports(connection, artifactPaths)
            val terminalJobs =
                delete(connection, "DELETE FROM export_jobs WHERE status IN ('expired','failed') AND requested_at < now() - interval '1 year'") +
                    delete(connection, "DELETE FROM account_deletion_jobs WHERE status = 'done' AND terminal_at < now() - interval '1 year'")
            MaintenanceCounts(syncOps, idem, feed, expiredExports, terminalJobs)
        }
        artifactPaths.forEach { path -> storage?.delete(path) }
        return buildJsonObject {
            put("syncOperationsPruned", counts.syncOperations)
            put("idempotencyKeysPruned", counts.idempotencyKeys)
            put("feedEntriesPruned", counts.feedEntries)
            put("exportsExpired", counts.exportsExpired)
            put("terminalJobsPruned", counts.terminalJobs)
        }
    }

    private fun expireExports(connection: Connection, paths: MutableList<String>): Int {
        val expired = connection.prepareStatement(
            """
            UPDATE export_jobs
            SET status = 'expired', artifact_json = NULL, artifact_path = NULL
            WHERE status = 'done' AND expires_at IS NOT NULL AND expires_at <= now()
            RETURNING artifact_path
            """.trimIndent(),
        ).queryList { it.getString("artifact_path") }
        paths += expired.filterNotNull()
        return expired.size
    }

    private fun delete(connection: Connection, sql: String): Int =
        connection.prepareStatement(sql).update()

    private data class MaintenanceCounts(
        val syncOperations: Int,
        val idempotencyKeys: Int,
        val feedEntries: Int,
        val exportsExpired: Int,
        val terminalJobs: Int,
    )
}
