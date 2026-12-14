package com.littlebridge.nudgey.core.designsystem

import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberReduceMotion(): Boolean {
    // The root host resolves the platform setting once and provides the combined
    // value, so downstream callers can skip observer registration entirely.
    if (LocalReduceMotionResolved.current) return LocalReduceMotion.current
    val context = LocalContext.current
    val resolver = context.contentResolver
    var scale by remember(resolver) { mutableFloatStateOf(readAnimationScale(resolver)) }

    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                scale = readAnimationScale(resolver)
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.TRANSITION_ANIMATION_SCALE),
            false,
            observer,
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return resolveReduceMotion(LocalReduceMotion.current, scale == 0f)
}

@Composable
actual fun rememberIntensityMode(): IntensityMode = LocalIntensityMode.current

private fun readAnimationScale(resolver: android.content.ContentResolver): Float {
    val animator = Settings.Global.getFloat(
        resolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    val transition = Settings.Global.getFloat(
        resolver,
        Settings.Global.TRANSITION_ANIMATION_SCALE,
        1f,
    )
    return minOf(animator, transition)
}
