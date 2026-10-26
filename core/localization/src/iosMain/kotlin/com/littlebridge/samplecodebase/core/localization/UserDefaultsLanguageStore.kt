package com.littlebridge.samplecodebase.core.localization

import platform.Foundation.NSUserDefaults

/** iOS language preference store. */
class UserDefaultsLanguageStore : LanguageStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun load(): String? = defaults.stringForKey(KEY_LANGUAGE)

    override fun save(tag: String?) {
        if (tag == null) {
            defaults.removeObjectForKey(KEY_LANGUAGE)
        } else {
            defaults.setObject(tag, KEY_LANGUAGE)
        }
    }

    private companion object {
        const val KEY_LANGUAGE = "samplecodebase_language_tag"
    }
}
