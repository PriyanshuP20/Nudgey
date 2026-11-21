package com.littlebridge.nudgey.core.designsystem

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo

@Composable
actual fun rememberNudgeyPosture(): NudgeyWindowPosture {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val density = LocalDensity.current
    val layoutInfo by produceState<WindowLayoutInfo?>(null, activity) {
        if (activity == null) return@produceState
        WindowInfoTracker.getOrCreate(context).windowLayoutInfo(activity).collect { value = it }
    }
    return remember(layoutInfo, density) {
        val fold = layoutInfo?.displayFeatures
            ?.filterIsInstance<FoldingFeature>()
            ?.firstOrNull { it.state == FoldingFeature.State.HALF_OPENED }
            ?: return@remember NudgeyWindowPosture()
        when (fold.orientation) {
            FoldingFeature.Orientation.HORIZONTAL -> NudgeyWindowPosture(
                posture = NudgeyPosture.TABLETOP,
                hingeThickness = with(density) { fold.bounds.height().toDp() }.coerceAtLeast(1.dp),
            )
            else -> NudgeyWindowPosture(
                posture = NudgeyPosture.BOOK,
                hingeThickness = with(density) { fold.bounds.width().toDp() }.coerceAtLeast(1.dp),
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
