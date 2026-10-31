package com.littlebridge.nudgey.api.sync

import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.epochMillis
import com.littlebridge.nudgey.api.db.json
import com.littlebridge.nudgey.api.db.jsonb
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import kotlinx.serialization.json.JsonObject
import java.sql.Connection
import java.time.Instant
import java.util.UUID

data class FeedEntry(
    val seq: Long,
    val kind: String,
    val payload: String,
    val createdAt: Instant,
)

class FeedRepository {
    fun append(connection: Connection, userId: UUID, kind: String, payload: JsonObject): Long {
        val seq = connection.prepareStatement(
            """
            INSERT INTO user_feed_state (user_id, last_seq) VALUES (?, 1)
            ON CONFLICT (user_id) DO UPDATE SET last_seq = user_feed_state.last_seq + 1
            RETURNING last_seq
            """.trimIndent(),
        ).bind(userId).queryOne { it.getLong("last_seq") } ?: error("feed sequence missing")

        connection.prepareStatement(
            "INSERT INTO change_feed (user_id, seq, kind, payload) VALUES (?, ?, ?, ?)",
        ).bind(userId, seq, kind, connection.jsonb(payload.toString())).update()
        return seq
    }

    fun read(connection: Connection, userId: UUID, cursor: Long, limit: Int): List<FeedEntry> =
        connection.prepareStatement(
            """
            SELECT seq, kind, payload, created_at FROM change_feed
            WHERE user_id = ? AND seq > ?
            ORDER BY seq ASC LIMIT ?
            """.trimIndent(),
        ).bind(userId, cursor, limit).queryList { rs ->
            FeedEntry(
                seq = rs.getLong("seq"),
                kind = rs.getString("kind"),
                payload = rs.json("payload"),
                createdAt = rs.getObject("created_at", java.time.OffsetDateTime::class.java).toInstant(),
            )
        }

    fun retentionFloor(connection: Connection, userId: UUID): Instant =
        connection.prepareStatement(
            "SELECT min(created_at) AS floor FROM change_feed WHERE user_id = ?",
        ).bind(userId).queryOne { rs ->
            rs.getObject("floor", java.time.OffsetDateTime::class.java)?.toInstant()
        } ?: Instant.now()

    fun lastSeq(connection: Connection, userId: UUID): Long =
        connection.prepareStatement("SELECT last_seq FROM user_feed_state WHERE user_id = ?")
            .bind(userId).queryOne { it.getLong("last_seq") } ?: 0L
}
