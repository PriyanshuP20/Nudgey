package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.component.drawOceanFish
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.sin

/**
 * A fish joins the home aquarium every five completed focus sessions, up to a
 * small school. The count is cumulative, so focusing is the only way to grow it.
 */
internal fun homeFishCount(totalFocusSessions: Int): Int =
    (1 + totalFocusSessions.coerceAtLeast(0) / 4).coerceAtMost(10)

/**
 * Slow, ambient school behind the Home content. One shared transition draws
 * every fish; Forest/White/Dark render nothing. Reduced motion parks the school
 * at stable positions instead of swimming.
 */
@Composable
internal fun OceanHomeAquarium(
    totalFocusSessions: Int,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    if (!theme.id.isOcean) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    val transition = rememberInfiniteTransition(label = "homeAquarium")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = NudgeyMotion.Ambient.MaxDrift,
                easing = NudgeyMotion.Linear,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "homeAquariumSwim",
    )
    val fishCount = homeFishCount(totalFocusSessions)
    val bodyColors = listOf(
        palette.danger,
        palette.accent,
        palette.accentSecondary,
        palette.textHigh,
    )

    Canvas(
        modifier = modifier
            .testTag("home_aquarium"),
    ) {
        repeat(fishCount) { index ->
            val direction = if (index % 2 == 0) 1f else -1f
            val phase = (
                (if (reduceMotion) 0.18f + index * 0.16f else progress) +
                    index * 0.17f
                ) % 1f
            val x = if (direction > 0f) {
                size.width * (-0.18f + phase * 1.36f)
            } else {
                size.width * (1.18f - phase * 1.36f)
            }
            // Keep the school in the open header water instead of behind the
            // Home cards, so every collected fish is visible.
            val y = size.height * (0.07f + 0.048f * (index % 3)) +
                sin((phase * 6.28f) + index) * size.height * 0.012f
            val length = (17 + (index % 3) * 5).dp.toPx()
            val body = bodyColors[index % bodyColors.size]
            drawOceanFish(
                center = Offset(x, y),
                length = length,
                bodyColor = body.copy(alpha = 0.62f),
                finColor = palette.accentSecondary.copy(alpha = 0.50f),
                stripeColor = palette.textHigh.copy(alpha = 0.68f),
                eyeColor = palette.textHigh.copy(alpha = 0.90f),
                pupilColor = palette.backdropGradient.last(),
                rotationDegrees = if (direction > 0f) 0f else 180f,
                tailPhase = if (reduceMotion) 0.9f else progress * 6.28f * 3f + index,
            )
        }
    }
}
