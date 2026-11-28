package com.littlebridge.nudgey.core.designsystem.component.loader

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme

/**
 * Palette-driven loading components (task_10 D-12).
 *
 * Rule: screens use this family instead of bare `CircularProgressIndicator`
 * or hand-rolled glows, so every loading surface follows the active theme.
 * Forest values are identical to the previous hand-drawn glows/spinners.
 */

/** Circular indeterminate loader tinted with the theme accent. */
@Composable
fun NudgeyCircularLoader(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Dp = 3.dp,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    if (reduceMotion) {
        // A fixed arc still reads as "loading" without the indeterminate spin.
        CircularProgressIndicator(
            progress = { 0.25f },
            modifier = modifier.size(size),
            color = palette.accent,
            trackColor = palette.glassBorderTop,
            strokeWidth = strokeWidth,
        )
    } else {
        CircularProgressIndicator(
            modifier = modifier.size(size),
            color = palette.accent,
            trackColor = palette.glassBorderTop,
            strokeWidth = strokeWidth,
        )
    }
}

/** Breathing accent dot — replaces hand-rolled focus-session pulses. */
@Composable
fun NudgeyGlassPulse(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    // Reduced motion gets a still dot and never registers the loop. Hold the
    // animation as a State so frames update the layer, not composition.
    val progress: State<Float> = if (reduceMotion) {
        rememberUpdatedState(0f)
    } else {
        rememberInfiniteTransition(label = "nudgeyGlassPulse").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Pulse,
                    easing = NudgeyMotion.StandardEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulseProgress",
        )
    }
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                val t = progress.value
                scaleX = 0.85f + 0.35f * t
                scaleY = 0.85f + 0.35f * t
                alpha = 0.55f + 0.45f * t
            }
            .clip(CircleShape)
            .background(palette.accentGlow),
    )
}

/** Glass sheen sweeping across skeleton placeholders. */
@Composable
fun NudgeyShimmer(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(NudgeyRadius.Small),
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    // Reduced motion parks the sheen off-canvas; no loop is registered. Hold
    // the sweep as a State and read it in drawBehind so frames only redraw.
    val sweepState: State<Float> = if (reduceMotion) {
        rememberUpdatedState(1.5f)
    } else {
        rememberInfiniteTransition(label = "nudgeyShimmer").animateFloat(
            initialValue = -1f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Shimmer,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "shimmerSweep",
        )
    }
    val gradientColors = remember(palette) {
        listOf(Color.Transparent, palette.glassBorderTop, Color.Transparent)
    }
    Box(
        modifier
            .clip(shape)
            .drawBehind {
                val sweep = sweepState.value
                drawRect(palette.glassTintTop)
                val startX = size.width * sweep - size.width
                drawRect(
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(startX, 0f),
                        end = Offset(startX + size.width, size.height),
                    ),
                )
            },
    )
}
