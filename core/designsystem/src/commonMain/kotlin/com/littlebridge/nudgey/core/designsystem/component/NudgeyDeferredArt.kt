package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier

/** True on low-RAM devices where ambient particle layers should be skipped. */
val LocalNudgeyLowRam = staticCompositionLocalOf { false }

/**
 * Holds a decorative layer until the first frame is committed. The caller's
 * modifier still measures the same box, so content appears without a layout
 * shift. Low-RAM devices skip the layer entirely.
 */
@Composable
fun NudgeyDeferredArt(
    modifier: Modifier = Modifier,
    skipOnLowRam: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (skipOnLowRam && LocalNudgeyLowRam.current) return
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        ready = true
    }
    Box(modifier = modifier) {
        if (ready) content()
    }
}
