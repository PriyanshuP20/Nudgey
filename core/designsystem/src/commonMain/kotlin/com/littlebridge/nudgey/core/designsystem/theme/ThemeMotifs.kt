package com.littlebridge.nudgey.core.designsystem.theme

// theme-allow: the neutral motif is a fixed light/dark charcoal glyph built
// outside composition; it deliberately does not read a theme token.

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Chooses an identity-appropriate motif at the call site. Forest keeps its
 * growth glyphs, Ocean uses water glyphs, Fire uses a flame, and the neutral
 * themes use a plain target ring so no identity leaks into Simple Light or
 * Plain Dark. The signature stays forest/ocean-only so Fire needs no call-site
 * changes.
 */
@Composable
fun themeMotif(
    forest: ImageVector,
    ocean: ImageVector,
): ImageVector = when {
    nudgeyTheme().id.isFire -> FireMotif
    nudgeyTheme().id.isOcean -> ocean
    nudgeyTheme().id.isNeutral ->
        if (nudgeyTheme().isDark) PlainDarkMotif else SimpleLightMotif
    else -> forest
}

private val FireMotif: ImageVector by lazy { Icons.Outlined.LocalFireDepartment }

private val SimpleLightMotif: ImageVector by lazy { neutralMotif(Color(0xFF3F3F46)) }

private val PlainDarkMotif: ImageVector by lazy { neutralMotif(Color(0xFFE4E4E7)) }

private fun neutralMotif(ink: Color): ImageVector =
    ImageVector.Builder(
        name = "NeutralMotif",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        addPath(
            pathData = PathParser()
                .parsePathString("M12,4a8,8 0 1,0 0,16a8,8 0 1,0 0,-16")
                .toNodes(),
            stroke = SolidColor(ink),
            strokeLineWidth = 2f,
        )
        addPath(
            pathData = PathParser()
                .parsePathString("M12,9a3,3 0 1,0 0,6a3,3 0 1,0 0,-6")
                .toNodes(),
            fill = SolidColor(ink),
        )
    }.build()
