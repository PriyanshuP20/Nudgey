package com.littlebridge.nudgey.core.designsystem.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persists the selected theme choice as a raw string. */
interface ThemeStore {
    fun load(): String?
    fun save(mode: String?)
}

/**
 * Owns the in-app theme choice. The app observes [choice], resolves SYSTEM
 * against the OS and passes it to [AppTheme]; selection persists via
 * [ThemeStore]. Legacy v1 values (`LIGHT`/`DARK`/`SYSTEM`) migrate in
 * [ThemeChoice.fromStored] (task_10 D-03).
 */
interface ThemeController {
    val choice: StateFlow<ThemeChoice>
    fun setChoice(choice: ThemeChoice)
}

class DefaultThemeController(
    private val store: ThemeStore,
) : ThemeController {

    private val _choice = MutableStateFlow(ThemeChoice.fromStored(store.load()))
    override val choice: StateFlow<ThemeChoice> = _choice.asStateFlow()

    override fun setChoice(choice: ThemeChoice) {
        store.save(choice.name)
        _choice.value = choice
    }
}
