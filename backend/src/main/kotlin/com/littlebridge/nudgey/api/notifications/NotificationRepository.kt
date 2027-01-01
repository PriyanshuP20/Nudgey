package com.littlebridge.nudgey.api.notifications

import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.epochMillis
import com.littlebridge.nudgey.api.db.epochMillisOrNull
import com.littlebridge.nudgey.api.db.json
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.util.ApiTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import java.sql.Connection
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.Base64
import java.util.UUID

data class NotificationPage(
    val items: List<NotificationItem>,
    val nextCursor: String?,
)

data class CursorPosition(val publishedAt: OffsetDateTime, val id: UUID)

class NotificationRepository(private val json: Json) {
    fun list(connection: Connection, userId: UUID, cursor: CursorPosition?, limit: Int): NotificationPage {
        val cursorClause = if (cursor == null) "" else """
              AND (
                a.published_at < ?
                OR (a.published_at = ? AND a.id < ?)
              )
        """.trimIndent()
        val sql = """
            SELECT a.id, a.category, a.copy, a.action, a.published_at, a.expires_at
            FROM announcements a
            WHERE (a.expires_at IS NULL OR a.expires_at > now())
            $cursorClause
            ORDER BY a.published_at DESC, a.id DESC
            LIMIT ?
        """.trimIndent()
        val statement = connection.prepareStatement(sql)
        if (cursor == null) {
            statement.bind(limit + 1)
        } else {
            statement.bind(cursor.publishedAt, cursor.publishedAt, cursor.id, limit + 1)
        }
        val rows = statement.queryList { rs ->
            val publishedAt = rs.getObject("published_at", OffsetDateTime::class.java)
            NotificationItem(
                id = rs.getString("id"),
                category = rs.getString("category"),
                copy = json.parseToJsonElement(rs.json("copy")).jsonObject,
                action = json.parseToJsonElement(rs.json("action")).jsonObject,
                publishedAtEpochMillis = ApiTime.epochMillis(publishedAt),
                expiresAtEpochMillis = rs.epochMillisOrNull("expires_at"),
            ) to publishedAt
        }
        val pageRows = rows.take(limit)
        val page = pageRows.map { it.first }
        val next = if (rows.size > limit && pageRows.isNotEmpty()) {
            val last = pageRows.last()
            encodeCursor(CursorPosition(last.second, UUID.fromString(last.first.id)))
        } else {
            null
        }
        return NotificationPage(page, next)
    }

    fun markRead(connection: Connection, userId: UUID, announcementId: UUID): Instant? {
        val exists = connection.prepareStatement(
            """
            SELECT 1 FROM announcements
            WHERE id = ? AND (expires_at IS NULL OR expires_at > now())
            """.trimIndent(),
        ).bind(announcementId).queryOne { true } != null
        if (!exists) return null
        return connection.prepareStatement(
            """
            INSERT INTO announcement_reads (user_id, announcement_id, read_at)
            VALUES (?, ?, now())
            ON CONFLICT (user_id, announcement_id) DO UPDATE SET read_at = now()
            RETURNING read_at
            """.trimIndent(),
        ).bind(userId, announcementId).queryOne { rs ->
            rs.getObject("read_at", java.time.OffsetDateTime::class.java).toInstant()
        }
    }

    fun latestFcmToken(connection: Connection, userId: UUID): String? =
        connection.prepareStatement(
            """
            SELECT fcm_token FROM user_devices
            WHERE user_id = ? AND fcm_token IS NOT NULL
            ORDER BY last_seen_at DESC LIMIT 1
            """.trimIndent(),
        ).bind(userId).queryOne { it.getString("fcm_token") }

    fun encodeCursor(cursor: CursorPosition): String =
        Base64.getUrlEncoder().withoutPadding()
            .encodeToString("${cursor.publishedAt.toInstant()}|${cursor.id}".toByteArray(Charsets.UTF_8))

    fun decodeCursor(raw: String?): CursorPosition? {
        if (raw.isNullOrBlank()) return null
        val decoded = try {
            String(Base64.getUrlDecoder().decode(raw), Charsets.UTF_8)
        } catch (_: Exception) {
            badRequest("cursor is invalid")
        }
        if ('|' in decoded) {
            val timePart = decoded.substringBefore('|')
            val idPart = decoded.substringAfter('|')
            val instant = try {
                Instant.parse(timePart)
            } catch (_: Exception) {
                badRequest("cursor is invalid")
            }
            val id = try {
                UUID.fromString(idPart)
            } catch (_: Exception) {
                badRequest("cursor is invalid")
            }
            return CursorPosition(OffsetDateTime.ofInstant(instant, ZoneOffset.UTC), id)
        }
        // Legacy cursor format: "<publishedAtEpochMillis>:<uuid>".
        val parts = decoded.split(':', limit = 2)
        if (parts.size != 2) badRequest("cursor is invalid")
        val millis = parts[0].toLongOrNull() ?: badRequest("cursor is invalid")
        val id = try {
            UUID.fromString(parts[1])
        } catch (_: Exception) {
            badRequest("cursor is invalid")
        }
        return CursorPosition(ApiTime.offset(millis), id)
    }
}
