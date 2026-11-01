package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.material3.ColorScheme

/**
 * One theme = one immutable bundle: Material surface semantics + the extended
 * semantic palette. Asset slots join the bundle in P2/P3 (task_10 D-02).
 *
 * Bundles are static singletons — switching themes only rebinds the
 * composition local; no allocation or recomposition work per frame.
 */
@Immutable
data class NudgeyThemeBundle(
    val id: ThemeId,
    val isDark: Boolean,
    val material: ColorScheme,
    val palette: NudgeyPalette,
)

object NudgeyThemeBundles {

    /** The shipped identity: today's forest dark scheme, byte-identical. */
    val FOREST = NudgeyThemeBundle(
        id = ThemeId.FOREST,
        isDark = true,
        material = DarkColorScheme,
        palette = FOREST_PALETTE,
    )

    /** Neutral light surfaces ("Basic White"). */
    val WHITE = NudgeyThemeBundle(
        id = ThemeId.WHITE,
        isDark = false,
        material = LightColorScheme,
        palette = WHITE_PALETTE,
    )

    /** Neutral charcoal surfaces ("Basic Dark"). */
    val DARK = NudgeyThemeBundle(
        id = ThemeId.DARK,
        isDark = true,
        material = NeutralDarkColorScheme,
        palette = DARK_PALETTE,
    )

    fun of(id: ThemeId): NudgeyThemeBundle = when (id) {
        ThemeId.FOREST -> FOREST
        ThemeId.WHITE -> WHITE
        ThemeId.DARK -> DARK
    }
}
