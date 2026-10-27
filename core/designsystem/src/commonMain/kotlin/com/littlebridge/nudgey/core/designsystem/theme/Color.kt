package com.littlebridge.nudgey.core.designsystem.theme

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

val LightColorScheme = lightColorScheme(
    primary = NudgeyEmerald,
    onPrimary = ForestNight,
    primaryContainer = SoftMint,
    onPrimaryContainer = ForestNight,
    secondary = GrowthGreen,
    onSecondary = ForestNight,
    secondaryContainer = MistSurface,
    onSecondaryContainer = ForestNight,
    tertiary = ElectricLime,
    onTertiary = ForestNight,
    tertiaryContainer = SoftMint,
    onTertiaryContainer = ForestNight,
    background = WarmCanvas,
    onBackground = Ink,
    surface = PureSurface,
    onSurface = Ink,
    surfaceVariant = MistSurface,
    onSurfaceVariant = MossText,
    surfaceTint = NudgeyEmerald,
    surfaceDim = Color(0xFFDDE5DE),
    surfaceBright = PureSurface,
    surfaceContainerLowest = PureSurface,
    surfaceContainerLow = Color(0xFFF4F8F3),
    surfaceContainer = Color(0xFFEFF5EF),
    surfaceContainerHigh = Color(0xFFE9F0EA),
    surfaceContainerHighest = Color(0xFFE3EBE4),
    inverseSurface = ForestNight,
    inverseOnSurface = WarmCanvas,
    inversePrimary = ElectricLime,
    error = SoftCoral,
    onError = ForestNight,
    errorContainer = CoralContainer,
    onErrorContainer = CoralInk,
    outline = BorderMist,
    outlineVariant = Color(0xFFE8EFE9),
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
