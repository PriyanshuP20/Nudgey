package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ForestGold = Color(0xFFFFD34D) // theme-allow: Forest semantic hue
private val ForestPurple = Color(0xFFC7A2FF) // theme-allow: Forest semantic hue
private val ForestGreen = Color(0xFF22C55E) // theme-allow: Forest semantic hue
private val ForestTeal = Color(0xFF34D399) // theme-allow: Forest semantic hue
private val ForestBlue = Color(0xFF8FC7FF) // theme-allow: Forest semantic hue

/** Semantic colors shared by feature surfaces. Always read through [nudgeySemanticColors]. */
data class NudgeySemanticColors(
    val background: Color,
    val backgroundDeep: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val glassSoft: Color,
    val border: Color,
    val borderSoft: Color,
    val lime: Color,
    val green: Color,
    val text: Color,
    val textMuted: Color,
    val textFaint: Color,
    val teal: Color,
    val gold: Color,
    val purple: Color,
    val blue: Color,
    val coral: Color,
)

@Composable
fun nudgeySemanticColors(): NudgeySemanticColors {
    val theme = nudgeyTheme()
    val palette = theme.palette
    return NudgeySemanticColors(
        background = theme.material.background,
        backgroundDeep = palette.backdropGradient.last(),
        glassTop = palette.glassTintTop,
        glassBottom = palette.glassTintBottom,
        glassSoft = palette.glassTintTop.copy(alpha = 0.80f),
        border = palette.glassBorderTop,
        borderSoft = palette.glassBorderBottom,
        lime = palette.accent,
        green = when {
            theme.id.isFire -> palette.success
            theme.id.isOcean || theme.id.isNeutral -> palette.accent
            else -> ForestGreen
        },
        text = palette.textHigh,
        textMuted = palette.textMid,
        textFaint = palette.textLow,
        teal = when {
            theme.id.isFire -> palette.accentSecondary
            theme.id.isOcean || theme.id.isNeutral -> palette.accent
            else -> ForestTeal
        },
        gold = when {
            theme.id.isFire -> palette.accentTertiary
            theme.id.isNeutral -> palette.accentTertiary
            !theme.id.isOcean -> ForestGold
            theme.isDark -> palette.accentSecondary
            else -> palette.accentTertiary
        },
        purple = when {
            theme.id.isFire -> palette.accent
            theme.id.isNeutral -> palette.accentSecondary
            theme.id.isOcean -> palette.accent
            else -> ForestPurple
        },
        blue = when {
            theme.id.isFire -> palette.accentSecondary
            theme.id.isOcean || theme.id.isNeutral -> palette.accentSecondary
            else -> ForestBlue
        },
        coral = palette.danger,
    )
}
