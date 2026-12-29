package com.littlebridge.nudgey.feature.progress

import androidx.compose.runtime.Immutable

import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.domain.profile.DailyMood

internal enum class ProgressTab {
    OVERVIEW,
    FOCUS_TIME,
    STREAK,
    GOALS,
}

internal enum class ProgressDateRange {
    THIS_WEEK,
    LAST_WEEK,
    THIS_MONTH,
    LAST_MONTH,
}

internal enum class OverviewChartMode {
    TIME,
    SESSIONS,
}

internal enum class FocusChartMode {
    DAILY,
    WEEKLY,
    MONTHLY,
}

internal enum class GoalListRange {
    DAILY,
    WEEKLY,
    MONTHLY,
}

internal enum class ProgressTreeStage {
    SEEDLING,
    GROWING,
    FLOURISHING,
    BLOOMING,
    ROOTED,
}

internal enum class ProgressTrend {
    UP,
    DOWN,
    FLAT,
}

internal sealed interface ChartLabel {
    data class Weekday(val mondayIndex: Int) : ChartLabel
    data class Date(val epochDay: Long) : ChartLabel
    data class Month(val month: Int) : ChartLabel
    data class Week(val index: Int) : ChartLabel
}

@Immutable
internal data class ChartPoint(
    val label: ChartLabel,
    val minutes: Int,
    val sessions: Int,
)

@Immutable
internal data class MetricChange(
    val percent: Int? = null,
    val deltaDays: Int? = null,
) {
    val trend: ProgressTrend
        get() {
            val value = percent ?: deltaDays ?: return ProgressTrend.FLAT
            return when {
                value > 0 -> ProgressTrend.UP
                value < 0 -> ProgressTrend.DOWN
                else -> ProgressTrend.FLAT
            }
        }
}

internal data class WeeklyTideReport(
    val focusMinutes: Int,
    val sessions: Int,
    val bestStartHour: Int?,
    val bestEndHour: Int?,
    val topActivityId: String?,
    val streakDays: Int,
    val reefLevel: Int,
    val reefStage: ProgressTreeStage,
)

@Immutable
internal data class OverviewData(
    val focusSessions: Int = 0,
    val focusMinutes: Int = 0,
    val currentStreak: Int = 0,
    val goalDays: Int = 0,
    val sessionsChange: MetricChange = MetricChange(),
    val timeChange: MetricChange = MetricChange(),
    val streakChange: MetricChange = MetricChange(),
    val goalDaysChange: MetricChange = MetricChange(),
    val treeLevel: Int = 1,
    val treeStage: ProgressTreeStage = ProgressTreeStage.SEEDLING,
    val treeSessions: Int = 0,
    val treeTargetSessions: Int = 20,
    val chart: List<ChartPoint> = emptyList(),
    val chartRange: DateSpan = DateSpan(0, 0),
    val bestFocusStartHour: Int? = null,
    val bestFocusEndHour: Int? = null,
    val activeDays: Int = 0,
    val rangeDays: Int = 0,
    val dailyMood: DailyMood? = null,
    val weeklyReport: WeeklyTideReport? = null,
    val weeklyReflection: WeeklyReflection? = null,
)

internal enum class FocusBand {
    SHORT,
    STEADY,
    DEEP,
}

internal data class FocusBreakdownSlice(
    val band: FocusBand,
    val minutes: Int,
    val percent: Int,
)

@Immutable
internal data class FocusData(
    val totalMinutes: Int = 0,
    val sessions: Int = 0,
    val averageSessionMinutes: Int = 0,
    val dailyAverageMinutes: Int = 0,
    val minutesChange: MetricChange = MetricChange(),
    val sessionsChange: MetricChange = MetricChange(),
    val averageChange: MetricChange = MetricChange(),
    val dailyAverageChange: MetricChange = MetricChange(),
    val chart: List<ChartPoint> = emptyList(),
    val chartRange: DateSpan = DateSpan(0, 0),
    val breakdown: List<FocusBreakdownSlice> = emptyList(),
    val bestFocusStartHour: Int? = null,
    val bestFocusEndHour: Int? = null,
    val longestSessionMinutes: Int = 0,
    val activeDays: Int = 0,
)

