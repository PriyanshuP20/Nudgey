// theme-allow: procedural scene art; white is a light/shading value, not a themed surface.
package com.littlebridge.nudgey.feature.progress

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.LocalWideContent
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeySemanticColors
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_sapling
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.progress_garden_level
import com.littlebridge.nudgey.localization.progress_metric_current_streak
import com.littlebridge.nudgey.localization.progress_metric_daily_goals
import com.littlebridge.nudgey.localization.progress_subtitle
import com.littlebridge.nudgey.localization.progress_title
import com.littlebridge.nudgey.localization.progress_tree_level
import com.littlebridge.nudgey.localization.progress_tree_sessions
import org.jetbrains.compose.resources.stringResource
import kotlin.math.cos
import kotlin.math.sin

private const val TAU = 6.2832f

private data class CanopyLeaf(val seed: Float, val speed: Float, val baseY: Float, val sway: Float, val size: Float, val alpha: Float)

private val canopyLeaves = listOf(
    CanopyLeaf(0.04f, 0.55f, 0.34f, 15f, 12f, 0.30f),
    CanopyLeaf(0.19f, 0.82f, 0.52f, 20f, 9f, 0.24f),
    CanopyLeaf(0.33f, 0.48f, 0.28f, 13f, 14f, 0.32f),
    CanopyLeaf(0.51f, 0.95f, 0.60f, 22f, 8f, 0.22f),
    CanopyLeaf(0.67f, 0.62f, 0.42f, 17f, 11f, 0.28f),
    CanopyLeaf(0.83f, 1.05f, 0.70f, 24f, 9f, 0.20f),
    CanopyLeaf(0.93f, 0.70f, 0.36f, 16f, 13f, 0.26f),
)

/** One rising ember: deterministic seed, speed, base X, lateral sway and size. */
private data class CanopyEmber(val seed: Float, val speed: Float, val baseX: Float, val sway: Float, val size: Float, val alpha: Float)

private val canopyEmbers = listOf(
    CanopyEmber(0.03f, 0.42f, 0.10f, 7f, 1.6f, 0.46f),
    CanopyEmber(0.16f, 0.58f, 0.22f, 10f, 2.2f, 0.38f),
    CanopyEmber(0.28f, 0.36f, 0.34f, 6f, 1.4f, 0.50f),
    CanopyEmber(0.39f, 0.64f, 0.45f, 12f, 2.6f, 0.32f),
    CanopyEmber(0.52f, 0.47f, 0.55f, 8f, 1.9f, 0.42f),
    CanopyEmber(0.63f, 0.71f, 0.66f, 13f, 2.0f, 0.36f),
    CanopyEmber(0.74f, 0.44f, 0.77f, 7f, 1.5f, 0.48f),
    CanopyEmber(0.85f, 0.60f, 0.88f, 11f, 2.4f, 0.34f),
    CanopyEmber(0.94f, 0.38f, 0.16f, 6f, 1.3f, 0.44f),
    CanopyEmber(0.09f, 0.68f, 0.30f, 14f, 2.7f, 0.30f),
    CanopyEmber(0.34f, 0.50f, 0.50f, 9f, 1.8f, 0.40f),
    CanopyEmber(0.58f, 0.75f, 0.71f, 15f, 2.5f, 0.28f),
    CanopyEmber(0.80f, 0.41f, 0.84f, 8f, 1.6f, 0.46f),
    CanopyEmber(0.46f, 0.63f, 0.05f, 12f, 2.1f, 0.34f),
)

/**
 * The Progress hero: a living canopy over the user's growing tree.
 *
 * The tree is real progression (`treeLevel`, `treeStage`, `treeSessions` /
 * `treeTargetSessions`), shown as a ringed medallion with an LV badge. Forest
 * gets layered leaf canopy, drifting leaves and fireflies; Ocean gets light
 * rays and rising bubbles; Fire gets a warm glow and rising embers. Reduced
 * motion/low-RAM park the field statically.
 */
