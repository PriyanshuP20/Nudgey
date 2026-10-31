package com.littlebridge.nudgey.api.progress

import com.littlebridge.nudgey.api.account.AccountRepository
import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.missions.MissionDefinition
import com.littlebridge.nudgey.api.missions.MissionRepository
import com.littlebridge.nudgey.api.util.ApiTime
import java.sql.Connection
import java.time.ZoneOffset
import java.util.UUID

class ProgressService(
    private val database: Database,
    private val accountRepository: AccountRepository = AccountRepository(),
    private val missionRepository: MissionRepository = MissionRepository(),
) {
    fun progress(userId: UUID, timezone: String?): ProgressResponse =
        database.withConnection { connection ->
            database.requireOperational()
            val zone = when {
                !timezone.isNullOrBlank() -> ApiTime.zone(timezone)
                else -> accountRepository.latestDeviceTimezone(connection, userId)
                    ?.let { runCatching { ApiTime.zone(it) }.getOrNull() }
                    ?: ZoneOffset.UTC
            }
            val now = ApiTime.nowMillis()
            val today = ApiTime.epochDay(now, zone)
            val week = ApiTime.isoWeekRange(today)
            val rows = progressRows(connection, userId)
            val todayRow = rows.firstOrNull { it.day == today }
            val focusDays = rows.filter { it.focusSessions > 0 }.map { it.day }
            val activityDays = rows.filter { it.activityCount > 0 }.map { it.day }
            val weeklyRows = rows.filter { it.day in week }
            val weeklySessions = weeklyRows.sumOf { it.focusSessions }
            val weeklyMinutes = weeklyRows.sumOf { it.focusMinutes }
            val focusStreak = currentStreak(focusDays, today)
            val activityStreak = currentStreak(activityDays, today)
            val definitions = missionRepository.definitions(connection)
            val claimed = claimedPeriods(connection, userId)
            val has25 = has25MinuteSession(connection, userId, today)

            ProgressResponse(
                timezone = zone.id,
                epochDay = today,
                weeklyPeriodKey = ApiTime.weeklyPeriodKey(now, zone),
                focus = FocusProgress(
                    sessionsToday = todayRow?.focusSessions ?: 0,
                    minutesToday = todayRow?.focusMinutes ?: 0,
                    streakDays = focusStreak,
                ),
                activity = ActivityProgress(
                    completedToday = todayRow?.activityCount ?: 0,
                    streakDays = activityStreak,
                ),
                weekly = WeeklyProgress(sessions = weeklySessions, focusMinutes = weeklyMinutes),
                missions = definitions.map { definition ->
                    missionProgress(
                        definition = definition,
                        zone = zone,
                        now = now,
                        today = today,
                        focusStreak = focusStreak,
                        weeklySessions = weeklySessions,
                        weeklyMinutes = weeklyMinutes,
                        bestStreak = bestStreak(focusDays),
                        has25 = has25,
                        claimed = claimed,
                    )
                },
            )
        }

    private fun missionProgress(
        definition: MissionDefinition,
        zone: java.time.ZoneId,
        now: Long,
        today: Int,
        focusStreak: Int,
        weeklySessions: Int,
        weeklyMinutes: Int,
        bestStreak: Int,
        has25: Boolean,
        claimed: Set<Pair<String, String>>,
    ): MissionProgressResponse {
        val periodKey = ApiTime.periodKey(
            period = definition.period,
            epochMillis = now,
            zone = zone,
            activeFromEpochDay = definition.activeFromEpochDay,
            activeToEpochDay = definition.activeToEpochDay,
        )
        val completed = (definition.id to periodKey) in claimed
        val raw = when (definition.id) {
            "focus_25" -> if (has25) 1 else 0
            "short_break", "social_free" -> 0
            "weekly_sessions" -> weeklySessions
            "weekly_streak" -> focusStreak
            "weekly_focus_time" -> weeklyMinutes
            "seven_day_challenge" -> bestStreak
            else -> 0
        }
        return MissionProgressResponse(
            missionId = definition.id,
            periodKey = periodKey,
            current = if (completed) definition.target else raw.coerceAtMost(definition.target),
            target = definition.target,
            completed = completed,
        )
    }

    private fun progressRows(connection: Connection, userId: UUID): List<ProgressRow> =
        connection.prepareStatement(
            """
            SELECT progress_day, focus_sessions_count, focus_minutes, activity_count
            FROM daily_progress WHERE user_id = ? ORDER BY progress_day
            """.trimIndent(),
        ).bind(userId).queryList { rs ->
            ProgressRow(
                day = rs.getInt("progress_day"),
                focusSessions = rs.getInt("focus_sessions_count"),
                focusMinutes = rs.getInt("focus_minutes"),
                activityCount = rs.getInt("activity_count"),
            )
        }

    private fun claimedPeriods(connection: Connection, userId: UUID): Set<Pair<String, String>> =
        connection.prepareStatement(
            "SELECT mission_id, period_key FROM mission_claims WHERE user_id = ?",
        ).bind(userId).queryList { it.getString("mission_id") to it.getString("period_key") }.toSet()

    private fun has25MinuteSession(connection: Connection, userId: UUID, day: Int): Boolean =
        connection.prepareStatement(
            """
            SELECT 1 FROM focus_sessions
            WHERE user_id = ? AND completed_day = ? AND duration_seconds >= ?
            LIMIT 1
            """.trimIndent(),
        ).bind(userId, day, 25 * 60).queryOne { true } != null

    private fun currentStreak(days: List<Int>, today: Int): Int {
        if (days.isEmpty()) return 0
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
        val sorted = days.distinct().sorted()
        var best = 1
        var run = 1
        for (index in 1 until sorted.size) {
            run = if (sorted[index] == sorted[index - 1] + 1) run + 1 else 1
            if (run > best) best = run
        }
        return best
    }

    private data class ProgressRow(
        val day: Int,
        val focusSessions: Int,
        val focusMinutes: Int,
        val activityCount: Int,
    )
}
