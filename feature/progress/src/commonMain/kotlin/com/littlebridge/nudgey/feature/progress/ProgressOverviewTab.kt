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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_sapling
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max

@Composable
internal fun ProgressOverviewTab(
    state: ProgressUiState,
    onChartMode: (OverviewChartMode) -> Unit,
    onSelectTab: (ProgressTab) -> Unit,
    onOpenProfile: (() -> Unit)?,
    onInfo: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val overview = state.overview
    ProgressMetricGrid(
        metrics = listOf(
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_focus_sessions),
                value = overview.focusSessions.toString(),
                icon = Icons.Outlined.BarChart,
                tint = ProgressColors.Lime,
                container = Color(0xFF183D26),
                change = overview.sessionsChange,
            ),
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_focus_time),
                value = progressDuration(overview.focusMinutes),
                icon = Icons.Outlined.Schedule,
                tint = ProgressColors.Lime,
                container = Color(0xFF183D26),
                change = overview.timeChange,
            ),
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_current_streak),
                value = progressDayCount(overview.currentStreak),
                icon = Icons.Outlined.LocalFireDepartment,
                tint = ProgressColors.Coral,
                container = Color(0xFF3C241D),
                change = overview.streakChange,
            ),
            ProgressMetricSpec(
                label = stringResource(Res.string.progress_metric_goal_days),
                value = overview.goalDays.toString(),
                icon = Icons.Outlined.EmojiEvents,
                tint = ProgressColors.Gold,
                container = Color(0xFF382D12),
                change = overview.goalDaysChange,
            ),
        ),
        modifier = modifier,
    )
    Spacer(modifier = Modifier.height(14.dp))
    FocusTreeCard(state = overview, onOpenProfile = onOpenProfile)
    Spacer(modifier = Modifier.height(14.dp))
    OverviewChartCard(
        state = state,
        onChartMode = onChartMode,
    )
    Spacer(modifier = Modifier.height(14.dp))
    KeyInsightsCard(
        state = state,
        onSeeAll = { onSelectTab(ProgressTab.FOCUS_TIME) },
        onInfo = onInfo,
    )
    Spacer(modifier = Modifier.height(14.dp))
    ProgressQuoteCard(
        title = stringResource(Res.string.progress_quote_overview_title),
        body = stringResource(Res.string.progress_quote_overview_body),
    )
}

@Composable
private fun FocusTreeCard(
    state: OverviewData,
    onOpenProfile: (() -> Unit)?,
) {
    val fraction = if (state.treeTargetSessions <= 0) 0f else {
        state.treeSessions.toFloat() / state.treeTargetSessions
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
            .clip(ProgressCardShape)
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF0B2B20), Color(0xFF10351F), Color(0xFF0A1F16))),
            )
            .then(
                if (onOpenProfile != null) {
                    Modifier.clickable(onClick = onOpenProfile)
                } else {
                    Modifier
                },
            )
            .border(1.dp, ProgressColors.Border.copy(alpha = 0.80f), ProgressCardShape),
    ) {
        Image(
            painter = painterResource(ProgressRes.drawable.progress_sapling),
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
                        0f to Color(0xFF082018).copy(alpha = 0.90f),
                        0.62f to Color(0xFF0A2A1E).copy(alpha = 0.30f),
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
                            Color.White.copy(alpha = 0.26f),
                            ProgressColors.Border.copy(alpha = 0.80f),
                        ),
                    ),
                    shadowRadius = 0.dp,
                    sheenAlpha = 0.10f,
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .padding(15.dp),
        ) {
            Text(
                text = stringResource(Res.string.progress_focus_tree),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = ProgressColors.Text,
            )
            Text(
                text = stringResource(Res.string.progress_focus_tree_desc),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, lineHeight = 15.sp),
                color = ProgressColors.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        Res.string.progress_tree_level,
                        state.treeLevel,
                        progressTreeStageLabel(state.treeStage),
                    ),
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
                    text = stringResource(
                        Res.string.progress_tree_sessions,
                        state.treeSessions,
                        state.treeTargetSessions,
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = ProgressColors.TextMuted,
                    maxLines = 1,
                )
                if (onOpenProfile != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ProgressColors.TextMuted,
                        modifier = Modifier.padding(start = 4.dp).size(17.dp),
                    )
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
    val noData = stringResource(Res.string.progress_insight_no_data)
    val mostProductiveBody = bestTime?.let {
        stringResource(Res.string.progress_insight_most_productive_body)
    } ?: noData
    val consistencyBody = if (state.overview.rangeDays > 0) consistencyText else noData
    ProgressGlassCard {
        Column(modifier = Modifier.padding(13.dp)) {
            ProgressSectionHeader(
                title = stringResource(Res.string.progress_key_insights),
                trailingLabel = stringResource(Res.string.progress_see_all),
                onTrailingClick = onSeeAll,
            )
            Spacer(modifier = Modifier.height(8.dp))
            InsightRow(
                title = comparisonTitle,
                body = comparisonBody,
                icon = if (changeValue != null && changeValue < 0) Icons.Filled.TrendingDown else Icons.Filled.TrendingUp,
                tint = if (changeValue != null && changeValue < 0) ProgressColors.Coral else ProgressColors.Lime,
                container = Color(0xFF183D26),
                onClick = { onInfo(comparisonTitle, comparisonBody) },
            )
            InsightRow(
                title = mostProductiveTitle,
                body = bestTime ?: noData,
                icon = Icons.Outlined.WbSunny,
                tint = ProgressColors.Gold,
                container = Color(0xFF3A3015),
                onClick = { onInfo(mostProductiveTitle, mostProductiveBody) },
            )
            InsightRow(
                title = consistencyTitle,
                body = consistencyBody,
                icon = Icons.Outlined.TrackChanges,
                tint = ProgressColors.Purple,
                container = Color(0xFF2C1D43),
                onClick = { onInfo(consistencyTitle, consistencyBody) },
            )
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
