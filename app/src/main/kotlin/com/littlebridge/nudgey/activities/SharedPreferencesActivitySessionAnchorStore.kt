package com.littlebridge.nudgey.activities

import android.content.Context
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionAnchor
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionAnchorStore

/** Persists the monotonic mindful-activity anchor across process restarts. */
class SharedPreferencesActivitySessionAnchorStore(
    context: Context,
) : ActivitySessionAnchorStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun load(): ActivitySessionAnchor? {
        val sessionId = prefs.getString(KEY_SESSION_ID, null) ?: return null
        return ActivitySessionAnchor(
            sessionId = sessionId,
            remainingMillisAtSave = prefs.getLong(KEY_REMAINING, 0L),
            savedAtElapsedRealtimeMillis = prefs.getLong(KEY_ELAPSED, 0L),
            savedAtEpochMillis = prefs.getLong(KEY_EPOCH, 0L),
            bootId = prefs.getString(KEY_BOOT_ID, null),
        )
    }

    override suspend fun save(anchor: ActivitySessionAnchor) {
        prefs.edit()
            .putString(KEY_SESSION_ID, anchor.sessionId)
            .putLong(KEY_REMAINING, anchor.remainingMillisAtSave)
            .putLong(KEY_ELAPSED, anchor.savedAtElapsedRealtimeMillis)
            .putLong(KEY_EPOCH, anchor.savedAtEpochMillis)
            .putString(KEY_BOOT_ID, anchor.bootId)
            .apply()
    }

    override suspend fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_activity_anchor"
        const val KEY_SESSION_ID = "session_id"
        const val KEY_REMAINING = "remaining_ms"
        const val KEY_ELAPSED = "elapsed_realtime_ms"
        const val KEY_EPOCH = "epoch_ms"
        const val KEY_BOOT_ID = "boot_id"
    }
}
