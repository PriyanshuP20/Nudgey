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
 * Opaque colors identify a paint set. Alpha is applied per draw call so faded
 * fish (which change alpha every frame) reuse the same cached paints.
 */
private data class FishColors(
    val body: Color,
    val fin: Color,
    val stripe: Color,
    val eye: Color,
    val pupil: Color,
)

private class FishPaints(colors: FishColors) {
    // Relative alphas are baked in; the caller supplies the palette alpha.
    val back = lerp(colors.body, Color.Black, 0.20f)
    val belly = lerp(colors.body, Color.White, 0.32f)
    val body = colors.body
    val outline = lerp(colors.body, Color.Black, 0.68f).copy(alpha = 0.78f)
    val outline28 = outline.copy(alpha = outline.alpha * 0.28f)
    val outline35 = outline.copy(alpha = outline.alpha * 0.35f)
    val outline45 = outline.copy(alpha = outline.alpha * 0.45f)
    val outline55 = outline.copy(alpha = outline.alpha * 0.55f)
    val outline62 = outline.copy(alpha = outline.alpha * 0.62f)
    val outline75 = outline.copy(alpha = outline.alpha * 0.75f)
    val fin = colors.fin.copy(alpha = 0.92f)
    val fin55 = fin.copy(alpha = fin.alpha * 0.55f)
    val finLight = lerp(colors.fin, Color.White, 0.30f).copy(alpha = 0.85f)
    val stripe = colors.stripe
    val eye = colors.eye
    val pupil = colors.pupil
    val specular = Color.White.copy(alpha = 0.85f)

    val tailBrush = Brush.linearGradient(
        colors = listOf(finLight, fin),
        start = Offset(-0.20f, -0.20f),
        end = Offset(-0.51f, 0.20f),
    )
    val dorsalBrush = Brush.verticalGradient(
        colors = listOf(finLight, fin),
        startY = -0.47f,
        endY = -0.24f,
    )
    val analBrush = Brush.verticalGradient(
        colors = listOf(fin, finLight),
        startY = 0.25f,
        endY = 0.40f,
    )
    val bodyBrush = Brush.verticalGradient(
        colors = listOf(back, body, belly),
        startY = -0.25f,
        endY = 0.25f,
    )
    val pectoralBrush = Brush.linearGradient(
        colors = listOf(finLight, fin55),
        start = Offset(0.19f, 0f),
        end = Offset(-0.02f, 0.19f),
    )
}

private fun unitBand(
    topX: Float,
    bottomX: Float,
    topWidth: Float,
    bottomWidth: Float,
): Path = Path().apply {
    moveTo(topX - topWidth / 2f, -0.31f)
    cubicTo(
        topX + 0.012f - topWidth / 2f, -0.10f,
        bottomX + 0.012f - bottomWidth / 2f, 0.10f,
        bottomX - bottomWidth / 2f, 0.31f,
    )
    lineTo(bottomX + bottomWidth / 2f, 0.31f)
    cubicTo(
        bottomX + 0.012f + bottomWidth / 2f, 0.10f,
        topX + 0.012f + topWidth / 2f, -0.10f,
        topX + topWidth / 2f, -0.31f,
    )
    close()
}

