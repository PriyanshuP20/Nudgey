package com.littlebridge.nudgey.core.designsystem.theme

/**
 * The concrete visual identity. Each id maps to one [NudgeyThemeBundle].
 * Adding a theme = adding an id + a bundle (D-08).
 */
enum class ThemeId {
    FOREST,
    OCEAN,
    WHITE,
    DARK;

    /**
     * Ocean and Ocean Light (WHITE) share one identity: artwork, copy, motifs,
     * and feature accents. Brightness still comes from the bundle's isDark.
     */
    val isOcean: Boolean get() = this == OCEAN || this == WHITE
}

/**
 * The user-selectable choice ("System follow" included). Persisted as
 * [name] through [ThemeStore]; legacy v1 values (`LIGHT` / `DARK` /
 * `SYSTEM`) migrate through [fromStored] (D-03).
 */
enum class ThemeChoice {
    SYSTEM,
    FOREST,
    OCEAN,
    WHITE,
    DARK;

    fun resolve(systemDark: Boolean): ThemeId = when (this) {
        SYSTEM -> if (systemDark) ThemeId.DARK else ThemeId.WHITE
        FOREST -> ThemeId.FOREST
        OCEAN -> ThemeId.OCEAN
        WHITE -> ThemeId.WHITE
        DARK -> ThemeId.DARK
    }

    companion object {
        /**
         * Fresh installs and unknown values resolve to FOREST — the app's
         * shipped identity (the old v1 default of LIGHT was accidental).
         */
        fun fromStored(raw: String?): ThemeChoice = when (raw) {
            "LIGHT" -> WHITE   // v1 schema: LIGHT meant the neutral light scheme
            "DARK" -> DARK     // v1 schema: DARK meant the dark scheme
            "SYSTEM" -> SYSTEM
            "FOREST" -> FOREST
            "OCEAN" -> OCEAN
            "WHITE" -> WHITE
            else -> FOREST
        }
    }
}
