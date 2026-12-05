// theme-allow: procedural scene art; white is a light/shading value, not a themed surface.
package com.littlebridge.nudgey.feature.missions

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.missions.resources.Res as MissionsRes
import com.littlebridge.nudgey.feature.missions.resources.missions_sapling
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.missions_level_details_cta
import com.littlebridge.nudgey.localization.missions_level_format
import com.littlebridge.nudgey.localization.missions_xp_format
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.cos
import kotlin.math.sin

private const val TAU = 6.2832f

/** One wind-blown leaf: deterministic seed, speed and size. */
private data class WindLeaf(
    val seed: Float,
    val speed: Float,
    val baseY: Float,
    val sway: Float,
    val sizeDp: Float,
    val alpha: Float,
)

private val windLeaves = listOf(
    WindLeaf(0.05f, 0.55f, 0.12f, 14f, 13f, 0.40f),
    WindLeaf(0.21f, 0.80f, 0.26f, 20f, 10f, 0.34f),
    WindLeaf(0.37f, 0.45f, 0.08f, 12f, 15f, 0.42f),
    WindLeaf(0.44f, 0.95f, 0.38f, 24f, 9f, 0.30f),
    WindLeaf(0.58f, 0.62f, 0.19f, 16f, 12f, 0.38f),
    WindLeaf(0.66f, 1.15f, 0.44f, 28f, 8f, 0.26f),
    WindLeaf(0.73f, 0.50f, 0.30f, 18f, 14f, 0.36f),
    WindLeaf(0.81f, 0.88f, 0.05f, 22f, 11f, 0.32f),
    WindLeaf(0.90f, 0.70f, 0.35f, 15f, 12f, 0.30f),
    WindLeaf(0.97f, 1.05f, 0.22f, 26f, 9f, 0.24f),
    WindLeaf(0.13f, 0.72f, 0.52f, 17f, 11f, 0.34f),
    WindLeaf(0.32f, 1.10f, 0.60f, 25f, 8f, 0.26f),
    WindLeaf(0.69f, 0.58f, 0.55f, 19f, 13f, 0.36f),
    WindLeaf(0.86f, 0.92f, 0.47f, 21f, 10f, 0.30f),
)

/**
 * Full-bleed living Missions hero.
 *
 * Forest: a sapling rooted in a soil mound at the right, ringed by an XP growth
 * arc, inside a wind field - leaves crossing the whole header on different
 * speeds, fireflies that multiply with today's sessions, and slow air streaks.
 *
 * Ocean: the same art as a porthole with the turtle, ringed by the same arc,
 * inside rising bubbles, light rays and drifting motes.
 *
 * Fire: the same growth ring over a basalt shelf with rising embers and a warm
 * halo instead of a grove field, soil or wind-blown leaves.
 *
 * The ring is the XP affordance: the level/stage crest and the truthful
 * within-level XP sit at the bottom of the medallion and open the level dialog.
 */
