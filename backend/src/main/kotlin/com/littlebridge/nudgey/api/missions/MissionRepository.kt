package com.littlebridge.nudgey.api.missions

import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.localDateOrNull
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import java.sql.Connection
import java.util.UUID

class MissionRepository {
    fun definitions(connection: Connection): List<MissionDefinition> =
        connection.prepareStatement(
            """
            SELECT id, period, target, reward_xp, manual, sort_key, active_from, active_to
            FROM mission_definitions ORDER BY sort_key ASC
            """.trimIndent(),
        ).queryList(::mapDefinition)

    fun definition(connection: Connection, id: String): MissionDefinition? =
        connection.prepareStatement(
            """
            SELECT id, period, target, reward_xp, manual, sort_key, active_from, active_to
            FROM mission_definitions WHERE id = ?
            """.trimIndent(),
        ).bind(id).queryOne(::mapDefinition)

    fun existingClaim(
        connection: Connection,
        userId: UUID,
        missionId: String,
        periodKey: String,
    ): ExistingClaim? =
        connection.prepareStatement(
            """
            SELECT xp_delta, claimed_at FROM mission_claims
            WHERE user_id = ? AND mission_id = ? AND period_key = ?
            """.trimIndent(),
        ).bind(userId, missionId, periodKey).queryOne { rs ->
            ExistingClaim(
                xpDelta = rs.getInt("xp_delta"),
                claimedAtEpochMillis = rs.getObject("claimed_at", java.time.OffsetDateTime::class.java)
                    .toInstant().toEpochMilli(),
            )
        }

    /** Returns false when a concurrent claim already owns this period. */
    fun insertClaim(
        connection: Connection,
        userId: UUID,
        missionId: String,
        periodKey: String,
        timezone: String,
        xpDelta: Int,
    ): Boolean =
        connection.prepareStatement(
            """
            INSERT INTO mission_claims (user_id, mission_id, period_key, claim_timezone, xp_delta)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (user_id, mission_id, period_key) DO NOTHING
            """.trimIndent(),
        ).bind(userId, missionId, periodKey, timezone, xpDelta).update() > 0

    fun balance(connection: Connection, userId: UUID, forUpdate: Boolean = false): BalanceRow {
        connection.prepareStatement(
            "INSERT INTO xp_balance (user_id) VALUES (?) ON CONFLICT (user_id) DO NOTHING",
        ).bind(userId).update()
        val suffix = if (forUpdate) " FOR UPDATE" else ""
        return connection.prepareStatement(
            "SELECT balance, version FROM xp_balance WHERE user_id = ?$suffix",
        ).bind(userId).queryOne { rs ->
            BalanceRow(rs.getInt("balance"), rs.getLong("version"))
        } ?: BalanceRow(0, 0)
    }

    fun setBalance(connection: Connection, userId: UUID, balance: Int) {
        connection.prepareStatement(
            "UPDATE xp_balance SET balance = ?, version = version + 1, updated_at = now() WHERE user_id = ?",
        ).bind(balance, userId).update()
    }

    fun insertLedger(
        connection: Connection,
        userId: UUID,
        missionId: String,
        periodKey: String,
        delta: Int,
        balanceAfter: Int,
    ) {
        connection.prepareStatement(
            """
            INSERT INTO xp_ledger (
                id, user_id, delta, reason, claim_user, claim_mission, claim_period, balance_after
            ) VALUES (?, ?, ?, 'mission_claim', ?, ?, ?, ?)
            """.trimIndent(),
        ).bind(
            UUID.randomUUID(), userId, delta, userId, missionId, periodKey, balanceAfter,
        ).update()
    }

    fun focusDays(connection: Connection, userId: UUID): List<Int> =
        connection.prepareStatement(
            "SELECT DISTINCT completed_day FROM focus_sessions WHERE user_id = ? ORDER BY completed_day",
        ).bind(userId).queryList { it.getInt("completed_day") }

    fun focusSessionsOnDay(
        connection: Connection,
        userId: UUID,
        day: Int,
    ): List<Int> =
        connection.prepareStatement(
            "SELECT duration_seconds FROM focus_sessions WHERE user_id = ? AND completed_day = ?",
        ).bind(userId, day).queryList { it.getInt("duration_seconds") }

    fun focusSessionsInRange(
        connection: Connection,
        userId: UUID,
        startDay: Int,
        endDay: Int,
    ): List<Int> =
        connection.prepareStatement(
            "SELECT duration_seconds FROM focus_sessions WHERE user_id = ? AND completed_day BETWEEN ? AND ?",
        ).bind(userId, startDay, endDay).queryList { it.getInt("duration_seconds") }

    private fun mapDefinition(rs: java.sql.ResultSet): MissionDefinition = MissionDefinition(
        id = rs.getString("id"),
        period = rs.getString("period"),
        target = rs.getInt("target"),
        rewardXp = rs.getInt("reward_xp"),
        manual = rs.getBoolean("manual"),
        sortKey = rs.getInt("sort_key"),
        activeFromEpochDay = rs.localDateOrNull("active_from")?.toEpochDay()?.toInt(),
        activeToEpochDay = rs.localDateOrNull("active_to")?.toEpochDay()?.toInt(),
    )
}
