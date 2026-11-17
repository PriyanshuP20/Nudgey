package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.sin

/**
 * Procedural deep-water backdrops for the Ocean theme. Keeping these drawn in
 * code instead of bundling one large PNG per screen keeps the second identity
 * light and lets the palette drive the art.
 */
internal class OceanBackdropPainter(
    private val slot: BackdropSlot,
    private val palette: NudgeyPalette,
) : Painter() {

    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        val variant = slot.ordinal
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    palette.backdropGradient.first(),
                    palette.backdropGradient[1],
                    palette.backdropGradient.last(),
                ),
                startY = 0f,
                endY = size.height,
            ),
        )

        drawLightRays(variant)
        drawSunGlow(variant)
        drawBubbles(variant)
        drawWaveBands(variant)
        drawSeaGrass(variant)
        drawVignette()
    }

    private fun DrawScope.drawLightRays(variant: Int) {
        val rays = 5
        repeat(rays) { index ->
            val originX = size.width * (0.1f + index * 0.2f)
            val topWidth = size.width * 0.035f
            val bottomWidth = size.width * 0.16f
            val path = Path().apply {
                moveTo(originX - topWidth / 2f, 0f)
                lineTo(originX + topWidth / 2f, 0f)
                lineTo(originX + bottomWidth / 2f + variant * 3f, size.height * 0.78f)
                lineTo(originX - bottomWidth / 2f + variant * 3f, size.height * 0.78f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.textHigh.copy(alpha = 0.06f),
                        palette.accent.copy(alpha = 0.025f),
                        Color.Transparent,
                    ),
                ),
            )
        }
    }

    private fun DrawScope.drawSunGlow(variant: Int) {
        val center = Offset(
            x = size.width * if (variant % 2 == 0) 0.78f else 0.22f,
            y = size.height * if (variant % 3 == 0) 0.16f else 0.24f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.danger.copy(alpha = 0.28f),
                    palette.accent.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = center,
                radius = size.minDimension * 0.62f,
            ),
            radius = size.minDimension * 0.62f,
            center = center,
        )
        drawCircle(
            color = palette.danger.copy(alpha = 0.45f),
            radius = size.minDimension * 0.026f,
            center = center,
        )
    }

    private fun DrawScope.drawBubbles(variant: Int) {
        val count = 18 + variant % 7
        repeat(count) { index ->
            val t = ((index * 37 + variant * 19) % 100) / 100f
            val x = size.width * ((index * 53 + variant * 11) % 97) / 97f
            val y = size.height * (0.18f + t * 0.72f)
            val radius = size.minDimension * (0.004f + ((index % 5) * 0.0035f))
            drawCircle(
                color = palette.textHigh.copy(alpha = 0.12f + (index % 4) * 0.03f),
                radius = radius,
                center = Offset(x, y),
                style = Stroke(width = radius * 0.55f),
            )
        }
    }

    private fun DrawScope.drawWaveBands(variant: Int) {
        val bands = listOf(
            0.62f to palette.accent.copy(alpha = 0.10f),
            0.72f to palette.accent.copy(alpha = 0.18f),
            0.83f to palette.backdropGradient.last().copy(alpha = 0.42f),
            0.93f to palette.backdropGradient.last().copy(alpha = 0.72f),
        )
        bands.forEachIndexed { index, (base, color) ->
            val path = Path()
            val top = size.height * base
            path.moveTo(0f, top)
            val segments = 4
            val segmentWidth = size.width / segments
            repeat(segments) { segment ->
                val startX = segment * segmentWidth
                val endX = startX + segmentWidth
                val peak = top + sin((segment + variant + index) * 1.3f) * size.height * 0.025f
                path.cubicTo(
                    startX + segmentWidth * 0.33f,
                    peak - size.height * 0.035f,
                    startX + segmentWidth * 0.66f,
                    peak + size.height * 0.035f,
                    endX,
                    top,
                )
            }
            path.lineTo(size.width, size.height)
            path.lineTo(0f, size.height)
            path.close()
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(color, color.copy(alpha = (color.alpha * 1.4f).coerceAtMost(1f))),
                    startY = top,
                    endY = size.height,
                ),
            )
        }
    }

    private fun DrawScope.drawSeaGrass(variant: Int) {
        val blades = 9
        repeat(blades) { index ->
            val baseX = size.width * (0.03f + index * 0.115f)
            val height = size.height * (0.10f + (index % 4) * 0.035f)
            val sway = sin((index + variant) * 1.7f) * size.width * 0.018f
            val path = Path().apply {
                moveTo(baseX, size.height)
                cubicTo(
                    baseX - size.width * 0.02f,
                    size.height - height * 0.5f,
                    baseX + sway,
                    size.height - height * 0.85f,
                    baseX + sway * 0.4f,
                    size.height - height,
                )
                cubicTo(
                    baseX + size.width * 0.02f,
                    size.height - height * 0.6f,
                    baseX + size.width * 0.015f,
                    size.height - height * 0.25f,
                    baseX + size.width * 0.014f,
                    size.height,
                )
                close()
            }
            drawPath(path, palette.accent.copy(alpha = 0.16f + (index % 3) * 0.04f))
        }
    }

    private fun DrawScope.drawVignette() {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.backdropGradient.last().copy(alpha = 0.58f),
                ),
                center = Offset(size.width / 2f, size.height * 0.42f),
                radius = size.maxDimension * 0.72f,
            ),
        )
    }
}

@Composable
internal fun rememberOceanBackdrop(slot: BackdropSlot): Painter {
    val palette = nudgeyTheme().palette
    return remember(slot, palette) { OceanBackdropPainter(slot, palette) }
}
