package com.littlebridge.samplecodebase.core.designsystem.theme

import platform.Foundation.NSUserDefaults

/** iOS theme preference store. */
class UserDefaultsThemeStore : ThemeStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun load(): String? = defaults.stringForKey(KEY_MODE)

    override fun save(mode: String?) {
        if (mode == null) {
            defaults.removeObjectForKey(KEY_MODE)
        } else {
            defaults.setObject(mode, KEY_MODE)
        }
    }

    private companion object {
        const val KEY_MODE = "samplecodebase_theme_mode"
    }
}
