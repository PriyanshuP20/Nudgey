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
 * The silhouette is deliberately heraldic: spread wings behind a narrow body,
 * a distinct head and beak, a fan of tail plumes, legs and a flame crest. Wings
 * and tail move on one shared phase; all reads happen in the draw pass.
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
            center = center,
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
        if (stage == PhoenixStage.EGG) {
            drawEgg(paint, wave)
            return@withTransform
        }
        val growth = when (stage) {
            PhoenixStage.HATCHLING -> 0.70f
            PhoenixStage.YOUNG -> 0.84f
            PhoenixStage.GROWING -> 1.0f
            PhoenixStage.EVOLVED -> 1.08f
            PhoenixStage.EGG -> 0.7f
        }
        withTransform({ scale(growth, growth, pivot = Offset(0f, 0.26f)) }) {
            drawWings(stage, paint, wave)
            drawBody(paint)
            // Tail sits in front of the body base so its fan stays readable at
            // small sizes instead of disappearing behind the chest.
            drawTail(stage, paint, wave)
            drawLegs(paint)
            drawHead(paint, wave)
            drawCrest(stage, paint, wave)
            if (celebrate) {
                repeat(10) { index ->
                    val angle = index * 0.628f + wave
                    val radius = 0.66f + (index % 3) * 0.06f
                    drawCircle(
                        color = if (index % 2 == 0) paint.crest else EmberCrystalViolet,
                        radius = 0.018f,
                        center = Offset(
                            cos(angle) * radius,
                            sin(angle) * radius * 0.66f - 0.08f,
                        ),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawBody(paint: PhoenixPaint) {
    // Narrow chest/body, distinct from the wings.
    val body = Path().apply {
        moveTo(0f, -0.18f)
        cubicTo(-0.13f, -0.10f, -0.16f, 0.14f, -0.10f, 0.32f)
        cubicTo(-0.04f, 0.42f, 0.04f, 0.42f, 0.10f, 0.32f)
        cubicTo(0.16f, 0.14f, 0.13f, -0.10f, 0f, -0.18f)
        close()
    }
    drawPath(
        body,
        brush = Brush.verticalGradient(
            colors = listOf(paint.shellLight, paint.body, paint.wing),
            startY = -0.18f,
            endY = 0.42f,
        ),
    )
    drawPath(body, color = Color(0xFF2A0E07).copy(alpha = 0.55f), style = Stroke(0.014f))
    drawOval(
        color = paint.shellLight.copy(alpha = 0.35f),
        topLeft = Offset(-0.05f, -0.02f),
        size = Size(0.10f, 0.24f),
    )
}

private fun DrawScope.drawWings(stage: PhoenixStage, paint: PhoenixPaint, wave: Float) {
    val feathers = when (stage) {
        PhoenixStage.HATCHLING -> 2
        PhoenixStage.YOUNG -> 3
        PhoenixStage.GROWING -> 4
        PhoenixStage.EVOLVED -> 5
        PhoenixStage.EGG -> 0
    }
    val reach = when (stage) {
        PhoenixStage.HATCHLING -> 0.30f
        PhoenixStage.YOUNG -> 0.44f
        PhoenixStage.GROWING -> 0.56f
        PhoenixStage.EVOLVED -> 0.66f
        PhoenixStage.EGG -> 0.0f
    }
    val flap = sin(wave * 1.5f) * (if (stage == PhoenixStage.HATCHLING) 4f else 9f)
    repeat(2) { side ->
        val dir = if (side == 0) -1f else 1f
        withTransform({ rotate(flap * dir, pivot = Offset(0.10f * dir, -0.02f)) }) {
            repeat(feathers) { index ->
                val spread = index * 0.035f
                val outer = reach - index * 0.045f
                val feather = Path().apply {
                    moveTo(0.07f * dir, -0.04f - spread * 0.3f)
                    cubicTo(
                        0.07f * dir + outer * 0.55f * dir,
                        -0.34f - spread,
                        0.07f * dir + outer * dir,
                        -0.16f - spread * 0.5f,
                        0.07f * dir + outer * 0.82f * dir,
                        0.16f - spread * 0.2f,
                    )
                    cubicTo(
                        0.07f * dir + outer * 0.52f * dir,
                        0.24f,
                        0.07f * dir + outer * 0.20f * dir,
                        0.16f,
                        0.06f * dir,
                        0.04f,
                    )
                    close()
                }
                drawPath(
                    feather,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            paint.shellLight,
                            if (index % 2 == 0) paint.wing else paint.crest,
                            paint.body,
                        ),
                        start = Offset(0.07f * dir, -0.30f),
                        end = Offset(0.07f * dir + outer * dir, 0.20f),
                    ),
                )
                drawPath(
                    feather,
                    color = Color(0xFFFFE8C8).copy(alpha = 0.32f),
                    style = Stroke(0.010f),
                )
            }
            // A warm shoulder joint keeps the wings attached to the body.
            drawCircle(
                color = paint.crest.copy(alpha = 0.86f),
                radius = 0.045f,
                center = Offset(0.08f * dir, -0.02f),
            )
        }
    }
}

private fun DrawScope.drawTail(stage: PhoenixStage, paint: PhoenixPaint, wave: Float) {
    val plumes = when (stage) {
        PhoenixStage.HATCHLING -> 1
        PhoenixStage.YOUNG -> 3
        PhoenixStage.GROWING -> 5
        PhoenixStage.EVOLVED -> 7
        PhoenixStage.EGG -> 0
    }
    repeat(plumes) { index ->
        val spread = (index - (plumes - 1) / 2f) * 0.065f
        val length = when (stage) {
            PhoenixStage.HATCHLING -> 0.18f
            PhoenixStage.YOUNG -> 0.34f
            PhoenixStage.GROWING -> 0.46f
            PhoenixStage.EVOLVED -> 0.58f
            PhoenixStage.EGG -> 0f
        }
        val tipX = spread * 2.0f
        val tipY = 0.34f + length
        val tail = Path().apply {
            moveTo(spread * 0.4f, 0.30f)
            cubicTo(
                spread * 1.2f, 0.44f,
                tipX - 0.045f, tipY - 0.08f,
                tipX - 0.035f, tipY,
            )
            cubicTo(
                tipX, tipY + 0.025f,
                tipX + 0.035f, tipY + 0.020f,
                tipX + 0.040f, tipY - 0.015f,
            )
            cubicTo(
                spread * 1.5f, 0.46f,
                spread * 0.7f, 0.38f,
                spread * 0.1f, 0.28f,
            )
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
                startY = 0.28f,
                endY = tipY,
            ),
        )
        drawPath(tail, color = Color(0xFFFFE9C9).copy(alpha = 0.30f), style = Stroke(0.009f))
        drawCircle(
            color = paint.crest.copy(alpha = 0.55f),
            radius = 0.014f,
            center = Offset(tipX, tipY),
        )
    }
}

private fun DrawScope.drawLegs(paint: PhoenixPaint) {
    listOf(-0.07f, 0.07f).forEach { x ->
        drawLine(
            color = paint.beak,
            start = Offset(x, 0.38f),
            end = Offset(x + sin(x * 40f) * 0.014f, 0.46f),
            strokeWidth = 0.024f,
        )
        drawLine(
            color = paint.beak,
            start = Offset(x, 0.46f),
            end = Offset(x - 0.045f, 0.51f),
            strokeWidth = 0.016f,
        )
        drawLine(
            color = paint.beak,
            start = Offset(x, 0.46f),
            end = Offset(x + 0.045f, 0.51f),
            strokeWidth = 0.016f,
        )
    }
}

private fun DrawScope.drawHead(paint: PhoenixPaint, wave: Float) {
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(paint.shellLight, paint.body),
        ),
        radius = 0.19f,
        center = Offset(0f, -0.30f),
    )
    drawCircle(
        color = Color(0xFF2A0E07).copy(alpha = 0.45f),
        radius = 0.19f,
        center = Offset(0f, -0.30f),
        style = Stroke(0.012f),
    )
    // Cheeks.
    drawCircle(color = paint.crest.copy(alpha = 0.22f), radius = 0.035f, center = Offset(-0.12f, -0.25f))
    drawCircle(color = paint.crest.copy(alpha = 0.22f), radius = 0.035f, center = Offset(0.12f, -0.25f))
    // Eyes.
    val blink = blink(wave)
    listOf(-0.065f, 0.065f).forEach { x ->
        drawCircle(color = Color(0xFFFFF3DD), radius = 0.048f, center = Offset(x, -0.32f))
        if (blink > 0.35f) {
            drawCircle(color = Color(0xFF20100A), radius = 0.023f, center = Offset(x + 0.006f, -0.32f))
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = 0.008f,
                center = Offset(x - 0.006f, -0.33f),
            )
        } else {
            drawLine(
                color = Color(0xFF20100A),
                start = Offset(x - 0.030f, -0.32f),
                end = Offset(x + 0.030f, -0.32f),
                strokeWidth = 0.012f,
            )
        }
    }
    // Beak.
    val beak = Path().apply {
        moveTo(-0.055f, -0.245f)
        lineTo(0.055f, -0.245f)
        lineTo(0f, -0.175f)
        close()
    }
    drawPath(beak, color = paint.beak)
    drawPath(beak, color = Color(0xFF5C2A0D).copy(alpha = 0.45f), style = Stroke(0.008f))
}

