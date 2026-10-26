package com.littlebridge.samplecodebase.core.localization

/** A selectable app language. A null [tag] means "follow the system locale". */
data class AppLanguage(
    val tag: String?,
    val displayName: String,
)

val supportedLanguages: List<AppLanguage> = listOf(
    AppLanguage(tag = null, displayName = "System default"),
    AppLanguage(tag = "en", displayName = "English"),
    AppLanguage(tag = "hi", displayName = "हिन्दी"),
    AppLanguage(tag = "es", displayName = "Español"),
)
