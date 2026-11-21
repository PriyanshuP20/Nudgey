package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme

private val CardShape = RoundedCornerShape(30.dp)
private val PerimeterRadius = 30.dp

/**
 * Card content sits above a breathing halo. The perimeter light follows the
 * card's rounded rectangle only; neither layer can consume input.
 */
@Composable
internal fun FocusCardSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    val glowLime = palette.accent
    val glowEmerald = palette.accentSecondary
    val glowTransition = rememberInfiniteTransition(label = "focusCardGlow")
    val animatedGlowAlpha by glowTransition.animateFloat(
        initialValue = 0.17f,
        targetValue = 0.31f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = NudgeyMotion.Ambient.FocusGlow,
                easing = NudgeyMotion.StandardEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "focusGlowAlpha",
    )
    val glowAlpha = if (theme.id.isNeutral) 0f else if (reduceMotion) 0.17f else animatedGlowAlpha
    val animatedGlowScale by glowTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.018f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = NudgeyMotion.Ambient.FocusGlow,
                easing = NudgeyMotion.StandardEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "focusGlowScale",
    )
    val glowScale = if (reduceMotion) 1.0f else animatedGlowScale
    val orbitTransition = rememberInfiniteTransition(label = "focusCardOrbit")
    val animatedOrbit by orbitTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = NudgeyMotion.Ambient.HomeFocus,
                easing = NudgeyMotion.Linear,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "focusOrbit",
    )
    val orbit = if (reduceMotion) 0f else animatedOrbit

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = glowScale
                    scaleY = glowScale
                    alpha = glowAlpha
                }
                .blur(radius = 30.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            glowLime.copy(alpha = 0.92f),
                            glowEmerald.copy(alpha = 0.48f),
                            glowLime.copy(alpha = 0.16f),
                        ),
                    ),
                    shape = CardShape,
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = 1.015f
                    scaleY = 1.015f
                    alpha = glowAlpha * 0.72f
                }
                .blur(radius = 58.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .background(
                    color = glowEmerald.copy(alpha = 0.46f),
                    shape = CardShape,
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    translationY = 18.dp.toPx()
                    scaleX = 1.006f
                    scaleY = 1.006f
                }
                .blur(radius = 34.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            glowEmerald.copy(alpha = 0.34f),
                            glowLime.copy(alpha = 0.10f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CardShape,
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(theme.material.background)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            glowLime.copy(alpha = 0.72f),
                            glowEmerald.copy(alpha = 0.55f),
                            glowLime.copy(alpha = 0.28f),
                        ),
                    ),
                    shape = CardShape,
                ),
            content = content,
        )
        if (!theme.id.isNeutral) {
            androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
                drawPerimeterLight(orbit, glowLime, palette.textHigh)
            }
        }
    }
}

private fun DrawScope.drawPerimeterLight(
    progress: Float,
    glowLime: Color,
    highlight: Color,
) {
    val radius = PerimeterRadius.toPx()
    val inset = 0.5.dp.toPx()
    if (size.width <= inset * 2 || size.height <= inset * 2) return
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                left = inset,
                top = inset,
                right = size.width - inset,
                bottom = size.height - inset,
                cornerRadius = CornerRadius(radius, radius),
            ),
        )
    }
    val measure = PathMeasure().apply { setPath(path, false) }
    val length = measure.length
    if (length <= 0f) return
    val fade = (minOf(progress, 1f - progress) / 0.045f).coerceIn(0f, 1f)
    if (fade <= 0f) return
    val headDistance = progress * length
    val head = measure.getPosition(headDistance)
    val headGlow = 19.dp.toPx()
    val outerHalo = 32.dp.toPx()
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glowLime.copy(alpha = 0.16f * fade),
                Color.Transparent,
            ),
            center = head,
            radius = outerHalo,
        ),
        radius = outerHalo,
        center = head,
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                highlight.copy(alpha = 0.82f * fade),
                glowLime.copy(alpha = 0.42f * fade),
                Color.Transparent,
            ),
            center = head,
            radius = headGlow,
        ),
        radius = headGlow,
        center = head,
    )
    drawCircle(
        color = highlight.copy(alpha = 0.92f * fade),
        radius = 3.6.dp.toPx(),
        center = head,
    )
    for (index in 0 until 40) {
        var distance = headDistance - index * 3.6.dp.toPx()
        while (distance < 0f) distance += length
        val point: Offset = measure.getPosition(distance)
        val strength = (1f - index / 42f) * fade
        drawCircle(
            color = glowLime.copy(alpha = 0.22f * strength),
            radius = (8.5f - index * 0.18f).coerceAtLeast(1.0f).dp.toPx(),
            center = point,
        )
    }
}
