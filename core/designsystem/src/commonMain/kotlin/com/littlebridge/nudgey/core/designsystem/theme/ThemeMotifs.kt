package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Picks an identity-appropriate motif at the call site. Forest keeps its
 * growth glyphs; Ocean and Ocean Light use their water glyphs.
 */
@Composable
fun themeMotif(forest: ImageVector, ocean: ImageVector): ImageVector =
    if (nudgeyTheme().id.isOcean) ocean else forest