@Composable
internal fun MissionsHeroScene(
    levelStage: MissionLevelStage,
    xpFraction: Float,
    sessionsToday: Int,
    showMedallion: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isOcean = theme.id.isOcean
    val isFire = theme.id.isFire
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animate = !reduceMotion && !lowRam

    val phase: State<Float> = if (animate) {
        rememberInfiniteTransition(label = "missionsHeroAmbient").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (isOcean) {
                        NudgeyMotion.Ambient.LongLoop
                    } else {
                        NudgeyMotion.Ambient.SlowDrift
                    },
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "missionsHeroPhase",
        )
    } else {
        rememberUpdatedState(0.28f)
    }
    val progress by animateFloatAsState(
        targetValue = xpFraction.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            tween(NudgeyMotion.Slow, easing = NudgeyMotion.StandardEasing)
        },
        label = "missionsGrowthRing",
    )
    val artScale = when (levelStage) {
        MissionLevelStage.SEEDLING -> 0.82f
        MissionLevelStage.GROWING -> 0.90f
        MissionLevelStage.FLOURISHING -> 0.96f
        MissionLevelStage.BLOOMING -> 1.02f
        MissionLevelStage.ROOTED -> 1.08f
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val artSize = minOf(maxHeight * 0.46f, maxWidth * 0.40f) * artScale
        val centerX = maxWidth * 0.73f
        val groundY = maxHeight * 0.84f
        val ringRadius = artSize * 0.55f
        val ringCenterY = groundY - artSize * 0.52f
        val medallionSize = maxOf(artSize, ringRadius * 2f) + 8.dp
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isFire) {
                        Modifier.testTag("missions_identity_ornament")
                    } else {
                        Modifier
                    },
                ),
        ) {
            val p = phase.value
            val wave = p * TAU
            val accent = palette.accent
            val glow = palette.accentGlow
            val cx = centerX.toPx()
            val cy = ringCenterY.toPx()
            val radius = ringRadius.toPx()

            when {
                isOcean -> {
                    drawWaterRays(wave, glow)
                    drawOceanField(wave, glow, accent)
                    if (showMedallion) drawGrowthRing(cx, cy, radius, progress, accent)
                }
                isFire -> {
                    drawEmberField(
                        wave = wave,
                        sessionsToday = sessionsToday,
                        glow = glow,
                        accent = accent,
                        gold = palette.accentTertiary,
                    )
                    if (showMedallion) {
                        drawGrowthRing(cx, cy, radius, progress, accent)
                        drawBasaltGround(groundY.toPx(), glow, accent)
                    }
                }
                else -> {
                    drawAirStreaks(wave, glow)
                    drawGroveField(wave, sessionsToday, glow, accent)
                    if (showMedallion) {
                        drawGrowthRing(cx, cy, radius, progress, accent)
                        drawSoil(groundY.toPx(), glow, accent)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .offset(
                    x = centerX - medallionSize / 2f,
                    y = ringCenterY - medallionSize / 2f,
                )
                .size(medallionSize)
                .testTag("missions_medallion"),
        ) {
            if (showMedallion) Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(medallionSize),
                contentAlignment = Alignment.Center,
            ) {
                if (isOcean) {
                    Box(
                        modifier = Modifier
                            .size(artSize)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .border(
                                width = 1.5.dp,
                                color = palette.accent.copy(alpha = 0.55f),
                                shape = androidx.compose.foundation.shape.CircleShape,
                            ),
                    ) {
                        Image(
                            painter = themePainter(
                                ThemeAssetSlot.MISSIONS_SAPLING,
                                MissionsRes.drawable.missions_sapling,
                            ),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val w = phase.value * TAU
                                    val drift = sin(w)
                                    val bob = sin(w * 2f + 0.9f)
                                    val zoom = 1.07f + 0.010f * sin(w * 0.5f)
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = drift * 4.dp.toPx()
                                    translationY = bob * 3.dp.toPx()
                                    rotationZ = drift * 0.9f
                                },
                        )
                    }
                } else {
                    Image(
                        painter = themePainter(
                            ThemeAssetSlot.MISSIONS_SAPLING,
                            MissionsRes.drawable.missions_sapling,
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(artSize)
                            .graphicsLayer {
                                // A barely-there float so the sapling never looks pasted on.
                                val w = phase.value * TAU
                                translationY = sin(w) * 2.5.dp.toPx()
                                rotationZ = sin(w * 0.7f) * 0.6f
                            },
                    )
                }
            }

        }
    }
}

/** Thin growth ring: quiet track, accent arc for XP within the current level. */
private fun DrawScope.drawGrowthRing(
    cx: Float,
    cy: Float,
    radius: Float,
    progress: Float,
    accent: Color,
) {
    drawCircle(
        color = accent.copy(alpha = 0.14f),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = 3.dp.toPx()),
    )
    if (progress <= 0f) return
    drawArc(
        color = accent.copy(alpha = 0.85f),
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(cx - radius, cy - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
    )
}

/** Slow air streaks that read as wind moving across the header. */
private fun DrawScope.drawAirStreaks(wave: Float, glow: Color) {
    repeat(4) { i ->
        val baseY = size.height * (0.12f + 0.18f * i)
        val travel = size.width * 1.25f
        val x = ((wave / TAU * (0.6f + i * 0.12f) + i * 0.31f) % 1f) * travel - size.width * 0.15f
        val length = size.width * (0.18f + 0.05f * i)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, glow.copy(alpha = 0.16f), Color.Transparent),
                start = Offset(x, baseY),
                end = Offset(x + length, baseY - 10.dp.toPx()),
            ),
            start = Offset(x, baseY),
            end = Offset(x + length, baseY - 10.dp.toPx()),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Leaves crossing the whole header plus the session-driven fireflies. */