/** Geometry is shared by every fish; it is built once in unit coordinates. */
private class FishPaths {
    val tail = Path().apply {
        moveTo(-0.21f, 0f)
        cubicTo(
            -0.29f, -0.02f,
            -0.40f, -0.10f,
            -0.48f, -0.24f,
        )
        cubicTo(
            -0.44f, -0.06f,
            -0.40f, -0.015f,
            -0.35f, 0f,
        )
        cubicTo(
            -0.40f, 0.015f,
            -0.44f, 0.06f,
            -0.48f, 0.24f,
        )
        cubicTo(
            -0.40f, 0.10f,
            -0.29f, 0.02f,
            -0.21f, 0f,
        )
        close()
    }
    val dorsal = Path().apply {
        moveTo(0.15f, -0.25f)
        cubicTo(
            0.12f, -0.45f,
            -0.04f, -0.47f,
            -0.18f, -0.26f,
        )
        lineTo(-0.11f, -0.24f)
        cubicTo(
            -0.02f, -0.39f,
            0.06f, -0.38f,
            0.11f, -0.24f,
        )
        close()
    }
    val anal = Path().apply {
        moveTo(0.02f, 0.25f)
        cubicTo(
            0.00f, 0.40f,
            -0.11f, 0.40f,
            -0.18f, 0.25f,
        )
        lineTo(-0.11f, 0.24f)
        cubicTo(
            -0.07f, 0.33f,
            -0.01f, 0.34f,
            0.02f, 0.25f,
        )
        close()
    }
    val body = Path().apply {
        moveTo(0.46f, 0f)
        cubicTo(
            0.40f, -0.13f,
            0.22f, -0.245f,
            0.00f, -0.235f,
        )
        cubicTo(
            -0.13f, -0.225f,
            -0.20f, -0.10f,
            -0.21f, 0f,
        )
        cubicTo(
            -0.20f, 0.10f,
            -0.13f, 0.225f,
            0.00f, 0.235f,
        )
        cubicTo(
            0.22f, 0.245f,
            0.40f, 0.13f,
            0.46f, 0f,
        )
        close()
    }
    val bands = listOf(
        unitBand(0.205f, 0.16f, 0.062f, 0.075f),
        unitBand(0.015f, -0.020f, 0.055f, 0.068f),
        unitBand(-0.135f, -0.155f, 0.034f, 0.044f),
    )
    val gill = Path().apply {
        moveTo(0.20f, -0.16f)
        cubicTo(
            0.15f, -0.08f,
            0.15f, 0.08f,
            0.20f, 0.16f,
        )
    }
    val pectoral = Path().apply {
        moveTo(0.19f, 0.02f)
        cubicTo(
            0.12f, 0.10f,
            0.05f, 0.17f,
            -0.02f, 0.19f,
        )
        cubicTo(
            0.04f, 0.10f,
            0.11f, 0.03f,
            0.19f, 0.02f,
        )
        close()
    }
    val mouth = Path().apply {
        moveTo(0.455f, 0.005f)
        quadraticTo(
            0.415f, 0.045f,
            0.365f, 0.035f,
        )
    }
}

private val fishPaths = FishPaths()
private val fishPaints = HashMap<FishColors, FishPaints>()

private fun paintsFor(
    bodyColor: Color,
    finColor: Color,
    stripeColor: Color,
    eyeColor: Color,
    pupilColor: Color,
): FishPaints {
    val key = FishColors(
        bodyColor.copy(alpha = 1f),
        finColor.copy(alpha = 1f),
        stripeColor.copy(alpha = 1f),
        eyeColor.copy(alpha = 1f),
        pupilColor.copy(alpha = 1f),
    )
    if (fishPaints.size >= 32) fishPaints.clear()
    return fishPaints.getOrPut(key) { FishPaints(key) }
}

