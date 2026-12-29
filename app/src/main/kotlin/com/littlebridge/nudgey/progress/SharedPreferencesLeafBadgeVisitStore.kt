package com.littlebridge.nudgey.progress

import android.content.Context
import com.littlebridge.nudgey.core.domain.progress.LeafBadgeVisitStore
import com.littlebridge.nudgey.core.domain.progress.LeafVisitMarker

class SharedPreferencesLeafBadgeVisitStore(context: Context) : LeafBadgeVisitStore {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun markVisited(completedSessions: Int, weekStartEpochDay: Long) {
        if (completedSessions < 0) return
        prefs.edit()
            .putInt(KEY_COMPLETED_SESSIONS, completedSessions)
            .putLong(KEY_WEEK_START_EPOCH_DAY, weekStartEpochDay)
            .apply()
    }

    override fun visitedMarker(): LeafVisitMarker? {
        if (!prefs.contains(KEY_COMPLETED_SESSIONS) || !prefs.contains(KEY_WEEK_START_EPOCH_DAY)) {
            return null
        }
        return LeafVisitMarker(
            completedSessions = prefs.getInt(KEY_COMPLETED_SESSIONS, -1),
            weekStartEpochDay = prefs.getLong(KEY_WEEK_START_EPOCH_DAY, -1L),
        )
    }

    private companion object {
        const val PREFS_NAME = "nudgey_ecosystem"
        const val KEY_COMPLETED_SESSIONS = "leaf_badge_visited_sessions"
        const val KEY_WEEK_START_EPOCH_DAY = "leaf_badge_visited_week_start"
    }
}
