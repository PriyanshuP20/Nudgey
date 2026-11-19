package com.littlebridge.nudgey.api.idempotency

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.json
import com.littlebridge.nudgey.api.db.jsonOrNull
import com.littlebridge.nudgey.api.db.jsonb
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.http.conflict
import com.littlebridge.nudgey.api.http.badRequest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import java.sql.SQLException
import java.util.UUID

sealed interface IdempotencyResult {
    data class Proceed(val key: UUID) : IdempotencyResult
    data class Existing(val response: JsonObject) : IdempotencyResult
    data object InProgress : IdempotencyResult
}

class IdempotencyService(
    private val database: Database,
    private val json: kotlinx.serialization.json.Json,
) {
    fun begin(userId: UUID, rawKey: String?, endpoint: String): IdempotencyResult {
        val key = parseKey(rawKey)
        val existing = find(userId, key)
        if (existing != null) {
            return when (existing.status) {
                "completed" -> IdempotencyResult.Existing(existing.response)
                else -> IdempotencyResult.InProgress
            }
        }
        try {
            database.withConnection { connection ->
                connection.prepareStatement(
                    "INSERT INTO idempotency_keys (user_id, idem_key, endpoint, status) VALUES (?, ?, ?, 'in_progress')",
                ).bind(userId, key, endpoint).update()
            }
            return IdempotencyResult.Proceed(key)
        } catch (e: SQLException) {
            // A concurrent request won the insert. Re-read and report its state.
            val raced = find(userId, key)
            return if (raced?.status == "completed") {
                IdempotencyResult.Existing(raced.response)
            } else {
                IdempotencyResult.InProgress
            }
        }
    }

    fun complete(userId: UUID, key: UUID, response: JsonObject) {
        database.withConnection { connection ->
            connection.prepareStatement(
                """
                UPDATE idempotency_keys
                SET status = 'completed', response = ?, completed_at = now()
                WHERE user_id = ? AND idem_key = ?
                """.trimIndent(),
            ).bind(connection.jsonb(response.toString()), userId, key).update()
        }
    }

    fun abandon(userId: UUID, key: UUID) {
        runCatching {
            database.withConnection { connection ->
                connection.prepareStatement(
                    "DELETE FROM idempotency_keys WHERE user_id = ? AND idem_key = ? AND status = 'in_progress'",
                ).bind(userId, key).update()
            }
        }
    }

    fun requireProceed(result: IdempotencyResult): UUID = when (result) {
        is IdempotencyResult.Proceed -> result.key
        is IdempotencyResult.Existing -> conflict("Request is already being processed")
        IdempotencyResult.InProgress -> conflict("Request is already in progress")
    }

    private fun find(userId: UUID, key: UUID): Stored? =
        database.withConnection { connection ->
            connection.prepareStatement(
                "SELECT status, response FROM idempotency_keys WHERE user_id = ? AND idem_key = ?",
            ).bind(userId, key).queryOne { rs ->
                val response = rs.jsonOrNull("response")
                Stored(
                    status = rs.getString("status"),
                    response = if (response.isNullOrBlank()) {
                        JsonObject(emptyMap())
                    } else {
                        json.parseToJsonElement(response).jsonObject
                    },
                )
            }
        }

    private fun parseKey(raw: String?): UUID {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() }
            ?: badRequest("Idempotency-Key is required")
        return try {
            UUID.fromString(value)
        } catch (_: Exception) {
            badRequest("Idempotency-Key must be a UUID")
        }
    }

    private data class Stored(val status: String, val response: JsonObject)
}
