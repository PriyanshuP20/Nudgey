package com.littlebridge.nudgey.feature.missions

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Source of truth for mission progress. Session-derived progress is recalculated
 * from persisted focus sessions; claims and XP are written once per cycle.
 */
class MissionCenter(
    private val focusRepository: FocusRepository,
    private val store: MissionStore,
    private val dayProvider: CurrentDayProvider,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    private val mutex = Mutex()
    private val claims = mutableMapOf<String, Long>()
    private var sessions: List<CompletedFocusSession> = emptyList()

    init {
        scope.launch {
            runCatching {
                store.entries(CLAIM_PREFIX).forEach { (key, value) ->
                    val day = value.toLongOrNull() ?: return@forEach
                    claims[key] = day
                }
            }
            runCatching {
                focusRepository.observeCompletedSessions().collect { completed ->
                    sessions = completed
                    refreshInternal()
                }
            }
        }
    }

    suspend fun refresh() {
        mutex.withLock { refreshInternal() }
    }

    suspend fun confirmDailyHabit(id: MissionId): Boolean {
        if (!id.manual || id.period != MissionPeriod.DAILY) return false
        return mutex.withLock {
            val today = dayProvider.currentEpochDay()
            val key = claimKey(id, dailyCycle(today))
            val eligible = sessions.any { it.completedEpochDay == today }
            if (!eligible || key in claims) return@withLock false
            runCatching { store.write(key, today.toString()) }.getOrElse { return@withLock false }
            claims[key] = today
            refreshInternal()
            true
        }
    }

    private suspend fun refreshInternal() {
        val today = dayProvider.currentEpochDay()
        val daily = dailyMetrics(today)
        val weekly = weeklyMetrics(today)
        val currentStreak = FocusStatsCalculator.calculate(sessions, today).streakDays
        val bestStreak = bestStreakDays(sessions)

        MissionId.entries
            .filter { !it.manual }
            .forEach { id ->
                val key = claimKey(id, cycleKey(id, today))
                if (key !in claims) {
                    val progress = currentProgress(id, daily, weekly, currentStreak, bestStreak)
                    if (progress >= id.target) {
                        runCatching { store.write(key, today.toString()) }
                            .onSuccess { claims[key] = today }
                    }
                }
            }

        val dailyProgress = dailyMissions(today, daily)
        val weeklyProgress = weeklyMissions(today)
        val specialProgress = specialMissions(bestStreak)
        val totalXp = claims.keys.sumOf { key ->
            missionIdFromKey(key)?.rewardXp ?: 0
        }
        val level = levelFor(totalXp)
        val completedHistory = completedHistory(today)
        val expiredHistory = expiredHistory(today)

        _state.update {
            it.copy(
                totalXp = totalXp,
                level = level.level,
                levelStage = level.stage,
                nextLevelXp = level.nextLevelXp,
                dailyMissions = dailyProgress,
                weeklyMissions = weeklyProgress,
                specialMissions = specialProgress,
                completedHistory = completedHistory,
                expiredHistory = expiredHistory,
                sessionsToday = daily.sessionCount,
                loaded = true,
            )
        }
    }

    private fun dailyMissions(today: Long, metrics: DailyMetrics): List<MissionProgress> =
        listOf(MissionId.FOCUS_25, MissionId.SHORT_BREAK, MissionId.SOCIAL_FREE).map { id ->
            val completed = claimKey(id, dailyCycle(today)) in claims
            MissionProgress(
                id = id,
                current = if (completed) id.target else if (id.manual) 0 else currentProgress(
                    id = id,
                    daily = metrics,
                    weekly = weeklyMetrics(today),
                    currentStreak = 0,
                    bestStreak = 0,
                ),
                target = id.target,
                completed = completed,
                canConfirm = id.manual && !completed && metrics.sessionCount > 0,
            )
        }

    private fun weeklyMissions(today: Long): List<MissionProgress> {
        val start = weekStart(today)
        val metrics = weeklyMetrics(start, today)
        val currentStreak = FocusStatsCalculator.calculate(sessions, today).streakDays
        return listOf(
            MissionId.WEEKLY_SESSIONS,
            MissionId.WEEKLY_STREAK,
            MissionId.WEEKLY_FOCUS_TIME,
        ).map { id ->
            val completed = claimKey(id, weeklyCycle(start)) in claims
            MissionProgress(
                id = id,
                current = if (completed) id.target else currentProgress(
                    id = id,
                    daily = dailyMetrics(today),
                    weekly = metrics,
                    currentStreak = currentStreak,
                    bestStreak = 0,
                ),
                target = id.target,
                completed = completed,
                canConfirm = false,
            )
        }
    }

    private fun specialMissions(bestStreak: Int): List<MissionProgress> {
        val id = MissionId.SEVEN_DAY_CHALLENGE
        val completed = claimKey(id, SPECIAL_CYCLE) in claims
        return listOf(
            MissionProgress(
                id = id,
                current = if (completed) id.target else bestStreak.coerceAtMost(id.target),
                target = id.target,
                completed = completed,
                canConfirm = false,
            ),
        )
    }

    private fun currentProgress(
        id: MissionId,
        daily: DailyMetrics,
        weekly: WeeklyMetrics,
        currentStreak: Int,
        bestStreak: Int,
    ): Int = when (id) {
        MissionId.FOCUS_25 -> if (daily.has25MinuteSession) 1 else 0
        MissionId.SHORT_BREAK, MissionId.SOCIAL_FREE -> 0
        MissionId.WEEKLY_SESSIONS -> weekly.sessionCount.coerceAtMost(id.target)
        MissionId.WEEKLY_STREAK -> currentStreak.coerceAtMost(id.target)
        MissionId.WEEKLY_FOCUS_TIME -> weekly.minutes.coerceAtMost(id.target)
        MissionId.SEVEN_DAY_CHALLENGE -> bestStreak.coerceAtMost(id.target)
    }

    private fun completedHistory(today: Long): List<MissionHistoryEntry> =
        claims.mapNotNull { (key, day) ->
            val id = missionIdFromKey(key) ?: return@mapNotNull null
            MissionHistoryEntry(
                id = id,
                completed = true,
                daysAgo = (today - day).coerceAtLeast(0),
                isLastWeek = false,
                xp = id.rewardXp,
            )
        }.sortedBy { it.daysAgo ?: Long.MAX_VALUE }.take(HISTORY_LIMIT)

    private fun expiredHistory(today: Long): List<MissionHistoryEntry> {
        val yesterday = today - 1
        val lastWeekStart = weekStart(today) - 7
        val dailyExpired = if (dailyMetrics(yesterday).sessionCount > 0) {
            listOf(MissionId.FOCUS_25, MissionId.SHORT_BREAK, MissionId.SOCIAL_FREE)
                .filter { claimKey(it, dailyCycle(yesterday)) !in claims }
                .map {
                    MissionHistoryEntry(
                        id = it,
                        completed = false,
                        daysAgo = 1,
                        isLastWeek = false,
                        xp = it.rewardXp,
                    )
                }
        } else {
            emptyList()
        }
        val lastWeekEnd = lastWeekStart + 6
        val lastWeekSessions = sessions.filter {
            it.completedEpochDay in lastWeekStart..lastWeekEnd
        }
        val weeklyExpired = if (lastWeekSessions.isNotEmpty()) {
            listOf(MissionId.WEEKLY_SESSIONS, MissionId.WEEKLY_STREAK, MissionId.WEEKLY_FOCUS_TIME)
                .filter { claimKey(it, weeklyCycle(lastWeekStart)) !in claims }
                .map {
                    MissionHistoryEntry(
                        id = it,
                        completed = false,
                        daysAgo = null,
                        isLastWeek = true,
                        xp = it.rewardXp,
                    )
                }
        } else {
            emptyList()
        }
        return dailyExpired + weeklyExpired
    }

    private fun dailyMetrics(day: Long): DailyMetrics {
        val todaySessions = sessions.filter { it.completedEpochDay == day }
        return DailyMetrics(
            sessionCount = todaySessions.size,
            has25MinuteSession = todaySessions.any { it.durationMillis >= 25 * 60_000L },
        )
    }

    private fun weeklyMetrics(today: Long): WeeklyMetrics =
        weeklyMetrics(weekStart(today), today)

    private fun weeklyMetrics(start: Long, end: Long): WeeklyMetrics {
        val weeklySessions = sessions.filter { it.completedEpochDay in start..end }
        return WeeklyMetrics(
            sessionCount = weeklySessions.size,
            minutes = weeklySessions.sumOf { (it.durationMillis / 60_000L).toInt() },
        )
    }

    private fun bestStreakDays(completedSessions: List<CompletedFocusSession>): Int {
        val days = completedSessions.map { it.completedEpochDay }.distinct().sorted()
        var best = 0
        var run = 0
        var previous: Long? = null
        days.forEach { day ->
            run = if (previous != null && day == previous + 1) run + 1 else 1
            if (run > best) best = run
            previous = day
        }
        return best
    }

    private fun cycleKey(id: MissionId, today: Long): String = when (id.period) {
        MissionPeriod.DAILY -> dailyCycle(today)
        MissionPeriod.WEEKLY -> weeklyCycle(weekStart(today))
        MissionPeriod.SPECIAL -> SPECIAL_CYCLE
    }

    private fun dailyCycle(day: Long): String = "d$day"
    private fun weeklyCycle(weekStart: Long): String = "w$weekStart"

    private fun claimKey(id: MissionId, cycle: String): String =
        "$CLAIM_PREFIX$cycle:${id.name}"

    private fun missionIdFromKey(key: String): MissionId? =
        MissionId.entries.firstOrNull { key.endsWith(":${it.name}") }

    private fun weekStart(day: Long): Long {
        val offset = ((day + 3) % 7 + 7) % 7
        return day - offset
    }

    private fun levelFor(xp: Int): LevelSnapshot {
        val thresholds = listOf(0, 100, 250, 500, 900, 1400, 2000)
        val index = thresholds.indexOfLast { xp >= it }.coerceAtLeast(0)
        return LevelSnapshot(
            level = index + 1,
            stage = when {
                index == 0 -> MissionLevelStage.SEEDLING
                index == 1 -> MissionLevelStage.GROWING
                index == 2 -> MissionLevelStage.FLOURISHING
                index == 3 -> MissionLevelStage.BLOOMING
                else -> MissionLevelStage.ROOTED
            },
            nextLevelXp = thresholds.getOrNull(index + 1) ?: thresholds.last(),
        )
    }

    private data class DailyMetrics(
        val sessionCount: Int,
        val has25MinuteSession: Boolean,
    )

    private data class WeeklyMetrics(
        val sessionCount: Int,
        val minutes: Int,
    )

    private data class LevelSnapshot(
        val level: Int,
        val stage: MissionLevelStage,
        val nextLevelXp: Int,
    )

    private companion object {
        const val CLAIM_PREFIX = "mission_claim:"
        const val SPECIAL_CYCLE = "s"
        const val HISTORY_LIMIT = 20
    }
}
