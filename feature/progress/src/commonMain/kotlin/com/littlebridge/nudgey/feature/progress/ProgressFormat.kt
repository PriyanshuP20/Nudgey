package com.littlebridge.nudgey.feature.progress

import androidx.compose.runtime.Composable
import com.littlebridge.nudgey.core.designsystem.component.emberlands.PhoenixStage
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun progressRangeLabel(range: ProgressDateRange): String = when (range) {
    ProgressDateRange.THIS_WEEK -> stringResource(Res.string.progress_range_this_week)
    ProgressDateRange.LAST_WEEK -> stringResource(Res.string.progress_range_last_week)
    ProgressDateRange.THIS_MONTH -> stringResource(Res.string.progress_range_this_month)
    ProgressDateRange.LAST_MONTH -> stringResource(Res.string.progress_range_last_month)
}

@Composable
internal fun progressMonthShort(month: Int): String = when (month) {
    1 -> stringResource(Res.string.progress_month_jan)
    2 -> stringResource(Res.string.progress_month_feb)
    3 -> stringResource(Res.string.progress_month_mar)
    4 -> stringResource(Res.string.progress_month_apr)
    5 -> stringResource(Res.string.progress_month_may)
    6 -> stringResource(Res.string.progress_month_jun)
    7 -> stringResource(Res.string.progress_month_jul)
    8 -> stringResource(Res.string.progress_month_aug)
    9 -> stringResource(Res.string.progress_month_sep)
    10 -> stringResource(Res.string.progress_month_oct)
    11 -> stringResource(Res.string.progress_month_nov)
    else -> stringResource(Res.string.progress_month_dec)
}

@Composable
internal fun progressWeekdayShort(mondayIndex: Int): String = when (mondayIndex.mod(7)) {
    0 -> stringResource(Res.string.progress_weekday_mon)
    1 -> stringResource(Res.string.progress_weekday_tue)
    2 -> stringResource(Res.string.progress_weekday_wed)
    3 -> stringResource(Res.string.progress_weekday_thu)
    4 -> stringResource(Res.string.progress_weekday_fri)
    5 -> stringResource(Res.string.progress_weekday_sat)
    else -> stringResource(Res.string.progress_weekday_sun)
}

@Composable
internal fun progressWeekdayFull(mondayIndex: Int): String = when (mondayIndex.mod(7)) {
    0 -> stringResource(Res.string.progress_weekday_full_monday)
    1 -> stringResource(Res.string.progress_weekday_full_tuesday)
    2 -> stringResource(Res.string.progress_weekday_full_wednesday)
    3 -> stringResource(Res.string.progress_weekday_full_thursday)
    4 -> stringResource(Res.string.progress_weekday_full_friday)
    5 -> stringResource(Res.string.progress_weekday_full_saturday)
    else -> stringResource(Res.string.progress_weekday_full_sunday)
}

@Composable
internal fun progressDateShort(epochDay: Long): String {
    val date = ProgressDates.civilFromEpochDay(epochDay)
    return stringResource(
        Res.string.progress_month_day,
        progressMonthShort(date.month),
        date.day,
    )
}

@Composable
internal fun progressDateSpan(span: DateSpan): String = stringResource(
    Res.string.progress_date_range,
    progressDateShort(span.start),
    progressDateShort(span.end),
)

@Composable
internal fun progressMonthYear(year: Int, month: Int): String = stringResource(
    Res.string.progress_month_year,
    progressMonthShort(month),
    year,
)

@Composable
internal fun progressChartLabel(label: ChartLabel): String = when (label) {
    is ChartLabel.Weekday -> progressWeekdayShort(label.mondayIndex)
    is ChartLabel.Date -> progressDateShort(label.epochDay)
    is ChartLabel.Month -> progressMonthShort(label.month)
    is ChartLabel.Week -> stringResource(Res.string.progress_chart_week, label.index)
}

