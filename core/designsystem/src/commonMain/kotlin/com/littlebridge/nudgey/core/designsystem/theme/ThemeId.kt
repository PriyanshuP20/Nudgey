package com.littlebridge.nudgey.core.designsystem.theme

/**
 * The concrete visual identity. Each id maps to one [NudgeyThemeBundle].
 * Adding a theme = adding an id + a bundle (D-08).
 */
enum class ThemeId {
    FOREST,
    FIRE,
    OCEAN,
    LIGHT,
    DARK_PLAIN;

    /** Ocean is the deep-water identity: artwork, copy, motifs, feature accents. */
    val isOcean: Boolean get() = this == OCEAN

    /** Light and Dark are the neutral, non-identity themes. */
    val isNeutral: Boolean get() = this == LIGHT || this == DARK_PLAIN

    /** Forest is the shipped growth identity; motion layers key off this. */
    val isForest: Boolean get() = this == FOREST

    /** Ember/Fire is the dark volcanic identity; Fire layers key off this. */
    val isFire: Boolean get() = this == FIRE
}

/**
 * The user-selectable choice ("System follow" included). Persisted as
 * [name] through [ThemeStore]; legacy v1 values (`LIGHT` / `DARK` /
 * `SYSTEM`) migrate through [fromStored] (D-03). The retired Ocean Light
 * and Charcoal choices fold into Ocean and Dark respectively.
 */
enum class ThemeChoice {
    SYSTEM,
    FOREST,
    FIRE,
    OCEAN,
    LIGHT,
    DARK_PLAIN;

    fun resolve(systemDark: Boolean): ThemeId = when (this) {
        SYSTEM -> if (systemDark) ThemeId.DARK_PLAIN else ThemeId.LIGHT
        FOREST -> ThemeId.FOREST
        FIRE -> ThemeId.FIRE
        OCEAN -> ThemeId.OCEAN
        LIGHT -> ThemeId.LIGHT
        DARK_PLAIN -> ThemeId.DARK_PLAIN
    }

    companion object {
        /**
         * Fresh installs and unknown values resolve to FOREST — the app's
         * shipped identity (the old v1 default of LIGHT was accidental).
         */
        fun fromStored(raw: String?): ThemeChoice = when (raw) {
            "WHITE", "OCEAN_LIGHT" -> OCEAN // retired Ocean Light folds into Ocean
            "LIGHT" -> LIGHT        // v1 and current neutral light
            "DARK" -> DARK_PLAIN    // retired Charcoal folds into the neutral Dark
            "DARK_PLAIN" -> DARK_PLAIN
            "SYSTEM" -> SYSTEM
            "FOREST" -> FOREST
            "FIRE", "EMBER" -> FIRE
            "OCEAN" -> OCEAN
            else -> FOREST
        }
    }
}
