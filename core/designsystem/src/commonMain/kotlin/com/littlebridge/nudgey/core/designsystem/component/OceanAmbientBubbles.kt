package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.sin

private data class AmbientBubble(
    val x: Float,
    val radius: Float,
    val phase: Float,
)

private val oceanBubbles = listOf(
    AmbientBubble(0.10f, 9f, 0.05f),
    AmbientBubble(0.18f, 4f, 0.42f),
    AmbientBubble(0.27f, 6f, 0.74f),
    AmbientBubble(0.34f, 3f, 0.22f),
    AmbientBubble(0.63f, 5f, 0.58f),
    AmbientBubble(0.72f, 8f, 0.12f),
    AmbientBubble(0.79f, 4f, 0.66f),
    AmbientBubble(0.88f, 6f, 0.34f),
    AmbientBubble(0.93f, 3f, 0.86f),
    AmbientBubble(0.06f, 5f, 0.62f),
    AmbientBubble(0.55f, 3f, 0.90f),
    AmbientBubble(0.45f, 2f, 0.50f),
)

/**
 * Ocean's ambient bubble field, shared by the splash and the app shell.
 *
 * The animation lives in one canvas above the screen content, so every Ocean
 * surface inherits it without per-screen animation instances. It is purely
 * decorative, never consumes input, and freezes at a stable phase when the
 * user asks for reduced motion or the device is low on RAM — those cases skip
 * the infinite transition entirely instead of ticking frames for a static art.
 */
@Composable
fun OceanAmbientBubbles(
    modifier: Modifier = Modifier,
    alphaScale: Float = 0.55f,
) {
    val theme = nudgeyTheme()
    if (!theme.id.isOcean) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    // Low-RAM devices and reduced-motion users get the same artwork at a fixed
    // phase, without paying for a running infinite transition.
    val animate = !reduceMotion && !LocalNudgeyLowRam.current
    val progress = if (animate) {
        rememberInfiniteTransition(label = "oceanAmbientBubbles").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Bubbles,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "oceanAmbientRise",
        )
    } else null
    val fill = palette.accentInk.copy(alpha = 0.07f * alphaScale)
    val stroke = palette.accentInk.copy(alpha = 0.20f * alphaScale)

    Canvas(modifier = modifier.testTag("theme_ambient_bubbles")) {
        val phase = progress?.value ?: 0.42f
        oceanBubbles.forEach { bubble ->
            val rise = (phase + bubble.phase) % 1f
            val x = size.width * bubble.x + sin((rise * 6.28f) + bubble.phase * 6.28f) * 14f
            val y = size.height * (1.08f - rise * 1.16f)
            val center = Offset(x, y)
            drawCircle(color = fill, radius = bubble.radius, center = center)
            drawCircle(
                color = stroke,
                radius = bubble.radius,
                center = center,
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }
    }
}
