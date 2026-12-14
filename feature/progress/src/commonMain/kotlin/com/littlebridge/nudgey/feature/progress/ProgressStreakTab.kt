package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.intensityShowsStreakNumbers
import com.littlebridge.nudgey.core.designsystem.rememberIntensityMode
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
internal fun ProgressStreakTab(
    state: ProgressUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onInfo: (String, String) -> Unit,
    onMilestones: () -> Unit,
    onStartFocus: () -> Unit,
    onCurrentMonth: () -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
) {
    val streak = state.streak
    val showStreakNumbers = intensityShowsStreakNumbers(rememberIntensityMode())
    val palette = nudgeyTheme().palette
    val fullBestDay = streak.bestDayMondayIndex?.let { progressWeekdayFull(it) }
    val commonTime = progressTimeRange(streak.mostCommonStartHour, streak.mostCommonEndHour)
    val emptyValue = stringResource(Res.string.progress_empty_value)
    val bestDayTitle = stringResource(Res.string.progress_best_day)
    val bestDayBody = if (fullBestDay != null) {
        stringResource(Res.string.progress_best_day_desc)
    } else {
        stringResource(Res.string.progress_empty_best_day)
    }
    val commonTimeTitle = stringResource(Res.string.progress_common_time)
    val commonTimeBody = if (commonTime != null) {
        stringResource(Res.string.progress_common_time_desc)
    } else {
        stringResource(Res.string.progress_empty_common_time)
    }
    val activeDaysTitle = stringResource(Res.string.progress_active_days)
    val activeDaysBody = if (streak.activeDays > 0 && streak.rangeDays > 0) {
        stringResource(
            Res.string.progress_active_days_desc,
            streak.activeDays,
            streak.rangeDays,
        )
    } else {
        stringResource(Res.string.progress_empty_active_days)
    }
    val streakInsightsTitle = stringResource(Res.string.progress_streak_insights)
    val streakInsightsBody = listOfNotNull(
        fullBestDay?.let { "$bestDayTitle: $it" },
        commonTime?.let { "$commonTimeTitle: $it" },
        activeDaysBody,
    ).joinToString("\n")
    val metrics = listOf(
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_current_streak),
            value = progressDayCount(streak.currentStreak),
            icon = Icons.Outlined.LocalFireDepartment,
            tint = nudgeySemanticColors().coral,
            container = palette.danger.copy(alpha = 0.16f),
            change = streak.currentStreakChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_longest_streak),
            value = progressDayCount(streak.longestStreak),
            icon = Icons.Outlined.WorkspacePremium,
            tint = nudgeySemanticColors().gold,
            container = palette.accent.copy(alpha = 0.14f),
            change = null,
            footnote = stringResource(Res.string.progress_all_time),
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_consistency),
            value = progressPercent(streak.consistencyPercent),
            icon = Icons.Outlined.CalendarMonth,
            tint = nudgeySemanticColors().lime,
            container = palette.accent.copy(alpha = 0.14f),
            change = streak.consistencyChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_total_streaks),
            value = streak.totalStreaks.toString(),
            icon = Icons.Outlined.EmojiEvents,
            tint = nudgeySemanticColors().purple,
            container = palette.accent.copy(alpha = 0.14f),
            change = null,
            footnote = stringResource(Res.string.progress_all_time),
        ),
    )
    val canGoNext = streak.calendar.year * 12 + streak.calendar.month <
        state.currentMonth.year * 12 + state.currentMonth.month
    if (wide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (showStreakNumbers) {
                    ProgressMetricGrid(metrics = metrics, columns = 2)
                } else {
                    CalmWeeklySummary(
                        weeklyCurrent = state.goals.weeklyCurrent,
                        weeklyTarget = state.goals.weeklyTarget,
                    )
                }
                if (showStreakNumbers &&
                    FocusStatsCalculator.shouldOfferTideReset(streak.currentStreak, streak.longestStreak)
                ) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    ProgressTideResetCard(
                        bestStreakDays = streak.longestStreak,
                        onStartFocus = onStartFocus,
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ProgressStreakCalendarCard(
                    data = streak.calendar,
                    currentStreak = streak.currentStreak,
                    canGoNext = canGoNext,
                    isCurrentMonth = state.calendarMonth == state.currentMonth,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth,
                    onToday = onCurrentMonth,
                    onMonthClick = onMonthClick,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                ProgressMilestoneCard(
                    milestones = streak.milestones,
                    onViewAll = onMilestones,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                StreakInsightsCard(
                    bestDay = fullBestDay,
                    bestDayMinutes = streak.bestDayMinutes,
                    commonTime = commonTime,
                    activeDays = streak.activeDays,
                    rangeDays = streak.rangeDays,
                    onSeeAll = { onInfo(streakInsightsTitle, streakInsightsBody) },
                    onInfo = onInfo,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ProgressQuoteCard(
                    title = stringResource(Res.string.progress_quote_streak_title),
                    body = stringResource(Res.string.progress_quote_streak_body),
                )
            }
        }
    } else {
        if (showStreakNumbers) {
            ProgressMetricGrid(metrics = metrics, modifier = modifier)
        } else {
            CalmWeeklySummary(
                weeklyCurrent = state.goals.weeklyCurrent,
                weeklyTarget = state.goals.weeklyTarget,
                modifier = modifier,
            )
        }
        if (showStreakNumbers &&
            FocusStatsCalculator.shouldOfferTideReset(streak.currentStreak, streak.longestStreak)
        ) {
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            ProgressTideResetCard(
                bestStreakDays = streak.longestStreak,
                onStartFocus = onStartFocus,
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        ProgressStreakCalendarCard(
            data = streak.calendar,
            currentStreak = streak.currentStreak,
            canGoNext = canGoNext,
            isCurrentMonth = state.calendarMonth == state.currentMonth,
            onPrevious = onPreviousMonth,
            onNext = onNextMonth,
            onToday = onCurrentMonth,
            onMonthClick = onMonthClick,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        ProgressMilestoneCard(
            milestones = streak.milestones,
            onViewAll = onMilestones,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        StreakInsightsCard(
            bestDay = fullBestDay,
            bestDayMinutes = streak.bestDayMinutes,
            commonTime = commonTime,
            activeDays = streak.activeDays,
            rangeDays = streak.rangeDays,
            onSeeAll = { onInfo(streakInsightsTitle, streakInsightsBody) },
            onInfo = onInfo,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        ProgressQuoteCard(
            title = stringResource(Res.string.progress_quote_streak_title),
            body = stringResource(Res.string.progress_quote_streak_body),
        )
    }
}

/**
 * Calm-mode replacement for the numeric streak metrics: this week's dots
 * plus the gentle summary copy. The weekly frame stays foreground in both
 * modes; only its numeric presentation changes.
 */
@Composable
private fun CalmWeeklySummary(
    weeklyCurrent: Int,
    weeklyTarget: Int,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val segments = weeklyStripSegments(weeklyTarget)
    val filled = weeklyCurrent.coerceIn(0, segments)
    val dotsDescription = stringResource(Res.string.progress_tree_sessions, filled, segments)
    ProgressGlassCard(modifier = modifier.testTag("progress_calm_weekly_summary")) {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Text(
                text = stringResource(Res.string.progress_range_this_week),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = nudgeySemanticColors().text,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Row(
                modifier = Modifier.semantics { contentDescription = dotsDescription },
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                repeat(segments) { index ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < filled) palette.accent
                                else palette.accent.copy(alpha = 0.30f),
                            ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.progress_calm_weekly_summary),
                style = MaterialTheme.typography.bodySmall,
                color = nudgeySemanticColors().textMuted,
            )
        }
    }
}

@Composable
private fun ProgressTideResetCard(
    bestStreakDays: Int,
    onStartFocus: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    ProgressGlassCard(modifier = Modifier.testTag("progress_tide_reset")) {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressIconTile(
                    icon = Icons.Outlined.WbSunny,
                    tint = nudgeySemanticColors().gold,
                    container = palette.accent.copy(alpha = 0.14f),
                    size = 36.dp,
                    iconSize = 18.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(nudgeyTheme().copy.resetTitle),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = nudgeySemanticColors().text,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(nudgeyTheme().copy.resetBody, bestStreakDays),
                        style = MaterialTheme.typography.bodySmall,
                        color = nudgeySemanticColors().textMuted,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(palette.accent)
                    .clickable(onClick = onStartFocus)
                    .testTag("progress_tide_reset_start"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(nudgeyTheme().copy.resetAction),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.onAccent,
                )
            }
        }
    }
}

@Composable
private fun StreakInsightsCard(
    bestDay: String?,
    bestDayMinutes: Int,
    commonTime: String?,
    activeDays: Int,
    rangeDays: Int,
    onSeeAll: () -> Unit,
    onInfo: (String, String) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val emptyValue = stringResource(Res.string.progress_empty_value)
    val bestDayTitle = stringResource(Res.string.progress_best_day)
    val bestDayBody = if (bestDay != null) {
        stringResource(Res.string.progress_best_day_desc)
    } else {
        stringResource(Res.string.progress_empty_best_day)
    }
    val commonTimeTitle = stringResource(Res.string.progress_common_time)
    val commonTimeBody = if (commonTime != null) {
        stringResource(Res.string.progress_common_time_desc)
    } else {
        stringResource(Res.string.progress_empty_common_time)
    }
    val activeDaysTitle = stringResource(Res.string.progress_active_days)
    val activeDaysBody = if (activeDays > 0 && rangeDays > 0) {
        stringResource(
            Res.string.progress_active_days_desc,
            activeDays,
            rangeDays,
        )
    } else {
        stringResource(Res.string.progress_empty_active_days)
    }
    ProgressGlassCard {
        Column(modifier = Modifier.padding(13.dp)) {
            ProgressSectionHeader(
                title = stringResource(Res.string.progress_streak_insights),
                trailingLabel = stringResource(Res.string.progress_see_all),
                onTrailingClick = onSeeAll,
            )
            Spacer(modifier = Modifier.height(9.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                StreakInsightTile(
                    title = bestDayTitle,
                    value = bestDay ?: emptyValue,
                    description = stringResource(Res.string.progress_best_day_desc),
                    icon = Icons.Outlined.LocalFireDepartment,
                    tint = nudgeySemanticColors().coral,
                    container = palette.danger.copy(alpha = 0.16f),
                    onClick = { onInfo(bestDayTitle, bestDayBody) },
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(6.dp))
                StreakInsightTile(
                    title = commonTimeTitle,
                    value = commonTime ?: emptyValue,
                    description = stringResource(Res.string.progress_common_time_desc),
                    icon = Icons.Outlined.Schedule,
                    tint = nudgeySemanticColors().gold,
                    container = palette.accent.copy(alpha = 0.14f),
                    onClick = { onInfo(commonTimeTitle, commonTimeBody) },
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(6.dp))
                StreakInsightTile(
                    title = activeDaysTitle,
                    value = progressFraction(activeDays, rangeDays),
                    description = activeDaysBody,
                    icon = Icons.Outlined.CalendarMonth,
                    tint = nudgeySemanticColors().purple,
                    container = palette.accent.copy(alpha = 0.14f),
                    onClick = { onInfo(activeDaysTitle, activeDaysBody) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StreakInsightTile(
    title: String,
    value: String,
    description: String,
    icon: ImageVector,
    tint: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(
        modifier = modifier
            .height(126.dp)
            .padding(horizontal = 1.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(NudgeyRadius.Medium))
            .background(palette.glassBorderTop.copy(alpha = 0.035f))
            .border(1.dp, nudgeySemanticColors().borderSoft, androidx.compose.foundation.shape.RoundedCornerShape(NudgeyRadius.Medium))
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(NudgeySpacing.Small),
    ) {
        ProgressIconTile(
            icon = icon,
            tint = tint,
            container = container,
            size = 28.dp,
            iconSize = 14.dp,
        )
        Text(
            text = title,
            modifier = Modifier.padding(top = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = nudgeySemanticColors().textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = nudgeySemanticColors().text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = description,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 7.3.sp, lineHeight = 10.sp),
            color = nudgeySemanticColors().textFaint,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}