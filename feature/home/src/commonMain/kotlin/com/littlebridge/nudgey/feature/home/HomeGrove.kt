package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.sin

/**
 * A firefly joins the Home grove every five completed focus sessions, up to a
 * small gathering. The count is cumulative, so focusing is the only way to
 * grow it — the Forest counterpart to [homeFishCount].
 */
internal fun homeFireflyCount(totalFocusSessions: Int): Int =
    (1 + totalFocusSessions.coerceAtLeast(0) / 5).coerceAtMost(6)

/** Quantised twinkle shades; enough steps for a smooth glow without per-frame colors. */
private const val FireflyTwinkleSteps = 12

/**
 * Slow, ambient fireflies behind the Home content. One shared transition draws
 * every firefly; Ocean/White/Dark render nothing. Reduced motion parks the
 * gathering at stable phases and skips the transition entirely.
 */
@Composable
internal fun ForestHomeGrove(
    totalFocusSessions: Int,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    if (!theme.id.isForest) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    // Hold the loop as a State so frame updates redraw the Canvas instead of
    // recomposing this composable. A static phase is all reduced motion needs.
    val progress: State<Float> = if (reduceMotion) {
        rememberUpdatedState(0.18f)
    } else {
        rememberInfiniteTransition(label = "homeGrove").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.SlowDrift,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "homeGroveWander",
        )
    }
    val fireflyCount = homeFireflyCount(totalFocusSessions)
    // Cache the alpha variants (and their gradient lists) per palette/count so
    // the draw loop never allocates a Color or a list on every frame.
    val haloGradients = remember(palette, fireflyCount) {
        List(FireflyTwinkleSteps) { step ->
            val twinkle = step.toFloat() / (FireflyTwinkleSteps - 1)
            listOf(
                palette.accentGlow.copy(alpha = 0.12f + 0.13f * twinkle),
                Color.Transparent,
            )
        }
    }
    val coreColors = remember(palette, fireflyCount) {
        List(FireflyTwinkleSteps) { step ->
            val twinkle = step.toFloat() / (FireflyTwinkleSteps - 1)
            palette.accentInk.copy(alpha = 0.38f + 0.36f * twinkle)
        }
    }

    Canvas(
        modifier = modifier
            .testTag("home_grove"),
    ) {
        val animatedPhase = progress.value
        repeat(fireflyCount) { index ->
            val direction = if (index % 2 == 0) 1f else -1f
            val phase = (
                (if (reduceMotion) 0.18f + index * 0.16f else animatedPhase) +
                    index * 0.17f
                ) % 1f
            val x = if (direction > 0f) {
                size.width * (-0.14f + phase * 1.28f)
            } else {
                size.width * (1.14f - phase * 1.28f)
            }
            // Keep the gathering in the open header air instead of behind the
            // Home cards, so every collected firefly is visible.
            val y = size.height * (0.06f + 0.05f * (index % 3)) +
                sin((phase * 6.28f) + index) * size.height * 0.014f
            val center = Offset(x, y)
            val haloRadius = (6 + (index % 3) * 3).dp.toPx() * 2.6f
            // Whole twinkle cycles per loop keep the glow continuous at the
            // 24 s restart (no derivative flip or brightness jump).
            val twinkleCycles = 2 + (index % 2)
            val twinkle = 0.5f + 0.5f * sin(
                (if (reduceMotion) 0.9f else animatedPhase) * 6.28f * twinkleCycles + index * 1.9f,
            )
            val shade = (twinkle * (FireflyTwinkleSteps - 1))
                .toInt()
                .coerceIn(0, FireflyTwinkleSteps - 1)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = haloGradients[shade],
                    center = center,
                    radius = haloRadius,
                ),
                radius = haloRadius,
                center = center,
            )
            drawCircle(
                color = coreColors[shade],
                radius = (6 + (index % 3) * 3).dp.toPx() * 0.28f,
                center = center,
            )
        }
    }
}
