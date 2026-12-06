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
    val copy: NudgeyThemeCopy = FOREST_COPY,
)

object NudgeyThemeBundles {

    /** The shipped identity: today's forest dark scheme, byte-identical. */
    val FOREST = NudgeyThemeBundle(
        id = ThemeId.FOREST,
        isDark = true,
        material = DarkColorScheme,
        palette = FOREST_PALETTE,
    )

    /** Ember: the dark volcanic identity with molten-orange and amber light. */
    val FIRE = NudgeyThemeBundle(
        id = ThemeId.FIRE,
        isDark = true,
        material = FireColorScheme,
        palette = FIRE_PALETTE,
        copy = FIRE_COPY,
    )

    /** Deep-water identity with aqua light, coral warmth, and sand accents. */
    val OCEAN = NudgeyThemeBundle(
        id = ThemeId.OCEAN,
        isDark = true,
        material = OceanColorScheme,
        palette = OCEAN_PALETTE,
        copy = OCEAN_COPY,
    )

    /** Ocean Light: the bright half of the Ocean identity. */
    val OCEAN_LIGHT = NudgeyThemeBundle(
        id = ThemeId.OCEAN_LIGHT,
        isDark = false,
        material = OceanLightColorScheme,
        palette = OCEAN_LIGHT_PALETTE,
        copy = OCEAN_COPY,
    )

    /** Plain neutral light: no forest or ocean identity. */
    val LIGHT = NudgeyThemeBundle(
        id = ThemeId.LIGHT,
        isDark = false,
        material = NeutralLightColorScheme,
        palette = LIGHT_PALETTE,
        copy = NEUTRAL_COPY,
    )

    /** Charcoal with a lime accent; the older dark identity. */
    val DARK = NudgeyThemeBundle(
        id = ThemeId.DARK,
        isDark = true,
        material = NeutralDarkColorScheme,
        palette = DARK_PALETTE,
        copy = NEUTRAL_COPY,
    )

    /** Plain Dark: the neutral dark half of the simple themes. */
    val DARK_PLAIN = NudgeyThemeBundle(
        id = ThemeId.DARK_PLAIN,
        isDark = true,
        material = PlainDarkColorScheme,
        palette = DARK_PLAIN_PALETTE,
        copy = NEUTRAL_COPY,
    )

    fun of(id: ThemeId): NudgeyThemeBundle = when (id) {
        ThemeId.FOREST -> FOREST
        ThemeId.FIRE -> FIRE
        ThemeId.OCEAN -> OCEAN
        ThemeId.OCEAN_LIGHT -> OCEAN_LIGHT
        ThemeId.LIGHT -> LIGHT
        ThemeId.DARK -> DARK
        ThemeId.DARK_PLAIN -> DARK_PLAIN
    }
}