private fun DrawScope.drawGroveField(
    wave: Float,
    sessionsToday: Int,
    glow: Color,
    accent: Color,
) {
    val fireflies = (1 + sessionsToday).coerceIn(1, 8)
    repeat(fireflies) { i ->
        val baseX = size.width * (0.10f + 0.80f * ((i * 0.37f) % 1f))
        val baseY = size.height * (0.10f + 0.62f * ((i * 0.53f) % 1f))
        val x = baseX + sin(wave + i * 1.7f) * 14.dp.toPx()
        val y = baseY + cos(wave * 1.3f + i * 2.1f) * 10.dp.toPx()
        val twinkle = 0.5f + 0.5f * sin(wave * (1.6f + i * 0.4f) + i)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.34f * twinkle), Color.Transparent),
                center = Offset(x, y),
                radius = 13.dp.toPx(),
            ),
            radius = 13.dp.toPx(),
            center = Offset(x, y),
        )
        drawCircle(
            color = accent.copy(alpha = 0.65f * twinkle),
            radius = 1.9.dp.toPx(),
            center = Offset(x, y),
        )
    }

    repeat(9) { i ->
        val mx = size.width * (0.06f + 0.88f * ((i * 0.29f) % 1f)) +
            sin(wave * 0.8f + i) * 18.dp.toPx()
        val my = size.height * (0.08f + 0.58f * ((i * 0.41f) % 1f)) +
            cos(wave * 0.6f + i * 1.3f) * 12.dp.toPx()
        drawCircle(
            color = glow.copy(alpha = 0.12f + 0.06f * sin(wave + i)),
            radius = 1.4.dp.toPx(),
            center = Offset(mx, my),
        )
    }

    windLeaves.forEach { leaf ->
        // Each leaf crosses the header at its own speed and bobs on the gust.
        val travel = (wave / TAU * leaf.speed + leaf.seed) % 1f
        val x = -size.width * 0.08f + travel * size.width * 1.16f
        val y = size.height * leaf.baseY + sin(wave * 1.6f + leaf.seed * TAU) * leaf.sway.dp.toPx()
        val sizePx = leaf.sizeDp.dp.toPx()
        val tilt = 34f * sin(wave * 1.2f + leaf.seed * TAU) + 14f
        translate(x, y) {
            rotate(tilt) {
                val path = Path().apply {
                    moveTo(0f, -sizePx * 0.55f)
                    quadraticBezierTo(sizePx * 0.52f, 0f, 0f, sizePx * 0.55f)
                    quadraticBezierTo(-sizePx * 0.52f, 0f, 0f, -sizePx * 0.55f)
                    close()
                }
                drawPath(path, accent.copy(alpha = leaf.alpha))
                drawLine(
                    color = accent.copy(alpha = leaf.alpha * 0.6f),
                    start = Offset(0f, -sizePx * 0.42f),
                    end = Offset(0f, sizePx * 0.42f),
                    strokeWidth = 0.8.dp.toPx(),
                )
            }
        }
    }
}

/** A soft soil mound under the sapling, with a few grass blades. */
private fun DrawScope.drawSoil(
    groundY: Float,
    glow: Color,
    accent: Color,
) {
    val moundWidth = size.width * 0.46f
    val moundHeight = 26.dp.toPx()
    val left = size.width * 0.73f - moundWidth / 2f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.26f), Color.Transparent),
            center = Offset(size.width * 0.73f, groundY),
            radius = moundWidth * 0.6f,
        ),
        topLeft = Offset(left, groundY - moundHeight),
        size = Size(moundWidth, moundHeight * 2f),
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(left + moundWidth * 0.10f, groundY),
        size = Size(moundWidth * 0.80f, moundHeight),
    )
    repeat(7) { i ->
        val bx = left + moundWidth * (0.18f + 0.64f * (i / 6f))
        val tip = 7.dp.toPx() + (i % 3) * 2.dp.toPx()
        drawLine(
            color = accent.copy(alpha = 0.35f),
            start = Offset(bx, groundY),
            end = Offset(bx + (i % 2 * 2 - 1) * 2.dp.toPx(), groundY - tip),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Rising embers over a faint basalt haze, plus session-driven brighter sparks. */
private fun DrawScope.drawEmberField(
    wave: Float,
    sessionsToday: Int,
    glow: Color,
    accent: Color,
    gold: Color,
) {
    // Warm volcanic haze pooling toward the floor of the header.
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, accent.copy(alpha = 0.07f)),
            startY = size.height * 0.55f,
            endY = size.height,
        ),
    )
    repeat(16) { i ->
        val t = (wave / TAU * (0.4f + (i % 5) * 0.09f) + i * 0.137f) % 1f
        val x = size.width * (0.06f + 0.88f * ((i * 0.37f) % 1f)) +
            sin(wave * 1.3f + i * 1.7f) * 8.dp.toPx()
        // Embers rise from the base to just above the top edge.
        val y = size.height * (1.02f - t * 0.96f)
        val radius = (1.4f + (i % 4) * 0.6f).dp.toPx()
        val twinkle = 0.5f + 0.5f * sin(wave * (2.1f + i * 0.3f) + i)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.24f * twinkle), Color.Transparent),
                center = Offset(x, y),
                radius = radius * 3.2f,
            ),
            radius = radius * 3.2f,
            center = Offset(x, y),
        )
        drawCircle(
            color = gold.copy(alpha = 0.50f * twinkle),
            radius = radius,
            center = Offset(x, y),
        )
    }
    // Brighter embers echo today's sessions, like the grove's fireflies.
    val sparks = (1 + sessionsToday).coerceIn(1, 8)
    repeat(sparks) { i ->
        val x = size.width * (0.12f + 0.76f * ((i * 0.41f) % 1f)) +
            sin(wave * 1.5f + i * 2.1f) * 11.dp.toPx()
        val y = size.height * (0.92f - ((wave / TAU * 0.55f + i * 0.19f) % 1f) * 0.72f)
        val twinkle = 0.5f + 0.5f * sin(wave * (1.8f + i * 0.4f) + i)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.34f * twinkle), Color.Transparent),
                center = Offset(x, y),
                radius = 12.dp.toPx(),
            ),
            radius = 12.dp.toPx(),
            center = Offset(x, y),
        )
        drawCircle(
            color = accent.copy(alpha = 0.60f * twinkle),
            radius = 1.8.dp.toPx(),
            center = Offset(x, y),
        )
    }
}