@Composable
internal fun progressDuration(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    return when {
        safe >= 60 -> {
            val hours = safe / 60
            val remaining = safe % 60
            if (remaining == 0) {
                stringResource(Res.string.progress_duration_hours, hours)
            } else {
                stringResource(Res.string.progress_duration_hours_minutes, hours, remaining)
            }
        }
        else -> stringResource(Res.string.progress_duration_minutes, safe)
    }
}

@Composable
internal fun progressDayCount(days: Int): String = pluralStringResource(
    Res.plurals.progress_days,
    days,
    days,
)

@Composable
internal fun progressStreakGrowing(days: Int): String = if (days == 1) {
    stringResource(Res.string.progress_streak_days_one)
} else {
    stringResource(Res.string.progress_streak_days_other, days)
}

@Composable
internal fun progressHour(hour: Int): String {
    val normalized = ((hour % 24) + 24) % 24
    val display = when {
        normalized == 0 -> 12
        normalized > 12 -> normalized - 12
        else -> normalized
    }
    return if (normalized < 12) {
        stringResource(Res.string.progress_time_am, display)
    } else {
        stringResource(Res.string.progress_time_pm, display)
    }
}

@Composable
internal fun progressTimeRange(startHour: Int?, endHour: Int?): String? {
    if (startHour == null || endHour == null) return null
    return stringResource(
        Res.string.progress_time_range,
        progressHour(startHour),
        progressHour(endHour),
    )
}

@Composable
internal fun progressPercent(value: Int): String =
    stringResource(Res.string.progress_goal_percent, value)

@Composable
internal fun progressFraction(current: Int, target: Int): String =
    stringResource(Res.string.progress_goal_fraction, current, target)

/** What the streak-insights active-days tile shows for its value. */
internal enum class ActiveDaysTileValue {
    /** Intense mode: the numeric active/range fraction, unchanged. */
    FRACTION,

    /** Calm mode with activity: an affirmative non-numeric value. */
    CALM_PRESENT,

    /** Calm mode without activity: the empty ("Not yet") value. */
    EMPTY,
}

/**
 * Pure active-days tile decision. Intense mode always shows the fraction;
 * in Calm mode the tile is affirmative only when there were active days,
 * so "Not yet" is shown solely when [activeDays] is zero.
 */
internal fun activeDaysTileValue(
    showStreakNumbers: Boolean,
    activeDays: Int,
): ActiveDaysTileValue = when {
    showStreakNumbers -> ActiveDaysTileValue.FRACTION
    activeDays > 0 -> ActiveDaysTileValue.CALM_PRESENT
    else -> ActiveDaysTileValue.EMPTY
}

@Composable
internal fun progressChangeText(change: MetricChange): String? {
    val percent = change.percent
    if (percent != null) {
        return when {
            percent > 0 -> stringResource(Res.string.progress_change_up, percent)
            percent < 0 -> stringResource(Res.string.progress_change_down, -percent)
            else -> stringResource(Res.string.progress_change_flat)
        }
    }
    val days = change.deltaDays ?: return null
    return when {
        days > 0 -> stringResource(Res.string.progress_change_days_up, days)
        days < 0 -> stringResource(Res.string.progress_change_days_down, -days)
        else -> stringResource(Res.string.progress_change_days_flat)
    }
}

@Composable
internal fun progressTabLabel(tab: ProgressTab): String = when (tab) {
    ProgressTab.OVERVIEW -> stringResource(Res.string.progress_tab_overview)
    ProgressTab.FOCUS_TIME -> stringResource(Res.string.progress_tab_focus_time)
    ProgressTab.STREAK -> stringResource(Res.string.progress_tab_streak)
    ProgressTab.GOALS -> stringResource(Res.string.progress_tab_goals)
}

