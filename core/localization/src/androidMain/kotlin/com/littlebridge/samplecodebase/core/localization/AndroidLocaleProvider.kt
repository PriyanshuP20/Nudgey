package com.littlebridge.samplecodebase.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Applies the selected locale to the Android configuration/resources so Compose
 * Multiplatform Resources resolve the matching `values-<lang>` catalog.
 *
 * `LocalConfiguration` is read by Compose Resources on Android, so providing it
 * is enough to re-resolve strings (no `key` reset, which would drop nav state).
 */
class AndroidLocaleProvider : LocaleProvider {

    private val systemLocale: Locale = Locale.getDefault()

    @Composable
    override fun Provide(languageTag: String?, content: @Composable () -> Unit) {
        val context = LocalContext.current
        val configuration = LocalConfiguration.current
        val locale = languageTag?.let { Locale.forLanguageTag(it) } ?: systemLocale

        Locale.setDefault(locale)
        configuration.setLocale(locale)
        val resources = context.resources
        @Suppress("DEPRECATION")
        resources.updateConfiguration(configuration, resources.displayMetrics)

        CompositionLocalProvider(LocalConfiguration provides configuration) {
            content()
        }
    }
}
