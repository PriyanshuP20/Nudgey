package com.littlebridge.nudgey.motion

import android.content.Context
import com.littlebridge.nudgey.core.common.IntensityMode
import com.littlebridge.nudgey.core.common.MotionPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPreferencesMotionPreferences(context: Context) : MotionPreferences {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _reduceMotion = MutableStateFlow(prefs.getBoolean(KEY_REDUCE_MOTION, false))
    override val reduceMotion: StateFlow<Boolean> = _reduceMotion.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(prefs.getBoolean(KEY_HAPTICS, true))
    override val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _intensityMode = MutableStateFlow(
        IntensityMode.fromStored(prefs.getString(KEY_INTENSITY_MODE, null)),
    )
    override val intensityMode: StateFlow<IntensityMode> = _intensityMode.asStateFlow()

    override fun setReduceMotion(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCE_MOTION, enabled).apply()
        _reduceMotion.value = enabled
    }

    override fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _hapticsEnabled.value = enabled
    }

    override fun setIntensityMode(mode: IntensityMode) {
        prefs.edit().putString(KEY_INTENSITY_MODE, mode.name).apply()
        _intensityMode.value = mode
    }

    private companion object {
        const val PREFS_NAME = "nudgey_motion"
        const val KEY_REDUCE_MOTION = "reduce_motion"
        const val KEY_HAPTICS = "haptics"
        const val KEY_INTENSITY_MODE = "intensity_mode"
    }
}