@Composable
internal fun ProgressCanopyHeader(
    rangeLabel: String,
    onRangeClick: () -> Unit,
    treeLevel: Int,
    treeStage: ProgressTreeStage,
    treeSessions: Int,
    treeTargetSessions: Int,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val semantic = nudgeySemanticColors()
    val isOcean = theme.id.isOcean
    val isFire = theme.id.isFire
    val wide = LocalWideContent.current
    val fontScale = LocalDensity.current.fontScale
    val largeText = fontScale > 1.15f
    val heroHeight = (if (wide) 264f else 368f).dp +
        ((fontScale.coerceIn(1f, 2f) - 1f) * 112f).dp
    // At large text the date chip grows; drop the medallion below it so the
    // two can never overlap on a narrow screen.
    val medallionSize = when {
        wide -> 154.dp
        largeText -> 150.dp
        else -> 196.dp
    }
    val medallionTopPadding = if (largeText && !wide) 72.dp else NudgeySpacing.Small
    val saplingSize = if (wide) 110.dp else 140.dp
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animate = !reduceMotion && !lowRam

    val phase: State<Float> = if (animate) {
        rememberInfiniteTransition(label = "progressCanopy").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.SlowDrift,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "progressCanopyPhase",
        )
    } else {
        rememberUpdatedState(0.3f)
    }
    val growth by animateFloatAsState(
        targetValue = if (treeTargetSessions <= 0) {
            0f
        } else {
            (treeSessions.toFloat() / treeTargetSessions).coerceIn(0f, 1f)
        },
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            tween(NudgeyMotion.Slow, easing = NudgeyMotion.StandardEasing)
        },
        label = "progressTreeGrowth",
    )

    Box(modifier = Modifier.fillMaxWidth().height(heroHeight)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isFire) {
                        Modifier.testTag("progress_identity_ornament")
                    } else {
                        Modifier
                    },
                ),
        ) {
            val wave = phase.value * TAU
            when {
                isOcean -> drawOceanHero(wave, palette.accentGlow, palette.accent)
                isFire -> drawEmberHero(
                    wave = wave,
                    glow = palette.accentGlow,
                    accent = palette.accent,
                    gold = palette.accentTertiary,
                    background = semantic.background,
                )
                else -> {
                    drawCanopy(wave, palette.accentGlow, palette.accent, semantic.background)
                    drawLeafFall(wave, palette.accent)
                    drawHeroFireflies(wave, palette.accentGlow, palette.accent)
                }
            }
        }

        // Soft scrim so the title always reads over the canopy.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to semantic.background.copy(alpha = 0.30f),
                        1f to semantic.background,
                    ),
                ),
        )

        ProgressDateChip(
            label = rangeLabel,
            onClick = onRangeClick,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = NudgeySpacing.XLarge, top = NudgeySpacing.Large)
                .testTag("progress_date_chip")
                .align(Alignment.TopStart),
        )

        // Growth medallion: ring = sessions toward the next level.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = NudgeySpacing.XLarge, top = medallionTopPadding)
                .size(medallionSize)
                .testTag("progress_medallion"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f - 6.dp.toPx()
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = palette.accent.copy(alpha = 0.16f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx()),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accentGlow.copy(alpha = 0.30f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                )
                if (growth > 0f) {
                    drawArc(
                        color = palette.accent,
                        startAngle = -90f,
                        sweepAngle = 360f * growth,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(saplingSize)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                palette.accentGlow.copy(alpha = 0.20f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .border(
                        width = 1.5.dp,
                        color = palette.accent.copy(alpha = 0.50f),
                        shape = CircleShape,
                    ),
            ) {
                Image(
                    painter = themePainter(
                        ThemeAssetSlot.PROGRESS_SAPLING,
                        ProgressRes.drawable.progress_sapling,
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val w = phase.value * TAU
                            val zoom = 1.04f + 0.012f * sin(w * 0.5f)
                            scaleX = zoom
                            scaleY = zoom
                            translationY = sin(w) * 2.5.dp.toPx()
                            rotationZ = sin(w * 0.7f) * 0.8f
                        },
                )
            }
            // Level badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-6).dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(palette.accent)
                    .border(1.dp, palette.accentGlow.copy(alpha = 0.55f), NudgeyRadius.PillShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(Res.string.progress_garden_level, treeLevel),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = palette.onAccent,
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = NudgeySpacing.XXLarge, end = NudgeySpacing.XXLarge, bottom = NudgeySpacing.Large),
        ) {
            Text(
                text = stringResource(Res.string.progress_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (wide) 30.sp else 38.sp,
                    lineHeight = if (wide) 36.sp else 44.sp,
                ),
                color = semantic.text,
            )
            Text(
                text = stringResource(Res.string.progress_subtitle),
                modifier = Modifier.padding(top = NudgeySpacing.XSmall),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = semantic.textMuted,
            )
            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(NudgeyRadius.PillShape)
                        .background(palette.accent.copy(alpha = 0.14f))
                        .border(1.dp, palette.accent.copy(alpha = 0.28f), NudgeyRadius.PillShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = progressTreeStageLabel(treeStage),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.accent,
                    )
                }
                Spacer(modifier = Modifier.width(NudgeySpacing.Small))
                Text(
                    text = stringResource(
                        Res.string.progress_tree_sessions,
                        treeSessions,
                        treeTargetSessions,
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = semantic.textMuted,
                )
            }
        }
    }
}

