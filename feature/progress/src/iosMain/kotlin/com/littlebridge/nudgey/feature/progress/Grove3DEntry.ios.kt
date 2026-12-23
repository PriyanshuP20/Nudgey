package com.littlebridge.nudgey.feature.progress

import androidx.compose.runtime.Composable

/**
 * No 3D garden on iOS yet: the launcher is a no-op, so hero taps do
 * nothing there (the Canvas hero remains the experience).
 */
@Composable
internal actual fun rememberGrove3DLauncher(
    stageOrdinal: Int,
    withinStage: Float,
    presence: Float,
    world: GardenVariant,
    sessionsToNext: Int,
): () -> Unit = {}
