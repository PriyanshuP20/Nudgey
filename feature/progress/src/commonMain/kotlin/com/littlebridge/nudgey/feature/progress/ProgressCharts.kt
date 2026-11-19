package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

internal data class ProgressBarData(
    val label: String,
    val valueLabel: String,
    val fraction: Float,
    val description: String,
)

/** The chart grows with text scale so axis and day labels are never clipped. */
internal fun progressChartHeight(fontScale: Float): Dp = when {
    fontScale >= 1.6f -> 264.dp
    fontScale > 1.15f -> 216.dp
    else -> 184.dp
}

@Composable
internal fun ProgressBarChart(
    bars: List<ProgressBarData>,
    axisLabels: List<String>,
    empty: Boolean,
    emptyText: String,
    modifier: Modifier = Modifier,
) {
    val fontScale = LocalDensity.current.fontScale
    val largeText = fontScale > 1.15f
    val chartHeight = progressChartHeight(fontScale)
    val topInset = if (largeText) 30.dp else 18.dp
    val bottomInset = if (largeText) 36.dp else 20.dp
    val axisWidth = if (largeText) 58.dp else 44.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(
            modifier = Modifier
                .width(axisWidth)
                .fillMaxHeight()
                .padding(top = topInset, bottom = bottomInset),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            axisLabels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = ProgressColors.TextFaint,
                    maxLines = 1,
                )
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topInset, bottom = bottomInset),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                repeat(3) {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ProgressColors.BorderSoft.copy(alpha = 0.07f)))
                }
            }
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.Bottom,
            ) {
                bars.forEach { bar ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = bar.valueLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = ProgressColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("progress_chart_bar_${bar.label}")
                                .semantics {
                                    contentDescription = bar.description
                                    progressBarRangeInfo = ProgressBarRangeInfo(
                                        bar.fraction.coerceIn(0f, 1f),
                                        0f..1f,
                                    )
                                },
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(bar.fraction.coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(ProgressColors.Lime),
                            )
                        }
                        Text(
                            text = bar.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = ProgressColors.TextMuted,
                            maxLines = 1,
                            modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                        )
                    }
                }
            }
            if (empty) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topInset, bottom = bottomInset)
                        .background(ProgressColors.Background.copy(alpha = 0.38f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emptyText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = ProgressColors.TextMuted,
                        modifier = Modifier.padding(horizontal = NudgeySpacing.Small),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ProgressBreakdownDonut(
    slices: List<FocusBreakdownSlice>,
    totalMinutes: Int,
    modifier: Modifier = Modifier,
) {
    val colors = listOf(
        FocusBand.DEEP to ProgressColors.Lime,
        FocusBand.STEADY to ProgressColors.Green,
        FocusBand.SHORT to ProgressColors.Teal,
    )
    val trackColor = ProgressColors.BorderSoft.copy(alpha = 0.07f)
    val accentColor = ProgressColors.Lime
    val breakdownTitle = stringResource(Res.string.progress_focus_breakdown)
    val sliceSummaries = slices.map { slice ->
        breakdownLabel(slice.band) + " " + progressPercent(slice.percent)
    }
    val breakdownSummary = breakdownTitle + ": " + sliceSummaries.joinToString()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(142.dp)
                .semantics { contentDescription = breakdownSummary },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 23.dp.toPx()
                val diameter = size.minDimension - stroke
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = stroke, cap = StrokeCap.Butt),
                )
                if (slices.isNotEmpty()) {
                    var start = -90f
                    slices.forEach { slice ->
                        val sweep = (slice.percent / 100f) * 360f
                        if (sweep > 0f) {
                            drawArc(
                                color = colors.firstOrNull { it.first == slice.band }?.second ?: accentColor,
                                startAngle = start + 1.5f,
                                sweepAngle = (sweep - 3f).coerceAtLeast(0.5f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = stroke, cap = StrokeCap.Butt),
                            )
                        }
                        start += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = progressDuration(totalMinutes),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ProgressColors.Text,
                )
                Text(
                    text = stringResource(Res.string.progress_breakdown_total),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = ProgressColors.TextMuted,
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = NudgeySpacing.XLarge),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (slices.isEmpty()) {
                Text(
                    text = stringResource(Res.string.progress_chart_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = ProgressColors.TextMuted,
                )
            } else {
                slices.forEach { slice ->
                    val color = colors.firstOrNull { it.first == slice.band }?.second ?: ProgressColors.Lime
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(8.dp).clip(CircleShape).background(color),
                        )
                        Text(
                            text = breakdownLabel(slice.band),
                            modifier = Modifier.weight(1f).padding(start = 7.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = ProgressColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = progressDuration(slice.minutes),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = ProgressColors.Text,
                            maxLines = 1,
                        )
                        Text(
                            text = progressPercent(slice.percent),
                            modifier = Modifier.padding(start = NudgeySpacing.Small),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = color,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun breakdownLabel(band: FocusBand): String = when (band) {
    FocusBand.DEEP -> stringResource(Res.string.progress_breakdown_deep)
    FocusBand.STEADY -> stringResource(Res.string.progress_breakdown_steady)
    FocusBand.SHORT -> stringResource(Res.string.progress_breakdown_quick)
}
