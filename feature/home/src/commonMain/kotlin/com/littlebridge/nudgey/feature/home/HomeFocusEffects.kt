package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.shadow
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
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.GrowthGreen

private val CardShape = RoundedCornerShape(30.dp)
private val PerimeterRadius = 30.dp
private val GlowLime = Color(0xFFA3F75A)
private val GlowEmerald = Color(0xFF2BC46A)

/**
 * Card content sits above a breathing halo. The perimeter light follows the
 * card's rounded rectangle only; neither layer can consume input.
 */
@Composable
internal fun FocusCardSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val glowTransition = rememberInfiniteTransition(label = "focusCardGlow")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.23f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "focusGlowAlpha",
    )
    val glowScale by glowTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.012f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "focusGlowScale",
    )
    val orbitTransition = rememberInfiniteTransition(label = "focusCardOrbit")
    val orbit by orbitTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "focusOrbit",
    )

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    scaleX = glowScale
                    scaleY = glowScale
                    alpha = glowAlpha
                }
                .blur(radius = 24.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            GlowLime.copy(alpha = 0.82f),
                            GlowEmerald.copy(alpha = 0.34f),
                            GlowLime.copy(alpha = 0.10f),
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
                    alpha = glowAlpha * 0.55f
                }
                .blur(radius = 46.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .background(
                    color = GlowEmerald.copy(alpha = 0.34f),
                    shape = CardShape,
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 20.dp, shape = CardShape, clip = false)
                .clip(CardShape)
                .background(ForestNight)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            GlowLime.copy(alpha = 0.72f),
                            GlowEmerald.copy(alpha = 0.55f),
                            GlowLime.copy(alpha = 0.28f),
                        ),
                    ),
                    shape = CardShape,
                ),
            content = content,
        )
        androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
            drawPerimeterLight(orbit)
        }
    }
}

private fun DrawScope.drawPerimeterLight(progress: Float) {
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
    val headGlow = 10.dp.toPx()
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.48f * fade),
                GlowLime.copy(alpha = 0.20f * fade),
                Color.Transparent,
            ),
            center = head,
            radius = headGlow,
        ),
        radius = headGlow,
        center = head,
    )
    for (index in 0 until 8) {
        var distance = headDistance - index * 2.4.dp.toPx()
        while (distance < 0f) distance += length
        val point: Offset = measure.getPosition(distance)
        val strength = (1f - index / 9f) * fade
        drawCircle(
            color = GlowLime.copy(alpha = 0.10f * strength),
            radius = (5.5f - index * 0.42f).coerceAtLeast(1.0f).dp.toPx(),
            center = point,
        )
    }
}
