package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Minimum content width that unlocks a two-pane layout. The value is applied by
 * the page wrappers (Progress, Settings, Missions) to the width available after
 * the navigation rail and window insets, not to the raw physical display size.
 */
val WideContentMinWidth = 840.dp

/** Width at which the root shell and app screens switch to a landscape/two-column layout. */
val WideNavigationMinWidth = 700.dp

/** Maximum content width used once [WideContentMinWidth] is met. */
val WideContentMaxWidth = 1120.dp

/** Comfortable reading measure for body copy on wide screens. */
val NudgeyReadingMaxWidth = 640.dp

/** Set by a page wrapper when its content area is wide enough for two panes. */
val LocalWideContent = staticCompositionLocalOf { false }
