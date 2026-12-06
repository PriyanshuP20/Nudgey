package com.littlebridge.nudgey.core.designsystem.component.emberlands

// theme-allow: the sigil is an original Emberlands crest, built from material
// colors. It is deliberately not a generic flame glyph.
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme

/**
 * Original Emberlands mark: an obsidian crystal crest holding a phoenix feather
 * and a rare violet ember. Used as the Fire motif, splash/onboarding mark and
 * theme-picker preview.
 */
@Composable
fun EmberlandsSigil(
    modifier: Modifier = Modifier,
    diameter: androidx.compose.ui.unit.Dp = 56.dp,
) {
    val palette = nudgeyTheme().palette
    Canvas(
        modifier = modifier
            .size(diameter)
            .testTag("emberlands_sigil"),
    ) {
        drawEmberlandsSigil(
            center = center,
            radius = size.minDimension / 2f,
            palette = palette,
        )
    }
}

/** DrawScope version used by splash, picker previews and empty states. */
fun DrawScope.drawEmberlandsSigil(
    center: Offset,
    radius: Float,
    palette: NudgeyPalette,
) {
    if (radius <= 0f) return
    val crest = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.72f, center.y - radius * 0.20f)
        lineTo(center.x + radius * 0.48f, center.y + radius * 0.82f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.48f, center.y + radius * 0.82f)
        lineTo(center.x - radius * 0.72f, center.y - radius * 0.20f)
        close()
    }
    drawPath(
        path = crest,
        brush = Brush.linearGradient(
            colors = listOf(
                EmberObsidianLight,
                EmberObsidian,
                Color(0xFF0B0706),
            ),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
        ),
    )
    drawPath(
        path = crest,
        color = palette.accentTertiary.copy(alpha = 0.82f),
        style = Stroke(width = radius * 0.045f),
    )

    // Phoenix feather: a tapered golden blade with a warm inner core.
    val feather = Path().apply {
        moveTo(center.x, center.y - radius * 0.58f)
        cubicTo(
            center.x + radius * 0.28f, center.y - radius * 0.20f,
            center.x + radius * 0.20f, center.y + radius * 0.34f,
            center.x, center.y + radius * 0.70f,
        )
        cubicTo(
            center.x - radius * 0.20f, center.y + radius * 0.34f,
            center.x - radius * 0.28f, center.y - radius * 0.20f,
            center.x, center.y - radius * 0.58f,
        )
        close()
    }
    drawPath(
        path = feather,
        brush = Brush.verticalGradient(
            colors = listOf(palette.accentTertiary, palette.accent, palette.accentSecondary),
            startY = center.y - radius * 0.58f,
            endY = center.y + radius * 0.70f,
        ),
    )
    drawLine(
        color = Color(0xFFFFF3D6).copy(alpha = 0.86f),
        start = Offset(center.x, center.y - radius * 0.40f),
        end = Offset(center.x, center.y + radius * 0.52f),
        strokeWidth = radius * 0.035f,
    )
    // A rare violet ember at the crest's heart.
    drawCircle(
        color = EmberCrystalViolet.copy(alpha = 0.90f),
        radius = radius * 0.085f,
        center = Offset(center.x, center.y + radius * 0.12f),
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.75f),
        radius = radius * 0.028f,
        center = Offset(center.x - radius * 0.02f, center.y + radius * 0.09f),
    )
}

/** Tintable motif for existing Icon call sites (nav, mission rows, settings). */
val EmberlandsSigilVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "EmberlandsSigil",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(
            pathData = PathParser()
                .parsePathString(
                    "M12,1.4 L19,7.8 L16.4,20 L12,22.6 L7.6,20 L5,7.8 Z",
                )
                .toNodes(),
            fill = SolidColor(Color.Black),
        )
        addPath(
            pathData = PathParser()
                .parsePathString(
                    "M12,5.2 C14.3,8.2 13.7,12.2 12,16.8 C10.3,12.2 9.7,8.2 12,5.2 Z",
                )
                .toNodes(),
            fill = SolidColor(Color.Black),
        )
        addPath(
            pathData = PathParser()
                .parsePathString("M12,14.2 m-1.1,0 a1.1,1.1 0,1,0 2.2,0 a1.1,1.1 0,1,0 -2.2,0")
                .toNodes(),
            fill = SolidColor(Color.Black),
        )
    }.build()
}