@Composable
internal fun progressGoalTitle(item: GoalItemData): String = when (item.kind) {
    GoalItemKind.SESSIONS -> stringResource(Res.string.progress_goal_item_sessions_title, item.target)
    GoalItemKind.GOAL_DAYS -> stringResource(Res.string.progress_goal_item_days_title, item.target)
    GoalItemKind.MINUTES -> stringResource(Res.string.progress_goal_item_minutes_title, progressDuration(item.target))
    GoalItemKind.STREAK -> stringResource(Res.string.progress_goal_item_streak_title, item.target)
}

@Composable
internal fun progressGoalDescription(item: GoalItemData): String = when (item.kind) {
    GoalItemKind.SESSIONS -> stringResource(Res.string.progress_goal_item_sessions_desc)
    GoalItemKind.GOAL_DAYS -> stringResource(Res.string.progress_goal_item_days_desc)
    GoalItemKind.MINUTES -> stringResource(Res.string.progress_goal_item_minutes_desc)
    GoalItemKind.STREAK -> stringResource(Res.string.progress_goal_item_streak_desc)
}

@Composable
internal fun progressGoalValue(item: GoalItemData): String = when (item.kind) {
    GoalItemKind.MINUTES -> progressDuration(item.current)
    else -> item.current.toString()
}

@Composable
internal fun progressGoalTarget(item: GoalItemData): String = when (item.kind) {
    GoalItemKind.MINUTES -> progressDuration(item.target)
    else -> item.target.toString()
}

@Composable
internal fun progressGoalProgress(item: GoalItemData): String = when (item.kind) {
    GoalItemKind.MINUTES -> "${progressDuration(item.current)} / ${progressDuration(item.target)}"
    else -> progressFraction(item.current, item.target)
}

@Composable
internal fun progressMilestoneName(milestone: StreakMilestone): String = when (milestone) {
    StreakMilestone.GETTING_STARTED -> stringResource(Res.string.progress_milestone_getting_started)
    StreakMilestone.ON_A_ROLL -> stringResource(Res.string.progress_milestone_on_a_roll)
    StreakMilestone.BUILDING_MOMENTUM -> stringResource(Res.string.progress_milestone_building_momentum)
    StreakMilestone.MINDFUL_MASTER -> stringResource(Res.string.progress_milestone_mindful_master)
    StreakMilestone.FOCUS_LEGEND -> stringResource(Res.string.progress_milestone_focus_legend)
}

@Composable
internal fun progressTreeStageLabel(stage: ProgressTreeStage): String =
    stringResource(progressTreeStageLabelRes(nudgeyTheme().id, stage))

/** Fire's real phoenix stage name, derived from the same tree stage. */
@Composable
internal fun progressPhoenixStageLabel(stage: PhoenixStage): String =
    stringResource(progressPhoenixStageLabelRes(stage))

/**
 * Pure stage-to-resource mapping for the Emberlands phoenix. The phoenix does
 * not invent progression: it is the existing tree stage rendered as a creature.
 */
internal fun progressPhoenixStageLabelRes(stage: PhoenixStage): StringResource = when (stage) {
    PhoenixStage.EGG -> Res.string.emberlands_phoenix_egg
    PhoenixStage.HATCHLING -> Res.string.emberlands_phoenix_hatchling
    PhoenixStage.YOUNG -> Res.string.emberlands_phoenix_young
    PhoenixStage.GROWING -> Res.string.emberlands_phoenix_growing
    PhoenixStage.EVOLVED -> Res.string.emberlands_phoenix_evolved
}

/**
 * Pure theme-to-resource mapping for the tree-stage chip. Kept out of
 * composition so the identity contract (Forest/Ocean/Fire/neutral) can be
 * unit-tested without a resource environment.
 */