/**
 * Today's quest under the hero: the real streak and the real daily goal, so the
 * gamification is earned progress rather than decoration.
 */
@Composable
internal fun TodayQuestStrip(
    streakDays: Int,
    dailyCurrent: Int,
    dailyTarget: Int,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val semantic = nudgeySemanticColors()
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val fraction = if (dailyTarget <= 0) 0f else (dailyCurrent.toFloat() / dailyTarget).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        palette.accent.copy(alpha = 0.16f),
                        palette.glassTintTop.copy(alpha = 0.55f),
                        palette.glassTintBottom.copy(alpha = 0.45f),
                    ),
                ),
            )
            .border(1.dp, palette.accent.copy(alpha = 0.30f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.16f))
                    .border(1.dp, palette.accent.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = progressDayCount(streakDays),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = semantic.text,
                )
                Text(
                    text = stringResource(Res.string.progress_metric_current_streak),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = semantic.textMuted,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(
                        Res.string.progress_tree_sessions,
                        dailyCurrent.coerceAtMost(dailyTarget),
                        dailyTarget,
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (fraction >= 1f) palette.accent else semantic.text,
                )
                Text(
                    text = stringResource(Res.string.progress_metric_daily_goals),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = semantic.textMuted,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        QuestBar(
            fraction = fraction,
            segments = dailyTarget.coerceIn(1, 8),
            palette = palette,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun QuestBar(
    fraction: Float,
    segments: Int,
    palette: com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(segments) { index ->
            val filled = fraction * segments > index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(NudgeyRadius.PillShape)
                    .background(
                        if (filled) {
                            palette.accent
                        } else {
                            palette.accent.copy(alpha = 0.30f)
                        },
                    ),
            )
        }
    }
}

/** Layered leaf fringe hugging the top edge, swaying on the wind. */
private fun DrawScope.drawCanopy(wave: Float, glow: Color, accent: Color, background: Color) {
    repeat(3) { layer ->
        val alpha = 0.26f - layer * 0.06f
        val shift = sin(wave * 0.55f + layer * 1.3f) * 14.dp.toPx()
        repeat(9) { i ->
            val x = size.width * (i / 8f) + shift * (1f - layer * 0.12f)
            val length = (46f + (i % 3) * 16f).dp.toPx() * (1f - layer * 0.08f)
            val width = (26f + (i % 2) * 9f).dp.toPx() * (1f - layer * 0.08f)
            val swing = sin(wave * 0.8f + i * 0.9f + layer) * 7f
            // Leaves hang from above the edge, so only their tips show.
            val y = (-14f - layer * 6f).dp.toPx() + (i % 3) * 3.dp.toPx()
            drawLeaf(
                center = Offset(x, y),
                length = length,
                width = width,
                rotation = 16f * sin(i * 1.4f) + swing,
                color = accent.copy(alpha = alpha),
            )
        }
    }
    // Warm light spilling through the canopy.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(size.width * 0.22f, size.height * 0.06f),
            radius = size.width * 0.55f,
        ),
        radius = size.width * 0.55f,
        center = Offset(size.width * 0.22f, size.height * 0.06f),
    )
    // Darken the very top so status bar icons stay legible over the leaves.
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(background.copy(alpha = 0.72f), Color.Transparent),
            startY = 0f,
            endY = 150.dp.toPx(),
        ),
    )
}

/** A single pointed leaf silhouette. */
private fun DrawScope.drawLeaf(
    center: Offset,
    length: Float,
    width: Float,
    rotation: Float,
    color: Color,
) {
    rotate(rotation, center) {
        val path = Path().apply {
            moveTo(center.x, center.y - length / 2f)
            quadraticTo(center.x + width / 2f, center.y, center.x, center.y + length / 2f)
            quadraticTo(center.x - width / 2f, center.y, center.x, center.y - length / 2f)
            close()
        }
        drawPath(path, color)
    }
}