private fun DrawScope.drawCrest(stage: PhoenixStage, paint: PhoenixPaint, wave: Float) {
    if (stage == PhoenixStage.EGG) return
    val sway = sin(wave * 1.2f) * 0.03f
    val count = when (stage) {
        PhoenixStage.HATCHLING -> 1
        PhoenixStage.YOUNG -> 2
        PhoenixStage.GROWING -> 3
        PhoenixStage.EVOLVED -> 4
        PhoenixStage.EGG -> 0
    }
    repeat(count) { index ->
        val offset = (index - (count - 1) / 2f) * 0.055f
        val tipY = -0.50f - index * 0.035f
        val crest = Path().apply {
            moveTo(offset - 0.035f, -0.42f)
            cubicTo(
                offset - 0.02f, tipY,
                offset + 0.06f + sway, tipY - 0.02f,
                offset + 0.035f + sway, -0.42f,
            )
            close()
        }
        drawPath(crest, color = if (index % 2 == 0) paint.crest else paint.aura)
        drawPath(crest, color = Color.White.copy(alpha = 0.18f), style = Stroke(0.008f))
    }
}

private fun DrawScope.drawEgg(paint: PhoenixPaint, wave: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                paint.aura.copy(alpha = 0.22f),
                paint.crest.copy(alpha = 0.08f),
                Color.Transparent,
            ),
            center = Offset(0f, 0.02f),
            radius = 0.62f,
        ),
        radius = 0.62f,
        center = Offset(0f, 0.02f),
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.34f),
        topLeft = Offset(-0.38f, 0.48f),
        size = Size(0.76f, 0.13f),
    )
    drawOval(
        color = Color(0xFF1A0F0C),
        topLeft = Offset(-0.44f, 0.40f),
        size = Size(0.88f, 0.20f),
    )
    repeat(4) { index ->
        val x = -0.30f + index * 0.20f
        drawLine(
            color = paint.aura.copy(alpha = 0.54f),
            start = Offset(x, 0.48f),
            end = Offset(x + 0.10f, 0.40f),
            strokeWidth = 0.014f,
        )
    }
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
            colors = listOf(Color(0xFF3A2118), paint.shell, Color(0xFF090504)),
        ),
    )
    drawPath(egg, color = paint.shellLight.copy(alpha = 0.90f), style = Stroke(0.018f))
    drawPath(egg, color = paint.crest.copy(alpha = 0.30f), style = Stroke(0.042f))
    val cracks = listOf(
        listOf(Offset(-0.18f, -0.18f), Offset(-0.04f, -0.05f), Offset(-0.12f, 0.12f), Offset(0.06f, 0.28f)),
        listOf(Offset(0.20f, -0.24f), Offset(0.10f, -0.10f), Offset(0.18f, 0.04f)),
        listOf(Offset(-0.26f, 0.08f), Offset(-0.16f, 0.18f), Offset(-0.22f, 0.32f)),
    )
    cracks.forEachIndexed { index, points ->
        val crack = Path().apply {
            moveTo(points[0].x, points[0].y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            crack,
            color = paint.aura.copy(alpha = 0.68f + 0.18f * sin(wave + index)),
            style = Stroke(0.014f),
        )
        drawPath(crack, color = Color.White.copy(alpha = 0.22f), style = Stroke(0.006f))
    }
    listOf(
        Offset(-0.12f, -0.26f) to EmberCrystalViolet,
        Offset(0.18f, 0.12f) to EmberCrystalAqua,
        Offset(-0.02f, 0.34f) to paint.crest,
    ).forEach { (center, color) ->
        drawCrystal(center = center, height = 0.055f, color = color, pulse = 0.70f + 0.20f * sin(wave))
    }
    drawCircle(
        color = paint.crest.copy(alpha = 0.55f + 0.15f * sin(wave)),
        radius = 0.030f,
        center = Offset(0.02f, 0.04f),
    )
}

private fun blink(wave: Float): Float {
    val phase = (wave / 6.2832f) % 1f
    return when {
        phase in 0.86f..0.89f -> 0.15f
        phase in 0.89f..0.905f -> 0.55f
        else -> 1f
    }
}
