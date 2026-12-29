package com.littlebridge.nudgey.core.domain.focus

/**
 * Cadence for the haptic-only [FocusSound.VIBRATION] focus cue: one gentle
 * pulse each time a full minute of focus time has elapsed. Pauses reset the
 * baseline so resuming never fires an immediate catch-up pulse.
 */
object FocusVibrationCues {
    const val MINUTE_INTERVAL_MILLIS = 60_000L

    /**
     * Minute bucket for the time left, counting down at each elapsed minute.
     * Null when the session is already finished.
     */
    fun minuteMark(remainingMillis: Long): Int? =
        if (remainingMillis <= 0L) null else ((remainingMillis - 1L) / MINUTE_INTERVAL_MILLIS).toInt()

    fun shouldPulse(previousMark: Int?, remainingMillis: Long): Boolean {
        val mark = minuteMark(remainingMillis) ?: return false
        return previousMark != null && mark < previousMark
    }
}
