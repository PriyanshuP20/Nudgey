package com.littlebridge.nudgey.core.designsystem.theme

/**
 * The concrete visual identity. Each id maps to one [NudgeyThemeBundle].
 * Adding a theme = adding an id + a bundle (D-08).
 */
enum class ThemeId {
    FOREST,
    FIRE,
    OCEAN,
    OCEAN_LIGHT,
    LIGHT,
    DARK,
    DARK_PLAIN;

    /**
     * Ocean and Ocean Light share one identity: artwork, copy, motifs, and
     * feature accents. Brightness still comes from the bundle's isDark.
     */
    val isOcean: Boolean get() = this == OCEAN || this == OCEAN_LIGHT

    /** Simple Light and Plain Dark are the neutral, non-identity themes. */
    val isNeutral: Boolean get() = this == LIGHT || this == DARK_PLAIN

    /** Forest is the shipped growth identity; motion layers key off this. */
    val isForest: Boolean get() = this == FOREST

    /** Ember/Fire is the dark volcanic identity; Fire layers key off this. */
    val isFire: Boolean get() = this == FIRE
}

/**
 * The user-selectable choice ("System follow" included). Persisted as
 * [name] through [ThemeStore]; legacy v1 values (`LIGHT` / `DARK` /
 * `SYSTEM`) migrate through [fromStored] (D-03).
 */
enum class ThemeChoice {
    SYSTEM,
    FOREST,
    FIRE,
    OCEAN,
    OCEAN_LIGHT,
    LIGHT,
    DARK,
    DARK_PLAIN;

    fun resolve(systemDark: Boolean): ThemeId = when (this) {
        SYSTEM -> if (systemDark) ThemeId.DARK_PLAIN else ThemeId.LIGHT
        FOREST -> ThemeId.FOREST
        FIRE -> ThemeId.FIRE
        OCEAN -> ThemeId.OCEAN
        OCEAN_LIGHT -> ThemeId.OCEAN_LIGHT
        LIGHT -> ThemeId.LIGHT
        DARK -> ThemeId.DARK
        DARK_PLAIN -> ThemeId.DARK_PLAIN
    }

    companion object {
        /**
         * Fresh installs and unknown values resolve to FOREST — the app's
         * shipped identity (the old v1 default of LIGHT was accidental).
         */
        fun fromStored(raw: String?): ThemeChoice = when (raw) {
            "WHITE" -> OCEAN_LIGHT // previous enum name for the Ocean light theme
            "OCEAN_LIGHT" -> OCEAN_LIGHT
            "LIGHT" -> LIGHT        // v1 and current neutral light
            "DARK" -> DARK          // charcoal/lime identity
            "DARK_PLAIN" -> DARK_PLAIN
            "SYSTEM" -> SYSTEM
            "FOREST" -> FOREST
            "FIRE" -> FIRE
            "EMBER" -> FIRE
            "OCEAN" -> OCEAN
            else -> FOREST
        }
    }
}
