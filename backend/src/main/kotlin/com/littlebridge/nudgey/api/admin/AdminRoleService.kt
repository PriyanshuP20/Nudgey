package com.littlebridge.nudgey.api.admin

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.jsonb
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.http.badRequest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.sql.Connection
import java.time.OffsetDateTime
import java.util.UUID

/**
 * Single-role (`admin`) grant management on top of `admin_roles`.
 *
 * The database is authoritative whenever a row exists: an active row admits
 * the user and an explicit revocation blocks them even if the Firebase token
 * still carries an `admin` claim. A token claim remains a bootstrap path for
 * users who have never been managed through this service.
 */
class AdminRoleService(
    private val database: Database,
) {

    fun roles(): RolesResponse {
        database.requireOperational()
        return database.withConnection { connection ->
            val items = connection.prepareStatement(
                """
                SELECT uid, role, granted_by, granted_at, revoked_at
                FROM admin_roles
                ORDER BY granted_at DESC
                """.trimIndent(),
            ).queryList { it.toRoleRow().toResponse() }
            RolesResponse(items)
        }
    }

    fun grant(actorUid: String, uid: String): AdminRoleResponse {
        val target = validUid(uid)
        database.requireOperational()
        return database.transaction { connection ->
            val before = read(connection, target)
            connection.prepareStatement(
                """
                INSERT INTO admin_roles (uid, role, granted_by, granted_at, revoked_at)
                VALUES (?, 'admin', ?, now(), NULL)
                ON CONFLICT (uid) DO UPDATE
                SET role = 'admin',
                    granted_by = EXCLUDED.granted_by,
                    granted_at = now(),
                    revoked_at = NULL
                """.trimIndent(),
            ).bind(target, actorUid).update()
            val after = read(connection, target)
                ?: error("Admin role row missing after grant")
            audit(connection, actorUid, ACTION_GRANT, before, after)
            after.toResponse()
        }
    }

    /**
     * Revokes the role and leaves a tombstone, so a still-valid Firebase
     * `admin` claim cannot re-admit the user. Re-granting clears the tombstone.
     */
    fun revoke(actorUid: String, uid: String): AdminRoleResponse {
        val target = validUid(uid)
        database.requireOperational()
        return database.transaction { connection ->
            val before = read(connection, target)
            connection.prepareStatement(
                """
                INSERT INTO admin_roles (uid, role, granted_by, granted_at, revoked_at)
                VALUES (?, 'admin', ?, now(), now())
                ON CONFLICT (uid) DO UPDATE
                SET revoked_at = now()
                """.trimIndent(),
            ).bind(target, actorUid).update()
            val after = read(connection, target)
                ?: error("Admin role row missing after revoke")
            audit(connection, actorUid, ACTION_REVOKE, before, after)
            after.toResponse()
        }
    }

    /**
     * Resolves administrator access from the verified token claim plus the
     * managed role table. A managed row always wins, including a revocation.
     */
    fun resolveAdmin(uid: String, claimAdmin: Boolean): Boolean {
        database.requireOperational()
        val row = database.withConnection { read(it, uid) } ?: return claimAdmin
        return row.role == ADMIN_ROLE && row.revokedAt == null
    }

    private fun read(connection: Connection, uid: String): AdminRoleRow? =
        connection.prepareStatement(
            "SELECT uid, role, granted_by, granted_at, revoked_at FROM admin_roles WHERE uid = ?",
        ).bind(uid).queryOne { it.toRoleRow() }

    private fun audit(
        connection: Connection,
        actorUid: String,
        action: String,
        before: AdminRoleRow?,
        after: AdminRoleRow,
    ) {
        connection.prepareStatement(
            """
            INSERT INTO audit_log (id, actor_uid, action, entity, entity_id, before, after)
            VALUES (?, ?, ?, 'admin_role', ?, ?, ?)
            """.trimIndent(),
        ).bind(
            UUID.randomUUID(),
            actorUid,
            action,
            after.uid,
            before?.toJson()?.let { connection.jsonb(it.toString()) },
            connection.jsonb(after.toJson().toString()),
        ).update()
    }

    private fun validUid(raw: String): String {
        val uid = raw.trim()
        if (uid.isEmpty()) badRequest("uid is required")
        if (uid.length > MAX_UID_LENGTH) badRequest("uid must be at most $MAX_UID_LENGTH characters")
        if (uid.any { it.isISOControl() }) badRequest("uid must not contain control characters")
        return uid
    }

    private data class AdminRoleRow(
        val uid: String,
        val role: String,
        val grantedBy: String?,
        val grantedAt: OffsetDateTime?,
        val revokedAt: OffsetDateTime?,
    ) {
        fun toResponse() = AdminRoleResponse(
            uid = uid,
            role = role,
            grantedBy = grantedBy,
            grantedAtEpochMillis = grantedAt?.toInstant()?.toEpochMilli(),
            revokedAtEpochMillis = revokedAt?.toInstant()?.toEpochMilli(),
        )

        fun toJson() = buildJsonObject {
            put("uid", uid)
            put("role", role)
            put("grantedBy", grantedBy)
            put("grantedAt", grantedAt?.toString())
            put("revokedAt", revokedAt?.toString())
        }
    }

    private fun java.sql.ResultSet.toRoleRow() = AdminRoleRow(
        uid = getString("uid"),
        role = getString("role"),
        grantedBy = getString("granted_by"),
        grantedAt = getObject("granted_at", OffsetDateTime::class.java),
        revokedAt = getObject("revoked_at", OffsetDateTime::class.java),
    )

    private companion object {
        const val ADMIN_ROLE = "admin"
        const val ACTION_GRANT = "admin.role.grant"
        const val ACTION_REVOKE = "admin.role.revoke"
        const val MAX_UID_LENGTH = 128
    }
}
