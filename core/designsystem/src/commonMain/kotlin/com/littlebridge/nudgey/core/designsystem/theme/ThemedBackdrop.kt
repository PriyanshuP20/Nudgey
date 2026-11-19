package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter

/**
 * Screen backdrops that are artwork today (forest) but need a themed treatment.
 * Features keep their own drawable and hand it to [themedBackdrop], which
 * returns artwork for Forest, the deep-water scene for Ocean, and the palette
 * gradient for Ocean Light/Dark. Ocean Light intentionally keeps a bright
 * gradient instead of the dark deep-water plate so it stays a light theme
 * (task_10 D-06 Tier A; KMP resources have no `-night` qualifier).
 */
enum class BackdropSlot {
    LOGIN,
    HOME,
    FOCUS,
    PROGRESS,
    MISSIONS,
    SETTINGS,
    SPLASH,
}

sealed interface ThemedBackdrop {
    data class Artwork(val painter: Painter) : ThemedBackdrop
    data class Gradient(val colors: List<Color>) : ThemedBackdrop
}

@Composable
fun themedBackdrop(slot: BackdropSlot, artwork: Painter): ThemedBackdrop {
    val theme = nudgeyTheme()
    return when (theme.id) {
        ThemeId.FOREST -> ThemedBackdrop.Artwork(artwork)
        ThemeId.OCEAN -> ThemedBackdrop.Artwork(rememberOceanBackdrop(slot))
        ThemeId.WHITE, ThemeId.DARK -> ThemedBackdrop.Gradient(theme.palette.backdropGradient)
    }
}
