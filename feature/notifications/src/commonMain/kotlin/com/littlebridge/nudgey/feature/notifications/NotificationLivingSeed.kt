package com.littlebridge.nudgey.feature.notifications

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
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
import com.littlebridge.nudgey.core.designsystem.motion.NudgeyAmbientProfile
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import kotlin.math.cos
import kotlin.math.sin

private const val TWO_PI = 6.2832f

/** Category identity colour, shared by the seed, the rail and the pond. */
@Composable
internal fun notificationAccent(category: NotificationCategory) = with(nudgeyTheme().palette) {
    when (category) {
        NotificationCategory.REMINDER -> accent
        NotificationCategory.UPDATE -> accentSecondary
        NotificationCategory.TIP -> accentTertiary
    }
}

/** Per-category phase offset so items never breathe in unison. */
internal fun notificationPhaseOffset(category: NotificationCategory): Float = when (category) {
    NotificationCategory.REMINDER -> 0f
    NotificationCategory.UPDATE -> 0.33f
    NotificationCategory.TIP -> 0.66f
}

/** Width of the rail that carries the feed's continuous vine. */
internal val NotificationVineNodeWidth = 40.dp

/** Opacity of the spine where one leaf/header meets the next. */
internal const val NotificationVineEdgeAlpha = 0.26f

/**
 * One opacity policy for the spine, shared by leaf cards and headers so the
 * vine never steps in brightness at a boundary. Read-state dimming belongs to
 * the seed, not to the connecting spine.
 */
internal fun notificationVineLineFactor(ambientIntensity: Float): Float =
    0.72f + 0.28f * ambientIntensity.coerceIn(0f, 1f)

/**
 * Edge alpha for a header, resolved against the current ambient motion.
 * A sleeping vine (quiet hours) drops to the settled ambient profile.
 */
@Composable
internal fun notificationVineEdgeAlpha(sleeping: Boolean = false): Float =
    NotificationVineEdgeAlpha * notificationVineLineFactor(
        sleepingAmbientIntensity(
            ambient = LocalNudgeyAmbientMotion.current.resolvedIntensity(),
            sleeping = sleeping,
        ),
    )

