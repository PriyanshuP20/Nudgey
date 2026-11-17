package com.littlebridge.nudgey.update

import android.content.Context
import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyCache
import org.json.JSONArray

/** SharedPreferences-backed last-known-good update policy. */
class SharedPreferencesUpdatePolicyCache(
    context: Context,
) : UpdatePolicyCache {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): AppUpdatePolicy? {
        val min = prefs.getString(KEY_MIN, null) ?: return null
        val soft = prefs.getString(KEY_SOFT, null) ?: return null
        val latest = prefs.getString(KEY_LATEST, null) ?: return null
        val storeUrl = prefs.getString(KEY_STORE_URL, null).orEmpty()
        val notes = prefs.getString(KEY_NOTES, null)?.let { raw ->
            runCatching {
                val array = JSONArray(raw)
                List(array.length()) { index -> array.optString(index) }
            }.getOrNull()
        }.orEmpty()
        return AppUpdatePolicy(
            minSupportedVersion = min,
            softPromptVersion = soft,
            latestVersion = latest,
            storeUrl = storeUrl,
            releaseNotes = notes,
        )
    }

    override fun save(policy: AppUpdatePolicy) {
        val notes = JSONArray(policy.releaseNotes).toString()
        prefs.edit()
            .putString(KEY_MIN, policy.minSupportedVersion)
            .putString(KEY_SOFT, policy.softPromptVersion)
            .putString(KEY_LATEST, policy.latestVersion)
            .putString(KEY_STORE_URL, policy.storeUrl)
            .putString(KEY_NOTES, notes)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "nudgey_update_policy"
        const val KEY_MIN = "min_supported"
        const val KEY_SOFT = "soft_prompt"
        const val KEY_LATEST = "latest"
        const val KEY_STORE_URL = "store_url"
        const val KEY_NOTES = "release_notes"
    }
}
