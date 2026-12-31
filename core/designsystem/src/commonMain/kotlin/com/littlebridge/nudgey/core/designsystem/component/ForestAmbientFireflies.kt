package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyAmbientClock
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyAmbientMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * One firefly in the Forest ambient field. Positions are screen fractions; the
 * phases keep every firefly's wander and twinkle out of step with the rest.
 */
private data class AmbientFirefly(
    val x: Float,
    val y: Float,
    val haloRadius: Float,
    val wanderPhase: Float,
    val twinklePhase: Float,
    val wanderAmplitude: Float,
)

private val forestFireflies = listOf(
    AmbientFirefly(0.12f, 0.18f, 5f, 0.05f, 0.10f, 14f),
    AmbientFirefly(0.24f, 0.09f, 3.5f, 0.42f, 0.68f, 10f),
    AmbientFirefly(0.36f, 0.26f, 6f, 0.74f, 0.31f, 16f),
    AmbientFirefly(0.48f, 0.07f, 4f, 0.22f, 0.84f, 11f),
    AmbientFirefly(0.60f, 0.21f, 5.5f, 0.58f, 0.47f, 15f),
    AmbientFirefly(0.71f, 0.10f, 4f, 0.12f, 0.19f, 12f),
    AmbientFirefly(0.82f, 0.24f, 6f, 0.66f, 0.92f, 17f),
    AmbientFirefly(0.92f, 0.12f, 3.5f, 0.34f, 0.55f, 9f),
    AmbientFirefly(0.06f, 0.44f, 5f, 0.86f, 0.27f, 14f),
    AmbientFirefly(0.30f, 0.55f, 3.5f, 0.15f, 0.72f, 10f),
    AmbientFirefly(0.55f, 0.62f, 4.5f, 0.49f, 0.05f, 13f),
    AmbientFirefly(0.78f, 0.52f, 3.5f, 0.77f, 0.61f, 9f),
    AmbientFirefly(0.44f, 0.78f, 4f, 0.29f, 0.38f, 11f),
    AmbientFirefly(0.68f, 0.85f, 5f, 0.63f, 0.15f, 14f),
    // Extra field for tall screens: fills the mid/lower gaps so the ambience
    // reads on every surface instead of clustering near the top.
    AmbientFirefly(0.18f, 0.68f, 4.5f, 0.91f, 0.44f, 12f),
    AmbientFirefly(0.40f, 0.38f, 5.5f, 0.37f, 0.81f, 15f),
    AmbientFirefly(0.86f, 0.70f, 4f, 0.58f, 0.24f, 10f),
    AmbientFirefly(0.62f, 0.93f, 4.5f, 0.71f, 0.66f, 13f),
)

/**
 * Wandering offset for one firefly at [phase] (0..1 over the drawn loop).
 *
 * Every harmonic is a whole number of cycles per loop, so phase wrapping from
 * 1 back to 0 is seamless: the firefly never teleports or shakes at the loop
 * boundary. Pure so the loop continuity is host-testable.
 */
internal fun forestFireflyWanderOffset(
    phase: Float,
    wanderPhase: Float,
    amplitude: Float,
): Offset {
    val wave = phase * 6.2832f
    return Offset(
        x = sin(wave + wanderPhase) * amplitude +
            sin(wave * 2f + wanderPhase * 3.7f) * amplitude * 0.35f,
        y = cos(wave * 2f + wanderPhase * 2.1f) * amplitude * 0.55f +
            sin(wave + wanderPhase) * amplitude * 0.45f,
    )
}

/**
 * Twinkle brightness (0..1) for one firefly at [phase]. Whole twinkle cycles
 * per loop keep the glow continuous across the loop seam.
 */
internal fun forestFireflyTwinkle(
    phase: Float,
    twinklePhase: Float,
): Float {
    val cycles = 2 + (twinklePhase * 4f).toInt().coerceIn(0, 3)
    return 0.5f + 0.5f * sin(phase * 6.2832f * cycles + twinklePhase * 6.2832f)
}

/**
 * Forest's ambient firefly field, shared by the splash and the app shell.
 *
 * The counterpart to [OceanAmbientBubbles]: one canvas above the screen
 * content, so every Forest surface inherits it without per-screen animation
 * instances. Each firefly wanders on a slow figure-eight and twinkles on its
 * own phase. Purely decorative and never consumes input.
 *
 * Time comes from the surface's shared [LocalNudgeyAmbientClock] and is read
 * only inside the draw pass, so the field never recomposes its host. Forest
 * keeps its own period and offset on that rhythm; reduced motion, low-RAM
 * devices and hidden surfaces are handled by the clock.
 */
@Composable
fun ForestAmbientFireflies(
    modifier: Modifier = Modifier,
    alphaScale: Float = 0.78f,
) {
    val theme = nudgeyTheme()
    if (!theme.id.isForest) return
    val palette = theme.palette
    val clock = LocalNudgeyAmbientClock.current
    val motion = LocalNudgeyAmbientMotion.current

    Canvas(modifier = modifier.testTag("theme_ambient_fireflies")) {
        val phase = clock.phase(
            periodSeconds = NudgeyMotion.Ambient.Drift / 1000f,
            offset = 0.28f,
        )
        val scale = alphaScale * motion.resolvedIntensity()
        forestFireflies.forEach { firefly ->
            // Slow figure-eight hover instead of a straight drift, so the
            // field reads as living foliage rather than rising bubbles. All
            // harmonics are integer cycles per loop, so the wrap is seamless.
            val offset = forestFireflyWanderOffset(
                phase = phase,
                wanderPhase = firefly.wanderPhase,
                amplitude = firefly.wanderAmplitude,
            )
            val x = size.width * firefly.x + offset.x
            val y = size.height * firefly.y + offset.y
            // Twinkle: brightness pulses on the firefly's own whole-cycle
            // frequency, so it never blinks in unison or snaps at the seam.
            val twinkle = forestFireflyTwinkle(phase, firefly.twinklePhase)
            val haloRadius = firefly.haloRadius.dp.toPx() * 3.4f
            val center = Offset(x, y)
            val haloAlpha = (0.14f + 0.16f * twinkle) * scale
            val coreAlpha = (0.45f + 0.45f * twinkle) * scale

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
                color = palette.accentInk.copy(alpha = coreAlpha),
                radius = (firefly.haloRadius.dp.toPx() * 0.32f).coerceAtLeast(1f),
                center = center,
            )
        }
    }
}

/**
 * The theme's ambient field for a screen's background stack. Draw it after the
 * backdrop and before the content so particles float behind cards and only show
 * in the gaps, never over the UI.
 *
 * All three themes read the same shared clock, each with its own period and
 * offset, so the environment has one rhythm without mechanical sync.
 */
@Composable
fun NudgeyAmbientField(
    modifier: Modifier = Modifier,
    alphaScale: Float = 0.78f,
) {
    OceanAmbientBubbles(modifier = modifier, alphaScale = alphaScale)
    ForestAmbientFireflies(modifier = modifier, alphaScale = alphaScale)
    FireAmbientEmbers(modifier = modifier, alphaScale = alphaScale)
}
