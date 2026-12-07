package com.littlebridge.nudgey.feature.notifications

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyAmbientClock
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyAmbientMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import kotlin.math.cos
import kotlin.math.sin

private const val TWO_PI = 6.2832f

/**
 * The living identity of one notification.
 *
 * Forest grows a firefly beside a leaf, Ocean keeps a rising bubble and a fish
 * whose tail beats, Fire (and any neutral theme) keeps a soft ember. Unread
 * items breathe on the shared ambient clock; read items settle into a dim,
 * nearly still seed. Motion is read only inside the draw pass and freezes
 * under reduced motion or on low-RAM devices through the clock.
 */
@Composable
internal fun NotificationLivingSeed(
    category: NotificationCategory,
    read: Boolean,
    modifier: Modifier = Modifier,
    seedSize: Dp = 34.dp,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val clock = LocalNudgeyAmbientClock.current
    val motion = LocalNudgeyAmbientMotion.current
    val accent = when (category) {
        NotificationCategory.REMINDER -> palette.accent
        NotificationCategory.UPDATE -> palette.accentSecondary
        NotificationCategory.TIP -> palette.accentTertiary
    }
    val offset = when (category) {
        NotificationCategory.REMINDER -> 0f
        NotificationCategory.UPDATE -> 0.33f
        NotificationCategory.TIP -> 0.66f
    }

    Canvas(modifier = modifier.size(seedSize)) {
        val intensity = if (read) 0.35f else motion.resolvedIntensity()
        val phase = if (intensity <= 0f) {
            offset
        } else {
            clock.phase(periodSeconds = if (read) 26f else 9f, offset = offset)
        }
        val wave = phase * TWO_PI
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val ring = accent.copy(alpha = (if (read) 0.14f else 0.30f) * (0.7f + 0.3f * intensity))

        drawCircle(
            color = accent.copy(alpha = 0.05f),
            radius = radius * 0.82f,
            center = center,
        )
        drawCircle(
            color = ring,
            radius = radius * 0.92f,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )

        when {
            theme.id.isForest -> drawForestSeed(
                center = center,
                radius = radius,
                wave = wave,
                accent = accent,
                ink = palette.accentInk,
                intensity = intensity,
            )
            theme.id.isOcean -> drawOceanSeed(
                center = center,
                radius = radius,
                wave = wave,
                accent = accent,
                ink = palette.accentInk,
                intensity = intensity,
            )
            else -> drawEmberSeed(
                center = center,
                radius = radius,
                wave = wave,
                accent = accent,
                ink = palette.accentInk,
                intensity = intensity,
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawForestSeed(
    center: Offset,
    radius: Float,
    wave: Float,
    accent: Color,
    ink: Color,
    intensity: Float,
) {
    // A leaf leans with the same rhythm the firefly wanders on.
    rotate(degrees = -16f + sin(wave) * 10f, pivot = center) {
        drawOval(
            color = accent.copy(alpha = 0.38f + 0.22f * intensity),
            topLeft = Offset(center.x - radius * 0.11f, center.y - radius * 0.28f),
            size = Size(radius * 0.40f, radius * 0.58f),
        )
    }
    val x = center.x + sin(wave) * radius * 0.32f
    val y = center.y + cos(wave * 1.3f) * radius * 0.22f
    val halo = radius * (0.26f + 0.08f * sin(wave * 2f))
    if (halo > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.34f * intensity),
                    Color.Transparent,
                ),
                center = Offset(x, y),
                radius = halo * 2.1f,
            ),
            radius = halo * 2.1f,
            center = Offset(x, y),
        )
    }
    drawCircle(
        color = ink.copy(alpha = 0.55f + 0.35f * intensity),
        radius = radius * 0.065f,
        center = Offset(x, y),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOceanSeed(
    center: Offset,
    radius: Float,
    wave: Float,
    accent: Color,
    ink: Color,
    intensity: Float,
) {
    // A bubble keeps rising and resetting on its own loop.
    val rise = wave / TWO_PI % 1f
    val bubbleY = center.y + radius * 0.55f - rise * radius * 1.05f
    val bubbleX = center.x + sin(wave * 1.7f) * radius * 0.20f
    drawCircle(
        color = accent.copy(alpha = (0.20f + 0.30f * intensity) * (1f - rise * 0.4f)),
        radius = radius * 0.13f,
        center = Offset(bubbleX, bubbleY),
        style = Stroke(width = 1.1.dp.toPx()),
    )

    // A small fish beats its tail; the body leans into the swim direction.
    val fishX = center.x + cos(wave * 0.9f) * radius * 0.10f
    val fishY = center.y + sin(wave * 1.1f) * radius * 0.08f
    val tailWag = sin(wave * 2.4f) * 0.45f
    val bodyWidth = radius * 0.42f
    val bodyHeight = radius * 0.24f
    drawOval(
        color = accent.copy(alpha = 0.42f + 0.32f * intensity),
        topLeft = Offset(fishX - bodyWidth / 2f, fishY - bodyHeight / 2f),
        size = Size(bodyWidth, bodyHeight),
    )
    val tail = Path().apply {
        moveTo(fishX - bodyWidth * 0.45f, fishY)
        lineTo(fishX - bodyWidth * 0.85f, fishY - bodyHeight * (0.55f + tailWag))
        lineTo(fishX - bodyWidth * 0.85f, fishY + bodyHeight * (0.55f - tailWag))
        close()
    }
    drawPath(path = tail, color = accent.copy(alpha = 0.36f + 0.28f * intensity))
    drawCircle(
        color = ink.copy(alpha = 0.75f),
        radius = radius * 0.045f,
        center = Offset(fishX + bodyWidth * 0.28f, fishY - bodyHeight * 0.12f),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEmberSeed(
    center: Offset,
    radius: Float,
    wave: Float,
    accent: Color,
    ink: Color,
    intensity: Float,
) {
    val drift = sin(wave) * radius * 0.16f
    val flicker = 0.5f + 0.5f * sin(wave * 3f)
    val centerEmber = Offset(center.x + drift, center.y - radius * 0.05f + cos(wave * 1.4f) * radius * 0.10f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accent.copy(alpha = (0.18f + 0.20f * flicker) * intensity),
                Color.Transparent,
            ),
            center = centerEmber,
            radius = radius * 0.55f,
        ),
        radius = radius * 0.55f,
        center = centerEmber,
    )
    drawCircle(
        color = ink.copy(alpha = 0.45f + 0.35f * intensity),
        radius = radius * 0.08f,
        center = centerEmber,
    )
}

/**
 * A small breathing marker for section headers and the living vine. It reads
 * the ambient clock in its draw pass only.
 */
@Composable
internal fun NotificationLivingMarker(
    modifier: Modifier = Modifier,
    markerSize: Dp = 8.dp,
) {
    val palette = nudgeyTheme().palette
    val clock = LocalNudgeyAmbientClock.current
    val motion = LocalNudgeyAmbientMotion.current
    Canvas(modifier = modifier.size(markerSize)) {
        val intensity = motion.resolvedIntensity()
        val phase = if (intensity <= 0f) 0.25f else clock.phase(periodSeconds = 7f, offset = 0.25f)
        val breath = 0.55f + 0.45f * (0.5f + 0.5f * sin(phase * TWO_PI))
        drawCircle(
            color = palette.accent.copy(alpha = 0.22f * breath),
            radius = size.minDimension * 0.5f * (0.85f + 0.25f * breath),
        )
        drawCircle(
            color = palette.accent.copy(alpha = 0.55f + 0.35f * breath),
            radius = size.minDimension * 0.24f,
        )
    }
}
