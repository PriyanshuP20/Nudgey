package com.littlebridge.nudgey.progress

import android.content.Context
import com.littlebridge.nudgey.core.domain.progress.PendingGrowthStore

class SharedPreferencesPendingGrowthStore(context: Context) : PendingGrowthStore {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun markPending(sessionId: String) {
        if (sessionId.isBlank()) return
        prefs.edit().putString(KEY_SESSION_ID, sessionId).apply()
    }

    override fun consumePending(): String? {
        val sessionId = prefs.getString(KEY_SESSION_ID, null) ?: return null
        prefs.edit().remove(KEY_SESSION_ID).apply()
        return sessionId
    }

    override fun hasPending(): Boolean =
        !prefs.getString(KEY_SESSION_ID, null).isNullOrBlank()

    private companion object {
        const val PREFS_NAME = "nudgey_ecosystem"
        const val KEY_SESSION_ID = "pending_growth_session_id"
    }
}
