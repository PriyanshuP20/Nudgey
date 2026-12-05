package com.littlebridge.nudgey.core.designsystem.component.emberlands

// theme-allow: the phoenix is an original material-shaded character. Gold/
// orange comes from the active palette; crystal accents are Emberlands art
// primitives, and white/black are eye and lighting primitives.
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
import kotlin.math.cos
import kotlin.math.sin

/**
 * The phoenix companion, the Emberlands symbol of transformation. It has five
 * visual stages mapped 1:1 to the existing ProgressTreeStage values; no XP,
 * level or threshold is invented here.
 *
 * Wings, tail and halo move on one shared phase. All reads happen in the draw
 * pass, so animating the phoenix never recomposes the Progress screen.
 */
@Composable
fun PhoenixCompanion(
    stage: PhoenixStage,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    animate: Boolean = true,
    celebrate: Boolean = false,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val paint = phoenixPaint(stage, palette)
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val live = animate && !reduceMotion && !lowRam
    val phaseState = if (live) {
        rememberInfiniteTransition(label = "phoenix_${stage.name}").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.FocusGlow,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "phoenixPhase",
        )
    } else {
        null
    }

    Canvas(
        modifier = modifier
            .size(size)
            .testTag("phoenix_${stage.name.lowercase()}"),
    ) {
        val wave = (phaseState?.value ?: 0.28f) * 6.2832f
        drawPhoenix(
            stage = stage,
            paint = paint,
            center = Offset(center.x, center.y),
            extent = this.size.minDimension,
            wave = wave,
            celebrate = celebrate,
        )
    }
}

private fun DrawScope.drawPhoenix(
    stage: PhoenixStage,
    paint: PhoenixPaint,
    center: Offset,
    extent: Float,
    wave: Float,
    celebrate: Boolean,
) {
    if (extent <= 0f) return
    withTransform({
        translate(center.x, center.y)
        scale(extent, extent, pivot = Offset.Zero)
    }) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    paint.aura.copy(alpha = 0.18f + if (celebrate) 0.12f else 0f),
                    Color.Transparent,
                ),
                center = Offset(0f, 0f),
                radius = 0.70f,
            ),
            radius = 0.70f,
            center = Offset(0f, 0f),
        )
        when (stage) {
            PhoenixStage.EGG -> drawEgg(paint, wave)
            PhoenixStage.HATCHLING -> drawHatchling(paint, wave)
            PhoenixStage.YOUNG -> drawJuvenile(paint, wave, grown = false)
            PhoenixStage.GROWING -> drawJuvenile(paint, wave, grown = true)
            PhoenixStage.EVOLVED -> drawEvolved(paint, wave, celebrate)
        }
        if (celebrate) {
            repeat(10) { index ->
                val angle = index * 0.628f + wave
                val radius = 0.58f + (index % 3) * 0.06f
                drawCircle(
                    color = if (index % 2 == 0) paint.crest else EmberCrystalViolet,
                    radius = 0.018f,
                    center = Offset(
                        cos(angle) * radius,
                        sin(angle) * radius * 0.66f,
                    ),
                )
            }
        }
    }
}

private fun DrawScope.drawEgg(paint: PhoenixPaint, wave: Float) {
    drawOval(
        color = Color.Black.copy(alpha = 0.32f),
        topLeft = Offset(-0.32f, 0.48f),
        size = Size(0.64f, 0.12f),
    )
    val egg = Path().apply {
        moveTo(0f, -0.50f)
        cubicTo(-0.28f, -0.46f, -0.38f, -0.02f, -0.30f, 0.28f)
        cubicTo(-0.22f, 0.52f, 0.22f, 0.52f, 0.30f, 0.28f)
        cubicTo(0.38f, -0.02f, 0.28f, -0.46f, 0f, -0.50f)
        close()
    }
    drawPath(
        egg,
        brush = Brush.verticalGradient(
            colors = listOf(paint.shell, EmberObsidian, Color(0xFF0A0605)),
        ),
    )
    drawPath(egg, color = paint.shellLight.copy(alpha = 0.55f), style = Stroke(0.014f))
    // Glowing cracks imply the hatchling inside.
    val crack = Path().apply {
        moveTo(-0.16f, -0.18f)
        lineTo(-0.02f, -0.04f)
        lineTo(-0.10f, 0.12f)
        lineTo(0.08f, 0.28f)
        lineTo(0.18f, 0.18f)
    }
    drawPath(crack, color = paint.aura.copy(alpha = 0.85f), style = Stroke(0.018f))
    drawPath(crack, color = Color.White.copy(alpha = 0.30f), style = Stroke(0.008f))
    drawCircle(
        color = paint.crest.copy(alpha = 0.55f + 0.15f * sin(wave)),
        radius = 0.055f,
        center = Offset(0.02f, 0.04f),
    )
    drawOval(
        color = EmberObsidianLight,
        topLeft = Offset(-0.42f, 0.42f),
        size = Size(0.84f, 0.16f),
    )
}

