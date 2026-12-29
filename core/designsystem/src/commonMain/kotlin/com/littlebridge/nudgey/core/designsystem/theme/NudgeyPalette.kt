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

    // --- Identity extensions (defaulted so existing themes are unchanged) ---
    /** Success state color. Defaults to the accent for the shipped themes. */
    val success: Color = accent,
    /**
     * Stops for primary-action fills. Existing themes stay a one-stop gradient
     * equal to their solid accent; Ember runs accent → accentSecondary.
     */
    val actionGradient: List<Color> = listOf(accent, accent),
    /** Non-text control boundary; Fire raises this to meet 3:1. */
    val controlBorder: Color = glassBorderTop,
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
    success = GrowthGreen,

    textHigh = Color.White.copy(alpha = 0.82f),
    textMid = Color.White.copy(alpha = 0.70f),
    textLow = Color.White.copy(alpha = 0.58f),
    textFaint = Color.White.copy(alpha = 0.55f),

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
// OCEAN LIGHT — the bright half of the Ocean identity. Pale aqua surfaces,
// deep-teal accent ink, ocean-blue and sand highlights, coral danger.
// ---------------------------------------------------------------------------

val OCEAN_LIGHT_PALETTE = NudgeyPalette(
    accent = Color(0xFF0B7F77),
    accentInk = Color(0xFF066B64),
    onAccent = Color.White,
    accentGlow = Color(0xFF2FC9BD),
    danger = Color(0xFFC7382E),
    onDanger = Color.White,
    accentSecondary = Color(0xFF1F6FB2),
    accentTertiary = Color(0xFFB9822F),

    textHigh = Color(0xFF062A33).copy(alpha = 0.92f),
    textMid = Color(0xFF062A33).copy(alpha = 0.72f),
    textLow = Color(0xFF062A33).copy(alpha = 0.66f),
    textFaint = Color(0xFF062A33).copy(alpha = 0.66f),

    glassTintTop = Color(0xF2FFFFFF),
    glassTintBottom = Color(0xEEF2FBFC),
    glassBorderTop = Color(0xFF062A33).copy(alpha = 0.20f),
    glassBorderBottom = Color(0xFF062A33).copy(alpha = 0.06f),
    glassSheen = Color.White.copy(alpha = 0.42f),
    glassOverlaySolid = Color(0xF7FFFFFF),

    screenOverlayTop = Color(0x8AFFFFFF),
    screenOverlayMid = Color(0xB3F2FBFC),
    screenOverlayBottom = Color(0xE6E7F6F8),

    nav = NavPillTokens(
        barTop = Color(0xD9FDFFFE),
        barBottom = Color(0xEEF3F9FA),
        barMid = Color(0xE3F8FCFD),
        borderTop = Color(0x33062A33),
        borderBottom = Color(0x14062A33),
        glassHighlight = Color(0x55FFFFFF),
        glassTint = Color(0x1A0B7F77),
        activeIcon = Color(0xFF064F4A),
        activeLabel = Color(0xFF064F4A),
        activeBorder = Color(0xFF0B7F77),
        activeFillTop = Color(0xF0C9F7F1),
        activeFillBottom = Color(0xF5A9EEE7),
        inactiveIcon = Color(0xFF4E6B70),
        inactiveLabel = Color(0xFF3A5559),
        badge = Color(0xFFC7382E),
        glow = Color(0xFF2FC9BD),
    ),

    backdropGradient = listOf(Color(0xFFF4FCFD), Color(0xFFEAF8FA), Color(0xFFDFF3F6)),
)

// ---------------------------------------------------------------------------
// LIGHT — plain neutral surfaces. Charcoal accent, grayscale glass, no
// green/blue identity tint. Intentionally the quietest theme.
// ---------------------------------------------------------------------------