/** A basalt shelf under the sapling with a warm rim and molten cracks. */
private fun DrawScope.drawBasaltGround(
    groundY: Float,
    glow: Color,
    accent: Color,
) {
    val slabWidth = size.width * 0.50f
    val left = size.width * 0.73f - slabWidth / 2f
    val shelfTop = groundY - 4.dp.toPx()
    // Warm light spilling onto the stone.
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(size.width * 0.73f, groundY),
            radius = slabWidth * 0.62f,
        ),
        topLeft = Offset(left, shelfTop - 26.dp.toPx()),
        size = Size(slabWidth, 60.dp.toPx()),
    )
    // Dark basalt shelf.
    drawOval(
        color = Color.Black.copy(alpha = 0.36f),
        topLeft = Offset(left + slabWidth * 0.06f, shelfTop),
        size = Size(slabWidth * 0.88f, 16.dp.toPx()),
    )
    // Warm rim light along the shelf's top edge.
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, accent.copy(alpha = 0.42f), Color.Transparent),
            startX = left + slabWidth * 0.10f,
            endX = left + slabWidth * 0.90f,
        ),
        start = Offset(left + slabWidth * 0.14f, shelfTop + 2.dp.toPx()),
        end = Offset(left + slabWidth * 0.86f, shelfTop + 2.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
    )
    // Molten cracks glowing through the stone.
    repeat(3) { i ->
        val cx = left + slabWidth * (0.26f + 0.24f * i)
        val cy = shelfTop + 6.dp.toPx() + (i % 2) * 2.dp.toPx()
        drawLine(
            color = accent.copy(alpha = 0.30f + 0.08f * i),
            start = Offset(cx - 5.dp.toPx(), cy),
            end = Offset(cx + 6.dp.toPx(), cy + 3.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Diagonal light rays sweeping the water. */
private fun DrawScope.drawWaterRays(wave: Float, glow: Color) {
    repeat(3) { i ->
        val shift = sin(wave * 0.35f + i * 1.9f) * size.width * 0.05f
        val x = size.width * (0.18f + i * 0.26f) + shift
        val top = Offset(x, -size.height * 0.05f)
        val bottom = Offset(x + size.width * 0.16f, size.height * 0.62f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(glow.copy(alpha = 0.11f), Color.Transparent),
                start = top,
                end = bottom,
            ),
            start = top,
            end = bottom,
            strokeWidth = 22.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** Rising bubbles plus a few twinkling glints across the header. */
private fun DrawScope.drawOceanField(
    wave: Float,
    glow: Color,
    accent: Color,
) {
    repeat(14) { i ->
        val t = (wave / TAU * (0.5f + (i % 4) * 0.15f) + i * 0.11f) % 1f
        val x = size.width * (0.08f + 0.84f * ((i * 0.31f) % 1f)) +
            sin(t * TAU * 1.2f + i) * 7.dp.toPx()
        val y = size.height * (0.98f - 0.86f * t)
        val radius = (2.0f + (i % 4) * 1.4f).dp.toPx()
        drawCircle(
            color = Color.White.copy(alpha = 0.06f + 0.08f * t),
            radius = radius,
            center = Offset(x, y),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.10f + 0.12f * t),
            radius = radius * 0.35f,
            center = Offset(x - radius * 0.3f, y - radius * 0.3f),
        )
    }
    repeat(6) { i ->
        val x = size.width * (0.12f + 0.76f * ((i * 0.47f) % 1f))
        val y = size.height * (0.14f + 0.52f * ((i * 0.61f) % 1f))
        val twinkle = 0.5f + 0.5f * sin(wave * (1.7f + i * 0.3f) + i)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.20f * twinkle), Color.Transparent),
                center = Offset(x, y),
                radius = 9.dp.toPx(),
            ),
            radius = 9.dp.toPx(),
            center = Offset(x, y),
        )
        drawCircle(
            color = accent.copy(alpha = 0.40f * twinkle),
            radius = 1.3.dp.toPx(),
            center = Offset(x, y),
        )
    }
}
