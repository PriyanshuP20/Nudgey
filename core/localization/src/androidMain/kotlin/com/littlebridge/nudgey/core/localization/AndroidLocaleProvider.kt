package com.littlebridge.nudgey.core.localization

import android.content.res.Configuration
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
        // Copy instead of mutating the current configuration in place. Compose
        // only invalidates LocalConfiguration readers when the provided value
        // changes identity; mutating it leaves the previous language cached in
        // already-composed parts of the UI (for example the bottom nav labels).
        val configuration = Configuration(LocalConfiguration.current)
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
