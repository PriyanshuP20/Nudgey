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
        drawCaustics(variant)
        drawSunGlow(variant)
        drawBubbles(variant)
        drawPlankton(variant)
        drawWaveBands(variant)
        drawFishSchool(variant)
        drawJellyfish(variant)
        drawSeaGrass(variant)
        drawVignette()
    }

    /** Soft interlocking light bands just below the surface. */
    private fun DrawScope.drawCaustics(variant: Int) {
        repeat(3) { band ->
            val path = Path()
            val top = size.height * (0.06f + band * 0.10f)
            val amplitude = size.height * (0.012f + band * 0.004f)
            path.moveTo(0f, top)
            val segments = 5
            val segmentWidth = size.width / segments
            repeat(segments) { segment ->
                val startX = segment * segmentWidth
                val endX = startX + segmentWidth
                val peak = top + sin((segment + variant + band) * 1.1f) * amplitude
                path.quadraticBezierTo(
                    startX + segmentWidth * 0.5f,
                    peak,
                    endX,
                    top,
                )
            }
            drawPath(
                path = path,
                color = palette.textHigh.copy(alpha = 0.028f + band * 0.006f),
                style = Stroke(width = size.minDimension * (0.004f + band * 0.0015f)),
            )
        }
    }

    /** Bioluminescent specks drifting through the mid-water column. */
    private fun DrawScope.drawPlankton(variant: Int) {
        val count = 12 + variant % 5
        repeat(count) { index ->
            val x = size.width * ((index * 41 + variant * 23) % 89) / 89f
            val y = size.height * (0.12f + ((index * 29 + variant * 17) % 68) / 100f)
            val radius = size.minDimension * (0.0018f + (index % 3) * 0.0012f)
            val center = Offset(x, y)
            drawCircle(
                color = palette.accent.copy(alpha = 0.10f + (index % 3) * 0.04f),
                radius = radius * 3.2f,
                center = center,
            )
            drawCircle(
                color = palette.textHigh.copy(alpha = 0.24f),
                radius = radius,
                center = center,
            )
        }
    }

    /** A loose school of distant fish, kept low-contrast so content stays legible. */
    private fun DrawScope.drawFishSchool(variant: Int) {
        val count = 5 + variant % 4
        repeat(count) { index ->
            val x = size.width * (0.10f + ((index * 19 + variant * 13) % 74) / 100f)
            val y = size.height * (0.28f + ((index * 11 + variant * 7) % 26) / 100f)
            val bodyWidth = size.minDimension * (0.010f + (index % 3) * 0.0035f)
            val bodyHeight = bodyWidth * 0.42f
            val alpha = 0.09f + (index % 3) * 0.025f
            val body = Path().apply {
                moveTo(x - bodyWidth, y)
                quadraticBezierTo(x - bodyWidth * 0.2f, y - bodyHeight, x + bodyWidth * 0.7f, y)
                quadraticBezierTo(x - bodyWidth * 0.2f, y + bodyHeight, x - bodyWidth, y)
                close()
            }
            drawPath(body, palette.textHigh.copy(alpha = alpha))
            val tail = Path().apply {
                moveTo(x + bodyWidth * 0.55f, y)
                lineTo(x + bodyWidth * 1.15f, y - bodyHeight * 0.9f)
                lineTo(x + bodyWidth * 1.15f, y + bodyHeight * 0.9f)
                close()
            }
            drawPath(tail, palette.textHigh.copy(alpha = alpha * 0.75f))
        }
    }

    /** One translucent jellyfish per screen variant, off to the quieter side. */
    private fun DrawScope.drawJellyfish(variant: Int) {
        val centerX = size.width * if (variant % 2 == 0) 0.16f else 0.84f
        val centerY = size.height * (0.38f + (variant % 3) * 0.06f)
        val bellRadius = size.minDimension * 0.042f
        drawArc(
            color = palette.accent.copy(alpha = 0.13f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(centerX - bellRadius, centerY - bellRadius),
            size = Size(bellRadius * 2f, bellRadius * 2f),
        )
        drawArc(
            color = palette.textHigh.copy(alpha = 0.12f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(centerX - bellRadius, centerY - bellRadius),
            size = Size(bellRadius * 2f, bellRadius * 2f),
            style = Stroke(width = size.minDimension * 0.0025f),
        )
        repeat(4) { tentacle ->
            val path = Path().apply {
                val startX = centerX - bellRadius * 0.6f + tentacle * bellRadius * 0.4f
                moveTo(startX, centerY)
                cubicTo(
                    startX - bellRadius * 0.35f,
                    centerY + bellRadius * 1.2f,
                    startX + bellRadius * 0.35f,
                    centerY + bellRadius * 1.9f,
                    startX - bellRadius * 0.15f,
                    centerY + bellRadius * 2.6f,
                )
            }
            drawPath(
                path = path,
                color = palette.accent.copy(alpha = 0.10f),
                style = Stroke(width = size.minDimension * 0.002f),
            )
        }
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
