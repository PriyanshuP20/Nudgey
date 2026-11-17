package com.littlebridge.nudgey.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * App-level override for reduced motion. Platform settings are also honoured by
 * [rememberReduceMotion].
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** App-level haptics gate; the platform's own haptics setting still applies. */
val LocalHapticsEnabled = staticCompositionLocalOf { true }

/** True when the platform or the app asks for reduced motion. */
@Composable
expect fun rememberReduceMotion(): Boolean
