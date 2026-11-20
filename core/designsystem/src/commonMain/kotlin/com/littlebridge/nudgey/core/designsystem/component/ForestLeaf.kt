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
 * A layered vector leaf used by the Forest focus ring trail.
 *
 * Drawn in code so it scales cleanly, tints with the theme, and allocates no
 * bitmaps — the Forest counterpart to [drawOceanFish]. The leaf points along
 * +x before rotation; [swayPhase] adds a gentle ±9° flutter.
 */
fun DrawScope.drawForestLeaf(
    center: Offset,
    size: Float,
    color: Color,
    rotationDegrees: Float = 0f,
    swayPhase: Float = 0f,
) {
    if (size <= 0f) return

    val sheen = lerp(color, Color.White, 0.28f).copy(alpha = color.alpha * 0.90f)
    val vein = lerp(color, Color.Black, 0.45f).copy(alpha = color.alpha * 0.55f)
    val outline = lerp(color, Color.Black, 0.60f).copy(alpha = color.alpha * 0.60f)
    val strokeWidth = max(0.55f, size * 0.012f)
    val flutter = sin(swayPhase) * 9f

    withTransform({
        translate(center.x, center.y)
        rotate(rotationDegrees + flutter, pivot = Offset.Zero)
    }) {
        val leaf = Path().apply {
            moveTo(-size * 0.42f, 0f)
            cubicTo(
                -size * 0.18f, -size * 0.30f,
                size * 0.22f, -size * 0.28f,
                size * 0.48f, 0f,
            )
            cubicTo(
                size * 0.22f, size * 0.28f,
                -size * 0.18f, size * 0.30f,
                -size * 0.42f, 0f,
            )
            close()
        }
        drawPath(
            path = leaf,
            brush = Brush.linearGradient(
                colors = listOf(sheen, color),
                start = Offset(-size * 0.42f, -size * 0.30f),
                end = Offset(size * 0.48f, size * 0.30f),
            ),
        )
        drawPath(
            path = leaf,
            color = outline,
            style = Stroke(width = strokeWidth * 0.8f),
        )
        // Stem, then a centre vein that splits into two side veins.
        drawLine(
            color = outline,
            start = Offset(-size * 0.42f, 0f),
            end = Offset(-size * 0.52f, 0f),
            strokeWidth = strokeWidth,
        )
        drawLine(
            color = vein,
            start = Offset(-size * 0.34f, 0f),
            end = Offset(size * 0.38f, 0f),
            strokeWidth = strokeWidth,
        )
        drawLine(
            color = vein.copy(alpha = vein.alpha * 0.7f),
            start = Offset(-size * 0.08f, 0f),
            end = Offset(size * 0.10f, -size * 0.14f),
            strokeWidth = strokeWidth * 0.8f,
        )
        drawLine(
            color = vein.copy(alpha = vein.alpha * 0.7f),
            start = Offset(-size * 0.08f, 0f),
            end = Offset(size * 0.10f, size * 0.14f),
            strokeWidth = strokeWidth * 0.8f,
        )
    }
}
