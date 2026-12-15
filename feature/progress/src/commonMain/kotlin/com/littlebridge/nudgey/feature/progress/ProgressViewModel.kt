package com.littlebridge.nudgey.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.core.domain.profile.DailyMoodRepository
import kotlinx.coroutines.Job
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private const val SESSIONS_PER_TREE_LEVEL = 20
private const val ASSUMED_SESSION_MINUTES = 25
private const val STREAK_GOAL_MONTHLY = 7
private const val STREAK_GOAL_DAILY_WEEKLY = 3
private const val REFRESH_FEEDBACK_MILLIS = 450L

internal class ProgressViewModel(
    private val focusRepository: FocusRepository,
    private val dailyMoodRepository: DailyMoodRepository,
    private val activityStore: ActivityStore,
    private val preferencesRepository: FocusPreferencesRepository,
    private val dayProvider: CurrentDayProvider,
    private val dispatchers: AppDispatchers,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProgressUiState(calendarMonth = ProgressDates.monthStart(dayProvider.currentEpochDay())),
    )
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    private val saveMutex = Mutex()
    // Serializes recomputes so off-main aggregation cannot emit stale results
    // ahead of newer ones. Acquisition is FIFO, matching the order of calls.
    private val recomputeMutex = Mutex()
    private var sessions: List<CompletedFocusSession> = emptyList()
    private var journalReflections: List<FocusReflection> = emptyList()
    private var activitySessions: List<CompletedActivitySession> = emptyList()
    private var dailyGoal = FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS
    private var sessionsLoaded = false
    private var preferencesLoaded = false
    private var dailyMood: DailyMood? = null
    private var dailyMoodJob: Job? = null

    init {
        viewModelScope.launch {
            focusRepository.observeCompletedSessions().collect { completed ->
                sessions = completed
                sessionsLoaded = true
                recompute()
            }
        }
        viewModelScope.launch {
            activityStore.observeCompletedSessions().collect { completed ->
                activitySessions = completed
                recompute()
            }
        }
        viewModelScope.launch {
            // Journal reflections feed the Stone Garden day summaries; the
            // flow is already maintained by FocusRepository for the journal.
            focusRepository.observeJournal().collect { entries ->
                journalReflections = entries.map { entry ->
                    FocusReflection(
                        sessionId = entry.sessionId,
                        intention = entry.intention,
                        energy = entry.energy,
                        mood = entry.mood,
                        tag = entry.tag,
                    )
                }
                recompute()
            }
        }
        loadPreferences()
        loadDailyMood()
    }

    fun refresh() {
        requestRecompute()
        loadDailyMood()
    }

    /** UI entry points stay non-suspending; recomputation is serialized off main. */
    private fun requestRecompute() {
        viewModelScope.launch { recompute() }
    }

    /**
     * Pull-to-refresh re-reads the daily mood and recomputes every tab from the
     * local stores. Concurrent pulls are ignored so only one read is in flight.
     */
    fun refreshFromPull() {
        if (_uiState.value.refreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(refreshing = true) }
            recompute()
            dailyMoodJob?.cancel()
            readDailyMood()
            recompute()
            delay(REFRESH_FEEDBACK_MILLIS)
            _uiState.update { it.copy(refreshing = false) }
        }
    }

    private fun loadDailyMood() {
        dailyMoodJob?.cancel()
        dailyMoodJob = viewModelScope.launch {
            readDailyMood()
            recompute()
        }
    }

    private suspend fun readDailyMood() {
        dailyMood = runCatching {
            dailyMoodRepository.mood(dayProvider.currentEpochDay())
        }.getOrNull()
    }

    fun selectTab(tab: ProgressTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectDateRange(range: ProgressDateRange) {
        _uiState.update { it.copy(dateRange = range) }
        requestRecompute()
    }

    fun setOverviewChartMode(mode: OverviewChartMode) {
        _uiState.update { it.copy(overviewChartMode = mode) }
    }

    fun setFocusChartMode(mode: FocusChartMode) {
        _uiState.update { it.copy(focusChartMode = mode) }
        requestRecompute()
    }

    fun setGoalListRange(range: GoalListRange) {
        _uiState.update { it.copy(goalListRange = range) }
        requestRecompute()
    }

    fun selectCalendarMonth(month: YearMonth) {
        _uiState.update { it.copy(calendarMonth = month) }
        requestRecompute()
    }

    fun showCurrentMonth() {
        _uiState.update { it.copy(calendarMonth = it.currentMonth) }
        requestRecompute()
    }

    fun previousCalendarMonth() {
        _uiState.update { it.copy(calendarMonth = ProgressDates.shiftMonth(it.calendarMonth, -1)) }
        requestRecompute()
    }

    fun nextCalendarMonth() {
        _uiState.update { it.copy(calendarMonth = ProgressDates.shiftMonth(it.calendarMonth, 1)) }
        requestRecompute()
    }

    fun setDailyGoal(target: Int) {
        val goal = target.coerceIn(
            FocusPreferences.MIN_DAILY_GOAL_SESSIONS,
            FocusPreferences.MAX_DAILY_GOAL_SESSIONS,
        )
        dailyGoal = goal
        _uiState.update { it.copy(dailyGoalSessions = goal) }
        requestRecompute()
        viewModelScope.launch {
            saveMutex.withLock {
                runCatching {
                    preferencesRepository.save(
                        preferencesRepository.load().copy(dailyGoalSessions = goal),
                    )
                }.onFailure {
                    _uiState.update { state -> state.copy(error = true) }
                }
            }
        }
    }

    fun retry() {
        _uiState.update { it.copy(error = false, loaded = false) }
        loadPreferences()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            runCatching {
                preferencesRepository.load()
            }.onSuccess { prefs ->
                dailyGoal = prefs.dailyGoalSessions
                preferencesLoaded = true
                _uiState.update { it.copy(error = false) }
                recompute()
            }.onFailure {
                _uiState.update { it.copy(error = true, loaded = false) }
            }
        }
    }

    private suspend fun recompute() = recomputeMutex.withLock {
        // Snapshot every mutable input on the caller (main) thread so the
        // off-main aggregation never races with repository collectors.
        val input = RecomputeInputs(
            state = _uiState.value,
            today = dayProvider.currentEpochDay(),
            sessions = sessions,
            journalReflections = journalReflections,
            activitySessions = activitySessions,
            dailyGoal = dailyGoal,
            dailyMood = dailyMood,
            sessionsLoaded = sessionsLoaded,
            preferencesLoaded = preferencesLoaded,
        )
        val patch = withContext(dispatchers.default) { aggregate(input) }
        // Only the final emission runs on main, in the order set by the mutex.
        withContext(dispatchers.main) {
            _uiState.update { current ->
                current.copy(
                    range = patch.range,
                    currentMonth = patch.currentMonth,
                    dailyGoalSessions = patch.dailyGoalSessions,
                    overview = patch.overview,
                    focus = patch.focus,
                    streak = patch.streak,
                    goals = patch.goals,
                    loaded = patch.loaded,
                    error = patch.error,
                )
            }
        }
    }

    /** Pure full-history aggregation over a snapshot; safe off the main thread. */
    private fun aggregate(input: RecomputeInputs): RecomputePatch {
        val state = input.state
        val today = input.today
        val sessions = input.sessions
        val journalReflections = input.journalReflections
        val activitySessions = input.activitySessions
        val dailyGoal = input.dailyGoal
        val dailyMood = input.dailyMood

        fun sessionsIn(span: DateSpan): List<CompletedFocusSession> =
            sessions.filter { it.completedEpochDay in span.start..span.end }

        fun minutesIn(span: DateSpan): Int =
            sessionsIn(span).sumOf { it.minutes }

        fun distinctDays(sessionsInRange: List<CompletedFocusSession>): Int =
            sessionsInRange.map { it.completedEpochDay }.distinct().size

        fun goalDays(sessionsInRange: List<CompletedFocusSession>, span: DateSpan): Int {
            if (dailyGoal <= 0) return 0
            val perDay = sessionsInRange.groupingBy { it.completedEpochDay }.eachCount()
            return (span.start..span.end).count { day -> (perDay[day] ?: 0) >= dailyGoal }
        }

        fun bestFocusWindow(sessionsInRange: List<CompletedFocusSession>): Pair<Int, Int>? {
            if (sessionsInRange.isEmpty()) return null
            val hours = sessionsInRange.groupBy { session ->
                dayProvider.localHourOfDay(session.startedAtEpochMillis)
            }
            val best = hours.maxByOrNull { (_, sessions) -> sessions.sumOf { it.minutes } }
                ?: return null
            val start = best.key
            return start to (start + 3).coerceAtMost(24)
        }

        fun overviewChart(resolved: ResolvedRange): List<ChartPoint> {
            val display = resolved.display
            return if (display.days <= 7) {
                (0 until display.days).map { offset ->
                    val day = display.start + offset
                    ChartPoint(
                        label = ChartLabel.Weekday(ProgressDates.dayOfWeekMondayZero(day)),
                        minutes = minutesIn(DateSpan(day, day)),
                        sessions = sessionsIn(DateSpan(day, day)).size,
                    )
                }
            } else {
                val weeks = ((display.days + 6) / 7).coerceAtLeast(1)
                (0 until weeks).map { index ->
                    val start = display.start + index * 7
                    val end = (start + 6).coerceAtMost(display.end)
                    ChartPoint(
                        label = ChartLabel.Week(index + 1),
                        minutes = minutesIn(DateSpan(start, end)),
                        sessions = sessionsIn(DateSpan(start, end)).size,
                    )
                }
            }
        }

        fun focusChart(span: DateSpan, mode: FocusChartMode): List<ChartPoint> =
            focusChartBuckets(span, mode).map { bucket ->
                ChartPoint(
                    label = when (mode) {
                        FocusChartMode.DAILY ->
                            ChartLabel.Weekday(ProgressDates.dayOfWeekMondayZero(bucket.start))

                        FocusChartMode.WEEKLY -> ChartLabel.Date(bucket.start)
                        FocusChartMode.MONTHLY ->
                            ChartLabel.Month(ProgressDates.monthStart(bucket.start).month)
                    },
                    minutes = minutesIn(bucket),
                    sessions = sessionsIn(bucket).size,
                )
            }

        fun goalPeriod(range: GoalListRange, today: Long): GoalPeriod {
            val weekStart = ProgressDates.startOfWeek(today)
            val monthStart = ProgressDates.monthStart(today)
            return when (range) {
                GoalListRange.DAILY -> GoalPeriod(
                    range = range,
                    span = DateSpan(today, today),
                    days = 1,
                    sessions = sessionsIn(DateSpan(today, today)).size,
                    minutes = minutesIn(DateSpan(today, today)),
                    goalDays = goalDays(sessionsIn(DateSpan(today, today)), DateSpan(today, today)),
                )
                GoalListRange.WEEKLY -> {
                    val span = DateSpan(weekStart, weekStart + 6)
                    val data = DateSpan(weekStart, today)
                    GoalPeriod(
                        range = range,
                        span = span,
                        days = 7,
                        sessions = sessionsIn(data).size,
                        minutes = minutesIn(data),
                        goalDays = goalDays(sessionsIn(data), data),
                    )
                }
                GoalListRange.MONTHLY -> {
                    val days = ProgressDates.daysInMonth(monthStart.year, monthStart.month)
                    val span = DateSpan(ProgressDates.monthStart(monthStart), ProgressDates.monthEnd(monthStart))
                    val data = DateSpan(span.start, today)
                    GoalPeriod(
                        range = range,
                        span = span,
                        days = days,
                        sessions = sessionsIn(data).size,
                        minutes = minutesIn(data),
                        goalDays = goalDays(sessionsIn(data), data),
                    )
                }
            }
        }

        fun goalsData(
            resolved: ResolvedRange,
            rangeSessions: List<CompletedFocusSession>,
            goalDays: Int,
            currentStreak: Int,
            goalPeriod: GoalPeriod,
        ): GoalsData {
            val today = dayProvider.currentEpochDay()
            val currentWeekStart = ProgressDates.startOfWeek(today)
            val weekSessions = sessionsIn(DateSpan(currentWeekStart, today))
            val currentMonth = ProgressDates.monthStart(today)
            val monthStart = ProgressDates.monthStart(currentMonth)
            val monthSessions = sessionsIn(DateSpan(monthStart, today))
            val todaySessions = sessionsIn(DateSpan(today, today))
            val goalRangeDays = goalPeriod.days
            val goalTarget = dailyGoal * goalRangeDays
            val goalMinutesTarget = dailyGoal * ASSUMED_SESSION_MINUTES * goalRangeDays
            val streakTarget = if (goalPeriod.range == GoalListRange.MONTHLY) {
                STREAK_GOAL_MONTHLY
            } else {
                STREAK_GOAL_DAILY_WEEKLY
            }
            val items = listOf(
                GoalItemData(
                    kind = GoalItemKind.SESSIONS,
                    current = goalPeriod.sessions,
                    target = goalTarget,
                ),
                GoalItemData(
                    kind = GoalItemKind.GOAL_DAYS,
                    current = goalPeriod.goalDays,
                    target = goalRangeDays,
                ),
                GoalItemData(
                    kind = GoalItemKind.MINUTES,
                    current = goalPeriod.minutes,
                    target = goalMinutesTarget,
                ),
                GoalItemData(
                    kind = GoalItemKind.STREAK,
                    current = currentStreak,
                    target = streakTarget,
                ),
            )
            val categoryTargetSessions = (dailyGoal * resolved.data.days).coerceAtLeast(1)
            val categoryTargetMinutes = (dailyGoal * ASSUMED_SESSION_MINUTES * resolved.data.days).coerceAtLeast(1)
            val categories = listOf(
                GoalCategoryData(
                    kind = GoalCategoryKind.FOCUS,
                    current = rangeSessions.size,
                    target = categoryTargetSessions,
                    percent = percent(rangeSessions.size, categoryTargetSessions),
                ),
                GoalCategoryData(
                    kind = GoalCategoryKind.CONSISTENCY,
                    current = goalDays,
                    target = resolved.data.days,
                    percent = percent(goalDays, resolved.data.days),
                ),
                GoalCategoryData(
                    kind = GoalCategoryKind.FOCUS_TIME,
                    current = rangeSessions.sumOf { it.minutes },
                    target = categoryTargetMinutes,
                    percent = percent(rangeSessions.sumOf { it.minutes }, categoryTargetMinutes),
                ),
                GoalCategoryData(
                    kind = GoalCategoryKind.STREAK,
                    current = currentStreak,
                    target = 7,
                    percent = percent(currentStreak, 7),
                ),
            )
            // The product north star is three intentional sessions a week;
            // the daily target is optional and must not frame a 3×/week user
            // as permanently behind. Keep the monthly frame consistent with it.
            val weeklyTarget = 3
            return GoalsData(
                dailyCurrent = todaySessions.size,
                dailyTarget = dailyGoal,
                weeklyCurrent = weekSessions.size,
                weeklyTarget = weeklyTarget,
                monthlyCurrent = monthSessions.size,
                monthlyTarget = weeklyTarget * 4,
                habitDays = goalDays,
                habitRangeDays = resolved.data.days,
                listRange = goalPeriod.span,
                items = items,
                categories = categories,
                activeDays = distinctDays(rangeSessions),
                rangeDays = resolved.data.days,
            )
        }

        val resolved = resolveRange(state.dateRange, today)
        val currentSessions = sessionsIn(resolved.data)
        val previousSessions = sessionsIn(resolved.previous)
        val completedDays = sessions.mapTo(hashSetOf()) { it.completedEpochDay }
        val stats = FocusStatsCalculator.calculate(sessions, today)

        val currentDays = distinctDays(currentSessions)
        val previousDays = distinctDays(previousSessions)
        val currentGoalDays = goalDays(currentSessions, resolved.data)
        val previousGoalDays = goalDays(previousSessions, resolved.previous)
        val totalSessions = sessions.size
        val totalMinutes = sessions.sumOf { it.minutes }
        val currentMinutes = currentSessions.sumOf { it.minutes }
        val previousMinutes = previousSessions.sumOf { it.minutes }
        val currentStreak = stats.streakDays
        val previousStreak = streakEndingAt(completedDays, resolved.previous.end)
        val longestStreak = longestStreak(completedDays)
        val garden = gardenProgressFor(totalSessions)
        val treeLevel = garden.level
        val bestFocus = bestFocusWindow(currentSessions)
        val calendar = buildCalendar(state.calendarMonth, completedDays, today)
        // Stone Garden aggregates for the visible month, from the sessions
        // and journal reflections already loaded above. Only today's mood
        // is carried in state, so only today's stone can show one.
        val sessionsByDay = sessions.groupBy { it.completedEpochDay }
        val reflectionsBySession = journalReflections.associateBy { it.sessionId }
        val daySummaries = calendar.days.associate { cell ->
            val daySessions = sessionsByDay[cell.epochDay].orEmpty()
            cell.epochDay to stoneSummary(
                day = cell.epochDay,
                sessions = daySessions,
                mood = if (cell.epochDay == today) dailyMood else null,
                reflections = daySessions.mapNotNull { reflectionsBySession[it.id] },
            )
        }
        val milestoneStoneDays = stageUpDays(sessions) + streakMilestoneDays(
            completedDays,
            milestoneData().map { it.first }.toSet(),
        )
        val goalPeriod = goalPeriod(state.goalListRange, today)
        val weekStart = ProgressDates.startOfWeek(today)
        val weekSpan = DateSpan(weekStart, weekStart + 6)
        val weekSessions = sessionsIn(weekSpan)
        val previousWeekStart = weekStart - 7
        val previousWeekSessions = sessionsIn(DateSpan(previousWeekStart, previousWeekStart + 6))
        val weeklyReflection = weeklyReflectionFor(weekSessions, previousWeekSessions)
        val weekBestWindow = bestFocusWindow(weekSessions)
        val weeklyReport = if (weekSessions.isEmpty()) {
            null
        } else {
            WeeklyTideReport(
                focusMinutes = weekSessions.sumOf { it.minutes },
                sessions = weekSessions.size,
                bestStartHour = weekBestWindow?.first,
                bestEndHour = weekBestWindow?.second,
                topActivityId = topActivityId(activitySessions, weekSpan),
                streakDays = currentStreak,
                reefLevel = treeLevel,
                reefStage = treeStage(treeLevel),
            )
        }

        return RecomputePatch(
            range = resolved.display,
            currentMonth = ProgressDates.monthStart(today),
            dailyGoalSessions = dailyGoal,
            overview = OverviewData(
                focusSessions = currentSessions.size,
                focusMinutes = currentMinutes,
                currentStreak = currentStreak,
                goalDays = currentGoalDays,
                sessionsChange = percentChange(currentSessions.size, previousSessions.size),
                timeChange = percentChange(currentMinutes, previousMinutes),
                streakChange = MetricChange(deltaDays = currentStreak - previousStreak),
                goalDaysChange = MetricChange(deltaDays = currentGoalDays - previousGoalDays),
                treeLevel = treeLevel,
                treeStage = treeStage(treeLevel),
                treeSessions = garden.sessions,
                treeTargetSessions = SESSIONS_PER_TREE_LEVEL,
                chart = overviewChart(resolved),
                chartRange = resolved.display,
                bestFocusStartHour = bestFocus?.first,
                bestFocusEndHour = bestFocus?.second,
                activeDays = currentDays,
                rangeDays = resolved.data.days,
                dailyMood = dailyMood,
                weeklyReport = weeklyReport,
                weeklyReflection = weeklyReflection,
            ),
            focus = FocusData(
                totalMinutes = currentMinutes,
                sessions = currentSessions.size,
                averageSessionMinutes = if (currentSessions.isEmpty()) 0 else currentMinutes / currentSessions.size,
                dailyAverageMinutes = if (resolved.data.days == 0) 0 else currentMinutes / resolved.data.days,
                minutesChange = percentChange(currentMinutes, previousMinutes),
                sessionsChange = percentChange(currentSessions.size, previousSessions.size),
                averageChange = percentChange(
                    if (currentSessions.isEmpty()) 0 else currentMinutes / currentSessions.size,
                    if (previousSessions.isEmpty()) 0 else previousMinutes / previousSessions.size,
                ),
                dailyAverageChange = percentChange(
                    if (resolved.data.days == 0) 0 else currentMinutes / resolved.data.days,
                    if (resolved.previous.days == 0) 0 else previousMinutes / resolved.previous.days,
                ),
                chart = focusChart(resolved.data, state.focusChartMode),
                chartRange = resolved.data,
                breakdown = breakdown(currentSessions),
                bestFocusStartHour = bestFocus?.first,
                bestFocusEndHour = bestFocus?.second,
                longestSessionMinutes = currentSessions.maxOfOrNull { it.minutes } ?: 0,
                activeDays = currentDays,
            ),
            streak = StreakData(
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                consistencyPercent = percent(currentDays, resolved.data.days),
                totalStreaks = totalStreaks(completedDays),
                currentStreakChange = MetricChange(deltaDays = currentStreak - previousStreak),
                consistencyChange = percentChange(
                    percent(currentDays, resolved.data.days),
                    percent(previousDays, resolved.previous.days),
                ),
                bestDayMondayIndex = bestDay(currentSessions),
                bestDayMinutes = bestDayMinutes(currentSessions),
                mostCommonStartHour = bestFocus?.first,
                mostCommonEndHour = bestFocus?.second,
                activeDays = currentDays,
                rangeDays = resolved.data.days,
                calendar = calendar,
                milestones = milestones(longestStreak),
                daySummaries = daySummaries,
                milestoneStoneDays = milestoneStoneDays,
            ),
            goals = goalsData(resolved, currentSessions, currentGoalDays, currentStreak, goalPeriod),
            loaded = input.sessionsLoaded && input.preferencesLoaded,
            error = false,
        )
    }

    private fun resolveRange(range: ProgressDateRange, today: Long): ResolvedRange {
        val weekStart = ProgressDates.startOfWeek(today)
        val thisMonth = ProgressDates.monthStart(today)
        val lastMonth = ProgressDates.shiftMonth(thisMonth, -1)
        val previousMonth = ProgressDates.shiftMonth(thisMonth, -2)
        return when (range) {
            ProgressDateRange.THIS_WEEK -> ResolvedRange(
                display = DateSpan(weekStart, weekStart + 6),
                data = DateSpan(weekStart, today),
                previous = DateSpan(weekStart - 7, today - 7),
            )
            ProgressDateRange.LAST_WEEK -> ResolvedRange(
                display = DateSpan(weekStart - 7, weekStart - 1),
                data = DateSpan(weekStart - 7, weekStart - 1),
                previous = DateSpan(weekStart - 14, weekStart - 8),
            )
            ProgressDateRange.THIS_MONTH -> {
                val start = ProgressDates.monthStart(thisMonth)
                val previousStart = ProgressDates.monthStart(lastMonth)
                val elapsed = (today - start).coerceAtLeast(0)
                val previousEnd = (previousStart + elapsed)
                    .coerceAtMost(ProgressDates.monthEnd(lastMonth))
                ResolvedRange(
                    display = DateSpan(start, ProgressDates.monthEnd(thisMonth)),
                    data = DateSpan(start, today),
                    previous = DateSpan(previousStart, previousEnd),
                )
            }
            ProgressDateRange.LAST_MONTH -> ResolvedRange(
                display = DateSpan(
                    ProgressDates.monthStart(lastMonth),
                    ProgressDates.monthEnd(lastMonth),
                ),
                data = DateSpan(
                    ProgressDates.monthStart(lastMonth),
                    ProgressDates.monthEnd(lastMonth),
                ),
                previous = DateSpan(
                    ProgressDates.monthStart(previousMonth),
                    ProgressDates.monthEnd(previousMonth),
                ),
            )
        }
    }

    private fun breakdown(sessionsInRange: List<CompletedFocusSession>): List<FocusBreakdownSlice> {
        if (sessionsInRange.isEmpty()) return emptyList()
        val total = sessionsInRange.sumOf { it.minutes }
        if (total <= 0) return emptyList()
        val bands = listOf(
            FocusBand.SHORT to sessionsInRange.filter { it.minutes <= 15 }.sumOf { it.minutes },
            FocusBand.STEADY to sessionsInRange.filter { it.minutes in 16..30 }.sumOf { it.minutes },
            FocusBand.DEEP to sessionsInRange.filter { it.minutes > 30 }.sumOf { it.minutes },
        )
        return bands.map { (band, minutes) ->
            FocusBreakdownSlice(
                band = band,
                minutes = minutes,
                percent = percent(minutes, total),
            )
        }
    }

    private fun buildCalendar(
        month: YearMonth,
        completedDays: Set<Long>,
        today: Long,
    ): CalendarData {
        val start = ProgressDates.monthStart(month)
        val days = ProgressDates.daysInMonth(month.year, month.month)
        val cells = (0 until days).map { offset ->
            val day = start + offset
            CalendarDayData(
                epochDay = day,
                day = offset + 1,
                focused = day in completedDays,
                isToday = day == today,
                future = day > today,
            )
        }
        return CalendarData(
            year = month.year,
            month = month.month,
            leadingEmpty = ProgressDates.dayOfWeekMondayZero(start),
            days = cells,
            activeDays = cells.count { it.focused },
        )
    }

    private fun milestoneData(): List<Pair<Int, StreakMilestone>> = listOf(
        3 to StreakMilestone.GETTING_STARTED,
        7 to StreakMilestone.ON_A_ROLL,
        14 to StreakMilestone.BUILDING_MOMENTUM,
        30 to StreakMilestone.MINDFUL_MASTER,
        60 to StreakMilestone.FOCUS_LEGEND,
    )

    private fun milestones(longestStreak: Int): List<StreakMilestoneData> =
        milestoneData().map { (days, milestone) ->
            StreakMilestoneData(
                days = days,
                milestone = milestone,
                unlocked = longestStreak >= days,
            )
        }

    private fun bestDay(sessionsInRange: List<CompletedFocusSession>): Int? {
        if (sessionsInRange.isEmpty()) return null
        return sessionsInRange
            .groupBy { ProgressDates.dayOfWeekMondayZero(it.completedEpochDay) }
            .maxByOrNull { (_, sessions) -> sessions.sumOf { it.minutes } }
            ?.key
    }

    private fun bestDayMinutes(sessionsInRange: List<CompletedFocusSession>): Int {
        val day = bestDay(sessionsInRange) ?: return 0
        return sessionsInRange
            .filter { ProgressDates.dayOfWeekMondayZero(it.completedEpochDay) == day }
            .sumOf { it.minutes }
    }

    private fun streakEndingAt(completedDays: Set<Long>, end: Long): Int {
        var cursor = if (end in completedDays) end else end - 1
        var streak = 0
        while (cursor in completedDays) {
            streak += 1
            cursor -= 1
        }
        return streak
    }

    private fun longestStreak(completedDays: Set<Long>): Int {
        val days = completedDays.sorted()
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

    private fun totalStreaks(completedDays: Set<Long>): Int {
        val days = completedDays.sorted()
        var total = 0
        var previous: Long? = null
        days.forEach { day ->
            if (previous == null || day != previous + 1) total += 1
            previous = day
        }
        return total
    }

    private fun percentChange(current: Int, previous: Int): MetricChange {
        if (previous <= 0) return MetricChange()
        val percent = ((current - previous).toDouble() / previous * 100).roundToInt()
        return MetricChange(percent = percent)
    }

    private fun percent(value: Int, total: Int): Int {
        if (total <= 0) return 0
        return (value.toFloat() / total * 100).roundToInt().coerceIn(0, 100)
    }

    private fun treeStage(level: Int): ProgressTreeStage = when {
        level <= 1 -> ProgressTreeStage.SEEDLING
        level == 2 -> ProgressTreeStage.GROWING
        level == 3 -> ProgressTreeStage.FLOURISHING
        level == 4 -> ProgressTreeStage.BLOOMING
        else -> ProgressTreeStage.ROOTED
    }

    private val CompletedFocusSession.minutes: Int
        get() = (durationMillis / 60_000L).toInt()

    /** Immutable inputs captured on main before aggregation moves off main. */
    private data class RecomputeInputs(
        val state: ProgressUiState,
        val today: Long,
        val sessions: List<CompletedFocusSession>,
        val journalReflections: List<FocusReflection>,
        val activitySessions: List<CompletedActivitySession>,
        val dailyGoal: Int,
        val dailyMood: DailyMood?,
        val sessionsLoaded: Boolean,
        val preferencesLoaded: Boolean,
    )

    /** The computed state patch emitted back on main in a single update. */
    private data class RecomputePatch(
        val range: DateSpan,
        val currentMonth: YearMonth,
        val dailyGoalSessions: Int,
        val overview: OverviewData,
        val focus: FocusData,
        val streak: StreakData,
        val goals: GoalsData,
        val loaded: Boolean,
        val error: Boolean,
    )

    private data class GoalPeriod(
        val range: GoalListRange,
        val span: DateSpan,
        val days: Int,
        val sessions: Int,
        val minutes: Int,
        val goalDays: Int,
    )
}

