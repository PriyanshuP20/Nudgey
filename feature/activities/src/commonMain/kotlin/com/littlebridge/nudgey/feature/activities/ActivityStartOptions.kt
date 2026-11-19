package com.littlebridge.nudgey.feature.activities

/**
 * One-shot bridge from the activity detail duration picker to the session
 * ViewModel. The session falls back to the activity's default when no override
 * was set (deep links, recreation, or a direct session start).
 */
class ActivityStartOptions {
    private var durationMinutes: Int? = null

    fun set(durationMinutes: Int) {
        this.durationMinutes = durationMinutes
    }

    fun consume(): Int? {
        val value = durationMinutes
        durationMinutes = null
        return value
    }
}
