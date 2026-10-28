package com.littlebridge.nudgey

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Lets navigation routes request light status/navigation icons for dark screens. */
class SystemBarsAppearance {
    private val _darkSurface = MutableStateFlow(false)
    val darkSurface: StateFlow<Boolean> = _darkSurface.asStateFlow()

    fun setDarkSurface(enabled: Boolean) {
        _darkSurface.value = enabled
    }
}
