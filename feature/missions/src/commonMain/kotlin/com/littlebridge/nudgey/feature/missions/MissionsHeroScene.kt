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
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyWorldState
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpirit
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpiritVariant
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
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
 * Fire: the living Emberlands quest world - an EmberlandsScene backdrop, a
 * floating fire spirit above a molten altar, ringed by small relic medallions -
 * with the same XP growth ring and level crest instead of a grove field or wind.
 *
 * The ring is the XP affordance: the level/stage crest and the truthful
 * within-level XP sit at the bottom of the medallion and open the level dialog.
 */
/**
 * Wave 2 Pilgrimage — ambient alpha behind the hero art scales with world
 * presence ("the path feels lived-in"), living worlds only. Mirrors the
 * Activities conditions curve; FIRE/plain return 0 (no layer composed).
 * Pure so the mapping is host-testable without a composition.
 */
internal fun missionAmbientAlpha(presence: Float, livingWorld: Boolean): Float =
    if (!livingWorld) 0f else 0.25f + 0.55f * presence.coerceIn(0f, 1f)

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
    val ambientAlpha = missionAmbientAlpha(
        presence = LocalNudgeyWorldState.current.presence,
        livingWorld = theme.id.isForest || isOcean,
    )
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
        // Wave 2 Pilgrimage: presence-scaled ambient field behind the hero
        // art (first child = drawn first; matchParentSize never sizes the
        // parent, so layout is unchanged). Skipped entirely outside living
        // worlds — the Fire Emberlands branch below stays byte-identical.
        if (ambientAlpha > 0f) {
            NudgeyAmbientField(
                modifier = Modifier.matchParentSize(),
                alphaScale = ambientAlpha,
            )
        }
        // The spirit art paints past its Canvas bounds (~1.6x the requested size),
        // so Fire requests ~107dp to land at a ~170dp visual footprint: ~40% of
        // the hero width, with the title/subtitle clear underneath.
        val fireArtSize = minOf(maxWidth * 0.26f, maxHeight * 0.34f).coerceAtMost(110.dp)
        val artSize = if (isFire) {
            fireArtSize
        } else {
            minOf(maxHeight * 0.46f, maxWidth * 0.40f) * artScale
        }
        val centerX = maxWidth * (if (isFire) 0.75f else 0.73f)
        val groundY = maxHeight * (if (isFire) 0.70f else 0.84f)
        // The Fire XP ring circles the smaller floating spirit; Forest/Ocean keep
        // their original ring geometry.
        val ringRadius = artSize * (if (isFire) 0.95f else 0.55f)
        val ringCenterY = if (isFire) {
            maxHeight * 0.38f
        } else {
            groundY - artSize * 0.52f
        }
        val medallionSize = maxOf(artSize, ringRadius * 2f) + 8.dp
        if (isFire) {
            // Fire hero backdrop: the living Emberlands kingdom.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("missions_identity_ornament"),
            ) {
                EmberlandsScene(
                    variant = EmberlandsSceneVariant.MISSIONS,
                    modifier = Modifier.fillMaxSize(),
                    animate = animate,
                )
            }
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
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
                    drawQuestWorld(
                        wave = wave,
                        cx = cx,
                        ringCy = cy,
                        groundY = groundY.toPx(),
                        artSize = artSize.toPx(),
                        ringRadius = radius,
                        glow = glow,
                        accent = accent,
                        gold = palette.accentTertiary,
                    )
                    if (showMedallion) drawGrowthRing(cx, cy, radius, progress, accent)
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
                } else if (isFire) {
                    // Energetic fire spirit at the centre of the quest world.
                    EmberSpirit(
                        variant = EmberSpiritVariant.FLARE,
                        size = artSize,
                        animate = animate,
                    )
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
        // Whole-cycle harmonics keep the fireflies continuous across the loop
        // seam instead of snapping in place together.
        val x = baseX + sin(wave + i * 1.7f) * 14.dp.toPx()
        val y = baseY + cos(wave * 2f + i * 2.1f) * 10.dp.toPx()
        val twinkleCycles = 2 + (i % 3)
        val twinkle = 0.5f + 0.5f * sin(wave * twinkleCycles + i)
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
            sin(wave + i) * 18.dp.toPx()
        val my = size.height * (0.08f + 0.58f * ((i * 0.41f) % 1f)) +
            cos(wave * 2f + i * 1.3f) * 12.dp.toPx()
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
        val y = size.height * leaf.baseY + sin(wave * 2f + leaf.seed * TAU) * leaf.sway.dp.toPx()
        val sizePx = leaf.sizeDp.dp.toPx()
        val tilt = 34f * sin(wave + leaf.seed * TAU) + 14f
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

/**
 * Fire quest world: a floating spirit above a molten altar, ringed by three
 * small relic medallions. Everything is procedural and decorative; the XP ring
 * is drawn separately so the level crest keeps its meaning.
 */
private fun DrawScope.drawQuestWorld(
    wave: Float,
    cx: Float,
    ringCy: Float,
    groundY: Float,
    artSize: Float,
    ringRadius: Float,
    glow: Color,
    accent: Color,
    gold: Color,
) {
    // Warm halo behind the spirit.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glow.copy(alpha = 0.20f),
                accent.copy(alpha = 0.06f),
                Color.Transparent,
            ),
            center = Offset(cx, ringCy),
            radius = ringRadius * 1.25f,
        ),
        radius = ringRadius * 1.25f,
        center = Offset(cx, ringCy),
    )
    // Molten light spilling around the altar below the floating spirit.
    val altarWidth = artSize * 1.15f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(gold.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(cx, groundY),
            radius = altarWidth * 0.72f,
        ),
        topLeft = Offset(cx - altarWidth * 0.72f, groundY - artSize * 0.12f),
        size = Size(altarWidth * 1.44f, artSize * 0.26f),
    )
    // Dark obsidian altar with a warm rim.
    drawOval(
        color = Color.Black.copy(alpha = 0.34f),
        topLeft = Offset(cx - altarWidth / 2f, groundY - artSize * 0.02f),
        size = Size(altarWidth, artSize * 0.14f),
    )
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, accent.copy(alpha = 0.45f), Color.Transparent),
            startX = cx - altarWidth * 0.44f,
            endX = cx + altarWidth * 0.44f,
        ),
        start = Offset(cx - altarWidth * 0.42f, groundY),
        end = Offset(cx + altarWidth * 0.42f, groundY),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
    )
    // Molten seams glowing through the stone.
    repeat(3) { i ->
        val seamX = cx + (i - 1) * altarWidth * 0.22f
        drawLine(
            color = accent.copy(alpha = 0.22f + 0.06f * i),
            start = Offset(seamX - artSize * 0.05f, groundY + artSize * 0.03f),
            end = Offset(seamX + artSize * 0.06f, groundY + artSize * 0.06f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
    // Three small relic medallions orbit the spirit, outside the title text.
    val bobA = sin(wave + 0.4f) * 3.dp.toPx()
    val bobB = sin(wave + 2.1f) * 3.dp.toPx()
    val bobC = sin(wave + 4.2f) * 3.dp.toPx()
    drawFloatingRelic(
        center = Offset(cx - ringRadius * 1.02f, ringCy - ringRadius * 0.55f + bobA),
        radius = ringRadius * 0.12f,
        color = gold,
        pulse = 0.65f + 0.35f * sin(wave * 1.6f),
    )
    drawFloatingRelic(
        center = Offset(cx + ringRadius * 0.65f, ringCy + ringRadius * 0.90f + bobB),
        radius = ringRadius * 0.10f,
        color = accent,
        pulse = 0.65f + 0.35f * sin(wave * 1.6f + 1.7f),
    )
    drawFloatingRelic(
        center = Offset(cx - ringRadius * 0.70f, ringCy + ringRadius * 0.86f + bobC),
        radius = ringRadius * 0.11f,
        color = gold,
        pulse = 0.65f + 0.35f * sin(wave * 1.6f + 3.1f),
    )
}

/** A small floating relic medallion: dark disc, accent rim, faceted shard. */
private fun DrawScope.drawFloatingRelic(
    center: Offset,
    radius: Float,
    color: Color,
    pulse: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.22f * pulse), Color.Transparent),
            center = center,
            radius = radius * 2.4f,
        ),
        radius = radius * 2.4f,
        center = center,
    )
    drawCircle(
        color = Color.Black.copy(alpha = 0.28f),
        radius = radius * 1.45f,
        center = center,
    )
    drawCircle(
        color = color.copy(alpha = 0.55f * pulse),
        radius = radius * 1.45f,
        center = center,
        style = Stroke(1.1.dp.toPx()),
    )
    drawRelicCrystal(
        center = center,
        height = radius * 2.1f,
        color = color,
        pulse = pulse,
    )
}

