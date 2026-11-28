package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

@Composable
internal fun ProgressFocusTab(
    state: ProgressUiState,
    onChartMode: (FocusChartMode) -> Unit,
    onInfo: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
) {
    val focus = state.focus
    val palette = nudgeyTheme().palette
    val emptyValue = stringResource(Res.string.progress_empty_value)
    val bestFocusTitle = stringResource(Res.string.progress_best_focus_time)
    val bestFocusBody = if (focus.bestFocusStartHour != null) {
        stringResource(Res.string.progress_best_focus_time_desc)
    } else {
        stringResource(Res.string.progress_empty_best_time)
    }
    val longestTitle = stringResource(Res.string.progress_longest_session)
    val longestBody = if (focus.longestSessionMinutes > 0) {
        stringResource(Res.string.progress_longest_session_desc)
    } else {
        stringResource(Res.string.progress_empty_longest)
    }
    val metrics = listOf(
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_total_focus_time),
            value = progressDuration(focus.totalMinutes),
            icon = Icons.Outlined.Schedule,
            tint = nudgeySemanticColors().lime,
            container = palette.accent.copy(alpha = 0.14f),
            change = focus.minutesChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_focus_sessions),
            value = focus.sessions.toString(),
            icon = Icons.Outlined.BarChart,
            tint = nudgeySemanticColors().lime,
            container = palette.accent.copy(alpha = 0.14f),
            change = focus.sessionsChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_average_session),
            value = progressDuration(focus.averageSessionMinutes),
            icon = Icons.Outlined.Timer,
            tint = nudgeySemanticColors().blue,
            container = palette.accent.copy(alpha = 0.14f),
            change = focus.averageChange,
        ),
        ProgressMetricSpec(
            label = stringResource(Res.string.progress_metric_daily_average),
            value = progressDuration(focus.dailyAverageMinutes),
            icon = Icons.Outlined.WbSunny,
            tint = nudgeySemanticColors().lime,
            container = palette.accent.copy(alpha = 0.14f),
            change = focus.dailyAverageChange,
        ),
    )
    if (wide) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XLarge),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ProgressMetricGrid(metrics = metrics, columns = 2)
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                FocusChartCard(state = state, onChartMode = onChartMode)
            }
            Column(modifier = Modifier.weight(1f)) {
                ProgressGlassCard {
                    Column(modifier = Modifier.padding(15.dp)) {
                        ProgressSectionHeader(
                            title = stringResource(Res.string.progress_focus_breakdown),
                        )
                        Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                        ProgressBreakdownDonut(
                            slices = focus.breakdown,
                            totalMinutes = focus.totalMinutes,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Row(modifier = Modifier.fillMaxWidth()) {
                    FocusDetailTile(
                        title = bestFocusTitle,
                        value = progressTimeRange(focus.bestFocusStartHour, focus.bestFocusEndHour) ?: emptyValue,
                        description = stringResource(Res.string.progress_best_focus_time_desc),
                        icon = Icons.Outlined.WbSunny,
                        tint = nudgeySemanticColors().gold,
                        container = palette.accent.copy(alpha = 0.14f),
                        onClick = { onInfo(bestFocusTitle, bestFocusBody) },
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                    FocusDetailTile(
                        title = longestTitle,
                        value = if (focus.longestSessionMinutes > 0) {
                            progressDuration(focus.longestSessionMinutes)
                        } else {
                            emptyValue
                        },
                        description = stringResource(Res.string.progress_longest_session_desc),
                        icon = Icons.Outlined.EmojiEvents,
                        tint = nudgeySemanticColors().gold,
                        container = palette.accent.copy(alpha = 0.14f),
                        onClick = { onInfo(longestTitle, longestBody) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ProgressQuoteCard(
                    title = stringResource(Res.string.progress_quote_focus_title),
                    body = stringResource(Res.string.progress_quote_focus_body),
                )
            }
        }
    } else {
        ProgressMetricGrid(metrics = metrics, modifier = modifier)
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        FocusChartCard(state = state, onChartMode = onChartMode)
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        ProgressGlassCard {
            Column(modifier = Modifier.padding(15.dp)) {
                ProgressSectionHeader(
                    title = stringResource(Res.string.progress_focus_breakdown),
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                ProgressBreakdownDonut(
                    slices = focus.breakdown,
                    totalMinutes = focus.totalMinutes,
                )
            }
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        Row(modifier = Modifier.fillMaxWidth()) {
            FocusDetailTile(
                title = bestFocusTitle,
                value = progressTimeRange(focus.bestFocusStartHour, focus.bestFocusEndHour) ?: emptyValue,
                description = stringResource(Res.string.progress_best_focus_time_desc),
                icon = Icons.Outlined.WbSunny,
                tint = nudgeySemanticColors().gold,
                container = palette.accent.copy(alpha = 0.14f),
                onClick = { onInfo(bestFocusTitle, bestFocusBody) },
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Small))
            FocusDetailTile(
                title = longestTitle,
                value = if (focus.longestSessionMinutes > 0) {
                    progressDuration(focus.longestSessionMinutes)
                } else {
                    emptyValue
                },
                description = stringResource(Res.string.progress_longest_session_desc),
                icon = Icons.Outlined.EmojiEvents,
                tint = nudgeySemanticColors().gold,
                container = palette.accent.copy(alpha = 0.14f),
                onClick = { onInfo(longestTitle, longestBody) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
        ProgressQuoteCard(
            title = stringResource(Res.string.progress_quote_focus_title),
            body = stringResource(Res.string.progress_quote_focus_body),
        )
    }
}

@Composable
private fun FocusChartCard(
    state: ProgressUiState,
    onChartMode: (FocusChartMode) -> Unit,
) {
    val values = state.focus.chart.map { it.minutes }
    val maxValue = values.maxOrNull() ?: 0
    val axisMax = max(60, ((maxValue + 29) / 30) * 30)
    val empty = values.all { it <= 0 }
    val bars = state.focus.chart.map { point ->
        ProgressBarData(
            label = progressChartLabel(point.label),
            valueLabel = progressDuration(point.minutes),
            fraction = if (axisMax == 0) 0f else point.minutes.toFloat() / axisMax,
            description = progressChartLabel(point.label) + " · " + progressDuration(point.minutes),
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
                        text = stringResource(Res.string.progress_chart_title_focus),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = nudgeySemanticColors().text,
                    )
                    Text(
                        text = progressDateSpan(state.focus.chartRange),
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = nudgeySemanticColors().textMuted,
                    )
                }
                ProgressSegmentedControl(
                    options = listOf(
                        FocusChartMode.DAILY to stringResource(Res.string.progress_chart_daily),
                        FocusChartMode.WEEKLY to stringResource(Res.string.progress_chart_weekly),
                        FocusChartMode.MONTHLY to stringResource(Res.string.progress_chart_monthly),
                    ),
                    selected = state.focusChartMode,
                    onSelect = { onChartMode(it as FocusChartMode) },
                )
            }
            Spacer(modifier = Modifier.height(13.dp))
            ProgressBarChart(
                bars = bars,
                axisLabels = listOf(
                    progressDuration(axisMax),
                    progressDuration(axisMax / 2),
                    progressDuration(0),
                ),
                empty = empty,
                emptyText = stringResource(Res.string.progress_chart_empty),
            )
        }
    }
}

@Composable
private fun FocusDetailTile(
    title: String,
    value: String,
    description: String,
    icon: ImageVector,
    tint: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProgressGlassCard(
        modifier = modifier,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(NudgeySpacing.Medium)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressIconTile(
                    icon = icon,
                    tint = tint,
                    container = container,
                    size = 36.dp,
                    iconSize = 18.dp,
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = nudgeySemanticColors().textMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = title,
                modifier = Modifier.padding(top = 9.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = nudgeySemanticColors().textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                modifier = Modifier.padding(top = 1.dp),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = nudgeySemanticColors().text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = description,
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.5.sp, lineHeight = 12.sp),
                color = nudgeySemanticColors().textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}