private fun DrawScope.drawHatchling(paint: PhoenixPaint, wave: Float) {
    val bob = sin(wave) * 0.018f
    withTransform({ translate(0f, bob) }) {
        drawOval(
            color = Color.Black.copy(alpha = 0.26f),
            topLeft = Offset(-0.28f, 0.42f),
            size = Size(0.56f, 0.10f),
        )
        // Tiny wings.
        repeat(2) { side ->
            val dir = if (side == 0) -1f else 1f
            val flap = sin(wave * 2f + side) * 8f
            withTransform({ rotate(flap * dir, pivot = Offset(0.20f * dir, 0.04f)) }) {
                drawOval(
                    color = paint.wing,
                    topLeft = Offset(0.16f * dir, -0.10f),
                    size = Size(0.28f, 0.36f),
                )
            }
        }
        // Round body.
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(paint.shellLight, paint.body, paint.wing),
            ),
            radius = 0.30f,
            center = Offset(0f, 0.10f),
        )
        drawCircle(
            color = paint.crest,
            radius = 0.10f,
            center = Offset(0f, -0.22f),
        )
        drawFlameTuft(paint, Offset(0f, -0.30f), wave, scale = 0.7f)
        drawPhoenixFace(paint, Offset(0f, 0.06f), eyeSpread = 0.10f, eyeRadius = 0.055f, blink = blink(wave))
        drawLine(
            color = paint.beak,
            start = Offset(0.10f, 0.10f),
            end = Offset(0.20f, 0.12f),
            strokeWidth = 0.038f,
        )
        drawLine(
            color = paint.beak,
            start = Offset(-0.10f, 0.10f),
            end = Offset(-0.20f, 0.12f),
            strokeWidth = 0.038f,
        )
    }
}

