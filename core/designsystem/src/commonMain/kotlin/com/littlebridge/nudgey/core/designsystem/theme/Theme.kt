package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The active theme bundle. Provided once at the app root by [AppTheme];
 * feature screens read semantic tokens via [nudgeyTheme].
 */
val LocalNudgeyTheme = staticCompositionLocalOf<NudgeyThemeBundle> {
    error("NudgeyThemeBundle was not provided — wrap content in AppTheme(choice).")
}

/** Accessor for the semantic theme: `nudgeyTheme().palette.accent` etc. */
@Composable
fun nudgeyTheme(): NudgeyThemeBundle = LocalNudgeyTheme.current

/**
 * Root theme: resolves the user [choice] (SYSTEM follows the OS) to one of the
 * immutable bundles and exposes both Material 3 and the extended semantic
 * palette. Switching recomposes live — no restart (task_10 D-09).
 */
@Composable
fun AppTheme(
    choice: ThemeChoice,
    tablet: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val bundle = remember(choice, systemDark) {
        NudgeyThemeBundles.of(choice.resolve(systemDark))
    }
    val baseTypography = nudgeyTypography()
    val typography = remember(baseTypography, tablet) {
        if (tablet) baseTypography.forTablet() else baseTypography
    }
    CompositionLocalProvider(LocalNudgeyTheme provides bundle) {
        MaterialTheme(
            colorScheme = bundle.material,
            typography = typography,
            shapes = NudgeyShapes,
            content = content,
        )
    }
}
