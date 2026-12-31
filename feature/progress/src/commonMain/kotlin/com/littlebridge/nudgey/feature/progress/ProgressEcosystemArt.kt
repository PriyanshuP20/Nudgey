// theme-allow: procedural forest/reef ecosystem art; fixed natural colors are artwork, not themed surfaces.
package com.littlebridge.nudgey.feature.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyWorldState
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_forest_bg
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.progress_ecosystem_eyebrow_grove
import com.littlebridge.nudgey.localization.progress_ecosystem_eyebrow_reef
import com.littlebridge.nudgey.localization.progress_ecosystem_next_remaining
import com.littlebridge.nudgey.localization.progress_ecosystem_sessions
import com.littlebridge.nudgey.localization.progress_garden_enter_3d_a11y
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val TAU = 6.2831855f

/**
 * The full-bleed living ecosystem for Forest and Ocean. The tree/reef is the
 * real [ProgressTreeStage]; the panel is the only progress chrome.
 */
@Composable
internal fun LivingEcosystemHero(
    variant: EcosystemVariant,
    stage: ProgressTreeStage,
    sessions: Int,
    target: Int,
    phase: State<Float>,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val fontScale = LocalDensity.current.fontScale
    val fraction = if (target <= 0) 0f else (sessions.toFloat() / target).coerceIn(0f, 1f)
    val next = nextEcosystemStage(stage)
    val remaining = sessionsUntilNextStage(sessions, target)
    val gardenVariant = if (variant == EcosystemVariant.GROVE) {
        GardenVariant.GROVE
    } else {
        GardenVariant.REEF
    }
    val copy = gardenCopyFor(gardenVariant)
    val eyebrow = stringResource(
        if (variant == EcosystemVariant.GROVE) {
            Res.string.progress_ecosystem_eyebrow_grove
        } else {
            Res.string.progress_ecosystem_eyebrow_reef
        },
    )
    // Stage extra is the tree ordinal (0..4), never a garden stage index;
    // within/presence/remaining are the values this hero already shows.
    val onEnter3D = rememberGrove3DLauncher(
        stageOrdinal = stage.ordinal,
        withinStage = fraction,
        presence = LocalNudgeyWorldState.current.presence,
        world = gardenVariant,
        sessionsToNext = remaining,
    )
    val enter3DA11yLabel = stringResource(Res.string.progress_garden_enter_3d_a11y)

    Box(modifier = modifier.fillMaxWidth().testTag("progress_ecosystem_hero")) {
        if (variant == EcosystemVariant.GROVE) {
            Image(
                painter = painterResource(ProgressRes.drawable.progress_forest_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.38f,
                modifier = Modifier.fillMaxSize(),
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            theme.material.background.copy(alpha = 0.58f),
                            theme.material.background.copy(alpha = 0.20f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.34f),
                        radius = size.minDimension * 0.62f,
                    ),
                    radius = size.minDimension * 0.62f,
                    center = Offset(size.width * 0.5f, size.height * 0.34f),
                )
            }
            // The hero shows the current stage at full growth; the progress
            // bar and the next-stage card carry the within-stage remainder.
            LivingGroveCanvas(
                fraction = 1f,
                stageIndex = stage.ordinal,
                phase = phase,
                modifier = Modifier.fillMaxSize(),
            )
            ForestDetails(
                stage = stage,
                phase = phase,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            ReefScene(
                stage = stage,
                fraction = fraction,
                phase = phase,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.48f to palette.screenOverlayMid.copy(alpha = 0.25f),
                        1f to palette.screenOverlayBottom,
                    ),
                ),
        )

        // Bonus tap target over the art (tree/reef), below the glass Column
        // so the card keeps its own touches; the chip above this layer is
        // the primary, discoverable entry into the same garden.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = enter3DA11yLabel }
                .clickable(
                    role = Role.Button,
                    onClickLabel = enter3DA11yLabel,
                    onClick = onEnter3D,
                )
                .testTag("progress_garden_3d_art"),
        )

        Grove3DChip(
            onClick = onEnter3D,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(NudgeySpacing.Large),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(NudgeySpacing.Large)
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XXLarge),
                    tintTop = palette.glassTintTop.copy(alpha = 0.70f),
                    tintBottom = palette.glassTintBottom.copy(alpha = 0.86f),
                    borderBrush = Brush.verticalGradient(
                        listOf(palette.glassBorderTop, palette.glassBorderBottom),
                    ),
                    shadowRadius = 0.dp,
                    sheenAlpha = palette.glassSheen.alpha,
                )
                .padding(NudgeySpacing.Large)
                .testTag("progress_medallion"),
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.accentInk,
            )
            Spacer(Modifier.height(4.dp))
            if (fontScale > 1.3f) {
                // At 200% text the stage label and count cannot share a row;
                // "Growing" would break mid-word.
                Text(
                    text = progressTreeStageLabel(stage),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.textHigh,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.progress_ecosystem_sessions, sessions, target),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textMid,
                )
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = progressTreeStageLabel(stage),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.textHigh,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(Res.string.progress_ecosystem_sessions, sessions, target),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textMid,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            EcosystemProgressBar(
                fraction = fraction,
                description = stringResource(
                    Res.string.progress_ecosystem_sessions,
                    sessions,
                    target,
                ),
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (next == null) {
                    stringResource(copy.completeRes)
                } else {
                    val untilNext = remaining.coerceAtLeast(1)
                    pluralStringResource(
                        Res.plurals.progress_ecosystem_next_remaining,
                        untilNext,
                        untilNext,
                        progressTreeStageLabel(next),
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun EcosystemProgressBar(
    fraction: Float,
    description: String,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Canvas(
        modifier = modifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
            contentDescription = description
        },
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            color = palette.glassBorderTop.copy(alpha = 0.35f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius),
        )
        if (fraction > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)),
                size = Size(size.width * fraction, size.height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius),
            )
        }
    }
}