private fun DrawScope.drawJuvenile(
    paint: PhoenixPaint,
    wave: Float,
    grown: Boolean,
) {
    val bob = sin(wave) * 0.012f
    val flap = sin(wave * 2f) * (if (grown) 12f else 8f)
    withTransform({ translate(0f, bob) }) {
        drawOval(
            color = Color.Black.copy(alpha = 0.28f),
            topLeft = Offset(-0.34f, 0.48f),
            size = Size(0.68f, 0.11f),
        )
        // Tail feathers.
        repeat(if (grown) 5 else 3) { index ->
            val spread = (index - (if (grown) 2 else 1)) * 0.09f
            val tail = Path().apply {
                moveTo(spread * 0.4f, 0.28f)
                cubicTo(spread, 0.48f, spread * 1.4f, 0.58f, spread * 1.7f, 0.66f)
                cubicTo(spread * 0.9f, 0.52f, spread * 0.6f, 0.40f, spread * 0.2f, 0.24f)
                close()
            }
            drawPath(
                tail,
                brush = Brush.verticalGradient(
                    colors = listOf(paint.wing, paint.crest.copy(alpha = 0.88f)),
                ),
            )
        }
        // Wings.
        repeat(2) { side ->
            val dir = if (side == 0) -1f else 1f
            withTransform({ rotate(flap * dir, pivot = Offset(0.18f * dir, 0f)) }) {
                val wing = Path().apply {
                    moveTo(0.12f * dir, -0.18f)
                    cubicTo(0.44f * dir, -0.40f, 0.68f * dir, -0.10f, 0.56f * dir, 0.20f)
                    cubicTo(0.42f * dir, 0.34f, 0.24f * dir, 0.24f, 0.12f * dir, 0.10f)
                    close()
                }
                drawPath(
                    wing,
                    brush = Brush.linearGradient(
                        colors = listOf(paint.shellLight, paint.wing, paint.body),
                    ),
                )
                drawPath(wing, color = paint.crest.copy(alpha = 0.40f), style = Stroke(0.012f))
            }
        }
        // Body and head.
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(paint.shellLight, paint.body, paint.wing),
            ),
            topLeft = Offset(-0.24f, -0.10f),
            size = Size(0.48f, 0.58f),
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(paint.shellLight, paint.body),
            ),
            radius = 0.25f,
            center = Offset(0f, -0.26f),
        )
        drawFlameTuft(paint, Offset(0f, -0.46f), wave, scale = 0.9f)
        drawPhoenixFace(
            paint,
            center = Offset(0f, -0.28f),
            eyeSpread = 0.085f,
            eyeRadius = 0.043f,
            blink = blink(wave),
        )
        drawBeak(paint, Offset(0f, -0.22f), scale = 0.7f)
        // Legs.
        drawLine(
            color = paint.beak,
            start = Offset(-0.10f, 0.42f),
            end = Offset(-0.14f, 0.52f),
            strokeWidth = 0.03f,
        )
        drawLine(
            color = paint.beak,
            start = Offset(0.10f, 0.42f),
            end = Offset(0.14f, 0.52f),
            strokeWidth = 0.03f,
        )
    }
}

private fun DrawScope.drawEvolved(
    paint: PhoenixPaint,
    wave: Float,
    celebrate: Boolean,
) {
    val bob = sin(wave * 0.8f) * 0.012f
    val flap = sin(wave * 1.6f) * 10f
    withTransform({ translate(0f, bob) }) {
        drawOval(
            color = Color.Black.copy(alpha = 0.30f),
            topLeft = Offset(-0.42f, 0.52f),
            size = Size(0.84f, 0.12f),
        )
        // Long tail plumes.
        repeat(7) { index ->
            val spread = (index - 3) * 0.075f
            val tail = Path().apply {
                moveTo(spread * 0.35f, 0.24f)
                cubicTo(spread, 0.58f, spread * 1.6f, 0.70f, spread * 2.0f, 0.82f)
                cubicTo(spread * 1.0f, 0.60f, spread * 0.6f, 0.42f, spread * 0.2f, 0.18f)
                close()
            }
            drawPath(
                tail,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        paint.wing,
                        paint.crest.copy(alpha = 0.92f),
                        Color.Transparent,
                    ),
                ),
            )
        }
        // Wide wings.
        repeat(2) { side ->
            val dir = if (side == 0) -1f else 1f
            withTransform({ rotate(flap * dir, pivot = Offset(0.15f * dir, -0.10f)) }) {
                repeat(5) { feather ->
                    val spread = feather * 0.07f
                    val wing = Path().apply {
                        moveTo(0.10f * dir, -0.22f - spread * 0.4f)
                        cubicTo(
                            0.42f * dir,
                            -0.56f - spread,
                            0.80f * dir,
                            -0.18f - spread * 0.4f,
                            0.66f * dir,
                            0.24f - spread * 0.2f,
                        )
                        cubicTo(
                            0.44f * dir,
                            0.36f,
                            0.22f * dir,
                            0.26f,
                            0.10f * dir,
                            0.12f,
                        )
                        close()
                    }
                    drawPath(
                        wing,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                paint.shellLight,
                                if (feather % 2 == 0) paint.wing else paint.crest,
                                paint.body,
                            ),
                        ),
                    )
                    drawPath(
                        wing,
                        color = Color(0xFFFFE9C9).copy(alpha = 0.28f),
                        style = Stroke(0.010f),
                    )
                }
            }
        }
        // Body and head.
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(paint.shellLight, paint.body, paint.wing),
            ),
            topLeft = Offset(-0.25f, -0.12f),
            size = Size(0.50f, 0.62f),
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(paint.shellLight, paint.body),
            ),
            radius = 0.26f,
            center = Offset(0f, -0.30f),
        )
        drawFlameTuft(paint, Offset(0f, -0.52f), wave, scale = 1.15f)
        drawPhoenixFace(
            paint,
            center = Offset(0f, -0.32f),
            eyeSpread = 0.09f,
            eyeRadius = 0.045f,
            blink = blink(wave),
        )
        drawBeak(paint, Offset(0f, -0.25f), scale = 0.8f)
        // Halo.
        drawCircle(
            color = paint.crest.copy(alpha = 0.12f + if (celebrate) 0.12f else 0f),
            radius = 0.60f,
            center = Offset(0f, -0.08f),
            style = Stroke(0.014f),
        )
        repeat(6) { index ->
            val angle = index * 1.047f + wave
            drawCircle(
                color = if (index % 2 == 0) EmberCrystalViolet else paint.crest,
                radius = 0.016f,
                center = Offset(cos(angle) * 0.58f, sin(angle) * 0.42f - 0.08f),
            )
        }
    }
}

