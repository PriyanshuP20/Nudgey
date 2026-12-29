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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.sin

/**
 * One ember in the Fire ambient field. Positions are screen fractions; the
 * phases keep every ember's rise, sway and twinkle out of step with the rest.
 */
private data class AmbientEmber(
    val x: Float,
    val radius: Float,
    val risePhase: Float,
    val swayPhase: Float,
    val twinklePhase: Float,
    val swayAmplitude: Float,
    val gold: Boolean = false,
)

private val fireEmbers = listOf(
    AmbientEmber(0.08f, 2.4f, 0.02f, 0.17f, 0.41f, 5f),
    AmbientEmber(0.17f, 1.8f, 0.36f, 0.62f, 0.08f, 7f),
    AmbientEmber(0.26f, 3.1f, 0.71f, 0.29f, 0.77f, 4f, gold = true),
    AmbientEmber(0.33f, 1.5f, 0.18f, 0.83f, 0.52f, 8f),
    AmbientEmber(0.41f, 2.7f, 0.55f, 0.06f, 0.23f, 6f),
    AmbientEmber(0.48f, 2.0f, 0.89f, 0.71f, 0.91f, 5f, gold = true),
    AmbientEmber(0.56f, 1.6f, 0.27f, 0.44f, 0.14f, 9f),
    AmbientEmber(0.63f, 2.9f, 0.63f, 0.92f, 0.68f, 6f),
    AmbientEmber(0.71f, 2.1f, 0.11f, 0.38f, 0.35f, 7f, gold = true),
    AmbientEmber(0.78f, 1.4f, 0.47f, 0.75f, 0.82f, 5f),
    AmbientEmber(0.85f, 2.6f, 0.83f, 0.21f, 0.57f, 8f),
    AmbientEmber(0.92f, 1.7f, 0.32f, 0.57f, 0.04f, 4f),
    AmbientEmber(0.13f, 1.9f, 0.68f, 0.88f, 0.46f, 6f),
    AmbientEmber(0.68f, 1.5f, 0.94f, 0.12f, 0.72f, 9f, gold = true),
    AmbientEmber(0.89f, 2.2f, 0.52f, 0.49f, 0.19f, 5f),
)

/**
 * Ember's ambient ember field, shared by the splash and the app shell.
 *
 * The counterpart to [ForestAmbientFireflies] and [OceanAmbientBubbles]: one
 * canvas above the screen content, so every Fire surface inherits the molten
 * glow and rising embers without per-screen animation instances. A very low
 * alpha radial bloom anchors the top of the screen while sparse embers rise
 * on individual phases and twinkle independently. The whole atmosphere runs on
 * a single infinite transition whose phase is read only inside the draw pass,
 * so it never recomposes the host screen; reduced motion and low-RAM devices
 * skip the transition entirely and draw a stable phase.
 */
@Composable
fun FireAmbientEmbers(
    modifier: Modifier = Modifier,
    alphaScale: Float = 0.7f,
) {
    val theme = nudgeyTheme()
    if (!theme.id.isFire) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    // See OceanAmbientBubbles: a static field must not keep an infinite
    // transition alive on low-RAM devices or under reduced motion.
    val animate = !reduceMotion && !LocalNudgeyLowRam.current
    val progress = if (animate) {
        rememberInfiniteTransition(label = "fireAmbientEmbers").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Embers,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "fireAmbientRise",
        )
    } else null

    Canvas(modifier = modifier.testTag("theme_ambient_embers")) {
        val phase = progress?.value ?: 0.3f
        val wave = phase * 6.2832f
        // The slow molten glow belongs to this same canvas instead of a second
        // infinite transition. It breathes on the share of the loop and stays
        // very low alpha so text and cards stay readable; the brief calls for
        // illumination, not a lava lamp.
        val glowBreathe = 0.88f + 0.12f * sin(wave - 1.5708f)
        val glowCenter = Offset(size.width * 0.5f, size.height * 0.04f)
        val glowRadius = size.width * 0.9f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accentGlow.copy(alpha = 0.10f * alphaScale * glowBreathe),
                    palette.accent.copy(alpha = 0.04f * alphaScale * glowBreathe),
                    Color.Transparent,
                ),
                center = glowCenter,
                radius = glowRadius,
            ),
            radius = glowRadius,
            center = glowCenter,
        )

        fireEmbers.forEach { ember ->
            // Each ember rises on its own offset so the field never pulses in
            // unison; wrapping the loop keeps the cycle seamless.
            val rise = (phase + ember.risePhase) % 1f
            // Fade in from the basalt and out near the top instead of popping.
            val envelope = sin(rise * 3.1416f)
            if (envelope <= 0.001f) return@forEach
            val sway = sin(wave * 2.3f + ember.swayPhase * 6.2832f) +
                sin(wave * 0.9f + ember.swayPhase * 3.7f) * 0.4f
            val x = size.width * ember.x + sway * ember.swayAmplitude.dp.toPx()
            val y = size.height * (1.04f - rise * 1.14f)
            val twinkle = 0.5f + 0.5f * sin(
                wave * (3f + ember.twinklePhase * 4f) + ember.twinklePhase * 6.2832f,
            )
            val center = Offset(x, y)
            val haloRadius = ember.radius.dp.toPx() * 3.2f
            val haloAlpha = (0.08f + 0.12f * twinkle) * envelope * alphaScale
            val core = if (ember.gold) palette.accentTertiary else palette.accent
            val coreAlpha = (0.26f + 0.36f * twinkle) * envelope * alphaScale

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentGlow.copy(alpha = haloAlpha),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = haloRadius,
                ),
                radius = haloRadius,
                center = center,
            )
            drawCircle(
                color = core.copy(alpha = coreAlpha),
                radius = (ember.radius.dp.toPx() * 0.38f).coerceAtLeast(0.75f),
                center = center,
            )
        }
    }
}
