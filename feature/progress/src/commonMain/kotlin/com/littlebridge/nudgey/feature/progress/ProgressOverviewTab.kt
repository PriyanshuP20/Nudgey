package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themeMotif
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.domain.profile.DailyMood
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_sapling
import com.littlebridge.nudgey.localization.*
import kotlin.math.max
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

/** Shown when the selected range has no sessions at all. */
internal fun shouldShowFirstWeekBanner(focusSessions: Int): Boolean = focusSessions == 0

@Composable
internal fun ProgressOverviewTab(
    state: ProgressUiState,
    onChartMode: (OverviewChartMode) -> Unit,
    onSelectTab: (ProgressTab) -> Unit,
    onOpenProfile: (() -> Unit)?,
    onOpenGarden: () -> Unit,
    onShareReport: (String, String) -> Unit,
    onInfo: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
) {
    val overview = state.overview
    val palette = nudgeyTheme().palette
    val showFirstWeek = shouldShowFirstWeekBanner(overview.focusSessions)
    val metrics = listOf(
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_focus_sessions),
            value = overview.focusSessions.toString(),
            icon = Icons.Outlined.BarChart,
            tint = ProgressColors.Lime,
            container = palette.accent.copy(alpha = 0.14f),
            change = overview.sessionsChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_focus_time),
            value = progressDuration(overview.focusMinutes),
            icon = Icons.Outlined.Schedule,
            tint = ProgressColors.Lime,
            container = palette.accent.copy(alpha = 0.14f),
            change = overview.timeChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_current_streak),
            value = progressDayCount(overview.currentStreak),
            icon = Icons.Outlined.LocalFireDepartment,
            tint = ProgressColors.Coral,
            container = palette.danger.copy(alpha = 0.16f),
            change = overview.streakChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_goal_days),
            value = overview.goalDays.toString(),
            icon = Icons.Outlined.EmojiEvents,
            tint = ProgressColors.Gold,
            container = palette.accent.copy(alpha = 0.14f),
            change = overview.goalDaysChange,
        ),
    )
    if (wide) {
        Column(modifier = modifier.fillMaxWidth()) {
            if (showFirstWeek) {
                FirstWeekCard()
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("progress_wide"),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
            ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .testTag("progress_left_column"),
            ) {
                ProgressMetricGrid(metrics = metrics, columns = 2, showChangeNote = !showFirstWeek)
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                OverviewChartCard(
                    state = state,
                    onChartMode = onChartMode,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .testTag("progress_right_column"),
            ) {
                FocusTreeCard(state = overview, onOpenProfile = onOpenProfile, onOpenGarden = onOpenGarden)
                overview.weeklyReport?.let { report ->
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    WeeklyTideReportCard(report = report, onShareReport = onShareReport)
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                KeyInsightsCard(
                    state = state,
                    onSeeAll = { onSelectTab(ProgressTab.FOCUS_TIME) },
                    onInfo = onInfo,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ProgressQuoteCard(
                    title = stringResource(Res.string.progress_quote_overview_title),
                    body = stringResource(Res.string.progress_quote_overview_body),
                )
            }
            }
        }
    } else {
        if (showFirstWeek) {
            FirstWeekCard()
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        }
        ProgressMetricGrid(metrics = metrics, modifier = modifier, showChangeNote = !showFirstWeek)
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        FocusTreeCard(state = overview, onOpenProfile = onOpenProfile, onOpenGarden = onOpenGarden)
        overview.weeklyReport?.let { report ->
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            WeeklyTideReportCard(report = report, onShareReport = onShareReport)
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        OverviewChartCard(
            state = state,
            onChartMode = onChartMode,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        KeyInsightsCard(
            state = state,
            onSeeAll = { onSelectTab(ProgressTab.FOCUS_TIME) },
            onInfo = onInfo,
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        ProgressQuoteCard(
            title = stringResource(Res.string.progress_quote_overview_title),
            body = stringResource(Res.string.progress_quote_overview_body),
        )
    }
}

@Composable
private fun FirstWeekCard(modifier: Modifier = Modifier) {
    val palette = nudgeyTheme().palette
    ProgressGlassCard(modifier = modifier.testTag("progress_first_week")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(NudgeySpacing.Large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressIconTile(
                icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
                tint = ProgressColors.Lime,
                container = palette.accent.copy(alpha = 0.14f),
                size = 36.dp,
                iconSize = 18.dp,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.progress_first_week_title),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ProgressColors.Text,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(Res.string.progress_first_week_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = ProgressColors.TextMuted,
                )
            }
        }
    }
}

@Composable
private fun WeeklyTideReportCard(
    report: WeeklyTideReport,
    onShareReport: (String, String) -> Unit,
) {
    val palette = nudgeyTheme().palette
    val duration = progressDuration(report.focusMinutes)
    val bestWindow = progressTimeRange(report.bestStartHour, report.bestEndHour)
        ?: stringResource(Res.string.progress_report_none)
    val topActivity = activityReportLabel(report.topActivityId)
    val stage = progressTreeStageLabel(report.reefStage)
    val shareTitle = stringResource(Res.string.progress_report_share_title)
    val shareBody = stringResource(
        Res.string.progress_report_share_body,
        duration,
        report.sessions,
        bestWindow,
        topActivity,
        report.streakDays,
        report.reefLevel,
        stage,
    )

    ProgressGlassCard(modifier = Modifier.testTag("progress_weekly_report")) {
        Column(modifier = Modifier.padding(NudgeySpacing.Large)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.progress_report_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = ProgressColors.Text,
                    )
                    Text(
                        text = stringResource(Res.string.progress_report_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = ProgressColors.TextMuted,
                    )
                }
                IconButton(
                    onClick = { onShareReport(shareTitle, shareBody) },
                    modifier = Modifier.testTag("progress_weekly_share"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(Res.string.progress_report_share),
                        tint = ProgressColors.Lime,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = duration,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = ProgressColors.Text,
            )
            Text(
                text = stringResource(Res.string.progress_report_sessions, report.sessions),
                style = MaterialTheme.typography.labelMedium,
                color = ProgressColors.TextMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                WeeklyReportStat(
                    icon = Icons.Outlined.WbSunny,
                    label = stringResource(Res.string.progress_report_best_window),
                    value = bestWindow,
                    tint = ProgressColors.Gold,
                    modifier = Modifier.weight(1f),
                )
                WeeklyReportStat(
                    icon = Icons.Outlined.DirectionsWalk,
                    label = stringResource(Res.string.progress_report_top_activity),
                    value = topActivity,
                    tint = ProgressColors.Lime,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
            ) {
                WeeklyReportStat(
                    icon = Icons.Outlined.LocalFireDepartment,
                    label = stringResource(Res.string.progress_report_streak),
                    value = stringResource(Res.string.progress_report_days, report.streakDays),
                    tint = ProgressColors.Coral,
                    modifier = Modifier.weight(1f),
                )
                WeeklyReportStat(
                    icon = themeMotif(Icons.Outlined.Eco, Icons.Outlined.Waves),
                    label = stringResource(Res.string.progress_report_reef),
                    value = stringResource(
                        Res.string.progress_report_reef_value,
                        report.reefLevel,
                        stage,
                    ),
                    tint = ProgressColors.Lime,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun WeeklyReportStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(NudgeyRadius.Medium))
            .background(palette.glassTintTop.copy(alpha = 0.34f))
            .border(1.dp, ProgressColors.BorderSoft, RoundedCornerShape(NudgeyRadius.Medium))
            .padding(horizontal = 9.dp, vertical = NudgeySpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(7.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = ProgressColors.TextMuted,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ProgressColors.Text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun activityReportLabel(id: String?): String = when {
    id == null -> stringResource(Res.string.progress_report_no_activity)
    id == "go-for-a-walk" -> stringResource(Res.string.home_activity_walk)
    id == "read-a-book" -> stringResource(Res.string.home_activity_read)
    id == "listen-to-music" -> stringResource(Res.string.home_activity_music)
    id == "stretch" -> stringResource(Res.string.home_activity_stretch)
    id == "journal" -> stringResource(Res.string.activity_journal_title)
    else -> stringResource(Res.string.progress_report_activity_other)
}

@Composable
private fun FocusTreeCard(
    state: OverviewData,
    onOpenProfile: (() -> Unit)?,
    onOpenGarden: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val isOcean = nudgeyTheme().id.isOcean
    val onClick: (() -> Unit)? = if (isOcean) onOpenGarden else onOpenProfile
    val fraction = if (state.treeTargetSessions <= 0) 0f else {
        state.treeSessions.toFloat() / state.treeTargetSessions
    }
    val fontScale = LocalDensity.current.fontScale
    // Extra room for the stacked level/session line at large font scales.
    val cardHeight = (166f + (fontScale.coerceIn(1f, 2f) - 1f) * 70f).dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .testTag("progress_tide_garden")
            .clip(ProgressCardShape)
            .background(
                Brush.horizontalGradient(listOf(palette.glassTintTop, palette.glassTintBottom)),
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                },
            )
            .border(1.dp, ProgressColors.Border.copy(alpha = 0.80f), ProgressCardShape),
    ) {
        Image(
            painter = themePainter(ThemeAssetSlot.PROGRESS_SAPLING, ProgressRes.drawable.progress_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomEnd,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .width(170.dp)
                .height(162.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to palette.screenOverlayTop.copy(alpha = 0.90f),
                        0.62f to palette.screenOverlayMid.copy(alpha = 0.30f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .nudgeyStaticGlass(
                    shape = ProgressCardShape,
                    tintTop = Color.Transparent,
                    tintBottom = Color.Transparent,
                    borderBrush = Brush.verticalGradient(
                        listOf(
                            palette.glassBorderTop,
                            palette.glassBorderTop,
                        ),
                    ),
                    shadowRadius = 0.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .padding(15.dp),
        ) {
            Text(
                text = stringResource(nudgeyTheme().copy.focusJourneyTitle),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = ProgressColors.Text,
            )
            Text(
                text = stringResource(nudgeyTheme().copy.focusJourneyBody),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, lineHeight = 15.sp),
                color = ProgressColors.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.weight(1f))
            val fontScale = LocalDensity.current.fontScale
            val levelText = stringResource(
                Res.string.progress_tree_level,
                state.treeLevel,
                progressTreeStageLabel(state.treeStage),
            )
            val sessionsText = stringResource(
                Res.string.progress_tree_sessions,
                state.treeSessions,
                state.treeTargetSessions,
            )
            if (fontScale > 1.3f) {
                // Stack the level and session count at large font scales instead
                // of squeezing both into one ellipsized row.
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = levelText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (state.treeLevel > 1) ProgressColors.Lime else ProgressColors.Text,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = sessionsText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = ProgressColors.TextMuted,
                            maxLines = 1,
                        )
                        if (onClick != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = ProgressColors.TextMuted,
                                modifier = Modifier.padding(start = NudgeySpacing.XSmall).size(17.dp),
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = levelText,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (state.treeLevel > 1) ProgressColors.Lime else ProgressColors.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = sessionsText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = ProgressColors.TextMuted,
                        maxLines = 1,
                    )
                    if (onClick != null) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ProgressColors.TextMuted,
                            modifier = Modifier.padding(start = NudgeySpacing.XSmall).size(17.dp),
                        )
                    }
                }
            }
            ProgressTrackBar(
                fraction = fraction,
                modifier = Modifier.padding(top = 7.dp),
                height = 6.dp,
            )
        }
    }
}

@Composable
private fun OverviewChartCard(
    state: ProgressUiState,
    onChartMode: (OverviewChartMode) -> Unit,
) {
    val isTime = state.overviewChartMode == OverviewChartMode.TIME
    val values = state.overview.chart.map { if (isTime) it.minutes else it.sessions }
    val maxValue = values.maxOrNull() ?: 0
    val axisMax = if (isTime) {
        max(60, ((maxValue + 29) / 30) * 30)
    } else {
        max(1, maxValue)
    }
    val empty = values.all { it <= 0 }
    val bars = state.overview.chart.map { point ->
        val value = if (isTime) point.minutes else point.sessions
        ProgressBarData(
            label = progressChartLabel(point.label),
            valueLabel = if (isTime) progressDuration(value) else value.toString(),
            fraction = if (axisMax == 0) 0f else value.toFloat() / axisMax,
            description = progressChartLabel(point.label) + " · " +
                if (isTime) progressDuration(value) else value.toString(),
        )
    }
    val axisLabels = if (isTime) {
        listOf(
            progressDuration(axisMax),
            progressDuration(axisMax / 2),
            progressDuration(0),
        )
    } else {
        listOf(
            axisMax.toString(),
            (axisMax / 2).coerceAtLeast(0).toString(),
            "0",
        )
    }
    ProgressGlassCard {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = progressRangeLabel(state.dateRange),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = ProgressColors.Text,
                    )
                    Text(
                        text = progressDateSpan(state.range),
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = ProgressColors.TextMuted,
                    )
                }
                ProgressSegmentedControl(
                    options = listOf(
                        OverviewChartMode.TIME to stringResource(Res.string.progress_chart_time),
                        OverviewChartMode.SESSIONS to stringResource(Res.string.progress_chart_sessions),
                    ),
                    selected = state.overviewChartMode,
                    onSelect = { onChartMode(it as OverviewChartMode) },
                )
            }
            Spacer(modifier = Modifier.height(13.dp))
            ProgressBarChart(
                bars = bars,
                axisLabels = axisLabels,
                empty = empty,
                emptyText = stringResource(Res.string.progress_chart_empty),
            )
        }
    }
}

@Composable
private fun KeyInsightsCard(
    state: ProgressUiState,
    onSeeAll: () -> Unit,
    onInfo: (String, String) -> Unit,
) {
    val change = state.overview.timeChange
    val palette = nudgeyTheme().palette
    val changeValue = change.percent
    val comparisonText = progressChangeText(change)
    val comparisonTitle = when {
        changeValue == null -> stringResource(Res.string.progress_metric_focus_time)
        changeValue > 0 -> stringResource(Res.string.progress_insight_more_time, changeValue)
        changeValue < 0 -> stringResource(Res.string.progress_insight_less_time, -changeValue)
        else -> stringResource(Res.string.progress_insight_same_time)
    }
    val comparisonBody = if (comparisonText == null) {
        stringResource(Res.string.progress_change_unavailable)
    } else if (changeValue == 0) {
        stringResource(Res.string.progress_insight_same_time_body)
    } else {
        stringResource(Res.string.progress_insight_comparison_body)
    }
    val bestTime = progressTimeRange(
        state.overview.bestFocusStartHour,
        state.overview.bestFocusEndHour,
    )
    val consistencyText = stringResource(
        Res.string.progress_insight_consistency_value,
        state.overview.activeDays,
        state.overview.rangeDays,
    )
    val mostProductiveTitle = stringResource(Res.string.progress_insight_most_productive)
    val consistencyTitle = stringResource(Res.string.progress_insight_consistency)
    val mostProductiveBody = bestTime?.let {
        stringResource(Res.string.progress_insight_most_productive_body)
    } ?: stringResource(Res.string.progress_empty_best_time)
    val consistencyBody = if (state.overview.rangeDays > 0 && state.overview.activeDays > 0) {
        consistencyText
    } else {
        stringResource(Res.string.progress_empty_consistency)
    }
    ProgressGlassCard {
        Column(modifier = Modifier.padding(13.dp)) {
            ProgressSectionHeader(
                title = stringResource(Res.string.progress_key_insights),
                trailingLabel = stringResource(Res.string.progress_see_all),
                onTrailingClick = onSeeAll,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            InsightRow(
                title = comparisonTitle,
                body = comparisonBody,
                icon = if (changeValue != null && changeValue < 0) Icons.Filled.TrendingDown else Icons.Filled.TrendingUp,
                tint = if (changeValue != null && changeValue < 0) ProgressColors.Coral else ProgressColors.Lime,
                container = if (changeValue != null && changeValue < 0) {
                    palette.danger.copy(alpha = 0.16f)
                } else {
                    palette.accent.copy(alpha = 0.14f)
                },
                onClick = { onInfo(comparisonTitle, comparisonBody) },
            )
            InsightRow(
                title = mostProductiveTitle,
                body = mostProductiveBody,
                icon = Icons.Outlined.WbSunny,
                tint = ProgressColors.Gold,
                container = palette.accent.copy(alpha = 0.14f),
                onClick = { onInfo(mostProductiveTitle, mostProductiveBody) },
            )
            InsightRow(
                title = consistencyTitle,
                body = consistencyBody,
                icon = Icons.Outlined.TrackChanges,
                tint = ProgressColors.Purple,
                container = palette.accent.copy(alpha = 0.14f),
                onClick = { onInfo(consistencyTitle, consistencyBody) },
            )
            state.overview.dailyMood?.let { mood ->
                val moodTitle = stringResource(
                    when (mood) {
                        DailyMood.LOW -> Res.string.progress_insight_mood_low_title
                        DailyMood.STEADY -> Res.string.progress_insight_mood_steady_title
                        DailyMood.HIGH -> Res.string.progress_insight_mood_high_title
                    },
                )
                val moodBody = stringResource(
                    when (mood) {
                        DailyMood.LOW -> Res.string.progress_insight_mood_low_body
                        DailyMood.STEADY -> Res.string.progress_insight_mood_steady_body
                        DailyMood.HIGH -> Res.string.progress_insight_mood_high_body
                    },
                )
                InsightRow(
                    title = moodTitle,
                    body = moodBody,
                    icon = Icons.Outlined.WbSunny,
                    tint = ProgressColors.Gold,
                    container = palette.accent.copy(alpha = 0.14f),
                    onClick = { onInfo(moodTitle, moodBody) },
                )
            }
        }
    }
}

@Composable
private fun InsightRow(
    title: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    container: Color,
    onClick: () -> Unit,
) {
    ProgressInsightRow(
        title = title,
        subtitle = body,
        icon = icon,
        tint = tint,
        container = container,
        onClick = onClick,
    )
}
