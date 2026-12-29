package com.littlebridge.nudgey.api.missions

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.sync.FeedRepository
import com.littlebridge.nudgey.api.util.ApiTime
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.sql.Connection
import java.util.UUID

class MissionService(
    private val database: Database,
    private val repository: MissionRepository = MissionRepository(),
    private val feedRepository: FeedRepository = FeedRepository(),
) {
    fun claim(
        userId: UUID,
        missionId: String,
        occurredAtEpochMillis: Long,
        timezone: String,
    ): ClaimOutcome = database.transaction { connection ->
        claim(connection, userId, missionId, occurredAtEpochMillis, timezone)
    }

    fun claim(
        connection: Connection,
        userId: UUID,
        missionId: String,
        occurredAtEpochMillis: Long,
        timezone: String,
    ): ClaimOutcome {
        val zone = ApiTime.zone(timezone)
        ApiTime.requireSaneInstant(occurredAtEpochMillis)
        val definition = repository.definition(connection, missionId)
                ?: return ClaimOutcome(
                    status = "rejected",
                    reason = "E-MISSION-NOT-ELIGIBLE",
                    xpDelta = null,
                    balance = repository.balance(connection, userId).balance,
                    missionId = missionId,
                    periodKey = "",
                    claimedAtEpochMillis = System.currentTimeMillis(),
                )

            val periodKey = ApiTime.periodKey(
                period = definition.period,
                epochMillis = occurredAtEpochMillis,
                zone = zone,
                activeFromEpochDay = definition.activeFromEpochDay,
                activeToEpochDay = definition.activeToEpochDay,
            )

            val existing = repository.existingClaim(connection, userId, missionId, periodKey)
            if (existing != null) {
                return ClaimOutcome(
                    status = "already_claimed",
                    reason = null,
                    xpDelta = existing.xpDelta,
                    balance = repository.balance(connection, userId).balance,
                    missionId = missionId,
                    periodKey = periodKey,
                    claimedAtEpochMillis = existing.claimedAtEpochMillis,
                )
            }

            val currentBalance = repository.balance(connection, userId).balance
            if (!isEligible(connection, userId, definition, occurredAtEpochMillis, zone)) {
                return ClaimOutcome(
                    status = "rejected",
                    reason = "E-MISSION-NOT-ELIGIBLE",
                    xpDelta = null,
                    balance = currentBalance,
                    missionId = missionId,
                    periodKey = periodKey,
                    claimedAtEpochMillis = System.currentTimeMillis(),
                )
            }

            val rewardXp = definition.rewardXp
            val inserted = repository.insertClaim(
                connection, userId, missionId, periodKey, timezone, rewardXp,
            )
            if (!inserted) {
                val prior = repository.existingClaim(connection, userId, missionId, periodKey)
                if (prior != null) {
                    return ClaimOutcome(
                        status = "already_claimed",
                        reason = null,
                        xpDelta = prior.xpDelta,
                        balance = repository.balance(connection, userId).balance,
                        missionId = missionId,
                        periodKey = periodKey,
                        claimedAtEpochMillis = prior.claimedAtEpochMillis,
                    )
                }
                error("mission claim disappeared after conflict")
            }
            val locked = repository.balance(connection, userId, forUpdate = true)
            val nextBalance = if (rewardXp > 0) {
                val updated = locked.balance + rewardXp
                repository.setBalance(connection, userId, updated)
                repository.insertLedger(connection, userId, missionId, periodKey, rewardXp, updated)
                updated
            } else {
                // Self-check missions are recorded but do not move the XP ledger.
                locked.balance
            }

            val claimedAt = System.currentTimeMillis()
            feedRepository.append(
                connection,
                userId,
                "mission_claim_result",
                buildJsonObject {
                    put("missionId", missionId)
                    put("periodKey", periodKey)
                    put("status", "claimed")
                    put("xpDelta", rewardXp)
                    put("balance", nextBalance)
                    put("claimedAtEpochMillis", claimedAt)
                },
            )

            return ClaimOutcome(
                status = "claimed",
                reason = null,
                xpDelta = rewardXp,
                balance = nextBalance,
                missionId = missionId,
                periodKey = periodKey,
                claimedAtEpochMillis = claimedAt,
            )
    }

    fun balance(userId: UUID): BalanceResponse = database.transaction { connection ->
        database.requireOperational()
        val row = repository.balance(connection, userId)
        BalanceResponse(xpBalance = row.balance, balanceVersion = row.version)
    }

    fun definitions(): List<MissionDefinition> =
        database.withConnection { connection -> repository.definitions(connection) }

    private fun isEligible(
        connection: Connection,
        userId: UUID,
        definition: MissionDefinition,
        occurredAtEpochMillis: Long,
        zone: java.time.ZoneId,
    ): Boolean {
        val today = ApiTime.epochDay(occurredAtEpochMillis, zone)
        val todaySessions = repository.focusSessionsOnDay(connection, userId, today)
        return when (definition.id) {
            // The client enforces the exact 10/15/25-minute onboarding plan.
            // The server accepts the minimum plan so shorter plans are not
            // dead-lettered; a modified client cannot gain access to anything
            // beyond this non-transactional XP surface.
            "focus_25" -> todaySessions.any { it >= 10 * 60 }
            "short_break", "social_free" -> todaySessions.isNotEmpty()
            "weekly_sessions" -> {
                val week = ApiTime.isoWeekRange(today)
                repository.focusSessionsInRange(connection, userId, week.first, week.last).size >= definition.target
            }
            "weekly_streak" -> {
                val days = repository.focusDays(connection, userId)
                currentStreak(days, today) >= definition.target
            }
            "weekly_focus_time" -> {
                val week = ApiTime.isoWeekRange(today)
                repository.focusSessionsInRange(connection, userId, week.first, week.last)
                    .sumOf { it / 60 } >= definition.target
            }
            "seven_day_challenge" -> {
                bestStreak(repository.focusDays(connection, userId)) >= definition.target
            }
            else -> false
        }
    }

    private fun currentStreak(days: List<Int>, today: Int): Int {
        val set = days.toHashSet()
        var cursor = if (today in set) today else today - 1
        var streak = 0
        while (cursor in set) {
            streak++
            cursor--
        }
        return streak
    }

    private fun bestStreak(days: List<Int>): Int {
        if (days.isEmpty()) return 0
        var best = 1
        var run = 1
        for (index in 1 until days.size) {
            run = if (days[index] == days[index - 1] + 1) run + 1 else 1
            if (run > best) best = run
        }
        return best
    }
}
