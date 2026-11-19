package com.littlebridge.nudgey.core.designsystem.theme

// theme-allow: the Simple Light motif is a fixed neutral charcoal glyph built
// outside composition; it deliberately does not read a theme token.

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Chooses an identity-appropriate motif at the call site. Forest keeps its
 * growth glyphs, Ocean uses water glyphs, and Simple Light uses a neutral
 * target ring so neither identity leaks into the plain theme.
 */
@Composable
fun themeMotif(
    forest: ImageVector,
    ocean: ImageVector,
    neutral: ImageVector = SimpleLightMotif,
): ImageVector = when {
    nudgeyTheme().id.isOcean -> ocean
    nudgeyTheme().id == ThemeId.LIGHT -> neutral
    else -> forest
}

private val SimpleLightMotif: ImageVector by lazy {
    ImageVector.Builder(
        name = "SimpleLightMotif",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(
            pathData = PathParser()
                .parsePathString("M12,4a8,8 0 1,0 0,16a8,8 0 1,0 0,-16")
                .toNodes(),
            stroke = SolidColor(Color(0xFF3F3F46)),
            strokeLineWidth = 2f,
        )
        addPath(
            pathData = PathParser()
                .parsePathString("M12,9a3,3 0 1,0 0,6a3,3 0 1,0 0,-6")
                .toNodes(),
            fill = SolidColor(Color(0xFF3F3F46)),
        )
    }.build()
}
