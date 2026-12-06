package com.littlebridge.nudgey.core.designsystem.component.emberlands

// theme-allow: rare Emberlands fauna are material-shaded illustrations. Warm
// colors come from the active palette; crystal accents are art materials.
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.sin

/**
 * Rare environmental life. These are deliberately small, sparse details — one
 * or two per scene — not a second cast of companions. The same draw functions
 * are used directly by the scene canvas so they cost no extra transition.
 */
@Composable
fun EmberlandsFauna(
    creature: EmberlandsCreature,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    animate: Boolean = true,
) {
    val theme = nudgeyTheme()
    if (!theme.id.isFire) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val live = animate && !reduceMotion && !lowRam
    val phaseState = if (live) {
        rememberInfiniteTransition(label = "emberlandsFauna_${creature.name}").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.Profile,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "faunaPhase",
        )
    } else {
        null
    }

    Canvas(
        modifier = modifier
            .size(size)
            .testTag("emberlands_fauna_${creature.name.lowercase()}"),
    ) {
        drawFauna(
            creature = creature,
            center = center,
            extent = this.size.minDimension,
            phase = phaseState?.value ?: 0.24f,
            palette = palette,
        )
    }
}

/** DrawScope companion for embedding rare fauna in the scene canvas. */
fun DrawScope.drawFauna(
    creature: EmberlandsCreature,
    center: Offset,
    extent: Float,
    phase: Float,
    palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette,
) {
    if (extent <= 0f) return
    withTransform({
        translate(center.x, center.y)
        scale(extent, extent, pivot = Offset.Zero)
    }) {
        when (creature) {
            EmberlandsCreature.LAVA_SLUG -> drawLavaSlug(palette, phase)
            EmberlandsCreature.MAGMA_BEETLE -> drawMagmaBeetle(palette, phase)
            EmberlandsCreature.CRYSTAL_MOTH -> drawCrystalMoth(palette, phase)
            EmberlandsCreature.VOLCANIC_BIRD -> drawVolcanicBird(palette, phase)
        }
    }
}

private fun DrawScope.drawLavaSlug(palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette, phase: Float) {
    val crawl = sin(phase * 6.2832f) * 0.02f
    drawOval(
        color = Color.Black.copy(alpha = 0.25f),
        topLeft = Offset(-0.34f, 0.26f),
        size = Size(0.68f, 0.10f),
    )
    val body = Path().apply {
        moveTo(-0.36f, 0.18f)
        cubicTo(-0.30f, -0.02f, -0.02f, -0.10f + crawl, 0.28f, 0.00f)
        cubicTo(0.40f, 0.06f, 0.42f, 0.20f, 0.30f, 0.24f)
        cubicTo(0.02f, 0.32f, -0.24f, 0.30f, -0.36f, 0.18f)
        close()
    }
    drawPath(
        body,
        brush = Brush.linearGradient(
            colors = listOf(
                palette.accentTertiary,
                palette.accent,
                EmberMagmaDeep,
            ),
            start = Offset(-0.30f, -0.05f),
            end = Offset(0.34f, 0.24f),
        ),
    )
    // Segmentation and molten cracks.
    repeat(4) { index ->
        val x = -0.24f + index * 0.15f
        drawLine(
            color = Color(0xFF5A1A10).copy(alpha = 0.50f),
            start = Offset(x, 0.02f),
            end = Offset(x + 0.02f, 0.24f),
            strokeWidth = 0.018f,
        )
    }
    drawLine(
        color = Color.White.copy(alpha = 0.24f),
        start = Offset(-0.28f, 0.10f),
        end = Offset(0.22f, 0.14f),
        strokeWidth = 0.012f,
    )
    // Friendly eyes on stalks.
    listOf(-0.12f, 0.10f).forEach { x ->
        drawLine(
            color = palette.accentTertiary,
            start = Offset(x, 0.00f),
            end = Offset(x - 0.02f, -0.16f),
            strokeWidth = 0.026f,
        )
        drawCircle(color = Color(0xFFFFF2D8), radius = 0.045f, center = Offset(x - 0.02f, -0.18f))
        drawCircle(color = Color(0xFF2A120B), radius = 0.020f, center = Offset(x - 0.02f, -0.18f))
    }
}

