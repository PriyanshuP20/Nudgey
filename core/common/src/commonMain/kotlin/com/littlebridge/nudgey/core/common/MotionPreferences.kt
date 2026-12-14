package com.littlebridge.nudgey.core.common

import kotlinx.coroutines.flow.StateFlow

/**
 * Calm↔Intensity presentation dial. [INTENSE] is the default and preserves
 * the shipped behaviour (numeric streak/XP readouts); [CALM] hides that
 * intensity in favour of a gentler weekly summary. Local-only: this is a
 * presentation preference, never synced or modelled in domain data.
 */
enum class IntensityMode {
    CALM,
    INTENSE,
    ;

    companion object {
        /** Unknown or missing stored values fall back to [INTENSE]. */
        fun fromStored(value: String?): IntensityMode =
            entries.firstOrNull { it.name == value } ?: INTENSE
    }
}

/**
 * App-level motion and haptics preferences. Platform settings remain
 * authoritative; these values can only turn effects further down.
 */
interface MotionPreferences {
    val reduceMotion: StateFlow<Boolean>
    val hapticsEnabled: StateFlow<Boolean>
    val intensityMode: StateFlow<IntensityMode>

    fun setReduceMotion(enabled: Boolean)
    fun setHapticsEnabled(enabled: Boolean)
    fun setIntensityMode(mode: IntensityMode)
}
