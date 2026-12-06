package com.littlebridge.nudgey.progress

import android.content.Context
import com.littlebridge.nudgey.core.domain.progress.EcosystemCelebrationStore

class SharedPreferencesEcosystemCelebrationStore(context: Context) : EcosystemCelebrationStore {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun lastCelebratedStage(): Int? =
        if (prefs.contains(KEY_STAGE)) prefs.getInt(KEY_STAGE, 0) else null

    override fun setLastCelebratedStage(stage: Int) {
        prefs.edit().putInt(KEY_STAGE, stage).apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_ecosystem"
        const val KEY_STAGE = "celebrated_stage"
    }
}
