package com.littlebridge.nudgey.core.designsystem

import androidx.compose.runtime.Composable

@Composable
actual fun rememberReduceMotion(): Boolean = LocalReduceMotion.current