private fun DrawScope.drawFlameTuft(
    paint: PhoenixPaint,
    center: Offset,
    wave: Float,
    scale: Float,
) {
    val sway = sin(wave * 1.3f) * 0.04f * scale
    val tuft = Path().apply {
        moveTo(center.x - 0.08f * scale, center.y)
        cubicTo(
            center.x - 0.10f * scale,
            center.y - 0.18f * scale,
            center.x + 0.08f * scale + sway,
            center.y - 0.26f * scale,
            center.x + 0.10f * scale + sway,
            center.y - 0.12f * scale,
        )
        cubicTo(
            center.x + 0.04f * scale,
            center.y - 0.10f * scale,
            center.x + 0.04f * scale,
            center.y - 0.04f * scale,
            center.x + 0.02f * scale,
            center.y + 0.02f * scale,
        )
        close()
    }
    drawPath(tuft, color = paint.crest)
    drawPath(tuft, color = Color.White.copy(alpha = 0.25f), style = Stroke(0.010f))
}

private fun DrawScope.drawPhoenixFace(
    paint: PhoenixPaint,
    center: Offset,
    eyeSpread: Float,
    eyeRadius: Float,
    blink: Float,
) {
    val eyeColor = Color(0xFFFFF3DD)
    val pupil = Color(0xFF20100A)
    listOf(center.x - eyeSpread, center.x + eyeSpread).forEach { x ->
        drawCircle(color = eyeColor, radius = eyeRadius, center = Offset(x, center.y))
        if (blink > 0.35f) {
            drawCircle(
                color = pupil,
                radius = eyeRadius * 0.46f,
                center = Offset(x + eyeRadius * 0.10f, center.y),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.90f),
                radius = eyeRadius * 0.16f,
                center = Offset(x - eyeRadius * 0.10f, center.y - eyeRadius * 0.16f),
            )
        } else {
            drawLine(
                color = pupil,
                start = Offset(x - eyeRadius * 0.60f, center.y),
                end = Offset(x + eyeRadius * 0.60f, center.y),
                strokeWidth = eyeRadius * 0.24f,
            )
        }
    }
}

private fun DrawScope.drawBeak(paint: PhoenixPaint, center: Offset, scale: Float) {
    val beak = Path().apply {
        moveTo(center.x - 0.06f * scale, center.y)
        lineTo(center.x + 0.06f * scale, center.y)
        lineTo(center.x, center.y + 0.09f * scale)
        close()
    }
    drawPath(beak, color = paint.beak)
}

private fun blink(wave: Float): Float {
    val phase = (wave / 6.2832f) % 1f
    return when {
        phase in 0.86f..0.89f -> 0.15f
        phase in 0.89f..0.905f -> 0.55f
        else -> 1f
    }
}
