package com.littlebridge.nudgey.feature.progress

import com.littlebridge.nudgey.feature.progress.progressGreen

import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors

import com.littlebridge.nudgey.core.designsystem.NudgeyRadius

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.localization.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import kotlin.math.floor
import kotlin.math.max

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

/**
 * Derived progress for one item of a chart driven by a single 0→1 reveal.
 * Items start in a short leading window and all settle together at 1f.
 */
private fun chartStaggeredProgress(progress: Float, index: Int, count: Int): Float {
    if (count <= 1) return progress.coerceIn(0f, 1f)
    val staggerWindow = 0.45f
    val step = staggerWindow / (count - 1)
    return ((progress - index * step) / (1f - staggerWindow)).coerceIn(0f, 1f)
}

@Composable
private fun ProgressBreakdownTable(
    slices: List<FocusBreakdownSlice>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        slices.forEachIndexed { index, slice ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = breakdownLabel(slice.band),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().text,
                )
                Text(
                    text = progressDuration(slice.minutes),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = nudgeySemanticColors().textMuted,
                )
                Text(
                    text = progressPercent(slice.percent),
                    modifier = Modifier.padding(start = NudgeySpacing.Small),
                    style = MaterialTheme.typography.labelSmall,
                    color = nudgeySemanticColors().textMuted,
                )
            }
            if (index != slices.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(nudgeySemanticColors().borderSoft.copy(alpha = 0.16f)),
                )
            }
        }
    }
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
    val haptics = rememberNudgeyHaptics()
    val reduceMotion = rememberReduceMotion()
    var scrubIndex by remember(bars.size) { mutableIntStateOf(-1) }
    var showTable by remember { mutableStateOf(false) }
    // One reveal per data set; individual bars derive a staggered slice of it.
    val dataKey = remember(bars) {
        bars.joinToString("|") { "${it.label}:${it.valueLabel}:${it.fraction}" }
    }
    val reveal = remember(dataKey) { Animatable(0f) }
    val revealState = reveal.asState()
    LaunchedEffect(dataKey, reduceMotion) {
        if (reduceMotion) {
            reveal.snapTo(1f)
        } else {
            reveal.animateTo(1f, tween(NudgeyMotion.Slow, easing = NudgeyMotion.EnterEasing))
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = { showTable = !showTable },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("progress_chart_table_toggle"),
            ) {
                Text(
                    text = stringResource(
                        if (showTable) Res.string.progress_chart_hide_table
                        else Res.string.progress_chart_view_table,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = nudgeySemanticColors().textMuted,
                )
            }
        }
        AnimatedContent(
            targetState = showTable,
            transitionSpec = {
                val duration = motionDuration(NudgeyMotion.Standard, reduceMotion)
                (fadeIn(tween(duration)) + expandVertically(
                    tween(duration),
                    expandFrom = Alignment.Top,
                )) togetherWith (fadeOut(tween(duration)) + shrinkVertically(
                    tween(duration),
                    shrinkTowards = Alignment.Top,
                ))
            },
            label = "progressChartTableToggle",
        ) { table ->
        if (table) {
            ProgressChartTable(
                bars = bars,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("progress_chart_table"),
            )
        } else {
            // Time always flows left to right, even in an RTL locale.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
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
                            color = nudgeySemanticColors().textFaint,
                            maxLines = 1,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(bars.size) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    val index = progressScrubIndex(offset.x, size.width.toFloat(), bars.size)
                                    if (index != scrubIndex) {
                                        scrubIndex = index
                                        if (index >= 0) haptics.perform(NudgeyHaptic.SELECTION)
                                    }
                                },
                                onHorizontalDrag = { change, _ ->
                                    val index = progressScrubIndex(change.position.x, size.width.toFloat(), bars.size)
                                    if (index != scrubIndex) {
                                        scrubIndex = index
                                        if (index >= 0) haptics.perform(NudgeyHaptic.SELECTION)
                                    }
                                },
                                onDragEnd = { scrubIndex = -1 },
                                onDragCancel = { scrubIndex = -1 },
                            )
                        },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topInset, bottom = bottomInset),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(nudgeySemanticColors().borderSoft.copy(alpha = 0.07f)),
                            )
                        }
                    }
                    if (scrubIndex in bars.indices) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            bars.forEachIndexed { index, _ ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    if (index == scrubIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(1.dp)
                                                .background(nudgeySemanticColors().lime.copy(alpha = 0.35f)),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        bars.forEachIndexed { index, bar ->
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
                                    color = nudgeySemanticColors().textMuted,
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
                                            .graphicsLayer {
                                                transformOrigin = TransformOrigin(0.5f, 1f)
                                                scaleY = chartStaggeredProgress(
                                                    revealState.value,
                                                    index,
                                                    bars.size,
                                                )
                                            }
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                            .background(nudgeySemanticColors().lime),
                                    )
                                }
                                Text(
                                    text = bar.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = nudgeySemanticColors().textMuted,
                                    maxLines = 1,
                                    modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                                )
                            }
                        }
                    }
                    if (scrubIndex in bars.indices) {
                        val bar = bars[scrubIndex]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(top = 2.dp),
                        ) {
                            bars.forEachIndexed { index, _ ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    if (index == scrubIndex) {
                                        Box(
                                            modifier = Modifier
                                                .clip(NudgeyRadius.PillShape)
                                                .background(nudgeySemanticColors().background.copy(alpha = 0.94f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                                .clearAndSetSemantics {},
                                        ) {
                                            Text(
                                                text = bar.valueLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = nudgeySemanticColors().lime,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (empty) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topInset, bottom = bottomInset)
                                .background(nudgeySemanticColors().background.copy(alpha = 0.38f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = emptyText,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = nudgeySemanticColors().textMuted,
                                modifier = Modifier.padding(horizontal = NudgeySpacing.Small),
                            )
                        }
                    }
                }
            }
            }
        }
        }
    }
}