internal fun progressTreeStageLabelRes(
    themeId: ThemeId,
    stage: ProgressTreeStage,
): StringResource = when {
    themeId.isOcean -> when (stage) {
        ProgressTreeStage.SEEDLING -> Res.string.progress_garden_stage_coral
        ProgressTreeStage.GROWING -> Res.string.progress_garden_stage_jellyfish
        ProgressTreeStage.FLOURISHING -> Res.string.progress_garden_stage_manta
        ProgressTreeStage.BLOOMING -> Res.string.progress_garden_stage_turtle
        ProgressTreeStage.ROOTED -> Res.string.progress_garden_stage_reef_rooted
    }
    themeId.isFire -> when (stage) {
        ProgressTreeStage.SEEDLING -> Res.string.progress_ember_stage_spark
        ProgressTreeStage.GROWING -> Res.string.progress_ember_stage_flame
        ProgressTreeStage.FLOURISHING -> Res.string.progress_ember_stage_blaze
        ProgressTreeStage.BLOOMING, ProgressTreeStage.ROOTED ->
            Res.string.progress_ember_stage_everlasting
    }
    themeId.isNeutral -> when (stage) {
        ProgressTreeStage.SEEDLING -> Res.string.progress_light_stage_starter
        ProgressTreeStage.GROWING -> Res.string.progress_light_stage_building
        ProgressTreeStage.FLOURISHING -> Res.string.progress_light_stage_steady
        ProgressTreeStage.BLOOMING -> Res.string.progress_light_stage_focused
        ProgressTreeStage.ROOTED -> Res.string.progress_light_stage_consistent
    }
    else -> when (stage) {
        ProgressTreeStage.SEEDLING -> Res.string.progress_tree_stage_seedling
        ProgressTreeStage.GROWING -> Res.string.progress_tree_stage_growing
        ProgressTreeStage.FLOURISHING -> Res.string.progress_tree_stage_flourishing
        ProgressTreeStage.BLOOMING -> Res.string.progress_tree_stage_blooming
        ProgressTreeStage.ROOTED -> Res.string.progress_tree_stage_rooted
    }
}

/**
 * Text twin for a growth moment, e.g. "Seedling → Growing · 2 of 3 sessions".
 * [previousStageOrdinal] is the true predecessor (the last celebrated
 * stage), so a multi-stage jump announces its real span; with no true
 * predecessor — including the first stage — it announces the current
 * label alone. Session counts follow the weekly frame:
 * [sessionsThisWeek] is clamped into 0..[weeklyTarget].
 */
@Composable
internal fun growthAnnouncement(
    stageOrdinal: Int,
    previousStageOrdinal: Int? = null,
    sessionsThisWeek: Int,
    weeklyTarget: Int,
): String {
    val verb = growthAnnouncementVerb(stageOrdinal)
    val current = ProgressTreeStage.entries[verb.stageOrdinal]
    val previous = growthAnnouncementPreviousStageOrdinal(
        previousStageOrdinal,
        verb.stageOrdinal,
    )?.let { ProgressTreeStage.entries[it] }
    val transition = if (previous == null) {
        progressTreeStageLabel(current)
    } else {
        "${progressTreeStageLabel(previous)} → ${progressTreeStageLabel(current)}"
    }
    val target = weeklyTarget.coerceAtLeast(0)
    val sessions = sessionsThisWeek.coerceIn(0, target)
    return stringResource(Res.string.progress_growth_announcement, transition, sessions, target)
}

@Composable
internal fun progressGoalCategoryLabel(kind: GoalCategoryKind): String = when (kind) {
    GoalCategoryKind.FOCUS -> stringResource(Res.string.progress_category_focus)
    GoalCategoryKind.CONSISTENCY -> stringResource(Res.string.progress_category_consistency)
    GoalCategoryKind.FOCUS_TIME -> stringResource(Res.string.progress_category_focus_time)
    GoalCategoryKind.STREAK -> stringResource(Res.string.progress_category_streak)
}

@Composable
internal fun progressGoalListTitle(range: GoalListRange): String = when (range) {
    GoalListRange.DAILY -> stringResource(Res.string.progress_goals_daily)
    GoalListRange.WEEKLY -> stringResource(Res.string.progress_goals_weekly)
    GoalListRange.MONTHLY -> stringResource(Res.string.progress_goals_monthly)
}
