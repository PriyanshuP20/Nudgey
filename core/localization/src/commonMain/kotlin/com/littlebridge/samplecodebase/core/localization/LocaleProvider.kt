package com.littlebridge.samplecodebase.core.localization

import androidx.compose.runtime.Composable

/**
 * Applies a language tag to the Compose resource environment. Implemented per
 * platform (Android configuration locale / iOS `AppleLanguages`) and bound in DI
 * — no expect/actual.
 */
interface LocaleProvider {
    @Composable
    fun Provide(languageTag: String?, content: @Composable () -> Unit)
}
