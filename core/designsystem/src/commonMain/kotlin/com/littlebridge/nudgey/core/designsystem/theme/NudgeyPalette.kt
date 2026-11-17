package com.littlebridge.nudgey.core.designsystem.theme

// theme-allow: the theme engine owns the raw palette values by design.

import androidx.compose.ui.graphics.Color

/**
 * Extended semantic tokens that Material 3 cannot express: glass chemistry,
 * the text alpha ramp, screen overlays, nav-pill colors, accent inks.
 *
 * Every feature screen consumes these through `nudgeyTheme().palette` — no
 * feature imports raw hexes anymore (task_10 D-01/D-10).
 */
data class NudgeyPalette(
    // --- Accents & inks -----------------------------------------------------
    val accent: Color,
    /** Accent variant for small text/icons on light surfaces (contrast-safe). */
    val accentInk: Color,
    /** Content color written on top of accent fills. */
    val onAccent: Color,
    /** Glow color for focal halos, bullet glows, underlines. */
    val accentGlow: Color,
    val danger: Color,
    val onDanger: Color,
    /** Secondary accent used by gradients, rings and progress fills. */
    val accentSecondary: Color = accent,
    /** Contrast accent used for arc ends and warm highlights. */
    val accentTertiary: Color = danger,

    // --- Text ramp (replaces Color.White.copy(alpha = …) usages) -----------
    val textHigh: Color,
    val textMid: Color,
    val textLow: Color,
    val textFaint: Color,

    // --- Glass chemistry (nudgeyStaticGlass, dialogs, nav, loaders) ---------
    val glassTintTop: Color,
    val glassTintBottom: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    /** Sheen wash drawn from the top-left corner (alpha baked in). */
    val glassSheen: Color,
    /** Solid backdrop for dialogs/sheets (no backdrop sampling available). */
    val glassOverlaySolid: Color,

    // --- Screen chrome -------------------------------------------------------
    /** Vertical overlay ramps painted above full-bleed artwork. */
    val screenOverlayTop: Color,
    val screenOverlayMid: Color,
    val screenOverlayBottom: Color,

    // --- Floating bottom navigation -----------------------------------------
    val nav: NavPillTokens,

    /** Painted backdrop when a screen has no per-theme image (Tier A). */
    val backdropGradient: List<Color>,
)

/** Token set for the floating liquid-glass bottom navigation bar. */
data class NavPillTokens(
    val barTop: Color,
    val barBottom: Color,
    val barMid: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val glassHighlight: Color,
    val glassTint: Color,
    val activeIcon: Color,
    val activeLabel: Color,
    val activeBorder: Color,
    val activeFillTop: Color,
    val activeFillBottom: Color,
    val inactiveIcon: Color,
    val inactiveLabel: Color,
    val badge: Color,
    val glow: Color,
)

// ---------------------------------------------------------------------------
// FOREST — the shipped identity. Values are byte-identical to the hexes that
// were hardcoded across the app before the theme system (task_11 byte-identity
// rule; see architecture.md §7 for the provenance table).
// ---------------------------------------------------------------------------

val FOREST_PALETTE = NudgeyPalette(
    accent = ElectricLime,
    accentInk = ElectricLime,
    onAccent = ForestNight,
    accentGlow = ElectricLime,
    danger = SoftCoral,
    onDanger = ForestNight,
    accentSecondary = GrowthGreen,
    accentTertiary = NudgeyEmerald,

    textHigh = Color.White.copy(alpha = 0.82f),
    textMid = Color.White.copy(alpha = 0.70f),
    textLow = Color.White.copy(alpha = 0.58f),
    textFaint = Color.White.copy(alpha = 0.45f),

    glassTintTop = Color(0xF20A2419),
    glassTintBottom = Color(0xF2051A12),
    glassBorderTop = Color.White.copy(alpha = 0.22f),
    glassBorderBottom = Color.White.copy(alpha = 0.05f),
    glassSheen = Color.White.copy(alpha = 0.08f),
    glassOverlaySolid = Color(0xF2091D16),

    screenOverlayTop = Color(0x8A04150F),
    screenOverlayMid = Color(0xB304150F),
    screenOverlayBottom = Color(0xE605130E),

    nav = NavPillTokens(
        barTop = Color(0xD90C271D),
        barBottom = Color(0xEE071A16),
        barMid = Color(0xE30A211A),
        borderTop = Color(0xCCD8FFE1),
        borderBottom = Color(0xCC2BC46A),
        glassHighlight = Color(0x55D8FFE1),
        glassTint = Color(0x3323C46A),
        activeIcon = Color(0xFFB8FF65),
        activeLabel = Color(0xFFD7FF72),
        activeBorder = Color(0xFF9AF052),
        activeFillTop = Color(0xF02F7A44),
        activeFillBottom = Color(0xF5185A32),
        inactiveIcon = Color(0xFF9CAC9F),
        inactiveLabel = Color(0xFFB9C9BF),
        badge = Color(0xFFFF4055),
        glow = Color(0xFFA3F75A),
    ),

    backdropGradient = listOf(Color(0xFF04150F), Color(0xFF071A16), Color(0xFF05130E)),
)