/** Leaves crossing the hero under the canopy. */
private fun DrawScope.drawLeafFall(wave: Float, accent: Color) {
    canopyLeaves.forEach { leaf ->
        val travel = (wave / TAU * leaf.speed + leaf.seed) % 1f
        val x = -size.width * 0.06f + travel * size.width * 1.12f
        val y = size.height * leaf.baseY + sin(wave * 1.5f + leaf.seed * TAU) * leaf.sway.dp.toPx()
        val sizePx = leaf.size.dp.toPx()
        rotate(34f * sin(wave * 1.1f + leaf.seed * TAU) + 12f) {
            translate(x, y) {
                val path = Path().apply {
                    moveTo(0f, -sizePx * 0.55f)
                    quadraticTo(sizePx * 0.52f, 0f, 0f, sizePx * 0.55f)
                    quadraticTo(-sizePx * 0.52f, 0f, 0f, -sizePx * 0.55f)
                    close()
                }
                drawPath(path, accent.copy(alpha = leaf.alpha))
            }
        }
    }
}

/** Fireflies drifting around the tree medallion. */
private fun DrawScope.drawHeroFireflies(wave: Float, glow: Color, accent: Color) {
    repeat(8) { i ->
        val baseX = size.width * (0.12f + 0.76f * ((i * 0.37f) % 1f))
        val baseY = size.height * (0.18f + 0.46f * ((i * 0.53f) % 1f))
        val x = baseX + sin(wave + i * 1.7f) * 12.dp.toPx()
        val y = baseY + cos(wave * 1.3f + i * 1.9f) * 9.dp.toPx()
        val twinkle = 0.5f + 0.5f * sin(wave * (1.6f + i * 0.35f) + i)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.30f * twinkle), Color.Transparent),
                center = Offset(x, y),
                radius = 12.dp.toPx(),
            ),
            radius = 12.dp.toPx(),
            center = Offset(x, y),
        )
        drawCircle(
            color = accent.copy(alpha = 0.55f * twinkle),
            radius = 1.7.dp.toPx(),
            center = Offset(x, y),
        )
    }
}

/** Ocean counterpart: light rays and rising bubbles instead of canopy/leaves. */
private fun DrawScope.drawOceanHero(wave: Float, glow: Color, accent: Color) {
    repeat(3) { i ->
        val x = size.width * (0.16f + i * 0.28f) + sin(wave * 0.35f + i * 1.9f) * size.width * 0.04f
        val top = Offset(x, -8.dp.toPx())
        val bottom = Offset(x + size.width * 0.14f, size.height * 0.62f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(glow.copy(alpha = 0.12f), Color.Transparent),
                start = top,
                end = bottom,
            ),
            start = top,
            end = bottom,
            strokeWidth = 20.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
    repeat(12) { i ->
        val t = (wave / TAU * (0.5f + (i % 4) * 0.12f) + i * 0.11f) % 1f
        val x = size.width * (0.08f + 0.84f * ((i * 0.31f) % 1f)) + sin(t * TAU + i) * 6.dp.toPx()
        val y = size.height * (0.96f - 0.82f * t)
        val radius = (2.0f + (i % 4) * 1.3f).dp.toPx()
        drawCircle(Color.White.copy(alpha = 0.07f + 0.07f * t), radius = radius, center = Offset(x, y))
        drawCircle(
            Color.White.copy(alpha = 0.10f + 0.10f * t),
            radius = radius * 0.35f,
            center = Offset(x - radius * 0.3f, y - radius * 0.3f),
        )
    }
}

/** Fire counterpart: a warm radial glow and rising embers instead of leaves. */
private fun DrawScope.drawEmberHero(
    wave: Float,
    glow: Color,
    accent: Color,
    gold: Color,
    background: Color,
) {
    // Slow molten glow near the top. It lives in this canvas, so Fire still has
    // exactly one ambient transition on the screen.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(size.width * 0.30f, size.height * 0.04f),
            radius = size.width * 0.62f,
        ),
        radius = size.width * 0.62f,
        center = Offset(size.width * 0.30f, size.height * 0.04f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.10f), Color.Transparent),
            center = Offset(size.width * 0.78f, size.height * 0.20f),
            radius = size.width * 0.42f,
        ),
        radius = size.width * 0.42f,
        center = Offset(size.width * 0.78f, size.height * 0.20f),
    )
    canopyEmbers.forEach { ember ->
        val travel = (wave / TAU * ember.speed + ember.seed) % 1f
        val x = size.width * ember.baseX +
            sin(wave * 1.4f + ember.seed * TAU) * ember.sway.dp.toPx()
        // Rise from the base of the hero to just past the top edge.
        val y = size.height * (0.98f - travel * 0.95f)
        val radius = ember.size.dp.toPx()
        val twinkle = 0.5f + 0.5f * sin(wave * (1.8f + ember.seed * 2f) + ember.seed * TAU)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    glow.copy(alpha = ember.alpha * 0.55f * twinkle),
                    Color.Transparent,
                ),
                center = Offset(x, y),
                radius = radius * 3.2f,
            ),
            radius = radius * 3.2f,
            center = Offset(x, y),
        )
        drawCircle(
            color = gold.copy(alpha = ember.alpha * 1.05f * twinkle),
            radius = radius,
            center = Offset(x, y),
        )
    }
    // Darken the very top so status bar icons stay legible over the glow.
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(background.copy(alpha = 0.72f), Color.Transparent),
            startY = 0f,
            endY = 150.dp.toPx(),
        ),
    )
}

