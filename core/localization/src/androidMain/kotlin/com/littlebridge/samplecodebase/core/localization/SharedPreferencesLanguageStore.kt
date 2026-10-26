package com.littlebridge.samplecodebase.core.localization

import android.content.Context

/** Android language preference store. */
class SharedPreferencesLanguageStore(
    context: Context,
) : LanguageStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): String? = prefs.getString(KEY_LANGUAGE, null)

    override fun save(tag: String?) {
        if (tag == null) {
            prefs.edit().remove(KEY_LANGUAGE).apply()
        } else {
            prefs.edit().putString(KEY_LANGUAGE, tag).apply()
        }
    }

    private companion object {
        const val PREFS_NAME = "samplecodebase_language"
        const val KEY_LANGUAGE = "language_tag"
    }
}