internal enum class StreakMilestone {
    GETTING_STARTED,
    ON_A_ROLL,
    BUILDING_MOMENTUM,
    MINDFUL_MASTER,
    FOCUS_LEGEND,
}

internal data class StreakMilestoneData(
    val days: Int,
    val milestone: StreakMilestone,
    val unlocked: Boolean,
)

internal data class CalendarDayData(
    val epochDay: Long,
    val day: Int,
    val focused: Boolean,
    val isToday: Boolean,
    val future: Boolean,
)

@Immutable
internal data class CalendarData(
    val year: Int = 0,
    val month: Int = 0,
    val leadingEmpty: Int = 0,
    val days: List<CalendarDayData> = emptyList(),
    val activeDays: Int = 0,
)

@Immutable
internal data class StreakData(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val consistencyPercent: Int = 0,
    val totalStreaks: Int = 0,
    val currentStreakChange: MetricChange = MetricChange(),
    val consistencyChange: MetricChange = MetricChange(),
    val bestDayMondayIndex: Int? = null,
    val bestDayMinutes: Int = 0,
    val mostCommonStartHour: Int? = null,
    val mostCommonEndHour: Int? = null,
    val activeDays: Int = 0,
    val rangeDays: Int = 0,
    val calendar: CalendarData = CalendarData(),
    val milestones: List<StreakMilestoneData> = emptyList(),
    /** Per-day aggregates for the Stone Garden, keyed by epoch day. */
    val daySummaries: Map<Long, StoneDaySummary> = emptyMap(),
    /** Days whose stone blooms: ecosystem stage-ups and streak milestones. */
    val milestoneStoneDays: Set<Long> = emptySet(),
)

internal enum class GoalItemKind {
    SESSIONS,
    GOAL_DAYS,
    MINUTES,
    STREAK,
}

@Immutable
internal data class GoalItemData(
    val kind: GoalItemKind,
    val current: Int,
    val target: Int,
)

internal enum class GoalCategoryKind {
    FOCUS,
    CONSISTENCY,
    FOCUS_TIME,
    STREAK,
}

@Immutable
internal data class GoalCategoryData(
    val kind: GoalCategoryKind,
    val current: Int,
    val target: Int,
    val percent: Int,
)

@Immutable
internal data class GoalsData(
    val dailyCurrent: Int = 0,
    val dailyTarget: Int = 1,
    val weeklyCurrent: Int = 0,
    val weeklyTarget: Int = 3,
    val monthlyCurrent: Int = 0,
    val monthlyTarget: Int = 12,
    val habitDays: Int = 0,
    val habitRangeDays: Int = 0,
    val listRange: DateSpan = DateSpan(0, 0),
    val items: List<GoalItemData> = emptyList(),
    val categories: List<GoalCategoryData> = emptyList(),
    val activeDays: Int = 0,
    val rangeDays: Int = 0,
)

@Immutable
internal data class ProgressUiState(
    val selectedTab: ProgressTab = ProgressTab.OVERVIEW,
    val dateRange: ProgressDateRange = ProgressDateRange.THIS_WEEK,
    val overviewChartMode: OverviewChartMode = OverviewChartMode.TIME,
    val focusChartMode: FocusChartMode = FocusChartMode.DAILY,
    val goalListRange: GoalListRange = GoalListRange.WEEKLY,
    val range: DateSpan = DateSpan(0, 0),
    val calendarMonth: YearMonth = YearMonth(1970, 1),
    val currentMonth: YearMonth = YearMonth(1970, 1),
    val dailyGoalSessions: Int = FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS,
    val overview: OverviewData = OverviewData(),
    val focus: FocusData = FocusData(),
    val streak: StreakData = StreakData(),
    val goals: GoalsData = GoalsData(),
    val loaded: Boolean = false,
    val error: Boolean = false,
    val refreshing: Boolean = false,
)

/** The activity completed most often inside a span, or null when there was none. */
internal fun topActivityId(
    sessions: List<CompletedActivitySession>,
    span: DateSpan,
): String? = sessions
    .filter { it.completedEpochDay in span.start..span.end }
    .groupingBy { it.activityId }
    .eachCount()
    .maxByOrNull { it.value }
    ?.key