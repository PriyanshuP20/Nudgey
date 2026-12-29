package com.littlebridge.nudgey.core.designsystem.theme

// theme-allow: the theme engine owns the Material color schemes by design.

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Nudgey brand palette
val NudgeyEmerald = Color(0xFF0F9D58)
val GrowthGreen = Color(0xFF22C55E)
val ElectricLime = Color(0xFFA3F75A)
val ForestNight = Color(0xFF071A16)
val DeepSurface = Color(0xFF102A22)
val WarmCanvas = Color(0xFFF8FAF6)
val PureSurface = Color(0xFFFFFFFF)
val Ink = Color(0xFF0B1220)
val Slate = Color(0xFF64748B)
val SoftMint = Color(0xFFD9FBE5)
val WarmAmber = Color(0xFFFFB84D)
val SoftCoral = Color(0xFFFF6B6B)

// Ember / Fire identity chrome. Raw values live here because the theme engine
// owns the palette by design.
val EmberBackground = Color(0xFF140D0B)
val EmberSurface = Color(0xFF21120F)
val EmberSurfaceElevated = Color(0xFF2B1914)
val EmberAccent = Color(0xFFFF7138)
val EmberAccentSecondary = Color(0xFFFFAA52)
val EmberGold = Color(0xFFFFD18A)
val EmberDeep = Color(0xFFB93824)
val EmberTextHigh = Color(0xFFFFF4EA)
val EmberTextMid = Color(0xFFBDA99D)
val EmberOutline = Color(0xFF493027)
val EmberControlBorder = Color(0xFF8A6A58)
val EmberSuccess = Color(0xFFA6D98C)
val EmberDanger = Color(0xFFFF8A72)

// Supporting neutrals
val MistSurface = Color(0xFFEDF3EE)
val MossText = Color(0xFF4B5B53)
val BorderMist = Color(0xFFDCE5DE)
val DarkHairline = Color(0xFF2B4639)
val CoralContainer = Color(0xFFFFE3E1)
val CoralInk = Color(0xFF5C1A1A)
val ForestContainer = Color(0xFF1B4A35)
val DarkCoralContainer = Color(0xFF5A2323)
val LimeContainer = Color(0xFF2C4A1C)
val MintContainer = Color(0xFF143A2A)

val OceanLightColorScheme = lightColorScheme(
    primary = Color(0xFF0B7F77),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC9F7F1),
    onPrimaryContainer = Color(0xFF043C38),
    secondary = Color(0xFF1F6FB2),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E9FF),
    onSecondaryContainer = Color(0xFF082A4A),
    tertiary = Color(0xFFB9822F),
    onTertiary = Color(0xFF2A1A00),
    tertiaryContainer = Color(0xFFFFEBC2),
    onTertiaryContainer = Color(0xFF3A2A06),
    background = Color(0xFFF4FCFD),
    onBackground = Color(0xFF062A33),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF062A33),
    surfaceVariant = Color(0xFFE2F3F5),
    onSurfaceVariant = Color(0xFF3E5B60),
    surfaceTint = Color(0xFF0B7F77),
    surfaceDim = Color(0xFFD7ECEF),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FDFE),
    surfaceContainer = Color(0xFFF2FAFB),
    surfaceContainerHigh = Color(0xFFECF7F8),
    surfaceContainerHighest = Color(0xFFE6F2F4),
    inverseSurface = Color(0xFF062A33),
    inverseOnSurface = Color(0xFFEAFDF9),
    inversePrimary = Color(0xFF4FE3D0),
    error = Color(0xFFC7382E),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF7AA0A5),
    outlineVariant = Color(0xFFCBE3E6),
    scrim = Color.Black,
)

val NeutralLightColorScheme = lightColorScheme(
    primary = Color(0xFF18181B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF52525B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF27272A),
    tertiary = Color(0xFF71717A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4E4E7),
    onTertiaryContainer = Color(0xFF18181B),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF18181B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18181B),
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFF52525B),
    surfaceTint = Color(0xFF18181B),
    surfaceDim = Color(0xFFE4E4E7),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF4F4F5),
    surfaceContainerHigh = Color(0xFFEEEEF0),
    surfaceContainerHighest = Color(0xFFE8E8EB),
    inverseSurface = Color(0xFF27272A),
    inverseOnSurface = Color(0xFFFAFAFA),
    inversePrimary = Color(0xFFD4D4D8),
    error = Color(0xFFB91C1C),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    outline = Color(0xFFA1A1AA),
    outlineVariant = Color(0xFFE4E4E7),
    scrim = Color.Black,
)