/** Maps a horizontal position in the plot to a bar index, or -1 when empty. */
internal fun progressScrubIndex(x: Float, width: Float, count: Int): Int {
    if (count <= 0 || width <= 0f) return -1
    return floor((x / width) * count).toInt().coerceIn(0, count - 1)
}

@Composable
private fun ProgressChartTable(
    bars: List<ProgressBarData>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        bars.forEachIndexed { index, bar ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = bar.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = nudgeySemanticColors().text,
                )
                Text(
                    text = bar.valueLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = nudgeySemanticColors().textMuted,
                )
            }
            if (index != bars.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(nudgeySemanticColors().borderSoft.copy(alpha = 0.16f)),
                )
            }
        }
    }
}

/**
 * Scrub-the-Tide: the ecosystem replacement for the weekly bars. Water
 * columns stand on a wave baseline, a horizontal drag (or tap) lifts the
 * selected column while the wave line follows it through the draw scope,
 * and a tooltip card narrates the selected day. Every column also carries
 * slider semantics, reusing the bar chart's pattern. Under reduced motion
 * the drag is replaced by tappable column buttons with visible values.
 * No ambient clock is read, so scrubbing never recomposes from a frame.
 */
@Composable
internal fun TideChart(
    points: List<ChartPoint>,
    emptyText: String,
    modifier: Modifier = Modifier,
) {
    val fontScale = LocalDensity.current.fontScale
    val chartHeight = progressChartHeight(fontScale)
    val haptics = rememberNudgeyHaptics()
    val reduceMotion = rememberReduceMotion()
    val semantic = nudgeySemanticColors()
    var selectedIndex by remember(points) { mutableIntStateOf(-1) }
    var showTable by remember { mutableStateOf(false) }

    fun select(index: Int) {
        if (points.isEmpty() || index == selectedIndex) return
        selectedIndex = index
        haptics.perform(NudgeyHaptic.SELECTION)
    }

    val maxMinutes = points.maxOfOrNull { it.minutes } ?: 0
    val axisMax = max(60, ((maxMinutes + 29) / 30) * 30)
    val empty = points.all { it.minutes <= 0 }
    val labels = points.map { progressChartLabel(it.label) }
    val valueLabels = points.map { progressDuration(it.minutes) }
    val sessionLabels = points.map {
        pluralStringResource(Res.plurals.progress_sessions_count, it.sessions, it.sessions)
    }
    val descriptions = points.indices.map { index ->
        labels[index] + " · " + valueLabels[index] + " · " + sessionLabels[index]
    }
    val fractions = points.map { point ->
        if (axisMax == 0) 0f else point.minutes.toFloat() / axisMax
    }
    val tables = points.indices.map { index ->
        ProgressBarData(
            label = labels[index],
            valueLabel = valueLabels[index],
            fraction = fractions[index],
            description = descriptions[index],
        )
    }
    val displayIndex = when {
        points.isEmpty() -> -1
        selectedIndex in points.indices -> selectedIndex
        else -> points.lastIndex
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = { showTable = !showTable },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("progress_chart_table_toggle"),
            ) {
                Text(
                    text = stringResource(
                        if (showTable) Res.string.progress_chart_hide_table
                        else Res.string.progress_chart_view_table,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = semantic.textMuted,
                )
            }
        }
        AnimatedContent(
            targetState = showTable,
            transitionSpec = {
                val duration = motionDuration(NudgeyMotion.Standard, reduceMotion)
                (fadeIn(tween(duration)) + expandVertically(
                    tween(duration),
                    expandFrom = Alignment.Top,
                )) togetherWith (fadeOut(tween(duration)) + shrinkVertically(
                    tween(duration),
                    shrinkTowards = Alignment.Top,
                ))
            },
            label = "tideChartTableToggle",
        ) { table ->
            if (table) {
                ProgressChartTable(
                    bars = tables,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("progress_chart_table"),
                )
            } else {
                // Time always flows left to right, even in an RTL locale.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (displayIndex in points.indices) {
                            Box(
                                modifier = Modifier
                                    .clip(NudgeyRadius.PillShape)
                                    .background(semantic.background.copy(alpha = 0.94f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("progress_tide_tooltip"),
                            ) {
                                Text(
                                    text = descriptions[displayIndex],
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                    color = semantic.lime,
                                    maxLines = 1,
                                )
                            }
                            Spacer(modifier = Modifier.height(NudgeySpacing.XSmall))
                        }
                        if (reduceMotion) {
                            TideReducedMotionColumns(
                                points = points,
                                labels = labels,
                                valueLabels = valueLabels,
                                descriptions = descriptions,
                                fractions = fractions,
                                selectedIndex = displayIndex,
                                onSelect = ::select,
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(chartHeight)
                                    .testTag("progress_tide_chart")
                                    .pointerInput(points) {
                                        detectHorizontalDragGestures(
                                            onDragStart = { offset ->
                                                select(
                                                    scrubIndexFor(offset.x, size.width.toFloat(), points.size),
                                                )
                                            },
                                            onHorizontalDrag = { change, _ ->
                                                select(
                                                    scrubIndexFor(
                                                        change.position.x,
                                                        size.width.toFloat(),
                                                        points.size,
                                                    ),
                                                )
                                            },
                                        )
                                    }
                                    .pointerInput(points) {
                                        detectTapGestures { offset ->
                                            select(
                                                scrubIndexFor(offset.x, size.width.toFloat(), points.size),
                                            )
                                        }
                                    },
                            ) {
                                val columnColor = semantic.teal.copy(alpha = 0.85f)
                                val selectedColor = semantic.lime
                                val waveColor = semantic.lime.copy(alpha = 0.55f)
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawTide(
                                        fractions = fractions,
                                        selectedIndex = displayIndex,
                                        columnColor = columnColor,
                                        selectedColor = selectedColor,
                                        waveColor = waveColor,
                                    )
                                }
                                // Per-day slider semantics over the plot; the
                                // boxes carry no pointer input, so drags and
                                // taps still reach the container above.
                                Row(modifier = Modifier.fillMaxSize()) {
                                    points.indices.forEach { index ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .testTag("progress_tide_column_${labels[index]}")
                                                .semantics {
                                                    contentDescription = descriptions[index]
                                                    progressBarRangeInfo = ProgressBarRangeInfo(
                                                        fractions[index].coerceIn(0f, 1f),
                                                        0f..1f,
                                                    )
                                                    selected = index == displayIndex
                                                },
                                        )
                                    }
                                }
                                if (empty && points.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(semantic.background.copy(alpha = 0.38f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = emptyText,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = semantic.textMuted,
                                            modifier = Modifier.padding(horizontal = NudgeySpacing.Small),
                                        )
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                labels.forEach { label ->
                                    Text(
                                        text = label,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(top = NudgeySpacing.XSmall),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = semantic.textMuted,
                                        maxLines = 1,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    )
                                }
                            }
                        }
                        if (points.isEmpty()) {
                            Text(
                                text = emptyText,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = semantic.textMuted,
                                modifier = Modifier.padding(vertical = NudgeySpacing.Small),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TideReducedMotionColumns(
    points: List<ChartPoint>,
    labels: List<String>,
    valueLabels: List<String>,
    descriptions: List<String>,
    fractions: List<Float>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val semantic = nudgeySemanticColors()
    // Above the threshold each column keeps a 48dp target in a horizontally
    // scrollable row; at or below it the columns share the width equally.
    val scrollable = tideNeedsHorizontalScroll(points.size)
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.horizontalScroll(scrollState) else Modifier),
    ) {
        points.indices.forEach { index ->
            val isSelected = index == selectedIndex
            Column(
                modifier = Modifier
                    .then(
                        if (scrollable) Modifier.widthIn(min = 48.dp) else Modifier.weight(1f),
                    )
                    .heightIn(min = 48.dp)
                    .testTag("progress_tide_column_${labels[index]}")
                    .clip(RoundedCornerShape(NudgeyRadius.Medium))
                    .clickable(role = Role.Button) { onSelect(index) }
                    .semantics {
                        contentDescription = descriptions[index]
                        progressBarRangeInfo = ProgressBarRangeInfo(
                            fractions[index].coerceIn(0f, 1f),
                            0f..1f,
                        )
                        selected = isSelected
                    }
                    .padding(horizontal = 2.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = valueLabels[index],
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (isSelected) semantic.lime else semantic.textMuted,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .width(14.dp)
                        .height(48.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fractions[index].coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                if (isSelected) semantic.lime
                                else semantic.teal.copy(alpha = 0.85f),
                            ),
                    )
                }
                Text(
                    text = labels[index],
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = semantic.textMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun DrawScope.drawTide(
    fractions: List<Float>,
    selectedIndex: Int,
    columnColor: androidx.compose.ui.graphics.Color,
    selectedColor: androidx.compose.ui.graphics.Color,
    waveColor: androidx.compose.ui.graphics.Color,
) {
    if (fractions.isEmpty() || size.width <= 0f) return
    val baselineY = size.height - 4.dp.toPx()
    val plotTop = 10.dp.toPx()
    val plotHeight = (baselineY - plotTop).coerceAtLeast(0f)
    val slot = size.width / fractions.size
    val columnWidth = (slot * 0.55f).coerceAtLeast(2.dp.toPx())
    val centers = FloatArray(fractions.size)
    val tops = FloatArray(fractions.size)

    fractions.forEachIndexed { index, fraction ->
        val centerX = slot * (index + 0.5f)
        val lift = if (index == selectedIndex) 1.12f else 1f
        val height = (plotHeight * fraction.coerceIn(0f, 1f) * lift)
            .coerceAtLeast(if (fraction > 0f) 3.dp.toPx() else 2.dp.toPx())
        val topY = (baselineY - height).coerceAtLeast(plotTop)
        centers[index] = centerX
        tops[index] = topY
        drawRoundRect(
            color = if (index == selectedIndex) selectedColor else columnColor,
            topLeft = Offset(centerX - columnWidth / 2f, topY),
            size = Size(columnWidth, baselineY - topY),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(columnWidth / 2f),
        )
    }

    // Wave baseline the columns stand on.
    val baseline = Path().apply {
        moveTo(0f, baselineY)
        val steps = max(4, fractions.size * 4)
        for (step in 1..steps) {
            val x = size.width * step / steps
            val y = baselineY - kotlin.math.sin(step * 1.7f) * 2.dp.toPx()
            lineTo(x, y)
        }
    }
    drawPath(baseline, color = waveColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

    // Tide line through the column tops; it lifts with the selected column.
    if (fractions.size > 1) {
        val wave = Path().apply {
            moveTo(centers[0], tops[0])
            for (index in 1 until fractions.lastIndex) {
                val midX = (centers[index] + centers[index + 1]) / 2f
                val midY = (tops[index] + tops[index + 1]) / 2f
                quadraticTo(centers[index], tops[index], midX, midY)
            }
            lineTo(centers[fractions.lastIndex], tops[fractions.lastIndex])
        }
        drawPath(wave, color = waveColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }

    if (selectedIndex in fractions.indices) {
        val center = Offset(centers[selectedIndex], tops[selectedIndex])
        drawCircle(color = selectedColor, radius = 5.dp.toPx(), center = center)
        drawCircle(
            color = selectedColor.copy(alpha = 0.45f),
            radius = 9.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )
    }
}

@Composable
internal fun ProgressBreakdownDonut(
    slices: List<FocusBreakdownSlice>,
    totalMinutes: Int,
    modifier: Modifier = Modifier,
) {
    val colors = listOf(
        FocusBand.DEEP to nudgeySemanticColors().lime,
        FocusBand.STEADY to progressGreen(),
        FocusBand.SHORT to nudgeySemanticColors().teal,
    )
    val trackColor = nudgeySemanticColors().borderSoft.copy(alpha = 0.07f)
    val accentColor = nudgeySemanticColors().lime
    val breakdownTitle = stringResource(Res.string.progress_focus_breakdown)
    val sliceSummaries = slices.map { slice ->
        breakdownLabel(slice.band) + " " + progressPercent(slice.percent)
    }
    val breakdownSummary = breakdownTitle + ": " + sliceSummaries.joinToString()
    val reduceMotion = rememberReduceMotion()
    var showTable by remember { mutableStateOf(false) }
    // One reveal per data set; slices sweep in sequence inside the draw lambda.
    val dataKey = remember(slices) {
        slices.joinToString("|") { "${it.band.name}:${it.percent}:${it.minutes}" }
    }
    val reveal = remember(dataKey) { Animatable(0f) }
    val revealState = reveal.asState()
    LaunchedEffect(dataKey, reduceMotion) {
        if (reduceMotion) {
            reveal.snapTo(1f)
        } else {
            reveal.animateTo(1f, tween(NudgeyMotion.Slow, easing = NudgeyMotion.EnterEasing))
        }
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = { showTable = !showTable },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("progress_breakdown_table_toggle"),
            ) {
                Text(
                    text = stringResource(
                        if (showTable) Res.string.progress_chart_hide_table
                        else Res.string.progress_chart_view_table,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = nudgeySemanticColors().textMuted,
                )
            }
        }
        AnimatedContent(
            targetState = showTable,
            transitionSpec = {
                val duration = motionDuration(NudgeyMotion.Standard, reduceMotion)
                (fadeIn(tween(duration)) + expandVertically(
                    tween(duration),
                    expandFrom = Alignment.Top,
                )) togetherWith (fadeOut(tween(duration)) + shrinkVertically(
                    tween(duration),
                    shrinkTowards = Alignment.Top,
                ))
            },
            label = "progressBreakdownTableToggle",
        ) { table ->
        if (table) {
            ProgressBreakdownTable(
                slices = slices,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("progress_breakdown_table"),
            )
        } else {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
                    val progress = revealState.value
                    slices.forEachIndexed { index, slice ->
                        val sweep = (slice.percent / 100f) * 360f
                        val grown = sweep * chartStaggeredProgress(progress, index, slices.size)
                        if (grown > 3f) {
                            drawArc(
                                color = colors.firstOrNull { it.first == slice.band }?.second ?: accentColor,
                                startAngle = start + 1.5f,
                                sweepAngle = grown - 3f,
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
                    color = nudgeySemanticColors().text,
                )
                Text(
                    text = stringResource(Res.string.progress_breakdown_total),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = nudgeySemanticColors().textMuted,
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
                    color = nudgeySemanticColors().textMuted,
                )
            } else {
                slices.forEach { slice ->
                    val color = colors.firstOrNull { it.first == slice.band }?.second ?: nudgeySemanticColors().lime
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(8.dp).clip(CircleShape).background(color),
                        )
                        Text(
                            text = breakdownLabel(slice.band),
                            modifier = Modifier.weight(1f).padding(start = 7.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = nudgeySemanticColors().textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = progressDuration(slice.minutes),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = nudgeySemanticColors().text,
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
        }
    }
}

@Composable
private fun breakdownLabel(band: FocusBand): String = when (band) {
    FocusBand.DEEP -> stringResource(Res.string.progress_breakdown_deep)
    FocusBand.STEADY -> stringResource(Res.string.progress_breakdown_steady)
    FocusBand.SHORT -> stringResource(Res.string.progress_breakdown_quick)
}