/** Small circular portrait used by the next-stage card and celebration. */
@Composable
internal fun EcosystemStagePortrait(
    variant: EcosystemVariant,
    stage: ProgressTreeStage,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val phase = rememberUpdatedState(0.32f)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.glassTintTop.copy(alpha = 0.55f))
            .testTag("progress_ecosystem_stage_portrait"),
        contentAlignment = Alignment.Center,
    ) {
        if (variant == EcosystemVariant.GROVE) {
            LivingGroveCanvas(
                fraction = 1f,
                stageIndex = stage.ordinal,
                phase = phase,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
        } else {
            ReefScene(
                stage = stage,
                fraction = 1f,
                phase = phase,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, nudgeyTheme().material.background.copy(alpha = 0.38f)),
                    ),
                ),
        )
    }
}

// ---------------------------------------------------------------------------
// Forest stage details
// ---------------------------------------------------------------------------

@Composable
private fun ForestDetails(
    stage: ProgressTreeStage,
    phase: State<Float>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val wave = phase.value * TAU
        val stageIndex = stage.ordinal

        // Low mist anchors the tree in the scene; without it the canopy reads
        // like a sticker on the wallpaper.
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color.Transparent,
                    Color(0xFFC8EBD1).copy(alpha = 0.055f),
                    Color(0xFFC8EBD1).copy(alpha = 0.025f),
                    Color.Transparent,
                ),
            ),
            topLeft = Offset(0f, size.height * 0.46f),
            size = Size(size.width, size.height * 0.24f),
        )

        if (stageIndex >= 1) {
            repeat(16) { index ->
                val random = Random(0x6A55 + index)
                val x = size.width * (0.04f + random.nextFloat() * 0.92f)
                val baseY = size.height * 0.665f
                val blade = size.height * (0.014f + random.nextFloat() * 0.026f)
                val sway = sin(wave + index * 0.7f) * blade * 0.18f
                drawLine(
                    color = Color(0xFF2C6B43).copy(alpha = 0.55f),
                    start = Offset(x, baseY),
                    end = Offset(x + sway, baseY - blade),
                    strokeWidth = size.minDimension * 0.0022f,
                    cap = StrokeCap.Round,
                )
            }
        }

        if (stageIndex >= 1) {
            // Meadow flowers sit in the band above the glass stage plaque;
            // lower positions were hidden behind it.
            repeat(7) { index ->
                val random = Random(0xF10 + index)
                val x = size.width * (0.10f + random.nextFloat() * 0.80f)
                val y = size.height * (0.54f + random.nextFloat() * 0.10f)
                val r = size.minDimension * (0.003f + random.nextFloat() * 0.004f)
                drawLine(
                    color = Color(0xFF6D8D4A).copy(alpha = 0.55f),
                    start = Offset(x, y + r),
                    end = Offset(x, y + r * 3.4f),
                    strokeWidth = r * 0.55f,
                )
                drawCircle(
                    color = Color(0xFFF7E7B0).copy(alpha = 0.62f),
                    radius = r,
                    center = Offset(x, y),
                )
            }
        }
        if (stageIndex >= 2) {
            repeat(3) { index ->
                // Travel wraps offscreen at both edges, so the loop restart
                // never teleports a butterfly/firefly across the meadow.
                val t = (phase.value + index * 0.33f) % 1f
                val x = size.width * (-0.12f + t * 1.24f)
                val y = size.height * (0.24f + sin(wave + index) * 0.025f)
                val wing = size.minDimension * 0.011f
                drawOval(
                    color = Color(0xFFF2D58A).copy(alpha = 0.70f),
                    topLeft = Offset(x - wing, y - wing * 0.55f),
                    size = Size(wing, wing * 1.1f),
                )
                drawOval(
                    color = Color(0xFFF2D58A).copy(alpha = 0.55f),
                    topLeft = Offset(x, y - wing * 0.55f),
                    size = Size(wing, wing * 1.1f),
                )
            }
        }
        if (stageIndex >= 3) {
            val pond = Offset(size.width * 0.77f, size.height * 0.615f)
            drawOval(
                color = Color(0xFF4C7F72).copy(alpha = 0.42f),
                topLeft = Offset(pond.x - size.width * 0.14f, pond.y - size.height * 0.028f),
                size = Size(size.width * 0.28f, size.height * 0.056f),
            )
            drawOval(
                color = Color(0xFFA8D9C8).copy(alpha = 0.32f),
                topLeft = Offset(pond.x - size.width * 0.11f, pond.y - size.height * 0.016f),
                size = Size(size.width * 0.22f, size.height * 0.032f),
            )
            drawLine(
                color = Color(0xFFD8F7E8).copy(alpha = 0.28f),
                start = Offset(pond.x - size.width * 0.06f, pond.y),
                end = Offset(pond.x + size.width * 0.05f, pond.y),
                strokeWidth = size.height * 0.003f,
                cap = StrokeCap.Round,
            )
        }
        if (stageIndex >= 4) {
            repeat(2) { index ->
                val x = size.width * (0.24f + index * 0.52f) + sin(wave + index) * size.width * 0.01f
                val y = size.height * (0.16f + index * 0.04f)
                val wing = size.minDimension * 0.012f
                val path = Path().apply {
                    moveTo(x - wing, y)
                    quadraticTo(x - wing * 0.2f, y - wing * 0.7f, x, y)
                    quadraticTo(x + wing * 0.2f, y - wing * 0.7f, x + wing, y)
                }
                drawPath(path, Color(0xFFE9F2DF).copy(alpha = 0.65f), style = Stroke(width = 1.4f))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Ocean reef
// ---------------------------------------------------------------------------

@Composable
private fun ReefScene(
    stage: ProgressTreeStage,
    fraction: Float,
    phase: State<Float>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val wave = phase.value * TAU
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF04252C), Color(0xFF0B4B4C), Color(0xFF041B20)),
            ),
        )
        // A broad water glow behind the reef, so the scene has depth instead
        // of a flat gradient.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2FC9BD).copy(alpha = 0.16f),
                    Color(0xFF2FC9BD).copy(alpha = 0.05f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.30f),
                radius = size.width * 0.58f,
            ),
            radius = size.width * 0.58f,
            center = Offset(size.width * 0.5f, size.height * 0.30f),
        )
        // Sun shafts.
        repeat(3) { index ->
            val x = size.width * (0.22f + index * 0.27f) + sin(wave + index) * size.width * 0.01f
            drawLine(
                color = Color(0xFFB8F2E4).copy(alpha = 0.09f),
                start = Offset(x, -size.height * 0.1f),
                end = Offset(x + size.width * 0.13f, size.height * 0.78f),
                strokeWidth = size.width * 0.06f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFFD8FFF5).copy(alpha = 0.05f),
                start = Offset(x, -size.height * 0.1f),
                end = Offset(x + size.width * 0.13f, size.height * 0.78f),
                strokeWidth = size.width * 0.022f,
                cap = StrokeCap.Round,
            )
        }

        // Reef floor and distant ridges sit just above the glass plaque.
        drawReefFloor()

        // Seaweed first, so coral can overlap it.
        repeat(9) { index ->
            val random = Random(0x5EA + index)
            val baseX = size.width * (0.04f + random.nextFloat() * 0.92f)
            val baseY = size.height * (0.655f + random.nextFloat() * 0.02f)
            val height = size.height * (0.07f + random.nextFloat() * 0.11f)
            drawSeaweed(
                base = Offset(baseX, baseY),
                height = height,
                color = Color(0xFF1C7A6A).copy(alpha = 0.55f),
                sway = sin(wave + index * 0.8f) * height * 0.24f,
            )
        }

        // Coral branches, more with each stage.
        val coralCount = 5 + stage.ordinal * 3
        repeat(coralCount) { index ->
            val random = Random(0xC0A1 + index)
            val baseX = size.width * (0.05f + (index + random.nextFloat() * 0.5f) / coralCount * 0.90f)
            val baseY = size.height * (0.645f + random.nextFloat() * 0.02f)
            val height = size.height * (0.11f + random.nextFloat() * 0.13f) * (0.82f + fraction * 0.35f)
            drawCoral(
                base = Offset(baseX, baseY),
                height = height,
                color = listOf(
                    Color(0xFFFF8A72),
                    Color(0xFF7FE0CF),
                    Color(0xFFF2C879),
                    Color(0xFFB88CF0),
                )[index % 4].copy(alpha = 0.82f),
                sway = sin(wave + index) * 0.012f,
            )
        }

        // Named residents arrive with their stage: jellyfish, then the manta,
        // then the turtle, matching the reef stage labels.
        if (stage.ordinal >= 1) {
            drawJellyfish(
                center = Offset(
                    size.width * (0.24f + sin(wave * 0.6f) * 0.015f),
                    size.height * (0.31f + cos(wave * 0.8f) * 0.012f),
                ),
                radius = size.minDimension * 0.044f,
                phase = wave,
                color = Color(0xFF8FF0E2),
            )
        }
        if (stage.ordinal >= 1) {
            drawJellyfish(
                center = Offset(
                    size.width * (0.78f + cos(wave * 0.5f) * 0.012f),
                    size.height * (0.43f + sin(wave * 0.7f) * 0.010f),
                ),
                radius = size.minDimension * 0.030f,
                phase = wave + 1.7f,
                color = Color(0xFFB6D8FF),
            )
        }
        if (stage.ordinal >= 2) {
            drawManta(
                center = Offset(
                    size.width * (0.62f + sin(wave * 0.35f) * 0.020f),
                    size.height * (0.36f + cos(wave * 0.5f) * 0.012f),
                ),
                span = size.minDimension * 0.085f,
                color = Color(0xFF224B57),
            )
        }
        if (stage.ordinal >= 3) {
            drawTurtle(
                center = Offset(
                    size.width * (0.36f + cos(wave * 0.4f) * 0.018f),
                    size.height * (0.50f + sin(wave * 0.6f) * 0.010f),
                ),
                span = size.minDimension * 0.048f,
                phase = wave,
            )
        }

        // Fish.
        repeat(3 + stage.ordinal) { index ->
            val random = Random(0xF15 + index)
            val x = size.width * ((0.08f + random.nextFloat() * 0.78f + phase.value * 0.08f) % 1f)
            val y = size.height * (0.28f + random.nextFloat() * 0.28f)
            drawFish(
                Offset(x, y),
                size.minDimension * (0.014f + random.nextFloat() * 0.006f),
                if (index % 3 == 0) {
                    Color(0xFFF6D58B).copy(alpha = 0.82f)
                } else {
                    Color(0xFF7FE0CF).copy(alpha = 0.66f)
                },
            )
        }

        // Bubbles and drifting particles.
        repeat(14) { index ->
            val random = Random(0xB0B + index)
            val x = size.width * random.nextFloat()
            val y = size.height * ((random.nextFloat() + phase.value * 0.5f) % 1f)
            drawCircle(
                color = Color(0xFFB8F2E4).copy(alpha = 0.22f),
                radius = size.minDimension * (0.002f + random.nextFloat() * 0.003f),
                center = Offset(x, y),
            )
        }
        repeat(10) { index ->
            val random = Random(0x9EED + index)
            val x = size.width * random.nextFloat()
            val y = size.height * (0.18f + random.nextFloat() * 0.44f)
            drawCircle(
                color = Color(0xFFD8FFF5).copy(alpha = 0.16f),
                radius = size.minDimension * 0.0016f,
                center = Offset(
                    x + sin(wave + index) * size.width * 0.006f,
                    y + cos(wave + index) * size.height * 0.004f,
                ),
            )
        }
    }
}