/** Ambient intensity after the sleeping (quiet-hours) settled profile. */
internal fun sleepingAmbientIntensity(ambient: Float, sleeping: Boolean): Float =
    if (sleeping) ambient * NudgeyAmbientProfile.Settled.intensity else ambient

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
    sleeping: Boolean = false,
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
        val intensity = sleepingAmbientIntensity(
            ambient = if (read) 0.35f else motion.resolvedIntensity(),
            sleeping = sleeping,
        )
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

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawForestSeed(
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

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOceanSeed(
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

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEmberSeed(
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

/**
 * A node on the feed's living vine.
 *
 * The vine runs the full height of the feed item so consecutive leaves read as
 * one continuous plant/current, with drifting motes and a breathing organism
 * at each attachment. Forest grows a vine with leaves, Ocean a current with
 * bubbles, Fire a rising ember thread. A short stem curves from the spine into
 * the leaf card. Everything is drawn from the shared ambient clock inside the
 * draw pass.
 */
@Composable
internal fun NotificationVineNode(
    category: NotificationCategory,
    read: Boolean,
    modifier: Modifier = Modifier,
    severity: NotificationSeverity = NotificationSeverity.LEAF,
    sleeping: Boolean = false,
    bowFraction: Float = 0f,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val clock = LocalNudgeyAmbientClock.current
    val motion = LocalNudgeyAmbientMotion.current
    val accent = notificationAccent(category)
    val offset = notificationPhaseOffset(category)

    Box(modifier = modifier.width(NotificationVineNodeWidth).fillMaxHeight()) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val ambient = sleepingAmbientIntensity(
                ambient = motion.resolvedIntensity(),
                sleeping = sleeping,
            )
            val intensity = (if (read) 0.38f else 1f) * ambient
            val phase = if (intensity <= 0f) offset else clock.phase(periodSeconds = 8f, offset = offset)
            val x = size.width / 2f
            val attachY = 17.dp.toPx()
            // The spine keeps a stable, readable alpha even on read cards and
            // under reduced motion; only the drifting motes need motion.
            val lineFactor = notificationVineLineFactor(ambient)
            val lineBrush = Brush.verticalGradient(
                colors = listOf(
                    accent.copy(alpha = NotificationVineEdgeAlpha * lineFactor),
                    accent.copy(alpha = 0.42f * lineFactor),
                    accent.copy(alpha = 0.30f * lineFactor),
                    accent.copy(alpha = NotificationVineEdgeAlpha * lineFactor),
                ),
                startY = 0f,
                endY = size.height,
            )
            // Tug-the-Vine bows the spine toward its card: a quadratic curve
            // whose control point follows the tug fraction. At rest the
            // control point sits on the spine, so the vine stays straight.
            val bowPx = bowFraction.coerceIn(0f, 1f) * size.width
            val spine = Path().apply {
                moveTo(x, 0f)
                quadraticBezierTo(x + bowPx, size.height / 2f, x, size.height)
            }
            drawPath(
                path = spine,
                brush = lineBrush,
                style = Stroke(width = 1.4.dp.toPx()),
            )
            // The stem that holds this leaf: it leaves the spine (at its
            // bowed position) and curves into the card's left edge at the
            // organism's height.
            val attachT = if (size.height > 0f) (attachY / size.height).coerceIn(0f, 1f) else 0f
            val spineAttachX = x + 2f * attachT * (1f - attachT) * bowPx
            val stem = Path().apply {
                moveTo(spineAttachX, attachY)
                cubicTo(
                    x + size.width * 0.35f, attachY - 2.dp.toPx(),
                    x + size.width * 0.70f, attachY + 2.dp.toPx(),
                    size.width, attachY,
                )
            }
            drawPath(
                path = stem,
                color = accent.copy(alpha = 0.40f * lineFactor),
                style = Stroke(width = 1.2.dp.toPx()),
            )
            // A bud knot ties a needs-attention leaf to the vine.
            if (severity == NotificationSeverity.BUD) {
                drawCircle(
                    color = accent.copy(alpha = 0.80f * lineFactor),
                    radius = 3.dp.toPx(),
                    center = Offset(spineAttachX, attachY),
                )
                drawCircle(
                    color = accent.copy(alpha = 0.45f * lineFactor),
                    radius = 5.2.dp.toPx(),
                    center = Offset(spineAttachX, attachY),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            // Motes travel down the vine on the shared rhythm; a sleeping
            // vine emits fewer, dimmer motes on the settled profile.
            repeat(if (sleeping) 2 else 4) { index ->
                val travel = (phase + index * 0.25f) % 1f
                val y = attachY + (size.height - attachY) * travel
                val fade = (1f - travel).coerceIn(0f, 1f)
                // Motes ride the (possibly bowed) spine at their height.
                val moteT = if (size.height > 0f) (y / size.height).coerceIn(0f, 1f) else 0f
                val moteX = x + 2f * moteT * (1f - moteT) * bowPx
                when {
                    theme.id.isForest -> {
                        rotate(degrees = sin(travel * TWO_PI * 2f) * 18f, pivot = Offset(moteX, y)) {
                            drawOval(
                                color = accent.copy(alpha = 0.28f * fade * intensity),
                                topLeft = Offset(moteX - 2.6.dp.toPx(), y - 1.2.dp.toPx()),
                                size = Size(5.2.dp.toPx(), 2.4.dp.toPx()),
                            )
                        }
                    }
                    theme.id.isOcean -> drawCircle(
                        color = accent.copy(alpha = 0.24f * fade * intensity),
                        radius = (2.4f - index * 0.35f).dp.toPx(),
                        center = Offset(moteX, y),
                        style = Stroke(width = 0.9.dp.toPx()),
                    )
                    else -> drawCircle(
                        color = accent.copy(alpha = 0.26f * fade * intensity),
                        radius = (2f - index * 0.3f).dp.toPx(),
                        center = Offset(moteX, y),
                    )
                }
            }
        }
        NotificationLivingSeed(
            category = category,
            read = read,
            seedSize = 34.dp,
            sleeping = sleeping,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

/**
 * The unread summary as a pool of water: expanding ripples around the theme's
 * organism. Replaces the static badge disc; the count still lives in the text.
 */
@Composable
internal fun NotificationAttentionPond(
    category: NotificationCategory,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val clock = LocalNudgeyAmbientClock.current
    val motion = LocalNudgeyAmbientMotion.current
    val accent = notificationAccent(category)
    val offset = notificationPhaseOffset(category)

    Canvas(modifier = modifier.size(56.dp)) {
        val intensity = motion.resolvedIntensity()
        val center = Offset(size.width / 2f, size.height / 2f)
        val base = size.minDimension / 2f
        drawCircle(color = accent.copy(alpha = 0.07f), radius = base * 0.94f, center = center)
        if (active && intensity > 0f) {
            repeat(3) { index ->
                val ripple = clock.phase(periodSeconds = 5.2f, offset = offset + index / 3f)
                drawCircle(
                    color = accent.copy(alpha = (1f - ripple) * 0.20f * intensity),
                    radius = base * (0.28f + 0.66f * ripple),
                    center = center,
                    style = Stroke(width = 0.9.dp.toPx()),
                )
            }
        }
        val wave = if (intensity <= 0f) offset * TWO_PI else clock.phase(6f, offset) * TWO_PI
        val organismRadius = base * 0.52f
        when {
            theme.id.isForest -> drawForestSeed(center, organismRadius, wave, accent, palette.accentInk, if (active) intensity else 0.4f)
            theme.id.isOcean -> drawOceanSeed(center, organismRadius, wave, accent, palette.accentInk, if (active) intensity else 0.4f)
            else -> drawEmberSeed(center, organismRadius, wave, accent, palette.accentInk, if (active) intensity else 0.4f)
        }
    }
}