/**
 * A layered vector clownfish used by the Ocean focus ring and home aquarium.
 *
 * The silhouette is counter-shaded (darker back, pale belly), the caudal fin is
 * forked and swings from the peduncle, and three white bars, a gill line, an eye
 * with a specular highlight, and translucent pectoral/dorsal/anal fins give it
 * real fish proportions. Drawn in code so it scales cleanly, tints with the
 * theme, and allocates no bitmaps. The fish points along +x before rotation.
 *
 * Paths and derived paints are cached in unit coordinates; each frame only
 * applies translate/scale/rotate transforms and per-color alphas.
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
    val finAlpha = finColor.alpha
    val stripeAlpha = stripeColor.alpha
    val eyeAlpha = eyeColor.alpha
    val pupilAlpha = pupilColor.alpha
    val paints = paintsFor(bodyColor, finColor, stripeColor, eyeColor, pupilColor)
    val paths = fishPaths
    // Stroke widths keep their pixel floors after the unit-scale transform.
    val detailStroke = max(0.55f, length * 0.006f) / length
    val outlineStroke = max(0.8f, length * 0.010f) / length

    withTransform({
        translate(center.x, center.y)
        // The default pivot is the canvas centre; after translating, the fish
        // must rotate and scale around its own nose-to-tail origin instead.
        rotate(rotationDegrees, pivot = Offset.Zero)
        scale(length, length, pivot = Offset.Zero)
    }) {
        // Caudal fin: two swept lobes with a soft membrane and fin rays.
        withTransform({
            rotate(sin(tailPhase) * 11f, pivot = Offset(-0.20f, 0f))
        }) {
            drawPath(path = paths.tail, brush = paints.tailBrush, alpha = finAlpha)
            repeat(4) { ray ->
                val y = (ray - 1.5f) * 0.055f
                drawLine(
                    color = paints.outline35,
                    start = Offset(-0.22f, 0f),
                    end = Offset(-0.48f, y * 1.55f),
                    strokeWidth = detailStroke * 0.7f,
                    alpha = bodyAlpha,
                )
            }
            drawPath(
                path = paths.tail,
                color = paints.outline,
                alpha = bodyAlpha,
                style = Stroke(detailStroke),
            )
        }

        // Dorsal fin: a tall, slightly scalloped sail behind the body.
        drawPath(path = paths.dorsal, brush = paints.dorsalBrush, alpha = finAlpha)
        drawPath(
            path = paths.dorsal,
            color = paints.outline62,
            alpha = bodyAlpha,
            style = Stroke(detailStroke),
        )
        repeat(4) { ray ->
            val x = 0.09f - ray * 0.065f
            drawLine(
                color = paints.outline28,
                start = Offset(x, -0.255f),
                end = Offset(x + 0.015f, -0.42f),
                strokeWidth = detailStroke * 0.6f,
                alpha = bodyAlpha,
            )
        }

        // Anal fin under the rear body.
        drawPath(path = paths.anal, brush = paints.analBrush, alpha = finAlpha)
        drawPath(
            path = paths.anal,
            color = paints.outline55,
            alpha = bodyAlpha,
            style = Stroke(detailStroke),
        )

        // Body: deep oval with counter-shading.
        drawPath(path = paths.body, brush = paints.bodyBrush, alpha = bodyAlpha)

        // Three white bands with a thin dark edge, clipped to the body.
        clipPath(paths.body) {
            paths.bands.forEach { band ->
                drawPath(path = band, color = paints.stripe, alpha = stripeAlpha)
                drawPath(
                    path = band,
                    color = paints.outline55,
                    alpha = bodyAlpha,
                    style = Stroke(detailStroke * 1.15f),
                )
            }
        }

        // Gill cover and a subtle lateral line.
        drawPath(
            path = paths.gill,
            color = paints.outline45,
            alpha = bodyAlpha,
            style = Stroke(detailStroke),
        )

        // Eye: sclera, iris ring, pupil, and a specular dot.
        val eyeCenter = Offset(0.305f, -0.045f)
        drawCircle(color = paints.eye, radius = 0.060f, center = eyeCenter, alpha = eyeAlpha)
        drawCircle(
            color = paints.outline55,
            radius = 0.060f,
            center = eyeCenter,
            alpha = bodyAlpha,
            style = Stroke(detailStroke * 0.9f),
        )
        drawCircle(
            color = paints.pupil,
            radius = 0.032f,
            center = Offset(0.318f, -0.043f),
            alpha = pupilAlpha,
        )
        drawCircle(
            color = paints.specular,
            radius = 0.011f,
            center = Offset(0.328f, -0.058f),
            alpha = bodyAlpha,
        )

        // Pectoral fin in front of the body, fluttering independently.
        withTransform({
            rotate(sin(tailPhase + 1.25f) * 12f, pivot = Offset(0.18f, 0.05f))
        }) {
            drawPath(path = paths.pectoral, brush = paints.pectoralBrush, alpha = finAlpha)
            drawPath(
                path = paths.pectoral,
                color = paints.outline35,
                alpha = bodyAlpha,
                style = Stroke(detailStroke * 0.8f),
            )
        }

        // Mouth and a final body outline.
        drawPath(
            path = paths.mouth,
            color = paints.outline75,
            alpha = bodyAlpha,
            style = Stroke(detailStroke),
        )
        drawPath(
            path = paths.body,
            color = paints.outline,
            alpha = bodyAlpha,
            style = Stroke(outlineStroke),
        )
    }
}
