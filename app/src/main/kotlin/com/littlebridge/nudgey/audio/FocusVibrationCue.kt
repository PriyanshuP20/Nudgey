package com.littlebridge.nudgey.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Fires the short, gentle pulse used by the haptic-only focus cue. Respects
 * the device's vibrator availability; pauses/no hardware are silent failures.
 */
class FocusVibrationCue(private val context: Context) {

    fun pulse() {
        runCatching {
            val effect = VibrationEffect.createOneShot(PULSE_MILLIS, PULSE_AMPLITUDE)
            vibrator()?.takeIf { it.hasVibrator() }?.vibrate(effect)
        }
    }

    private fun vibrator(): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    private companion object {
        const val PULSE_MILLIS = 40L
        const val PULSE_AMPLITUDE = 70
    }
}
