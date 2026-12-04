package com.littlebridge.nudgey.feature.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import kotlin.math.sin

private const val BeamCount = 5
private const val BeamLayerCount = 5
private const val CausticLines = 6
/** A dozen segments is plenty for a low-amplitude surface ripple. */
private const val CausticSteps = 12
private const val GlintCount = 12
private const val PlanktonCount = 14

/** Nested widths feather each beam's edges without a full-screen blur pass. */
private val BeamLayers = listOf(
    1.00f to 0.020f,
    0.82f to 0.030f,
    0.64f to 0.040f,
    0.46f to 0.048f,
    0.28f to 0.055f,
)

private class Beam(
    val index: Int,
    val path: Path,
    val brush: Brush,
)

/**
 * Everything that only changes with size or palette. The caustic paths are
 * reused (reset, not reallocated) every frame because only their wave phase
 * moves; the reusable matrix applies the beam sway at draw time.
 */
private class WaterArtwork(
    val size: Size,
    val palette: NudgeyPalette,
    val beamEnd: Float,
    val beams: List<Beam>,
    val beamMatrix: Matrix,
    val causticPaths: List<Path>,
    val causticColors: List<Color>,
    val causticStrokes: List<Stroke>,
    val glintSizes: List<Size>,
    val planktonColors: List<Color>,
    val planktonRadii: List<Float>,
)

private class WaterArtworkCache {
    private var artwork: WaterArtwork? = null

    fun get(density: Density, size: Size, palette: NudgeyPalette): WaterArtwork {
        val cached = artwork
        if (cached != null && cached.size == size && cached.palette == palette) return cached
        return buildArtwork(density, size, palette).also { artwork = it }
    }
}

private fun buildArtwork(
    density: Density,
    size: Size,
    palette: NudgeyPalette,
): WaterArtwork {
    val beamEnd = size.height * 0.74f
    val ink = palette.accentInk
    val beams = buildList(BeamCount * BeamLayerCount) {
        repeat(BeamCount) { index ->
            val baseX = size.width * (0.08f + index * 0.21f)
            val topWidth = size.width * 0.028f
            val bottomWidth = size.width * (0.10f + index * 0.008f)
            BeamLayers.forEach { (widthScale, alpha) ->
                val topHalf = topWidth * widthScale / 2f
                val bottomHalf = bottomWidth * widthScale / 2f
                add(
                    Beam(
                        index = index,
                        path = Path().apply {
                            moveTo(baseX - topHalf, 0f)
                            lineTo(baseX + topHalf, 0f)
                            lineTo(baseX + bottomHalf, beamEnd)
                            lineTo(baseX - bottomHalf, beamEnd)
                            close()
                        },
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ink.copy(alpha = alpha - index * 0.002f),
                                Color.Transparent,
                            ),
                            startY = 0f,
                            endY = beamEnd,
                        ),
                    ),
                )
            }
        }
    }
    return WaterArtwork(
        size = size,
        palette = palette,
        beamEnd = beamEnd,
        beams = beams,
        beamMatrix = Matrix(),
        causticPaths = List(CausticLines) { Path() },
        causticColors = List(CausticLines) { index ->
            ink.copy(alpha = 0.12f - index * 0.012f)
        },
        causticStrokes = with(density) {
            List(CausticLines) { index ->
                Stroke(width = (if (index % 2 == 0) 1.6f else 1f).dp.toPx())
            }
        },
        glintSizes = with(density) {
            List(GlintCount) { index ->
                Size(
                    width = (8 + (index % 4) * 5).dp.toPx(),
                    height = (1.6f + (index % 3) * 0.6f).dp.toPx(),
                )
            }
        },
        planktonColors = List(4) { index ->
            palette.accentSecondary.copy(alpha = 0.16f - index * 0.02f)
        },
        planktonRadii = with(density) {
            List(3) { index -> (1.2f + index * 0.7f).dp.toPx() }
        },
    )
}

/**
 * Living-water pass for Home: drifting sunbeams, surface caustics, glints, and
 * plankton over the static reef artwork. One canvas and one transition; frozen
 * under reduced motion. Ocean only.
 *
 * Static geometry and gradients are cached per size/palette; only the animation
 * phase is read during draw, so the composable does not recompose each frame.
 */
@Composable
internal fun OceanWaterLighting(modifier: Modifier = Modifier) {
    val theme = nudgeyTheme()
    if (!theme.id.isOcean) return
    val palette = theme.palette
    val reduceMotion = rememberReduceMotion()
    val transition = rememberInfiniteTransition(label = "homeWaterLighting")
    val progress = transition.animateFloat(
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
    val artworkCache = remember { WaterArtworkCache() }

    Canvas(
        modifier = modifier
            .testTag("home_water_lighting"),
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val artwork = artworkCache.get(this, size, palette)
        val phase = if (reduceMotion) 0.35f else progress.value
        val wave = phase * 6.2832f
        val ink = palette.accentInk

        // Slanted sunbeams entering from the surface. Geometry is cached at zero
        // sway; the matrix reproduces the original top/bottom sway split exactly
        // (x' = x + sway * (1 + y / beamEnd)) without rebuilding 25 paths.
        artwork.beams.forEach { beam ->
            val sway = sin(wave + beam.index * 1.7f) * size.width * 0.018f
            val matrix = artwork.beamMatrix
            matrix.reset()
            matrix[0, 1] = sway / artwork.beamEnd
            matrix[0, 3] = sway
            withTransform({ transform(matrix) }) {
                drawPath(
                    path = beam.path,
                    brush = beam.brush,
                    blendMode = BlendMode.Screen,
                )
            }
        }

        // Moving surface caustics: same paths, refreshed in place with fewer
        // segments per line.
        artwork.causticPaths.forEachIndexed { index, line ->
            line.reset()
            val lineY = size.height * (0.045f + index * 0.052f)
            val amplitude = size.height * 0.007f
            for (step in 0..CausticSteps) {
                val x = size.width * step / CausticSteps
                val y = lineY + sin((x / size.width) * 12.56f + wave + index * 0.9f) * amplitude
                if (step == 0) line.moveTo(x, y) else line.lineTo(x, y)
            }
            drawPath(
                path = line,
                color = artwork.causticColors[index],
                style = artwork.causticStrokes[index],
                blendMode = BlendMode.Screen,
            )
        }

        // Broken glints on the surface.
        repeat(GlintCount) { index ->
            val x = size.width * ((index * 0.137f + phase * 0.08f) % 1f)
            val y = size.height * (0.035f + (index % 5) * 0.028f)
            val pulse = 0.5f + 0.5f * sin(wave * 1.4f + index * 2.1f)
            drawOval(
                color = ink.copy(alpha = 0.10f + pulse * 0.10f),
                topLeft = Offset(x, y),
                size = artwork.glintSizes[index],
                blendMode = BlendMode.Screen,
            )
        }

        // Plankton motes drifting with the current.
        repeat(PlanktonCount) { index ->
            val x = size.width * ((index * 0.073f + phase * 0.11f) % 1f)
            val y = size.height * (0.20f + (index % 7) * 0.095f) +
                sin(wave + index) * size.height * 0.008f
            drawCircle(
                color = artwork.planktonColors[index % 4],
                radius = artwork.planktonRadii[index % 3],
                center = Offset(x, y),
                blendMode = BlendMode.Screen,
            )
        }
    }
}
