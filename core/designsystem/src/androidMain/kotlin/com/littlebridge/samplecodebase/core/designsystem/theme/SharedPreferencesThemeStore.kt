package com.littlebridge.samplecodebase.core.designsystem.theme

import android.content.Context

/** Android theme preference store. */
class SharedPreferencesThemeStore(
    context: Context,
) : ThemeStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): String? = prefs.getString(KEY_MODE, null)

    override fun save(mode: String?) {
        if (mode == null) {
            prefs.edit().remove(KEY_MODE).apply()
        } else {
            prefs.edit().putString(KEY_MODE, mode).apply()
        }
    }

    private companion object {
        const val PREFS_NAME = "samplecodebase_theme"
        const val KEY_MODE = "theme_mode"
    }
}