/** Distant reef shape so the water does not end in a flat gradient. */
private fun DrawScope.drawReefFloor() {
    val ridge = Path().apply {
        moveTo(0f, size.height * 0.66f)
        cubicTo(
            size.width * 0.18f, size.height * 0.58f,
            size.width * 0.32f, size.height * 0.64f,
            size.width * 0.50f, size.height * 0.61f,
        )
        cubicTo(
            size.width * 0.68f, size.height * 0.58f,
            size.width * 0.84f, size.height * 0.64f,
            size.width, size.height * 0.60f,
        )
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(ridge, Color(0xFF052A2B).copy(alpha = 0.72f))
    val shelf = Path().apply {
        moveTo(0f, size.height * 0.665f)
        cubicTo(
            size.width * 0.25f, size.height * 0.63f,
            size.width * 0.62f, size.height * 0.68f,
            size.width, size.height * 0.645f,
        )
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(shelf, Color(0xFF0A3B38).copy(alpha = 0.78f))
}

private fun DrawScope.drawSeaweed(base: Offset, height: Float, color: Color, sway: Float) {
    val path = Path().apply {
        moveTo(base.x, base.y)
        cubicTo(
            base.x - sway, base.y - height * 0.35f,
            base.x + sway, base.y - height * 0.68f,
            base.x + sway * 0.4f, base.y - height,
        )
    }
    drawPath(
        path,
        color,
        style = Stroke(width = size.minDimension * 0.006f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawJellyfish(
    center: Offset,
    radius: Float,
    phase: Float,
    color: Color,
) {
    val pulse = 1f + sin(phase * 1.4f) * 0.06f
    drawCircle(
        color = color.copy(alpha = 0.10f),
        radius = radius * 1.9f,
        center = center,
    )
    drawArc(
        color = color.copy(alpha = 0.42f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - radius * pulse, center.y - radius * 0.85f),
        size = Size(radius * 2f * pulse, radius * 1.7f),
    )
    repeat(4) { index ->
        val startX = center.x + (index - 1.5f) * radius * 0.45f
        val startY = center.y + radius * 0.35f
        val path = Path().apply {
            moveTo(startX, startY)
            cubicTo(
                startX - radius * 0.18f, startY + radius * 0.55f,
                startX + radius * 0.24f, startY + radius * 0.95f,
                startX - radius * 0.10f, startY + radius * 1.45f,
            )
        }
        drawPath(
            path,
            color.copy(alpha = 0.48f),
            style = Stroke(width = size.minDimension * 0.0026f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawManta(center: Offset, span: Float, color: Color) {
    val wing = span
    val body = Path().apply {
        moveTo(center.x, center.y + wing * 0.30f)
        quadraticTo(center.x - wing * 0.55f, center.y + wing * 0.18f, center.x - wing * 1.30f, center.y - wing * 0.05f)
        quadraticTo(center.x - wing * 0.62f, center.y - wing * 0.55f, center.x, center.y - wing * 0.22f)
        quadraticTo(center.x + wing * 0.62f, center.y - wing * 0.55f, center.x + wing * 1.30f, center.y - wing * 0.05f)
        quadraticTo(center.x + wing * 0.55f, center.y + wing * 0.18f, center.x, center.y + wing * 0.30f)
        close()
    }
    drawPath(body, color.copy(alpha = 0.78f))
    drawPath(
        body,
        Color(0xFF7FE0CF).copy(alpha = 0.18f),
        style = Stroke(width = size.minDimension * 0.0016f),
    )
    drawLine(
        color = color.copy(alpha = 0.62f),
        start = Offset(center.x, center.y + wing * 0.26f),
        end = Offset(center.x + wing * 0.10f, center.y + wing * 0.95f),
        strokeWidth = size.minDimension * 0.0018f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawTurtle(center: Offset, span: Float, phase: Float) {
    val body = Color(0xFF2F7D63).copy(alpha = 0.85f)
    val shell = Color(0xFF1F5C4C).copy(alpha = 0.92f)
    // Flippers.
    drawOval(
        body,
        topLeft = Offset(center.x - span * 1.15f, center.y - span * 0.10f),
        size = Size(span * 0.75f, span * 0.32f),
    )
    drawOval(
        body,
        topLeft = Offset(center.x + span * 0.40f, center.y - span * 0.10f),
        size = Size(span * 0.75f, span * 0.32f),
    )
    drawOval(
        body,
        topLeft = Offset(center.x - span * 0.75f, center.y + span * 0.42f),
        size = Size(span * 0.70f, span * 0.28f),
    )
    drawOval(
        body,
        topLeft = Offset(center.x + span * 0.05f, center.y + span * 0.42f),
        size = Size(span * 0.70f, span * 0.28f),
    )
    // Head.
    drawCircle(
        body,
        radius = span * 0.30f,
        center = Offset(center.x + span * 0.95f, center.y + span * 0.12f),
    )
    // Shell.
    drawOval(
        shell,
        topLeft = Offset(center.x - span * 0.78f, center.y - span * 0.52f),
        size = Size(span * 1.56f, span * 1.10f),
    )
    drawArc(
        color = Color(0xFF8CE0C2).copy(alpha = 0.30f),
        startAngle = 200f + sin(phase) * 6f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(center.x - span * 0.62f, center.y - span * 0.42f),
        size = Size(span * 1.24f, span * 0.90f),
        style = Stroke(width = size.minDimension * 0.0022f),
    )
}

private fun DrawScope.drawCoral(base: Offset, height: Float, color: Color, sway: Float) {
    val path = Path().apply {
        moveTo(base.x, base.y)
        quadraticTo(base.x + sway * size.width, base.y - height * 0.45f, base.x - height * 0.12f, base.y - height)
        moveTo(base.x, base.y)
        quadraticTo(base.x - sway * size.width, base.y - height * 0.35f, base.x + height * 0.18f, base.y - height * 0.72f)
        moveTo(base.x, base.y)
        quadraticTo(base.x + sway * size.width * 0.5f, base.y - height * 0.20f, base.x + height * 0.24f, base.y - height * 0.45f)
    }
    drawPath(path, color, style = Stroke(width = size.minDimension * 0.010f, cap = StrokeCap.Round))
    drawCircle(color.copy(alpha = 0.55f), radius = size.minDimension * 0.006f, center = base)
}

private fun DrawScope.drawFish(center: Offset, radius: Float, color: Color) {
    drawOval(
        color = color,
        topLeft = Offset(center.x - radius, center.y - radius * 0.55f),
        size = Size(radius * 1.8f, radius * 1.1f),
    )
    val tail = Path().apply {
        moveTo(center.x + radius * 0.8f, center.y)
        lineTo(center.x + radius * 1.5f, center.y - radius * 0.55f)
        lineTo(center.x + radius * 1.5f, center.y + radius * 0.55f)
        close()
    }
    drawPath(tail, color)
}
