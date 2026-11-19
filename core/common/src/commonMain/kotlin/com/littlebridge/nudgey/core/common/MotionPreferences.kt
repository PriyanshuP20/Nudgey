package com.littlebridge.nudgey.core.common

import kotlinx.coroutines.flow.StateFlow

/**
 * App-level motion and haptics preferences. Platform settings remain
 * authoritative; these values can only turn effects further down.
 */
interface MotionPreferences {
    val reduceMotion: StateFlow<Boolean>
    val hapticsEnabled: StateFlow<Boolean>

    fun setReduceMotion(enabled: Boolean)
    fun setHapticsEnabled(enabled: Boolean)
}