// ---------------------------------------------------------------------------
// WHITE — neutral light (Tier A starting values; contrast tuned in P4).
// ---------------------------------------------------------------------------

val WHITE_PALETTE = NudgeyPalette(
    accent = ElectricLime,
    accentInk = Color(0xFF5FA824),
    onAccent = Color(0xFF071A16),
    accentGlow = ElectricLime,
    danger = Color(0xFFE5484D),
    onDanger = Color.White,
    accentSecondary = GrowthGreen,
    accentTertiary = NudgeyEmerald,

    textHigh = Ink.copy(alpha = 0.92f),
    textMid = Ink.copy(alpha = 0.72f),
    textLow = Ink.copy(alpha = 0.58f),
    textFaint = Ink.copy(alpha = 0.42f),

    glassTintTop = Color(0xF2FFFFFF),
    glassTintBottom = Color(0xEEF6FBF5),
    glassBorderTop = Ink.copy(alpha = 0.18f),
    glassBorderBottom = Ink.copy(alpha = 0.05f),
    glassSheen = Ink.copy(alpha = 0.05f),
    glassOverlaySolid = Color(0xF7FFFFFF),

    screenOverlayTop = Color(0x8AFFFFFF),
    screenOverlayMid = Color(0xB3F7FAF6),
    screenOverlayBottom = Color(0xE6F8FAF6),

    nav = NavPillTokens(
        barTop = Color(0xD9FDFFFC),
        barBottom = Color(0xEEF4F8F2),
        barMid = Color(0xE3F8FBF7),
        borderTop = Color(0x330B1220),
        borderBottom = Color(0x140B1220),
        glassHighlight = Color(0x33FFFFFF),
        glassTint = Color(0x1417A34A),
        activeIcon = ForestNight,
        activeLabel = ForestNight,
        activeBorder = Color(0xFF7CD93C),
        activeFillTop = Color(0xF0B8FA6F),
        activeFillBottom = Color(0xF593EC44),
        inactiveIcon = Color(0xFF5B6B60),
        inactiveLabel = Color(0xFF46554B),
        badge = Color(0xFFE5484D),
        glow = Color(0xFFA3F75A),
    ),

    backdropGradient = listOf(Color(0xFFF8FAF6), Color(0xFFFFFFFF), Color(0xFFEFF5EF)),
)

// ---------------------------------------------------------------------------
// DARK — neutral charcoal (deliberately not green), lime accent.
// ---------------------------------------------------------------------------

