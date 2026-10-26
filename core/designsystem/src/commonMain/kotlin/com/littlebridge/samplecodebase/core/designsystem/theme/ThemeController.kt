package com.littlebridge.samplecodebase.core.designsystem.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/** Persists the selected theme mode. */
interface ThemeStore {
    fun load(): String?
    fun save(mode: String?)
}

/**
 * Owns the in-app theme mode. The app observes [mode] and passes the resolved
 * boolean to `AppTheme`; selection persists via [ThemeStore].
 */
interface ThemeController {
    val mode: StateFlow<ThemeMode>
    fun setMode(mode: ThemeMode)
}

class DefaultThemeController(
    private val store: ThemeStore,
) : ThemeController {

    private val _mode = MutableStateFlow(
        store.load()
            ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
            ?: ThemeMode.SYSTEM,
    )
    override val mode: StateFlow<ThemeMode> = _mode.asStateFlow()

    override fun setMode(mode: ThemeMode) {
        store.save(mode.name)
        _mode.value = mode
    }
}
