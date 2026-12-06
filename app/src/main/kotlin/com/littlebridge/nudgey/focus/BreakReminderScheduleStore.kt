package com.littlebridge.nudgey.focus

import android.content.Context

/**
 * Persisted single-slot break-reminder schedule. The controller and the
 * broadcast receiver share it so an alarm that was superseded, fired or
 * cancelled can be identified and ignored.
 */
class BreakReminderScheduleStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun dueAt(): Long = prefs.getLong(KEY_DUE_AT, 0L)

    fun save(dueAtEpochMillis: Long) {
        prefs.edit().putLong(KEY_DUE_AT, dueAtEpochMillis).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_DUE_AT).apply()
    }

    companion object {
        const val PREFS_NAME = "nudgey_focus_system"
        const val KEY_DUE_AT = "break_reminder_due_at_ms"
        const val EXTRA_DUE_AT = "com.littlebridge.nudgey.extra.BREAK_REMINDER_DUE_AT"
        const val REQUEST_CODE = 4101
    }
}
