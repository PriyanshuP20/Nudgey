package com.littlebridge.nudgey.core.designsystem.component.emberlands

// theme-allow: fire spirits are material-shaded character illustrations. Their
// body colours come from the active palette; white/black are eye and lighting
// primitives, and the crystal accents are original Emberlands materials.
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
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
 * A living Emberlands fire spirit. It floats, looks around, blinks, reacts to a
 * tap and can perform a short celebration. All animation phases are read only
 * inside the Canvas draw pass, so a tick never recomposes the host screen.
 *
 * The five variants have distinct silhouettes, crests, eye shapes and colours:
 * Emberling (curious), Sol (cheerful), Cinder (shy), Flare (energetic), Pyra
 * (mystic). They are drawn in code so they stay crisp, tint with the Fire
 * palette and need no bitmap or emoji.
 */
@Composable
fun EmberSpirit(
    variant: EmberSpiritVariant,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    animate: Boolean = true,
    celebrate: Boolean = false,
    onTap: (() -> Unit)? = null,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val paint = emberSpiritPaint(variant, palette)
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val live = animate && !reduceMotion && !lowRam
    val phaseState = if (live) {
        rememberInfiniteTransition(label = "emberSpirit_${variant.name}").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.FocusGlow,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "emberSpiritPhase",
        )
    } else {
        null
    }
    var touchCount by remember(variant) { mutableIntStateOf(0) }
    val touch = remember(variant) { Animatable(0f) }
    LaunchedEffect(touchCount) {
        if (touchCount == 0) return@LaunchedEffect
        touch.snapTo(0f)
        touch.animateTo(1f, tween(120, easing = LinearEasing))
        touch.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 260f))
    }
    val celebration = remember(variant) { Animatable(0f) }
    LaunchedEffect(celebrate) {
        if (!celebrate) {
            celebration.snapTo(0f)
            return@LaunchedEffect
        }
        celebration.snapTo(0f)
        celebration.animateTo(1f, tween(480, easing = LinearEasing))
        celebration.animateTo(0f, tween(420, easing = LinearEasing))
    }

    Canvas(
        modifier = modifier
            .size(size)
            .testTag("ember_spirit_${variant.name.lowercase()}")
            .pointerInput(variant) {
                detectTapGestures {
                    touchCount++
                    onTap?.invoke()
                }
            },
    ) {
        val phase = phaseState?.value ?: 0.24f
        val wave = phase * 6.2832f
        val bob = sin(wave) * 0.035f
        val touchValue = touch.value
        val celebrateValue = celebration.value
        val scale = 1f + touchValue * 0.14f + celebrateValue * 0.10f
        val rotation = sin(wave * 0.7f) * 2.4f + celebrateValue * 360f
        drawEmberSpirit(
            variant = variant,
            paint = paint,
            center = Offset(center.x, center.y + bob * this.size.height),
            extent = this.size.minDimension,
            wave = wave,
            look = if (live) Offset(sin(wave * 0.8f), cos(wave * 0.6f) * 0.45f) else Offset.Zero,
            blink = if (live) blinkAmount(phase, variant) else 1f,
            scale = scale,
            rotation = rotation,
            celebrate = celebrateValue,
            touch = touchValue,
        )
    }
}

private fun blinkAmount(phase: Float, variant: EmberSpiritVariant): Float {
    // Two short blinks per long loop; the shy Cinder blinks more often.
    val second = if (variant == EmberSpiritVariant.CINDER) 0.58f else 0.74f
    return when {
        phase in 0.90f..0.925f -> 0.08f
        phase in 0.925f..0.94f -> 0.45f
        phase in second..(second + 0.022f) -> 0.10f
        phase in (second + 0.022f)..(second + 0.036f) -> 0.52f
        else -> 1f
    }
}