val LIGHT_PALETTE = NudgeyPalette(
    accent = Color(0xFF18181B),
    accentInk = Color(0xFF3F3F46),
    onAccent = Color.White,
    accentGlow = Color(0xFF71717A),
    danger = Color(0xFFB91C1C),
    onDanger = Color.White,
    accentSecondary = Color(0xFF52525B),
    accentTertiary = Color(0xFF71717A),

    textHigh = Color(0xFF18181B).copy(alpha = 0.92f),
    textMid = Color(0xFF18181B).copy(alpha = 0.72f),
    textLow = Color(0xFF18181B).copy(alpha = 0.62f),
    textFaint = Color(0xFF18181B).copy(alpha = 0.62f),

    glassTintTop = Color(0xF2FFFFFF),
    glassTintBottom = Color(0xEEF7F7F8),
    glassBorderTop = Color(0xFF18181B).copy(alpha = 0.18f),
    glassBorderBottom = Color(0xFF18181B).copy(alpha = 0.05f),
    glassSheen = Color.White.copy(alpha = 0.42f),
    glassOverlaySolid = Color(0xF7FFFFFF),

    screenOverlayTop = Color(0x8AFFFFFF),
    screenOverlayMid = Color(0xB3F7F7F8),
    screenOverlayBottom = Color(0xE6EFEFF1),

    nav = NavPillTokens(
        barTop = Color(0xD9FFFFFF),
        barBottom = Color(0xEEF4F4F5),
        barMid = Color(0xE3FAFAFA),
        borderTop = Color(0x3318181B),
        borderBottom = Color(0x1418181B),
        glassHighlight = Color(0x55FFFFFF),
        glassTint = Color(0x1A18181B),
        activeIcon = Color.White,
        activeLabel = Color.White,
        activeBorder = Color(0xFFD4D4D8),
        activeFillTop = Color(0xF027272A),
        activeFillBottom = Color(0xF018181B),
        inactiveIcon = Color(0xFF52525B),
        inactiveLabel = Color(0xFF3F3F46),
        badge = Color(0xFFB91C1C),
        glow = Color(0xFFA1A1AA),
    ),

    backdropGradient = listOf(Color(0xFFFAFAFA), Color(0xFFF4F4F5), Color(0xFFEFEFF1)),
)

// ---------------------------------------------------------------------------
// DARK PLAIN — the neutral dark counterpart to Simple Light. Charcoal
// surfaces, light-gray accent, no green/blue identity tint.
// ---------------------------------------------------------------------------

val DARK_PLAIN_PALETTE = NudgeyPalette(
    accent = Color(0xFFE4E4E7),
    accentInk = Color(0xFFD4D4D8),
    onAccent = Color(0xFF18181B),
    accentGlow = Color(0xFF71717A),
    danger = Color(0xFFF87171),
    onDanger = Color(0xFF1A0A08),
    accentSecondary = Color(0xFFA1A1AA),
    accentTertiary = Color(0xFF71717A),

    textHigh = Color(0xFFFAFAFA).copy(alpha = 0.92f),
    textMid = Color(0xFFFAFAFA).copy(alpha = 0.72f),
    textLow = Color(0xFFFAFAFA).copy(alpha = 0.60f),
    textFaint = Color(0xFFFAFAFA).copy(alpha = 0.55f),

    glassTintTop = Color(0xF218181B),
    glassTintBottom = Color(0xF3111113),
    glassBorderTop = Color.White.copy(alpha = 0.14f),
    glassBorderBottom = Color.White.copy(alpha = 0.04f),
    glassSheen = Color.White.copy(alpha = 0.06f),
    glassOverlaySolid = Color(0xF3161618),

    screenOverlayTop = Color(0x8A0B0C0B),
    screenOverlayMid = Color(0xB30B0C0B),
    screenOverlayBottom = Color(0xE60A0B0A),

    nav = NavPillTokens(
        barTop = Color(0xD918181B),
        barBottom = Color(0xEE111113),
        barMid = Color(0xE3161618),
        borderTop = Color(0x24FFFFFF),
        borderBottom = Color(0x0DFFFFFF),
        glassHighlight = Color(0x55FFFFFF),
        glassTint = Color(0x1AFFFFFF),
        activeIcon = Color(0xFF18181B),
        activeLabel = Color(0xFF18181B),
        activeBorder = Color(0xFF52525B),
        activeFillTop = Color(0xF0E4E4E7),
        activeFillBottom = Color(0xF5C9C9CF),
        inactiveIcon = Color(0xFFA1A1AA),
        inactiveLabel = Color(0xFFD4D4D8),
        badge = Color(0xFFEF4444),
        glow = Color(0xFFA1A1AA),
    ),

    backdropGradient = listOf(Color(0xFF111113), Color(0xFF0B0C0B), Color(0xFF09090B)),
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
    success = GrowthGreen,

    textHigh = Color(0xFFF2F3F2).copy(alpha = 0.90f),
    textMid = Color(0xFFF2F3F2).copy(alpha = 0.70f),
    textLow = Color(0xFFF2F3F2).copy(alpha = 0.55f),
    textFaint = Color(0xFFF2F3F2).copy(alpha = 0.55f),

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
    textFaint = Color(0xFFEAFDF9).copy(alpha = 0.55f),

    glassTintTop = Color(0xF2062A3A),
    glassTintBottom = Color(0xF3031C2A),
    glassBorderTop = Color.White.copy(alpha = 0.20f),
    glassBorderBottom = Color.White.copy(alpha = 0.05f),
    glassSheen = Color.White.copy(alpha = 0.10f),
    glassOverlaySolid = Color(0xF3041F2E),

    screenOverlayTop = Color(0x5C02121F),
    screenOverlayMid = Color(0x8C041B2D),
    screenOverlayBottom = Color(0xC8021420),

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

    backdropGradient = listOf(Color(0xFF02121F), Color(0xFF063A4F), Color(0xFF0A5A6E)),
)