val DARK_PALETTE = NudgeyPalette(
    accent = ElectricLime,
    accentInk = ElectricLime,
    onAccent = Color(0xFF0E0F0E),
    accentGlow = ElectricLime,
    danger = SoftCoral,
    onDanger = Color(0xFF0E0F0E),
    accentSecondary = GrowthGreen,
    accentTertiary = NudgeyEmerald,

    textHigh = Color(0xFFF2F3F2).copy(alpha = 0.90f),
    textMid = Color(0xFFF2F3F2).copy(alpha = 0.70f),
    textLow = Color(0xFFF2F3F2).copy(alpha = 0.55f),
    textFaint = Color(0xFFF2F3F2).copy(alpha = 0.40f),

    glassTintTop = Color(0xF31A1C1A),
    glassTintBottom = Color(0xEE141614),
    glassBorderTop = Color.White.copy(alpha = 0.14f),
    glassBorderBottom = Color.White.copy(alpha = 0.03f),
    glassSheen = Color.White.copy(alpha = 0.06f),
    glassOverlaySolid = Color(0xF3161816),

    screenOverlayTop = Color(0x8A0B0C0B),
    screenOverlayMid = Color(0xB30B0C0B),
    screenOverlayBottom = Color(0xE60A0B0A),

    nav = NavPillTokens(
        barTop = Color(0xD91C1E1C),
        barBottom = Color(0xEE121412),
        barMid = Color(0xE3161816),
        borderTop = Color(0x24FFFFFF),
        borderBottom = Color(0x0DFFFFFF),
        glassHighlight = Color(0x55FFFFFF),
        glassTint = Color(0x3317A34A),
        activeIcon = Color(0xFFB8FF65),
        activeLabel = Color(0xFFD7FF72),
        activeBorder = Color(0xFF9AF052),
        activeFillTop = Color(0xF02F7A44),
        activeFillBottom = Color(0xF5185A32),
        inactiveIcon = Color(0xFFA6AAA6),
        inactiveLabel = Color(0xFFB9BFB9),
        badge = Color(0xFFFF4055),
        glow = Color(0xFFA3F75A),
    ),

    backdropGradient = listOf(Color(0xFF101210), Color(0xFF0B0C0B), Color(0xFF0A0B0A)),
)

// ---------------------------------------------------------------------------
// OCEAN — deep-water identity with aqua light, coral warmth, and sand accents.
// ---------------------------------------------------------------------------

val OCEAN_PALETTE = NudgeyPalette(
    accent = Color(0xFF4FE3D0),
    accentInk = Color(0xFF8BFFF2),
    onAccent = Color(0xFF031A22),
    accentGlow = Color(0xFF2FE0D0),
    danger = Color(0xFFFF8A7A),
    onDanger = Color(0xFF1A0A08),
    accentSecondary = Color(0xFF8BFFF2),
    accentTertiary = Color(0xFFFF8A7A),

    textHigh = Color(0xFFEAFDF9).copy(alpha = 0.90f),
    textMid = Color(0xFFEAFDF9).copy(alpha = 0.72f),
    textLow = Color(0xFFEAFDF9).copy(alpha = 0.58f),
    textFaint = Color(0xFFEAFDF9).copy(alpha = 0.42f),

    glassTintTop = Color(0xF2062A3A),
    glassTintBottom = Color(0xF3031C2A),
    glassBorderTop = Color.White.copy(alpha = 0.20f),
    glassBorderBottom = Color.White.copy(alpha = 0.05f),
    glassSheen = Color.White.copy(alpha = 0.10f),
    glassOverlaySolid = Color(0xF3041F2E),

    screenOverlayTop = Color(0x8A02121F),
    screenOverlayMid = Color(0xB3021A28),
    screenOverlayBottom = Color(0xE6021420),

    nav = NavPillTokens(
        barTop = Color(0xD9062A3A),
        barBottom = Color(0xEE031C2A),
        barMid = Color(0xE3042433),
        borderTop = Color(0xCCB8FFF4),
        borderBottom = Color(0xCC1FC9B8),
        glassHighlight = Color(0x557DFFF0),
        glassTint = Color(0x3322C7B8),
        activeIcon = Color(0xFFA8FFF1),
        activeLabel = Color(0xFFD6FFFA),
        activeBorder = Color(0xFF4FE3D0),
        activeFillTop = Color(0xF0085A63),
        activeFillBottom = Color(0xF0043D48),
        inactiveIcon = Color(0xFF9AB7BE),
        inactiveLabel = Color(0xFFB9D2D7),
        badge = Color(0xFFFF7A6B),
        glow = Color(0xFF4FE3D0),
    ),

    backdropGradient = listOf(Color(0xFF02121F), Color(0xFF041B2D), Color(0xFF06283A)),
)