private fun DrawScope.drawEmberSpirit(
    variant: EmberSpiritVariant,
    paint: EmberSpiritPaint,
    center: Offset,
    extent: Float,
    wave: Float,
    look: Offset,
    blink: Float,
    scale: Float,
    rotation: Float,
    celebrate: Float,
    touch: Float,
) {
    if (extent <= 0f) return
    withTransform({
        translate(center.x, center.y)
        rotate(rotation, pivot = Offset.Zero)
        scale(extent * scale, extent * scale, pivot = Offset.Zero)
    }) {
        // Halo and ground shadow.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    paint.crest.copy(alpha = 0.20f + celebrate * 0.18f),
                    Color.Transparent,
                ),
                center = Offset(0f, -0.05f),
                radius = 0.72f,
            ),
            radius = 0.72f,
            center = Offset(0f, -0.05f),
        )
        drawOval(
            color = Color.Black.copy(alpha = 0.28f),
            topLeft = Offset(-0.34f, 0.70f),
            size = androidx.compose.ui.geometry.Size(0.68f, 0.12f),
        )

        val body = spiritBodyPath(variant)
        val rimWidth = 0.018f
        val bodyBrush = Brush.verticalGradient(
            colors = listOf(paint.rim, paint.body, paint.deep),
            startY = -0.55f,
            endY = 0.75f,
        )
        drawPath(body, brush = bodyBrush)
        drawPath(body, color = Color(0xFF1A0D08).copy(alpha = 0.55f), style = Stroke(rimWidth))
        drawPath(
            path = spiritCorePath(variant),
            brush = Brush.radialGradient(
                colors = listOf(
                    paint.core.copy(alpha = 0.78f),
                    paint.crest.copy(alpha = 0.28f),
                    Color.Transparent,
                ),
                center = Offset(0f, 0.18f),
                radius = 0.42f,
            ),
        )

        drawCrest(variant, paint, wave)
        drawArms(variant, paint, wave, touch)
        drawFace(variant, paint, look, blink)
        drawSparkles(paint, wave, celebrate)

        if (celebrate > 0.01f) {
            val ringRadius = 0.52f + celebrate * 0.22f
            repeat(8) { index ->
                val angle = index * 0.785f + wave
                drawCircle(
                    color = if (index % 2 == 0) {
                        paint.accent
                    } else {
                        EmberCrystalViolet
                    }.copy(alpha = (1f - celebrate) * 0.75f + 0.10f),
                    radius = 0.018f + celebrate * 0.015f,
                    center = Offset(
                        cos(angle) * ringRadius,
                        sin(angle) * ringRadius * 0.72f - 0.10f,
                    ),
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = celebrate * 0.45f),
                radius = 0.16f,
                center = Offset(0f, -0.02f),
            )
        }
    }
}

private fun spiritBodyPath(variant: EmberSpiritVariant): Path = when (variant) {
    EmberSpiritVariant.EMBERLING -> Path().apply {
        moveTo(0f, -0.62f)
        cubicTo(-0.12f, -0.42f, -0.48f, -0.30f, -0.50f, 0.10f)
        cubicTo(-0.51f, 0.55f, -0.20f, 0.76f, 0f, 0.76f)
        cubicTo(0.20f, 0.76f, 0.51f, 0.55f, 0.50f, 0.10f)
        cubicTo(0.48f, -0.30f, 0.12f, -0.42f, 0f, -0.62f)
        close()
    }
    EmberSpiritVariant.SOL -> Path().apply {
        moveTo(0f, -0.58f)
        cubicTo(-0.24f, -0.50f, -0.52f, -0.22f, -0.50f, 0.14f)
        cubicTo(-0.48f, 0.56f, -0.18f, 0.74f, 0f, 0.74f)
        cubicTo(0.18f, 0.74f, 0.48f, 0.56f, 0.50f, 0.14f)
        cubicTo(0.52f, -0.22f, 0.24f, -0.50f, 0f, -0.58f)
        close()
    }
    EmberSpiritVariant.CINDER -> Path().apply {
        moveTo(0f, -0.48f)
        cubicTo(-0.16f, -0.34f, -0.42f, -0.26f, -0.44f, 0.08f)
        cubicTo(-0.45f, 0.50f, -0.18f, 0.70f, 0f, 0.70f)
        cubicTo(0.18f, 0.70f, 0.45f, 0.50f, 0.44f, 0.08f)
        cubicTo(0.42f, -0.26f, 0.16f, -0.34f, 0f, -0.48f)
        close()
    }
    EmberSpiritVariant.FLARE -> Path().apply {
        moveTo(0.03f, -0.76f)
        cubicTo(-0.12f, -0.48f, -0.54f, -0.24f, -0.46f, 0.18f)
        cubicTo(-0.40f, 0.56f, -0.16f, 0.72f, 0f, 0.72f)
        cubicTo(0.18f, 0.72f, 0.44f, 0.54f, 0.47f, 0.16f)
        cubicTo(0.52f, -0.30f, 0.18f, -0.48f, 0.03f, -0.76f)
        close()
    }
    EmberSpiritVariant.PYRA -> Path().apply {
        moveTo(0f, -0.82f)
        cubicTo(-0.10f, -0.54f, -0.38f, -0.38f, -0.40f, 0.02f)
        cubicTo(-0.42f, 0.50f, -0.18f, 0.70f, 0f, 0.70f)
        cubicTo(0.18f, 0.70f, 0.42f, 0.50f, 0.40f, 0.02f)
        cubicTo(0.38f, -0.38f, 0.10f, -0.54f, 0f, -0.82f)
        close()
    }
}