// ---------------------------------------------------------------------------
// FIRE (Ember) — deep volcanic darkness with molten-orange to amber light.
// Dark-only identity. Deep ember is reserved for containers and gradient
// stops; the readable danger token carries error text.
// ---------------------------------------------------------------------------

val FIRE_PALETTE = NudgeyPalette(
    accent = EmberAccent,
    accentInk = EmberGold,
    onAccent = Color(0xFF1C0B04),
    accentGlow = Color(0xFFFF8A4C),
    danger = EmberDanger,
    onDanger = Color(0xFF1C0B04),
    accentSecondary = EmberAccentSecondary,
    accentTertiary = EmberGold,
    success = EmberSuccess,

    textHigh = EmberTextHigh,
    textMid = EmberTextMid,
    textLow = Color(0xFFA99182),
    textFaint = Color(0xFF957D6F),

    glassTintTop = Color(0xF22B1914),
    glassTintBottom = Color(0xEE1A0F0C),
    glassBorderTop = Color(0x33FFD9B8),
    glassBorderBottom = Color(0x12FF7138),
    glassSheen = Color(0x12FFE3C4),
    glassOverlaySolid = Color(0xF21A0F0C),

    screenOverlayTop = Color(0x8A140D0B),
    screenOverlayMid = Color(0xB31C100C),
    screenOverlayBottom = Color(0xE6120A08),

    nav = NavPillTokens(
        barTop = Color(0xD92A1712),
        barBottom = Color(0xEE160C09),
        barMid = Color(0xE320120E),
        borderTop = Color(0xCCFFD9B8),
        borderBottom = Color(0xCCFF7138),
        glassHighlight = Color(0x55FFE0B8),
        glassTint = Color(0x33FF7138),
        activeIcon = Color(0xFFFFD18A),
        activeLabel = Color(0xFFFFE9C9),
        activeBorder = Color(0xFFFF7138),
        activeFillTop = Color(0xF0421C10),
        activeFillBottom = Color(0xF52A1008),
        inactiveIcon = Color(0xFFA98F80),
        inactiveLabel = Color(0xFFC9B3A3),
        badge = Color(0xFFFFAA52),
        glow = Color(0xFFFF7138),
    ),

    backdropGradient = listOf(Color(0xFF140D0B), Color(0xFF1B0F0B), Color(0xFF2A150E)),
    actionGradient = listOf(EmberAccent, EmberAccentSecondary),
    controlBorder = EmberControlBorder,
)
