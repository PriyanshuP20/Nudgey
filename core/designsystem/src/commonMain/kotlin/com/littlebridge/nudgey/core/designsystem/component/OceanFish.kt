package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.sin

/**
 * A small vector clownfish used by the Ocean focus ring and home aquarium.
 * Drawn in code so it scales cleanly, tints with the theme, and allocates no
 * bitmaps. The fish points along +x before rotation.
 */
fun DrawScope.drawOceanFish(
    center: Offset,
    length: Float,
    bodyColor: Color,
    finColor: Color,
    stripeColor: Color,
    eyeColor: Color,
    pupilColor: Color,
    rotationDegrees: Float = 0f,
    tailPhase: Float = 0f,
) {
    if (length <= 0f) return
    withTransform({
        translate(center.x, center.y)
        rotate(rotationDegrees)
    }) {
        val wiggle = sin(tailPhase) * length * 0.05f
        val tail = Path().apply {
            moveTo(-length * 0.18f, 0f)
            lineTo(-length * 0.52f, -length * 0.20f + wiggle)
            lineTo(-length * 0.46f, 0f)
            lineTo(-length * 0.52f, length * 0.20f + wiggle)
            close()
        }
        drawPath(tail, finColor)

        val topFin = Path().apply {
            moveTo(length * 0.02f, -length * 0.16f)
            quadraticBezierTo(-length * 0.06f, -length * 0.36f, -length * 0.16f, -length * 0.18f)
            close()
        }
        drawPath(topFin, finColor)

        val body = Path().apply {
            moveTo(length * 0.48f, 0f)
            cubicTo(
                length * 0.24f, -length * 0.28f,
                -length * 0.08f, -length * 0.25f,
                -length * 0.20f, 0f,
            )
            cubicTo(
                -length * 0.08f, length * 0.25f,
                length * 0.24f, length * 0.28f,
                length * 0.48f, 0f,
            )
            close()
        }
        drawPath(body, bodyColor)

        val stripe = Path().apply {
            moveTo(length * 0.10f, -length * 0.23f)
            cubicTo(
                length * 0.16f, -length * 0.10f,
                length * 0.16f, length * 0.10f,
                length * 0.10f, length * 0.23f,
            )
            lineTo(0f, length * 0.20f)
            cubicTo(
                length * 0.05f, length * 0.08f,
                length * 0.05f, -length * 0.08f,
                0f, -length * 0.20f,
            )
            close()
        }
        drawPath(stripe, stripeColor)

        drawCircle(
            color = eyeColor,
            radius = length * 0.045f,
            center = Offset(length * 0.30f, -length * 0.05f),
        )
        drawCircle(
            color = pupilColor,
            radius = length * 0.022f,
            center = Offset(length * 0.31f, -length * 0.05f),
        )
    }
}