private fun spiritCorePath(variant: EmberSpiritVariant): Path = when (variant) {
    EmberSpiritVariant.EMBERLING, EmberSpiritVariant.CINDER -> Path().apply {
        moveTo(0f, -0.22f)
        cubicTo(-0.12f, 0.00f, -0.16f, 0.30f, 0f, 0.48f)
        cubicTo(0.16f, 0.30f, 0.12f, 0.00f, 0f, -0.22f)
        close()
    }
    EmberSpiritVariant.SOL, EmberSpiritVariant.FLARE -> Path().apply {
        moveTo(0f, -0.36f)
        cubicTo(-0.18f, -0.04f, -0.22f, 0.30f, 0f, 0.52f)
        cubicTo(0.22f, 0.30f, 0.18f, -0.04f, 0f, -0.36f)
        close()
    }
    EmberSpiritVariant.PYRA -> Path().apply {
        moveTo(0f, -0.44f)
        cubicTo(-0.14f, -0.10f, -0.18f, 0.28f, 0f, 0.48f)
        cubicTo(0.18f, 0.28f, 0.14f, -0.10f, 0f, -0.44f)
        close()
    }
}

private fun DrawScope.drawCrest(
    variant: EmberSpiritVariant,
    paint: EmberSpiritPaint,
    wave: Float,
) {
    val sway = sin(wave * 0.9f) * 0.03f
    when (variant) {
        EmberSpiritVariant.EMBERLING -> {
            val crest = Path().apply {
                moveTo(-0.10f, -0.56f)
                cubicTo(-0.10f, -0.78f, 0.12f, -0.88f, 0.22f + sway, -0.72f)
                cubicTo(0.10f, -0.70f, 0.08f, -0.60f, 0.06f, -0.54f)
                close()
            }
            drawPath(crest, color = paint.crest)
        }
        EmberSpiritVariant.SOL -> {
            repeat(5) { index ->
                val angle = -2.7f + index * 0.36f + sway
                val tip = Offset(cos(angle) * 0.30f, -0.58f + sin(angle) * 0.22f)
                drawLine(
                    color = paint.crest,
                    start = Offset(0f, -0.46f),
                    end = tip,
                    strokeWidth = 0.045f,
                )
            }
        }
        EmberSpiritVariant.CINDER -> {
            drawOval(
                color = paint.crest.copy(alpha = 0.85f),
                topLeft = Offset(-0.18f, -0.62f),
                size = androidx.compose.ui.geometry.Size(0.36f, 0.15f),
            )
        }
        EmberSpiritVariant.FLARE -> {
            val crest = Path().apply {
                moveTo(-0.06f, -0.50f)
                cubicTo(0.04f, -0.92f, 0.42f, -0.78f, 0.34f + sway, -0.50f)
                cubicTo(0.20f, -0.58f, 0.08f, -0.50f, 0.04f, -0.42f)
                close()
            }
            drawPath(crest, color = paint.crest)
            drawPath(crest, color = Color.White.copy(alpha = 0.22f), style = Stroke(0.012f))
        }
        EmberSpiritVariant.PYRA -> {
            val halo = Path().apply {
                moveTo(-0.22f, -0.60f)
                cubicTo(-0.02f, -0.96f, 0.22f, -0.82f, 0.30f, -0.58f)
                cubicTo(0.12f, -0.68f, -0.04f, -0.62f, -0.22f, -0.60f)
                close()
            }
            drawPath(halo, brush = Brush.linearGradient(listOf(EmberCrystalViolet, EmberCrystalAqua)))
            drawCircle(
                color = Color.White.copy(alpha = 0.78f),
                radius = 0.035f,
                center = Offset(0f, -0.64f),
            )
        }
    }
}

private fun DrawScope.drawArms(
    variant: EmberSpiritVariant,
    paint: EmberSpiritPaint,
    wave: Float,
    touch: Float,
) {
    if (variant == EmberSpiritVariant.CINDER) return
    val swing = sin(wave * 1.6f) * 0.05f + touch * 0.18f
    val armColor = paint.rim.copy(alpha = 0.90f)
    // Left arm.
    withTransform({ rotate(-16f + swing * 60f, pivot = Offset(-0.36f, 0.06f)) }) {
        drawLine(
            color = armColor,
            start = Offset(-0.34f, 0.04f),
            end = Offset(-0.52f, 0.18f),
            strokeWidth = 0.085f,
        )
        drawCircle(
            color = paint.core.copy(alpha = 0.95f),
            radius = 0.065f,
            center = Offset(-0.53f, 0.20f),
        )
    }
    // Right arm.
    withTransform({ rotate(16f - swing * 60f, pivot = Offset(0.36f, 0.06f)) }) {
        drawLine(
            color = armColor,
            start = Offset(0.34f, 0.04f),
            end = Offset(0.52f, 0.18f),
            strokeWidth = 0.085f,
        )
        drawCircle(
            color = paint.core.copy(alpha = 0.95f),
            radius = 0.065f,
            center = Offset(0.53f, 0.20f),
        )
    }
}

