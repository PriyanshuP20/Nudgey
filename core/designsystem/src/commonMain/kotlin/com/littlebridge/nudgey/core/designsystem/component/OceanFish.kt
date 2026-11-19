package com.littlebridge.nudgey.core.designsystem.component

// theme-allow: the fish is a material-shaded illustration; white/black are
// lighting primitives for fin membranes and specular highlights, not theme
// colors. All body/fin colors still come from the active palette.

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.max
import kotlin.math.sin

/**
 * A layered vector clownfish used by the Ocean focus ring and home aquarium.
 *
 * The silhouette is counter-shaded (darker back, pale belly), the caudal fin is
 * forked and swings from the peduncle, and three white bars, a gill line, an eye
 * with a specular highlight, and translucent pectoral/dorsal/anal fins give it
 * real fish proportions. Drawn in code so it scales cleanly, tints with the
 * theme, and allocates no bitmaps. The fish points along +x before rotation.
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

    val bodyAlpha = bodyColor.alpha
    val back = lerp(bodyColor, Color.Black, 0.20f).copy(alpha = bodyAlpha)
    val belly = lerp(bodyColor, Color.White, 0.32f).copy(alpha = bodyAlpha)
    val outline = lerp(bodyColor, Color.Black, 0.68f)
        .copy(alpha = bodyAlpha * 0.78f)
    val fin = finColor.copy(alpha = finColor.alpha * 0.92f)
    val finLight = lerp(finColor, Color.White, 0.30f)
        .copy(alpha = finColor.alpha * 0.85f)
    val detailStroke = max(0.55f, length * 0.006f)
    val outlineStroke = max(0.8f, length * 0.010f)

    val tailSwing = sin(tailPhase) * 11f
    val finFlutter = sin(tailPhase + 1.25f) * 12f

    withTransform({
        translate(center.x, center.y)
        // The default pivot is the canvas centre; after translating, the fish
        // must rotate around its own nose-to-tail origin instead.
        rotate(rotationDegrees, pivot = Offset.Zero)
    }) {
        // Caudal fin: two swept lobes with a soft membrane and fin rays.
        withTransform({
            rotate(tailSwing, pivot = Offset(-length * 0.20f, 0f))
        }) {
            val tail = Path().apply {
                moveTo(-length * 0.21f, 0f)
                cubicTo(
                    -length * 0.29f, -length * 0.02f,
                    -length * 0.40f, -length * 0.10f,
                    -length * 0.48f, -length * 0.24f,
                )
                cubicTo(
                    -length * 0.44f, -length * 0.06f,
                    -length * 0.40f, -length * 0.015f,
                    -length * 0.35f, 0f,
                )
                cubicTo(
                    -length * 0.40f, length * 0.015f,
                    -length * 0.44f, length * 0.06f,
                    -length * 0.48f, length * 0.24f,
                )
                cubicTo(
                    -length * 0.40f, length * 0.10f,
                    -length * 0.29f, length * 0.02f,
                    -length * 0.21f, 0f,
                )
                close()
            }
            drawPath(
                path = tail,
                brush = Brush.linearGradient(
                    colors = listOf(finLight, fin),
                    start = Offset(-length * 0.20f, -length * 0.20f),
                    end = Offset(-length * 0.51f, length * 0.20f),
                ),
            )
            repeat(4) { ray ->
                val y = (ray - 1.5f) * length * 0.055f
                drawLine(
                    color = outline.copy(alpha = outline.alpha * 0.35f),
                    start = Offset(-length * 0.22f, 0f),
                    end = Offset(-length * 0.48f, y * 1.55f),
                    strokeWidth = detailStroke * 0.7f,
                )
            }
            drawPath(
                path = tail,
                color = outline,
                style = Stroke(width = detailStroke),
            )
        }

        // Dorsal fin: a tall, slightly scalloped sail behind the body.
        val dorsal = Path().apply {
            moveTo(length * 0.15f, -length * 0.25f)
            cubicTo(
                length * 0.12f, -length * 0.45f,
                -length * 0.04f, -length * 0.47f,
                -length * 0.18f, -length * 0.26f,
            )
            lineTo(-length * 0.11f, -length * 0.24f)
            cubicTo(
                -length * 0.02f, -length * 0.39f,
                length * 0.06f, -length * 0.38f,
                length * 0.11f, -length * 0.24f,
            )
            close()
        }
        drawPath(
            path = dorsal,
            brush = Brush.verticalGradient(
                colors = listOf(finLight, fin),
                startY = -length * 0.47f,
                endY = -length * 0.24f,
            ),
        )
        drawPath(dorsal, outline.copy(alpha = outline.alpha * 0.62f), style = Stroke(detailStroke))
        repeat(4) { ray ->
            val x = length * (0.09f - ray * 0.065f)
            drawLine(
                color = outline.copy(alpha = outline.alpha * 0.28f),
                start = Offset(x, -length * 0.255f),
                end = Offset(x + length * 0.015f, -length * 0.42f),
                strokeWidth = detailStroke * 0.6f,
            )
        }

        // Anal fin under the rear body.
        val anal = Path().apply {
            moveTo(length * 0.02f, length * 0.25f)
            cubicTo(
                length * 0.00f, length * 0.40f,
                -length * 0.11f, length * 0.40f,
                -length * 0.18f, length * 0.25f,
            )
            lineTo(-length * 0.11f, length * 0.24f)
            cubicTo(
                -length * 0.07f, length * 0.33f,
                -length * 0.01f, length * 0.34f,
                length * 0.02f, length * 0.25f,
            )
            close()
        }
        drawPath(
            path = anal,
            brush = Brush.verticalGradient(
                colors = listOf(fin, finLight),
                startY = length * 0.25f,
                endY = length * 0.40f,
            ),
        )
        drawPath(anal, outline.copy(alpha = outline.alpha * 0.55f), style = Stroke(detailStroke))

        // Body: deep oval with counter-shading.
        val body = Path().apply {
            moveTo(length * 0.46f, 0f)
            cubicTo(
                length * 0.40f, -length * 0.13f,
                length * 0.22f, -length * 0.245f,
                length * 0.00f, -length * 0.235f,
            )
            cubicTo(
                -length * 0.13f, -length * 0.225f,
                -length * 0.20f, -length * 0.10f,
                -length * 0.21f, 0f,
            )
            cubicTo(
                -length * 0.20f, length * 0.10f,
                -length * 0.13f, length * 0.225f,
                length * 0.00f, length * 0.235f,
            )
            cubicTo(
                length * 0.22f, length * 0.245f,
                length * 0.40f, length * 0.13f,
                length * 0.46f, 0f,
            )
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(
                colors = listOf(back, bodyColor, belly),
                startY = -length * 0.25f,
                endY = length * 0.25f,
            ),
        )

        // Three white bands with a thin dark edge, clipped to the body.
        clipPath(body) {
            fun band(topX: Float, bottomX: Float, topWidth: Float, bottomWidth: Float) {
                val path = Path().apply {
                    moveTo(topX - topWidth / 2f, -length * 0.31f)
                    cubicTo(
                        topX + length * 0.012f - topWidth / 2f, -length * 0.10f,
                        bottomX + length * 0.012f - bottomWidth / 2f, length * 0.10f,
                        bottomX - bottomWidth / 2f, length * 0.31f,
                    )
                    lineTo(bottomX + bottomWidth / 2f, length * 0.31f)
                    cubicTo(
                        bottomX + length * 0.012f + bottomWidth / 2f, length * 0.10f,
                        topX + length * 0.012f + topWidth / 2f, -length * 0.10f,
                        topX + topWidth / 2f, -length * 0.31f,
                    )
                    close()
                }
                drawPath(path, stripeColor)
                drawPath(
                    path,
                    outline.copy(alpha = outline.alpha * 0.55f),
                    style = Stroke(detailStroke * 1.15f),
                )
            }

            band(length * 0.205f, length * 0.16f, length * 0.062f, length * 0.075f)
            band(length * 0.015f, -length * 0.020f, length * 0.055f, length * 0.068f)
            band(-length * 0.135f, -length * 0.155f, length * 0.034f, length * 0.044f)
        }

        // Gill cover and a subtle lateral line.
        val gill = Path().apply {
            moveTo(length * 0.20f, -length * 0.16f)
            cubicTo(
                length * 0.15f, -length * 0.08f,
                length * 0.15f, length * 0.08f,
                length * 0.20f, length * 0.16f,
            )
        }
        drawPath(
            gill,
            outline.copy(alpha = outline.alpha * 0.45f),
            style = Stroke(detailStroke),
        )

        // Eye: sclera, iris ring, pupil, and a specular dot.
        val eyeCenter = Offset(length * 0.305f, -length * 0.045f)
        drawCircle(
            color = eyeColor,
            radius = length * 0.060f,
            center = eyeCenter,
        )
        drawCircle(
            color = outline.copy(alpha = outline.alpha * 0.55f),
            radius = length * 0.060f,
            center = eyeCenter,
            style = Stroke(detailStroke * 0.9f),
        )
        drawCircle(
            color = pupilColor,
            radius = length * 0.032f,
            center = Offset(length * 0.318f, -length * 0.043f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * bodyAlpha),
            radius = length * 0.011f,
            center = Offset(length * 0.328f, -length * 0.058f),
        )

        // Pectoral fin in front of the body, fluttering independently.
        withTransform({
            rotate(finFlutter, pivot = Offset(length * 0.18f, length * 0.05f))
        }) {
            val pectoral = Path().apply {
                moveTo(length * 0.19f, length * 0.02f)
                cubicTo(
                    length * 0.12f, length * 0.10f,
                    length * 0.05f, length * 0.17f,
                    -length * 0.02f, length * 0.19f,
                )
                cubicTo(
                    length * 0.04f, length * 0.10f,
                    length * 0.11f, length * 0.03f,
                    length * 0.19f, length * 0.02f,
                )
                close()
            }
            drawPath(
                path = pectoral,
                brush = Brush.linearGradient(
                    colors = listOf(finLight, fin.copy(alpha = fin.alpha * 0.55f)),
                    start = Offset(length * 0.19f, 0f),
                    end = Offset(-length * 0.02f, length * 0.19f),
                ),
            )
            drawPath(pectoral, outline.copy(alpha = outline.alpha * 0.35f), style = Stroke(detailStroke * 0.8f))
        }

        // Mouth and a final body outline.
        val mouth = Path().apply {
            moveTo(length * 0.455f, length * 0.005f)
            quadraticBezierTo(
                length * 0.415f, length * 0.045f,
                length * 0.365f, length * 0.035f,
            )
        }
        drawPath(
            mouth,
            outline.copy(alpha = outline.alpha * 0.75f),
            style = Stroke(detailStroke),
        )
        drawPath(body, outline, style = Stroke(outlineStroke))
    }
}