val PlainDarkColorScheme = darkColorScheme(
    primary = Color(0xFFE4E4E7),
    onPrimary = Color(0xFF18181B),
    primaryContainer = Color(0xFF3F3F46),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF18181B),
    secondaryContainer = Color(0xFF27272A),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFF71717A),
    onTertiary = Color(0xFFFAFAFA),
    tertiaryContainer = Color(0xFF27272A),
    onTertiaryContainer = Color(0xFFD4D4D8),
    background = Color(0xFF0B0C0B),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF18181B),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF27272A),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceTint = Color(0xFFE4E4E7),
    surfaceDim = Color(0xFF0B0C0B),
    surfaceBright = Color(0xFF27272A),
    surfaceContainerLowest = Color(0xFF09090B),
    surfaceContainerLow = Color(0xFF111113),
    surfaceContainer = Color(0xFF18181B),
    surfaceContainerHigh = Color(0xFF1F1F23),
    surfaceContainerHighest = Color(0xFF27272A),
    inverseSurface = Color(0xFFFAFAFA),
    inverseOnSurface = Color(0xFF18181B),
    inversePrimary = Color(0xFF52525B),
    error = Color(0xFFF87171),
    onError = Color(0xFF1A0A08),
    errorContainer = Color(0xFF5A2323),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF52525B),
    outlineVariant = Color(0xFF27272A),
    scrim = Color.Black,
)

val DarkColorScheme = darkColorScheme(
    primary = GrowthGreen,
    onPrimary = ForestNight,
    primaryContainer = ForestContainer,
    onPrimaryContainer = SoftMint,
    secondary = NudgeyEmerald,
    onSecondary = ForestNight,
    secondaryContainer = MintContainer,
    onSecondaryContainer = SoftMint,
    tertiary = ElectricLime,
    onTertiary = ForestNight,
    tertiaryContainer = LimeContainer,
    onTertiaryContainer = SoftMint,
    background = ForestNight,
    onBackground = WarmCanvas,
    surface = DeepSurface,
    onSurface = WarmCanvas,
    surfaceVariant = Color(0xFF17342B),
    onSurfaceVariant = Color(0xFFB8C8BE),
    surfaceTint = GrowthGreen,
    surfaceDim = ForestNight,
    surfaceBright = Color(0xFF1B3A31),
    surfaceContainerLowest = Color(0xFF06130F),
    surfaceContainerLow = Color(0xFF0C211B),
    surfaceContainer = DeepSurface,
    surfaceContainerHigh = Color(0xFF153329),
    surfaceContainerHighest = Color(0xFF1A3C30),
    inverseSurface = WarmCanvas,
    inverseOnSurface = Ink,
    inversePrimary = NudgeyEmerald,
    error = SoftCoral,
    onError = ForestNight,
    errorContainer = DarkCoralContainer,
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF3E5C4F),
    outlineVariant = DarkHairline,
    scrim = Color.Black,
)

/**
 * Neutral charcoal dark scheme for the "Dark" theme (no forest hue — it must
 * read as a different identity from Forest). Lime stays the accent family.
 * Introduced by task_10/task_11 (dynamic theming).
 */
val NeutralDarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = Color(0xFF0E0F0E),
    primaryContainer = Color(0xFF2C332C),
    onPrimaryContainer = Color(0xFFE8F0E6),
    secondary = Color(0xFF8FA091),
    onSecondary = Color(0xFF0E0F0E),
    secondaryContainer = Color(0xFF222622),
    onSecondaryContainer = Color(0xFFDDE4DC),
    tertiary = ElectricLime,
    onTertiary = Color(0xFF0E0F0E),
    tertiaryContainer = LimeContainer,
    onTertiaryContainer = Color(0xFFDDF5C9),
    background = Color(0xFF0B0C0B),
    onBackground = Color(0xFFF2F3F2),
    surface = Color(0xFF141614),
    onSurface = Color(0xFFF2F3F2),
    surfaceVariant = Color(0xFF1E201E),
    onSurfaceVariant = Color(0xFFB7BCB6),
    surfaceTint = ElectricLime,
    surfaceDim = Color(0xFF0B0C0B),
    surfaceBright = Color(0xFF262926),
    surfaceContainerLowest = Color(0xFF080908),
    surfaceContainerLow = Color(0xFF101210),
    surfaceContainer = Color(0xFF141614),
    surfaceContainerHigh = Color(0xFF1A1C1A),
    surfaceContainerHighest = Color(0xFF202320),
    inverseSurface = Color(0xFFF2F3F2),
    inverseOnSurface = Color(0xFF141614),
    inversePrimary = Color(0xFF5FA824),
    error = SoftCoral,
    onError = Color(0xFF0E0F0E),
    errorContainer = DarkCoralContainer,
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF3A3F3A),
    outlineVariant = Color(0xFF262926),
    scrim = Color.Black,
)

