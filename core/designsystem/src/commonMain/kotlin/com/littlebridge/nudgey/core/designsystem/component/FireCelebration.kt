package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.cos
import kotlin.math.sin

/** The bloom and embers settle in under one second; it never loops. */
private const val CELEBRATION_MILLIS = 900

/** Frozen frame for reduced motion and low-RAM devices. */
private const val STATIC_PROGRESS = 0.62f

private data class CelebrationEmber(
    val angleDegrees: Float,
    val distanceFraction: Float,
    val radiusFraction: Float,
    val phase: Float,
)

/**
 * A sparse ring of embers; angles are deliberately uneven so the bloom does
 * not read as a mechanical starburst.
 */
private val celebrationEmbers = listOf(
    CelebrationEmber(18f, 0.34f, 0.030f, 0.0f),
    CelebrationEmber(74f, 0.42f, 0.022f, 1.3f),
    CelebrationEmber(128f, 0.30f, 0.026f, 2.6f),
    CelebrationEmber(171f, 0.44f, 0.018f, 3.9f),
    CelebrationEmber(219f, 0.36f, 0.028f, 5.2f),
    CelebrationEmber(263f, 0.40f, 0.020f, 0.7f),
    CelebrationEmber(312f, 0.32f, 0.025f, 2.0f),
    CelebrationEmber(347f, 0.43f, 0.017f, 4.4f),
)

/**
 * Fire's one-shot completion bloom: a short radial glow plus a few embers.
 *
 * It is only rendered on existing completion surfaces, never on cards or list
 * rows. The reveal is a single [Animatable] driven once; reduced motion and
 * low-RAM devices get the same artwork frozen at a stable frame instead of a
 * running animation. The canvas is decorative and never consumes input.
 */
@Composable
fun FireCelebration(modifier: Modifier = Modifier) {
    val theme = nudgeyTheme()
    if (!theme.id.isFire) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    val animate = !reduceMotion && !LocalNudgeyLowRam.current
    val reveal = remember { Animatable(if (animate) 0f else STATIC_PROGRESS) }
    LaunchedEffect(animate) {
        if (animate) {
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = CELEBRATION_MILLIS,
                    easing = NudgeyMotion.EnterEasing,
                ),
            )
        } else {
            reveal.snapTo(STATIC_PROGRESS)
        }
    }

    Canvas(modifier = modifier.testTag("fire_completion_glow")) {
        val progress = reveal.value
        val center = Offset(size.width / 2f, size.height / 2f)
        val bloomRadius = size.minDimension * (0.20f + 0.36f * progress)
        val bloomAlpha = 0.50f * (1f - progress * 0.60f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accentTertiary.copy(alpha = bloomAlpha),
                    palette.accent.copy(alpha = bloomAlpha * 0.65f),
                    Color.Transparent,
                ),
                center = center,
                radius = bloomRadius,
            ),
            radius = bloomRadius,
            center = center,
        )

        val travel = size.minDimension * (0.06f + 0.22f * progress)
        val emberAlpha = (1f - progress).coerceIn(0f, 1f)
        celebrationEmbers.forEachIndexed { index, ember ->
            val angle = Math.toRadians(
                (ember.angleDegrees + progress * 12f).toDouble(),
            )
            val distance = size.minDimension * ember.distanceFraction + travel
            val twinkle = 0.70f + 0.30f * sin(progress * 6.2832f + ember.phase).toFloat()
            val color = when (index % 3) {
                0 -> palette.accentTertiary
                1 -> palette.accent
                else -> palette.accentSecondary
            }
            drawCircle(
                color = color.copy(
                    alpha = (color.alpha * emberAlpha * twinkle).coerceIn(0f, 1f),
                ),
                radius = size.minDimension * ember.radiusFraction,
                center = Offset(
                    x = center.x + cos(angle).toFloat() * distance,
                    y = center.y + sin(angle).toFloat() * distance,
                ),
            )
        }
    }
}