/** A small faceted relic shard with a soft pulse. */
private fun DrawScope.drawRelicCrystal(
    center: Offset,
    height: Float,
    color: Color,
    pulse: Float,
) {
    val width = height * 0.46f
    drawCircle(
        color = color.copy(alpha = 0.10f * pulse),
        radius = height * 0.85f,
        center = center,
    )
    val shard = Path().apply {
        moveTo(center.x, center.y - height)
        lineTo(center.x + width / 2f, center.y - height * 0.28f)
        lineTo(center.x + width * 0.28f, center.y + height * 0.30f)
        lineTo(center.x, center.y + height * 0.52f)
        lineTo(center.x - width * 0.28f, center.y + height * 0.30f)
        lineTo(center.x - width / 2f, center.y - height * 0.28f)
        close()
    }
    drawPath(
        shard,
        brush = Brush.verticalGradient(
            colors = listOf(
                color.copy(alpha = 0.92f * pulse),
                color.copy(alpha = 0.26f * pulse),
            ),
        ),
    )
    drawPath(
        shard,
        color = Color.White.copy(alpha = 0.20f * pulse),
        style = Stroke(height * 0.030f),
    )
    drawLine(
        color = Color.White.copy(alpha = 0.28f * pulse),
        start = Offset(center.x, center.y - height * 0.70f),
        end = Offset(center.x - width * 0.10f, center.y + height * 0.16f),
        strokeWidth = height * 0.024f,
    )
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
