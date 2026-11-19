package com.littlebridge.nudgey.progress

import android.content.Context
import com.littlebridge.nudgey.core.domain.progress.GardenCelebrationStore

class SharedPreferencesGardenCelebrationStore(context: Context) : GardenCelebrationStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun lastCelebratedThreshold(level: Int): Int {
        if (prefs.getInt(KEY_LEVEL, 0) != level) return 0
        return prefs.getInt(KEY_THRESHOLD, 0)
    }

    override fun setLastCelebratedThreshold(level: Int, threshold: Int) {
        prefs.edit()
            .putInt(KEY_LEVEL, level)
            .putInt(KEY_THRESHOLD, threshold)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_garden"
        const val KEY_LEVEL = "celebrated_level"
        const val KEY_THRESHOLD = "celebrated_threshold"
    }
}
