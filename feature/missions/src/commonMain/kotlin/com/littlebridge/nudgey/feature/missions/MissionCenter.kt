package com.littlebridge.nudgey.feature.missions

import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPlanProvider
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.featureflags.FeatureParams
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Source of truth for mission progress. Definitions (membership, order,
 * targets, rewards, copy) come from the server snapshot with the bundled
 * catalog as fallback (task_13). Progress rules remain client-side for known
 * ids; server-only missions are manual-confirm missions.
 */
internal fun qualifiesForDailyPlan(sessionMinutes: Int, planMinutes: Int): Boolean =
    sessionMinutes >= planMinutes.coerceAtLeast(1)

class MissionCenter(
    private val focusRepository: FocusRepository,
    private val store: MissionStore,
    private val dayProvider: CurrentDayProvider,
    private val contentRepository: StaticContentRepository,
    private val scope: CoroutineScope,
    private val featureFlags: FeatureFlags? = null,
    private val planProvider: FocusPlanProvider = FocusPlanProvider { 25 },
) {
    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    private val mutex = Mutex()
    private val claims = mutableMapOf<String, Long>()
    private var sessions: List<CompletedFocusSession> = emptyList()
    private var observationJob: Job? = null
    private val claimsReady = CompletableDeferred<Unit>()

    init {
        scope.launch {
            try {
                runCatching {
                    store.entries(CLAIM_PREFIX).forEach { (key, value) ->
                        val day = value.toLongOrNull() ?: return@forEach
                        claims[key] = day
                    }
                }
            } finally {
                claimsReady.complete(Unit)
            }
            startObservation()
        }
    }

    private fun startObservation() {
        if (observationJob?.isActive == true) return
        observationJob = scope.launch {
            try {
                // Never compute or auto-claim against an empty claims map.
                claimsReady.await()
                focusRepository.observeCompletedSessions().collect { completed ->
                    mutex.withLock {
                        sessions = completed
                        refreshInternal()
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                // retry() restarts this subscription after a transient failure.
                _state.update { state -> state.copy(loaded = true, error = true) }
            }
        }
    }

    suspend fun refresh() {
        claimsReady.await()
        startObservation()
        _state.update { state -> state.copy(refreshing = true) }
        try {
            mutex.withLock { refreshInternal() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            _state.update { state -> state.copy(loaded = true, error = true) }
        } finally {
            _state.update { state -> state.copy(refreshing = false) }
        }
    }

    /** Manual confirmation for a mission definition (bundled or server-only). */
    suspend fun confirmHabit(id: String): Boolean {
        return try {
            claimsReady.await()
            val definition = definitions().firstOrNull { it.id == id } ?: return false
            if (!definition.manual) return false
            mutex.withLock {
                val today = dayProvider.currentEpochDay()
                val key = claimKey(definition, cycleKey(definition, today))
                // Known rules (break/social-free) are confirmed after a focus
                // session; server-only manual missions can be confirmed anytime.
                val eligible = definition.rule == null ||
                    sessions.any { it.completedEpochDay == today }
                if (!eligible || key in claims) return@withLock false
                runCatching { store.write(key, today.toString()) }
                    .getOrElse { return@withLock false }
                claims[key] = today
                refreshInternal()
                true
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            _state.update { state -> state.copy(loaded = true, error = true) }
            false
        }
    }

    private fun definitions(): List<MissionDefinition> {
        val snapshot = contentRepository.snapshot.value
        if (snapshot.missionsRevision <= 0) return MissionCatalog.bundled
        return snapshot.missions.map { remote ->
            val rule = MissionId.entries.firstOrNull { it.name.equals(remote.id, ignoreCase = true) }
            val manual = remote.manual || rule == null
            MissionDefinition(
                id = rule?.name ?: remote.id,
                rule = rule,
                period = when (remote.period.uppercase()) {
                    "DAILY" -> MissionPeriod.DAILY
                    "WEEKLY" -> MissionPeriod.WEEKLY
                    "SPECIAL" -> MissionPeriod.SPECIAL
                    else -> rule?.period ?: MissionPeriod.SPECIAL
                },
                target = effectiveMissionTarget(rule, remote.target),
                rewardXp = effectiveMissionRewardXp(manual, remote.rewardXp),
                // Server-only ids have no client rule → confirmation based.
                manual = manual,
                sortKey = if (remote.sortKey > 0) remote.sortKey else Int.MAX_VALUE,
                copy = remote.copy["en"] ?: remote.copy.values.firstOrNull(),
            )
        }
    }

    private suspend fun refreshInternal() {
        val today = dayProvider.currentEpochDay()
        val definitions = definitions()
        val daily = dailyMetrics(today)
        val weekly = weeklyMetrics(today)
        val weekStart = weekStart(today)
        val weeklyFocusDays = weeklyFocusDayPresence(sessions, weekStart)
        val todayWeekIndex = (today - weekStart).toInt().coerceIn(0, 6)
        val currentStreak = FocusStatsCalculator.calculate(sessions, today).streakDays
        val bestStreak = bestStreakDays(sessions)

        definitions
            .filter { !it.manual && it.rule != null }
            .forEach { definition ->
                val key = claimKey(definition, cycleKey(definition, today))
                if (key !in claims) {
                    val progress = currentProgress(definition, daily, weekly, currentStreak, bestStreak)
                    if (progress >= definition.target) {
                        runCatching { store.write(key, today.toString()) }
                            .onSuccess { claims[key] = today }
                    }
                }
            }

        val dailyProgress = progressFor(definitions, MissionPeriod.DAILY, daily, weekly, currentStreak, bestStreak)
        val weeklyProgress = progressFor(definitions, MissionPeriod.WEEKLY, daily, weekly, currentStreak, bestStreak)
        val specialProgress = progressFor(definitions, MissionPeriod.SPECIAL, daily, weekly, currentStreak, bestStreak)
        val totalXp = claims.keys.sumOf { key ->
            definitions.firstOrNull { key.endsWith(":${it.id}") }?.rewardXp ?: 0
        }
        val level = levelFor(totalXp)
        val completedHistory = completedHistory(today, definitions)
        val expiredHistory = expiredHistory(today, definitions)

        _state.update {
            it.copy(
                totalXp = totalXp,
                level = level.level,
                levelStage = level.stage,
                nextLevelXp = level.nextLevelXp,
                levelStartXp = level.startXp,
                dailyMissions = dailyProgress,
                weeklyMissions = weeklyProgress,
                specialMissions = specialProgress,
                completedHistory = completedHistory,
                expiredHistory = expiredHistory,
                sessionsToday = daily.sessionCount,
                weeklyFocusDays = weeklyFocusDays,
                todayWeekIndex = todayWeekIndex,
                loaded = true,
                error = false,
            )
        }
    }

    private suspend fun progressFor(
        definitions: List<MissionDefinition>,
        period: MissionPeriod,
        daily: DailyMetrics,
        weekly: WeeklyMetrics,
        currentStreak: Int,
        bestStreak: Int,
    ): List<MissionProgress> {
        val dailyLimit = if (period == MissionPeriod.DAILY && featureFlags != null) {
            featureFlags.value(FeatureParams.MISSIONS_DAILY_COUNT)
        } else {
            Int.MAX_VALUE
        }
        return definitions
        .filter { it.period == period }
        .sortedBy { it.sortKey }
        .take(dailyLimit)
        .map { definition ->
            val claimed = claimKey(definition, cycleKey(definition, dayProvider.currentEpochDay())) in claims
            // A claim is proof that the mission was completed under the plan
            // in force at claim time. Changing the goal later must not revoke
            // the displayed completion while its XP and history remain granted;
            // the plan requirement still gates every *new* claim above.
            val completed = claimed
            MissionProgress(
                definition = definition,
                current = if (completed) {
                    definition.target
                } else {
                    currentProgress(definition, daily, weekly, currentStreak, bestStreak)
                },
                completed = completed,
                canConfirm = definition.manual && !completed &&
                    (definition.rule == null || daily.sessionCount > 0),
            )
        }
    }

    private fun currentProgress(
        definition: MissionDefinition,
        daily: DailyMetrics,
        weekly: WeeklyMetrics,
        currentStreak: Int,
        bestStreak: Int,
    ): Int = when (definition.rule) {
        MissionId.FOCUS_25 -> if (daily.hasPlanSession) 1 else 0
        MissionId.SHORT_BREAK, MissionId.SOCIAL_FREE -> 0
        MissionId.WEEKLY_SESSIONS -> weekly.sessionCount.coerceAtMost(definition.target)
        MissionId.WEEKLY_STREAK -> currentStreak.coerceAtMost(definition.target)
        MissionId.WEEKLY_FOCUS_TIME -> weekly.minutes.coerceAtMost(definition.target)
        MissionId.SEVEN_DAY_CHALLENGE -> bestStreak.coerceAtMost(definition.target)
        null -> 0
    }

    private fun completedHistory(today: Long, definitions: List<MissionDefinition>): List<MissionHistoryEntry> =
        claims.mapNotNull { (key, day) ->
            val definition = definitions.firstOrNull { key.endsWith(":${it.id}") } ?: return@mapNotNull null
            MissionHistoryEntry(
                definition = definition,
                completed = true,
                daysAgo = (today - day).coerceAtLeast(0),
                isLastWeek = false,
            )
        }.sortedBy { it.daysAgo ?: Long.MAX_VALUE }.take(HISTORY_LIMIT)

    private suspend fun expiredHistory(today: Long, definitions: List<MissionDefinition>): List<MissionHistoryEntry> {
        val yesterday = today - 1
        val lastWeekStart = weekStart(today) - 7
        val dailyExpired = if (dailyMetrics(yesterday).sessionCount > 0) {
            definitions
                .filter { it.period == MissionPeriod.DAILY }
                .filter { claimKey(it, dailyCycle(yesterday)) !in claims }
                .map { MissionHistoryEntry(it, completed = false, daysAgo = 1, isLastWeek = false) }
        } else {
            emptyList()
        }
        val lastWeekEnd = lastWeekStart + 6
        val lastWeekSessions = sessions.filter {
            it.completedEpochDay in lastWeekStart..lastWeekEnd
        }
        val weeklyExpired = if (lastWeekSessions.isNotEmpty()) {
            definitions
                .filter { it.period == MissionPeriod.WEEKLY }
                .filter { claimKey(it, weeklyCycle(lastWeekStart)) !in claims }
                .map { MissionHistoryEntry(it, completed = false, daysAgo = null, isLastWeek = true) }
        } else {
            emptyList()
        }
        return dailyExpired + weeklyExpired
    }

    private suspend fun dailyMetrics(day: Long): DailyMetrics {
        val todaySessions = sessions.filter { it.completedEpochDay == day }
        val planMinutes = planProvider.plannedMinutes().coerceAtLeast(1)
        return DailyMetrics(
            sessionCount = todaySessions.size,
            hasPlanSession = todaySessions.any {
                qualifiesForDailyPlan(
                    sessionMinutes = (it.durationMillis / 60_000L).toInt(),
                    planMinutes = planMinutes,
                )
            },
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

    private fun cycleKey(definition: MissionDefinition, today: Long): String = when (definition.period) {
        MissionPeriod.DAILY -> dailyCycle(today)
        MissionPeriod.WEEKLY -> weeklyCycle(weekStart(today))
        MissionPeriod.SPECIAL -> SPECIAL_CYCLE
    }

    private fun dailyCycle(day: Long): String = "d$day"
    private fun weeklyCycle(weekStart: Long): String = "w$weekStart"

    private fun claimKey(definition: MissionDefinition, cycle: String): String =
        "$CLAIM_PREFIX$cycle:${definition.id}"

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
            startXp = thresholds[index],
        )
    }

    private data class DailyMetrics(
        val sessionCount: Int,
        val hasPlanSession: Boolean,
    )

    private data class WeeklyMetrics(
        val sessionCount: Int,
        val minutes: Int,
    )

    private data class LevelSnapshot(
        val level: Int,
        val stage: MissionLevelStage,
        val nextLevelXp: Int,
        val startXp: Int,
    )

    private companion object {
        const val CLAIM_PREFIX = "mission_claim:"
        const val SPECIAL_CYCLE = "s"
        const val HISTORY_LIMIT = 20
    }
}
