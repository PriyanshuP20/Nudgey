package com.littlebridge.nudgey.core.designsystem.component

// theme-allow: the leaf is a material-shaded illustration; white is a
// lighting primitive for the leaf sheen, not a theme color. The leaf color
// always comes from the active palette.

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.max
import kotlin.math.sin

/**
 * Relative alphas are baked in; the caller supplies the palette alpha so faded
 * leaves reuse the same paints.
 */
private class LeafPaints(color: Color) {
    val body = color
    val sheen = lerp(color, Color.White, 0.28f).copy(alpha = 0.90f)
    val vein = lerp(color, Color.Black, 0.45f).copy(alpha = 0.55f)
    val vein70 = vein.copy(alpha = vein.alpha * 0.7f)
    val outline = lerp(color, Color.Black, 0.60f).copy(alpha = 0.60f)
    val brush = Brush.linearGradient(
        colors = listOf(sheen, body),
        start = Offset(-0.42f, -0.30f),
        end = Offset(0.48f, 0.30f),
    )
}

/** One unit-scale silhouette shared by every leaf. */
private val leafPath = Path().apply {
    moveTo(-0.42f, 0f)
    cubicTo(
        -0.18f, -0.30f,
        0.22f, -0.28f,
        0.48f, 0f,
    )
    cubicTo(
        0.22f, 0.28f,
        -0.18f, 0.30f,
        -0.42f, 0f,
    )
    close()
}

private val leafPaints = HashMap<Color, LeafPaints>()

private fun paintsForLeaf(color: Color): LeafPaints {
    val key = color.copy(alpha = 1f)
    if (leafPaints.size >= 16) leafPaints.clear()
    return leafPaints.getOrPut(key) { LeafPaints(key) }
}

/**
 * A layered vector leaf used by the Forest focus ring trail.
 *
 * Drawn in code so it scales cleanly, tints with the theme, and allocates no
 * bitmaps — the Forest counterpart to [drawOceanFish]. The leaf points along
 * +x before rotation; [swayPhase] adds a gentle ±9° flutter. Geometry and
 * paints are cached in unit coordinates; each frame only applies transforms.
 */
fun DrawScope.drawForestLeaf(
    center: Offset,
    size: Float,
    color: Color,
    rotationDegrees: Float = 0f,
    swayPhase: Float = 0f,
) {
    if (size <= 0f) return

    val alpha = color.alpha
    val paints = paintsForLeaf(color)
    val strokeWidth = max(0.55f, size * 0.012f) / size

    withTransform({
        translate(center.x, center.y)
        rotate(rotationDegrees + sin(swayPhase) * 9f, pivot = Offset.Zero)
        scale(size, size, pivot = Offset.Zero)
    }) {
        drawPath(path = leafPath, brush = paints.brush, alpha = alpha)
        drawPath(
            path = leafPath,
            color = paints.outline,
            alpha = alpha,
            style = Stroke(width = strokeWidth * 0.8f),
        )
        // Stem, then a centre vein that splits into two side veins.
        drawLine(
            color = paints.outline,
            start = Offset(-0.42f, 0f),
            end = Offset(-0.52f, 0f),
            strokeWidth = strokeWidth,
            alpha = alpha,
        )
        drawLine(
            color = paints.vein,
            start = Offset(-0.34f, 0f),
            end = Offset(0.38f, 0f),
            strokeWidth = strokeWidth,
            alpha = alpha,
        )
        drawLine(
            color = paints.vein70,
            start = Offset(-0.08f, 0f),
            end = Offset(0.10f, -0.14f),
            strokeWidth = strokeWidth * 0.8f,
            alpha = alpha,
        )
        drawLine(
            color = paints.vein70,
            start = Offset(-0.08f, 0f),
            end = Offset(0.10f, 0.14f),
            strokeWidth = strokeWidth * 0.8f,
            alpha = alpha,
        )
    }
}
