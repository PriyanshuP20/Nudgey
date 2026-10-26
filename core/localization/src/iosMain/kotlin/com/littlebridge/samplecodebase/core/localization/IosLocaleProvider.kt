package com.littlebridge.samplecodebase.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import platform.Foundation.NSUserDefaults

/**
 * Applies the selected locale to `AppleLanguages` so Compose Multiplatform
 * Resources resolve the matching `values-<lang>` catalog. `key` forces the
 * content to recompose when the language changes.
 */
class IosLocaleProvider : LocaleProvider {

    private val defaults = NSUserDefaults.standardUserDefaults
    private val systemLanguage: String = resolveSystemLanguage()

    private fun resolveSystemLanguage(): String {
        defaults.stringForKey(KEY_SYSTEM_LANGUAGE)?.let { return it }
        val detected = (defaults.stringArrayForKey(LANG_KEY)?.firstOrNull() as? String) ?: "en"
        defaults.setObject(detected, KEY_SYSTEM_LANGUAGE)
        return detected
    }

    @Composable
    override fun Provide(languageTag: String?, content: @Composable () -> Unit) {
        val resolved = languageTag ?: systemLanguage
        if (languageTag == null) {
            defaults.removeObjectForKey(LANG_KEY)
        } else {
            defaults.setObject(arrayListOf(resolved), LANG_KEY)
        }
        key(resolved) { content() }
    }

    private companion object {
        const val LANG_KEY = "AppleLanguages"
        const val KEY_SYSTEM_LANGUAGE = "samplecodebase_system_language"
    }
}
