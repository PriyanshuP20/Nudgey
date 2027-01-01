package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import com.littlebridge.nudgey.core.designsystem.resources.Res
import com.littlebridge.nudgey.core.designsystem.resources.forest_update_backdrop
import org.jetbrains.compose.resources.painterResource

/**
 * Screen backdrops that are artwork today (forest) but need a themed treatment.
 * [themedBackdrop] returns the single shared Forest artwork by default, the
 * deep-water scene for Ocean, and the palette gradient for Ocean Light, Simple
 * Light, Charcoal, and Plain Dark. The light themes keep a bright gradient
 * instead of the dark deep-water plate (task_10 D-06 Tier A; KMP resources have
 * no `-night` qualifier).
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
fun themedBackdrop(slot: BackdropSlot, artwork: Painter? = null): ThemedBackdrop {
    val theme = nudgeyTheme()
    return when (theme.id) {
        ThemeId.FOREST -> ThemedBackdrop.Artwork(
            artwork ?: painterResource(SharedForestArt.backdrop),
        )
        ThemeId.OCEAN -> ThemedBackdrop.Artwork(rememberOceanBackdrop(slot))
        ThemeId.FIRE,
        ThemeId.OCEAN_LIGHT,
        ThemeId.LIGHT,
        ThemeId.DARK,
        ThemeId.DARK_PLAIN,
        -> ThemedBackdrop.Gradient(theme.palette.backdropGradient)
    }
}