/**
 * The growth journey: the five real tree stages as a rail, with the current
 * stage lit from actual session progress. Replaces the old tree card that
 * repeated the hero's level, count and sapling.
 */
@Composable
internal fun FocusJourneyCard(
    treeLevel: Int,
    treeStage: ProgressTreeStage,
    treeSessions: Int,
    treeTargetSessions: Int,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val semantic = nudgeySemanticColors()
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    val animate = !reduceMotion && !lowRam
    val phase: State<Float> = if (animate) {
        rememberInfiniteTransition(label = "journeyPulse").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = NudgeyMotion.Linear),
                repeatMode = RepeatMode.Restart,
            ),
            label = "journeyPulsePhase",
        )
    } else {
        rememberUpdatedState(0f)
    }
    val fraction = if (treeTargetSessions <= 0) {
        0f
    } else {
        (treeSessions.toFloat() / treeTargetSessions).coerceIn(0f, 1f)
    }
    val currentIndex = treeStage.ordinal.coerceIn(0, STAGE_COUNT - 1)
    val stageLabel = progressTreeStageLabel(treeStage)
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        semantic.glassTop.copy(alpha = 0.78f),
                        semantic.glassBottom.copy(alpha = 0.62f),
                    ),
                ),
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .border(1.dp, semantic.border.copy(alpha = 0.80f), shape)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("progress_tide_garden"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(theme.copy.focusJourneyTitle),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = semantic.text,
            )
            if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = semantic.textMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = stringResource(theme.copy.focusJourneyBody),
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 16.sp),
            color = semantic.textMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .height(40.dp),
        ) {
            val inset = 9.dp.toPx()
            val gap = (size.width - inset * 2f) / (STAGE_COUNT - 1)
            val baseline = size.height / 2f
            val wave = phase.value * TAU
            val reached = (treeLevel - 1).coerceIn(0, STAGE_COUNT - 1) + fraction
            for (index in 0 until STAGE_COUNT - 1) {
                val from = Offset(inset + gap * index, baseline)
                val to = Offset(inset + gap * (index + 1), baseline)
                drawLine(
                    color = semantic.border.copy(alpha = 0.40f),
                    start = from,
                    end = to,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                val segmentFill = (reached - index).coerceIn(0f, 1f)
                if (segmentFill > 0f) {
                    drawLine(
                        color = palette.accent.copy(alpha = 0.85f),
                        start = from,
                        end = Offset(from.x + (to.x - from.x) * segmentFill, baseline),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            repeat(STAGE_COUNT) { index ->
                val center = Offset(inset + gap * index, baseline)
                val done = index <= treeLevel - 1
                val current = index == currentIndex
                if (current) {
                    val pulse = 0.5f + 0.5f * sin(wave)
                    drawCircle(
                        color = palette.accentGlow.copy(alpha = 0.10f + 0.12f * pulse),
                        radius = (12f + 2f * pulse).dp.toPx(),
                        center = center,
                    )
                }
                drawCircle(
                    color = if (done) palette.accent else semantic.glassTop,
                    radius = if (current) 5.5f.dp.toPx() else 4.dp.toPx(),
                    center = center,
                )
                drawCircle(
                    color = if (current || done) {
                        palette.accent.copy(alpha = 0.9f)
                    } else {
                        semantic.border.copy(alpha = 0.7f)
                    },
                    radius = if (current) 5.5f.dp.toPx() else 4.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(NudgeyRadius.PillShape)
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.26f), NudgeyRadius.PillShape)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    text = stringResource(Res.string.progress_tree_level, treeLevel, stageLabel),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = palette.accent,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(
                    Res.string.progress_tree_sessions,
                    treeSessions,
                    treeTargetSessions,
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = semantic.textMuted,
            )
        }
    }
}

private const val STAGE_COUNT = 5
