package com.littlebridge.nudgey.core.localization

/** A selectable app language. A null [tag] means "follow the system locale". */
data class AppLanguage(
    val tag: String?,
    val displayName: String,
    val englishName: String = displayName,
    val sample: String = "",
    val isRtl: Boolean = false,
) {
    /** Search matches the native name, English name or BCP-47 tag. */
    fun matches(query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return displayName.contains(q, ignoreCase = true) ||
            englishName.contains(q, ignoreCase = true) ||
            tag?.contains(q, ignoreCase = true) == true
    }
}

val supportedLanguages: List<AppLanguage> = listOf(
    AppLanguage(
        tag = null,
        displayName = "System default",
        englishName = "System default",
        sample = "Follows your device language.",
    ),
    AppLanguage(
        tag = "en",
        displayName = "English",
        englishName = "English",
        sample = "A calmer, brighter you.",
    ),
    AppLanguage(
        tag = "hi",
        displayName = "हिन्दी",
        englishName = "Hindi",
        sample = "एक शांत, बेहतर आप।",
    ),
    AppLanguage(
        tag = "es",
        displayName = "Español",
        englishName = "Spanish",
        sample = "Un tú más tranquilo y brillante.",
    ),
)
