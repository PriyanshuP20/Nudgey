package com.littlebridge.samplecodebase.core.localization

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persists the user's language choice across launches. */
interface LanguageStore {
    fun load(): String?
    fun save(tag: String?)
}

/**
 * Owns the current in-app language. The app observes [current] and applies it to
 * the Compose resource environment; changing it recomposes the whole UI.
 */
interface LocaleController {
    val current: StateFlow<AppLanguage>
    fun setLanguage(language: AppLanguage)
}

class DefaultLocaleController(
    private val store: LanguageStore,
) : LocaleController {

    private val initial = supportedLanguages
        .firstOrNull { it.tag == store.load() }
        ?: supportedLanguages.first()

    private val _current = MutableStateFlow(initial)
    override val current: StateFlow<AppLanguage> = _current.asStateFlow()

    override fun setLanguage(language: AppLanguage) {
        store.save(language.tag)
        _current.value = language
    }
}