private fun DrawScope.drawFace(
    variant: EmberSpiritVariant,
    paint: EmberSpiritPaint,
    look: Offset,
    blink: Float,
) {
    val eyeY = when (variant) {
        EmberSpiritVariant.PYRA -> -0.10f
        else -> -0.02f
    }
    val eyeSpread = when (variant) {
        EmberSpiritVariant.CINDER -> 0.15f
        EmberSpiritVariant.SOL -> 0.18f
        else -> 0.17f
    }
    val eyeRadius = when (variant) {
        EmberSpiritVariant.CINDER -> 0.095f
        EmberSpiritVariant.PYRA -> 0.085f
        else -> 0.12f
    }
    val eyeColor = Color(0xFFFFF2D8)
    val pupilColor = Color(0xFF241009)
    val leftEye = Offset(-eyeSpread, eyeY)
    val rightEye = Offset(eyeSpread, eyeY)
    val pupilShift = Offset(look.x * 0.035f, look.y * 0.025f)

    listOf(leftEye, rightEye).forEach { eye ->
        drawCircle(
            color = eyeColor.copy(alpha = 0.96f),
            radius = eyeRadius,
            center = eye,
        )
        if (blink > 0.30f) {
            val pupil = Offset(eye.x + pupilShift.x, eye.y + pupilShift.y)
            drawCircle(
                color = pupilColor,
                radius = eyeRadius * 0.48f,
                center = pupil,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.92f),
                radius = eyeRadius * 0.17f,
                center = Offset(pupil.x - eyeRadius * 0.20f, pupil.y - eyeRadius * 0.22f),
            )
        } else {
            drawLine(
                color = pupilColor,
                start = Offset(eye.x - eyeRadius * 0.65f, eye.y),
                end = Offset(eye.x + eyeRadius * 0.65f, eye.y),
                strokeWidth = eyeRadius * 0.26f,
            )
        }
        drawCircle(
            color = Color(0xFF3A1A10).copy(alpha = 0.28f),
            radius = eyeRadius,
            center = eye,
            style = Stroke(width = eyeRadius * 0.10f),
        )
    }

    // Cheeks and mouth give each personality a different expression.
    drawCircle(
        color = paint.cheek,
        radius = eyeRadius * 0.56f,
        center = Offset(-0.34f, 0.18f),
    )
    drawCircle(
        color = paint.cheek,
        radius = eyeRadius * 0.56f,
        center = Offset(0.34f, 0.18f),
    )
    val mouth = Path().apply {
        when (variant) {
            EmberSpiritVariant.SOL -> {
                moveTo(-0.10f, 0.20f)
                quadraticTo(0f, 0.34f, 0.10f, 0.20f)
            }
            EmberSpiritVariant.CINDER -> {
                moveTo(-0.06f, 0.24f)
                quadraticTo(0f, 0.18f, 0.06f, 0.24f)
            }
            EmberSpiritVariant.FLARE -> {
                moveTo(-0.08f, 0.22f)
                quadraticTo(0f, 0.30f, 0.08f, 0.22f)
            }
            else -> {
                moveTo(-0.07f, 0.23f)
                quadraticTo(0f, 0.28f, 0.07f, 0.23f)
            }
        }
    }
    drawPath(
        path = mouth,
        color = pupilColor.copy(alpha = 0.78f),
        style = Stroke(width = 0.020f),
    )
}

private fun DrawScope.drawSparkles(
    paint: EmberSpiritPaint,
    wave: Float,
    celebrate: Float,
) {
    val sparkle = 0.35f + 0.25f * sin(wave * 2.3f)
    listOf(
        Offset(-0.44f, -0.36f) to 0.030f,
        Offset(0.42f, -0.18f) to 0.024f,
        Offset(0.30f, -0.54f) to 0.020f,
    ).forEachIndexed { index, (position, radius) ->
        drawCircle(
            color = if (index == 1) EmberCrystalAqua else paint.accent,
            radius = radius * (sparkle + celebrate * 0.6f),
            center = position,
        )
    }
}
