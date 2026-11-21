package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.sin

/**
 * Living-water pass for Home: drifting sunbeams, surface caustics, glints, and
 * plankton over the static reef artwork. One canvas and one transition; frozen
 * under reduced motion. Ocean only.
 */
@Composable
internal fun OceanWaterLighting(modifier: Modifier = Modifier) {
    val theme = nudgeyTheme()
    if (!theme.id.isOcean) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    val transition = rememberInfiniteTransition(label = "homeWaterLighting")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = NudgeyMotion.Ambient.Drift,
                easing = NudgeyMotion.Linear,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "homeWaterPhase",
    )
    val phase = if (reduceMotion) 0.35f else progress

    Canvas(
        modifier = modifier
            .testTag("home_water_lighting"),
    ) {
        val wave = phase * 6.2832f
        val beamEnd = size.height * 0.74f

        // Slanted sunbeams entering from the surface. Each beam is built from
        // nested widths so its edges feather without a full-screen blur pass.
        val beamLayers = listOf(
            1.00f to 0.020f,
            0.82f to 0.030f,
            0.64f to 0.040f,
            0.46f to 0.048f,
            0.28f to 0.055f,
        )
        repeat(5) { index ->
            val baseX = size.width * (0.08f + index * 0.21f)
            val sway = sin(wave + index * 1.7f) * size.width * 0.018f
            val topWidth = size.width * 0.028f
            val bottomWidth = size.width * (0.10f + index * 0.008f)
            beamLayers.forEach { (widthScale, alpha) ->
                val beam = Path().apply {
                    moveTo(baseX - topWidth * widthScale / 2f + sway, 0f)
                    lineTo(baseX + topWidth * widthScale / 2f + sway, 0f)
                    lineTo(baseX + bottomWidth * widthScale / 2f + sway * 2f, beamEnd)
                    lineTo(baseX - bottomWidth * widthScale / 2f + sway * 2f, beamEnd)
                    close()
                }
                drawPath(
                    path = beam,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.accentInk.copy(alpha = alpha - index * 0.002f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = beamEnd,
                    ),
                    blendMode = BlendMode.Screen,
                )
            }
        }

        // Moving surface caustics.
        repeat(6) { index ->
            val lineY = size.height * (0.045f + index * 0.052f)
            val line = Path()
            var x = 0f
            val steps = 30
            while (x <= size.width) {
                val y = lineY +
                    sin((x / size.width) * 12.56f + wave + index * 0.9f) * size.height * 0.007f
                if (x == 0f) line.moveTo(x, y) else line.lineTo(x, y)
                x += size.width / steps
            }
            drawPath(
                path = line,
                color = palette.accentInk.copy(alpha = 0.12f - index * 0.012f),
                style = Stroke(width = if (index % 2 == 0) 1.6.dp.toPx() else 1.dp.toPx()),
                blendMode = BlendMode.Screen,
            )
        }

        // Broken glints on the surface.
        repeat(12) { index ->
            val x = size.width * ((index * 0.137f + phase * 0.08f) % 1f)
            val y = size.height * (0.035f + (index % 5) * 0.028f)
            val pulse = 0.5f + 0.5f * sin(wave * 1.4f + index * 2.1f)
            drawOval(
                color = palette.accentInk.copy(alpha = 0.10f + pulse * 0.10f),
                topLeft = Offset(x, y),
                size = Size(
                    width = (8 + (index % 4) * 5).dp.toPx(),
                    height = (1.6 + (index % 3) * 0.6).dp.toPx(),
                ),
                blendMode = BlendMode.Screen,
            )
        }

        // Plankton motes drifting with the current.
        repeat(14) { index ->
            val x = size.width * ((index * 0.073f + phase * 0.11f) % 1f)
            val y = size.height * (0.20f + (index % 7) * 0.095f) +
                sin(wave + index) * size.height * 0.008f
            drawCircle(
                color = palette.accentSecondary.copy(alpha = 0.16f - (index % 4) * 0.02f),
                radius = (1.2 + (index % 3) * 0.7).dp.toPx(),
                center = Offset(x, y),
                blendMode = BlendMode.Screen,
            )
        }
    }
}
