package com.littlebridge.nudgey.focus

import androidx.compose.runtime.Composable

/**
 * Deprecated bar override. System-bar colors and icon polarity are now owned
 * globally by `MainActivity` and follow the active theme (task_11), so
 * per-screen overrides were removed: they restored stale values on navigation
 * and theme changes (e.g. leaving a screen reset the bars to Forest while the
 * White theme was active).
 *
 * Kept as a no-op composable so existing call sites remain untouched; delete
 * the call sites in a follow-up cleanup.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun FocusSystemBars() {
    // Intentionally empty — see KDoc.
}