/**
 * Tide Garden level and in-level session count. A level completes at 20
 * sessions and remains on screen at 20/20 until the next session starts, so
 * the final Turtle stage can actually be unlocked and celebrated.
 */
internal data class GardenProgress(val level: Int, val sessions: Int)

internal fun gardenProgressFor(totalSessions: Int): GardenProgress {
    val completedLevels = totalSessions / SESSIONS_PER_TREE_LEVEL
    val remainder = totalSessions % SESSIONS_PER_TREE_LEVEL
    return if (totalSessions > 0 && remainder == 0) {
        GardenProgress(level = completedLevels, sessions = SESSIONS_PER_TREE_LEVEL)
    } else {
        GardenProgress(level = completedLevels + 1, sessions = remainder)
    }
}

/**
 * Buckets the selected date range for the Field Notes focus chart. Buckets
 * tile the span exactly — clipped at its edges — so the chart never shows
 * days outside the range chosen in the page selector (HF-130-4).
 */
internal fun focusChartBuckets(span: DateSpan, mode: FocusChartMode): List<DateSpan> = when (mode) {
    FocusChartMode.DAILY -> (span.start..span.end).map { DateSpan(it, it) }
    FocusChartMode.WEEKLY -> buildList {
        var cursor = span.start
        while (cursor <= span.end) {
            val weekStart = ProgressDates.startOfWeek(cursor)
            val end = minOf(weekStart + 6, span.end)
            add(DateSpan(maxOf(weekStart, span.start), end))
            cursor = end + 1
        }
    }

    FocusChartMode.MONTHLY -> buildList {
        var cursor = span.start
        while (cursor <= span.end) {
            val month = ProgressDates.monthStart(cursor)
            val monthEnd = ProgressDates.monthEnd(month)
            val end = minOf(monthEnd, span.end)
            add(DateSpan(maxOf(ProgressDates.monthStart(month), span.start), end))
            cursor = end + 1
        }
    }
}
