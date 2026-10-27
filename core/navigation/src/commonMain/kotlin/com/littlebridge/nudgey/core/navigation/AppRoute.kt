package com.littlebridge.nudgey.core.navigation

/**
 * Central registry of top-level destinations. Feature modules reference these
 * routes from their own packages, keeping navigation decoupled from any single
 * feature while still allowing new features to be "plugged in" here.
 */
sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Settings : AppRoute("settings")
    data object Focus : AppRoute("focus")
}