/**
 * Deep-ocean scheme for the "Ocean" identity. Aqua is the primary light,
 * sand and coral supply warmth without falling back to the forest palette.
 */
val OceanColorScheme = darkColorScheme(
    primary = Color(0xFF4FE3D0),
    onPrimary = Color(0xFF031A22),
    primaryContainer = Color(0xFF083E4A),
    onPrimaryContainer = Color(0xFFC9FFF7),
    secondary = Color(0xFFF4D58D),
    onSecondary = Color(0xFF1E1604),
    secondaryContainer = Color(0xFF3A2F12),
    onSecondaryContainer = Color(0xFFFFE7B0),
    tertiary = Color(0xFF7FB8FF),
    onTertiary = Color(0xFF001B33),
    tertiaryContainer = Color(0xFF123A5A),
    onTertiaryContainer = Color(0xFFD6E9FF),
    background = Color(0xFF02121F),
    onBackground = Color(0xFFEAFDF9),
    surface = Color(0xFF06283A),
    onSurface = Color(0xFFEAFDF9),
    surfaceVariant = Color(0xFF0A3346),
    onSurfaceVariant = Color(0xFFB9D2D7),
    surfaceTint = Color(0xFF4FE3D0),
    surfaceDim = Color(0xFF02121F),
    surfaceBright = Color(0xFF0B4054),
    surfaceContainerLowest = Color(0xFF010C14),
    surfaceContainerLow = Color(0xFF031A28),
    surfaceContainer = Color(0xFF06283A),
    surfaceContainerHigh = Color(0xFF083247),
    surfaceContainerHighest = Color(0xFF0B4054),
    inverseSurface = Color(0xFFEAFDF9),
    inverseOnSurface = Color(0xFF031A22),
    inversePrimary = Color(0xFF087F73),
    error = Color(0xFFFF8A7A),
    onError = Color(0xFF1A0A08),
    errorContainer = Color(0xFF5A2323),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF2B5A66),
    outlineVariant = Color(0xFF12323E),
    scrim = Color.Black,
)

/**
 * Ember / Fire: deep volcanic darkness with molten-orange and amber light.
 * Material `error` uses the readable danger token (`EmberDanger`) rather than
 * the raw deep ember: LoginScreen renders error copy and borders from
 * `colorScheme.error`. Deep ember stays a container, inverse-primary and
 * gradient value.
 */
val FireColorScheme = darkColorScheme(
    primary = EmberAccent,
    onPrimary = Color(0xFF1C0B04),
    primaryContainer = Color(0xFF4A1F10),
    onPrimaryContainer = Color(0xFFFFD9C2),
    secondary = EmberAccentSecondary,
    onSecondary = Color(0xFF1C0B04),
    secondaryContainer = Color(0xFF4A2A12),
    onSecondaryContainer = Color(0xFFFFE2C4),
    tertiary = EmberGold,
    onTertiary = Color(0xFF1C0B04),
    tertiaryContainer = Color(0xFF4A3616),
    onTertiaryContainer = Color(0xFFFFEACB),
    background = EmberBackground,
    onBackground = EmberTextHigh,
    surface = EmberSurface,
    onSurface = EmberTextHigh,
    surfaceVariant = EmberSurfaceElevated,
    onSurfaceVariant = EmberTextMid,
    surfaceTint = EmberAccent,
    surfaceDim = EmberBackground,
    surfaceBright = Color(0xFF3A241C),
    surfaceContainerLowest = Color(0xFF0E0806),
    surfaceContainerLow = Color(0xFF1A0F0C),
    surfaceContainer = EmberSurface,
    surfaceContainerHigh = EmberSurfaceElevated,
    surfaceContainerHighest = Color(0xFF352019),
    inverseSurface = EmberTextHigh,
    inverseOnSurface = EmberSurface,
    inversePrimary = EmberDeep,
    error = EmberDanger,
    onError = Color(0xFF1C0B04),
    errorContainer = Color(0xFF5A1F15),
    onErrorContainer = Color(0xFFFFDAD2),
    outline = EmberControlBorder,
    outlineVariant = Color(0xFF35221B),
    scrim = Color.Black,
)