private fun DrawScope.drawMagmaBeetle(palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette, phase: Float) {
    val scuttle = sin(phase * 6.2832f * 3f) * 0.02f
    drawOval(
        color = Color.Black.copy(alpha = 0.24f),
        topLeft = Offset(-0.26f, 0.22f),
        size = Size(0.52f, 0.09f),
    )
    // Legs.
    repeat(3) { index ->
        val y = -0.02f + index * 0.10f
        drawLine(
            color = EmberObsidianLight,
            start = Offset(-0.18f, y),
            end = Offset(-0.34f, y + 0.10f + scuttle),
            strokeWidth = 0.028f,
        )
        drawLine(
            color = EmberObsidianLight,
            start = Offset(0.18f, y),
            end = Offset(0.34f, y + 0.10f - scuttle),
            strokeWidth = 0.028f,
        )
    }
    // Shell.
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(palette.accentSecondary, EmberObsidian, EmberObsidianLight),
        ),
        topLeft = Offset(-0.22f, -0.20f),
        size = Size(0.44f, 0.44f),
    )
    drawOval(
        color = palette.accentTertiary.copy(alpha = 0.55f),
        topLeft = Offset(-0.04f, -0.18f),
        size = Size(0.10f, 0.36f),
    )
    // Glowing cracks.
    repeat(3) { index ->
        val x = -0.10f + index * 0.10f
        drawLine(
            color = palette.accent.copy(alpha = 0.82f),
            start = Offset(x, -0.16f),
            end = Offset(x + 0.04f, 0.16f),
            strokeWidth = 0.014f,
        )
    }
    drawCircle(color = Color(0xFF20100A), radius = 0.055f, center = Offset(0.24f, -0.02f))
    drawCircle(color = palette.accentTertiary, radius = 0.024f, center = Offset(0.25f, -0.02f))
}

private fun DrawScope.drawCrystalMoth(palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette, phase: Float) {
    val flutter = sin(phase * 6.2832f * 2f)
    val lift = flutter * 0.10f
    drawOval(
        color = Color.Black.copy(alpha = 0.18f),
        topLeft = Offset(-0.20f, 0.28f),
        size = Size(0.40f, 0.08f),
    )
    repeat(2) { side ->
        val dir = if (side == 0) -1f else 1f
        withTransform({ rotate(flutter * 18f * dir, pivot = Offset(0.02f * dir, 0f)) }) {
            val wing = Path().apply {
                moveTo(0.02f * dir, -0.02f)
                cubicTo(0.20f * dir, -0.34f + lift, 0.44f * dir, -0.18f + lift, 0.34f * dir, 0.12f)
                cubicTo(0.26f * dir, 0.28f, 0.10f * dir, 0.18f, 0.02f * dir, 0.02f)
                close()
            }
            drawPath(
                wing,
                brush = Brush.linearGradient(
                    colors = listOf(
                        EmberCrystalViolet.copy(alpha = 0.72f),
                        EmberCrystalAqua.copy(alpha = 0.42f),
                    ),
                ),
            )
            drawPath(wing, color = Color.White.copy(alpha = 0.30f), style = Stroke(0.010f))
        }
    }
    drawOval(
        color = palette.accentTertiary,
        topLeft = Offset(-0.035f, -0.10f),
        size = Size(0.07f, 0.28f),
    )
    drawCircle(color = Color(0xFF241009), radius = 0.026f, center = Offset(0f, -0.10f))
    // Antennae.
    drawLine(
        color = EmberCrystalAqua.copy(alpha = 0.75f),
        start = Offset(-0.01f, -0.12f),
        end = Offset(-0.12f, -0.24f),
        strokeWidth = 0.008f,
    )
    drawLine(
        color = EmberCrystalAqua.copy(alpha = 0.75f),
        start = Offset(0.01f, -0.12f),
        end = Offset(0.12f, -0.24f),
        strokeWidth = 0.008f,
    )
}

private fun DrawScope.drawVolcanicBird(palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette, phase: Float) {
    val flap = sin(phase * 6.2832f * 2f) * 14f
    val bob = sin(phase * 6.2832f) * 0.02f
    withTransform({ translate(0f, bob) }) {
        drawOval(
            color = Color.Black.copy(alpha = 0.16f),
            topLeft = Offset(-0.22f, 0.30f),
            size = Size(0.44f, 0.08f),
        )
        repeat(2) { side ->
            val dir = if (side == 0) -1f else 1f
            withTransform({ rotate(flap * dir, pivot = Offset(0.12f * dir, -0.04f)) }) {
                drawOval(
                    color = if (side == 0) palette.accent else palette.accentSecondary,
                    topLeft = Offset(0.06f * dir, -0.14f),
                    size = Size(0.28f, 0.20f),
                )
            }
        }
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(palette.accentTertiary, palette.accent, EmberMagmaDeep),
            ),
            topLeft = Offset(-0.18f, -0.14f),
            size = Size(0.36f, 0.42f),
        )
        drawCircle(
            color = palette.accentTertiary,
            radius = 0.15f,
            center = Offset(0.10f, -0.20f),
        )
        drawCircle(color = Color(0xFFFFF2D8), radius = 0.055f, center = Offset(0.16f, -0.23f))
        drawCircle(color = Color(0xFF241009), radius = 0.024f, center = Offset(0.17f, -0.23f))
        val beak = Path().apply {
            moveTo(0.23f, -0.19f)
            lineTo(0.34f, -0.16f)
            lineTo(0.24f, -0.11f)
            close()
        }
        drawPath(beak, color = palette.accentSecondary)
        // Ember tail.
        repeat(3) { index ->
            drawLine(
                color = palette.accent.copy(alpha = 0.72f - index * 0.12f),
                start = Offset(-0.16f, 0.10f),
                end = Offset(-0.34f - index * 0.04f, 0.20f + index * 0.04f),
                strokeWidth = 0.028f,
            )
        }
    }
}
