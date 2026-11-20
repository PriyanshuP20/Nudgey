package com.littlebridge.nudgey.update

import android.content.Context
import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyCache
import org.json.JSONArray
import org.json.JSONObject

/** SharedPreferences-backed last-known-good update policy. */
class SharedPreferencesUpdatePolicyCache(
    context: Context,
) : UpdatePolicyCache {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): AppUpdatePolicy? {
        val min = prefs.getString(KEY_MIN, null) ?: return null
        val soft = prefs.getString(KEY_SOFT, null) ?: return null
        val latest = prefs.getString(KEY_LATEST, null) ?: return null
        return AppUpdatePolicy(
            minSupportedVersion = min,
            softPromptVersion = soft,
            latestVersion = latest,
            storeUrl = prefs.getString(KEY_STORE_URL, null).orEmpty(),
            releaseNotes = prefs.getString(KEY_NOTES, null)?.let(::decodeList).orEmpty(),
            minSupportedVersionCode = prefs.getInt(KEY_MIN_CODE, NO_CODE).takeIf { it > 0 },
            softPromptVersionCode = prefs.getInt(KEY_SOFT_CODE, NO_CODE).takeIf { it > 0 },
            latestVersionCode = prefs.getInt(KEY_LATEST_CODE, NO_CODE).takeIf { it > 0 },
            latestVersionName = prefs.getString(KEY_LATEST_NAME, null),
            forceUpdateEnabled = prefs.getBoolean(KEY_FORCE_ENABLED, true),
            softUpdateEnabled = prefs.getBoolean(KEY_SOFT_ENABLED, true),
            title = prefs.getString(KEY_TITLE, null)?.let(::decodeMap).orEmpty(),
            message = prefs.getString(KEY_MESSAGE, null)?.let(::decodeMap).orEmpty(),
            fallbackUrl = prefs.getString(KEY_FALLBACK_URL, null).orEmpty(),
            remindAfterHours = prefs.getInt(KEY_REMIND_HOURS, 24),
            maxPromptsPerVersion = prefs.getInt(KEY_MAX_PROMPTS, 3),
            channels = prefs.getString(KEY_CHANNELS, null)?.let(::decodeList).orEmpty(),
            revision = prefs.getInt(KEY_REVISION, 0),
        )
    }

    override fun save(policy: AppUpdatePolicy) {
        prefs.edit()
            .putString(KEY_MIN, policy.minSupportedVersion)
            .putString(KEY_SOFT, policy.softPromptVersion)
            .putString(KEY_LATEST, policy.latestVersion)
            .putString(KEY_STORE_URL, policy.storeUrl)
            .putString(KEY_NOTES, JSONArray(policy.releaseNotes).toString())
            .putInt(KEY_MIN_CODE, policy.minSupportedVersionCode ?: NO_CODE)
            .putInt(KEY_SOFT_CODE, policy.softPromptVersionCode ?: NO_CODE)
            .putInt(KEY_LATEST_CODE, policy.latestVersionCode ?: NO_CODE)
            .putString(KEY_LATEST_NAME, policy.latestVersionName)
            .putBoolean(KEY_FORCE_ENABLED, policy.forceUpdateEnabled)
            .putBoolean(KEY_SOFT_ENABLED, policy.softUpdateEnabled)
            .putString(KEY_TITLE, encodeMap(policy.title))
            .putString(KEY_MESSAGE, encodeMap(policy.message))
            .putString(KEY_FALLBACK_URL, policy.fallbackUrl)
            .putInt(KEY_REMIND_HOURS, policy.remindAfterHours)
            .putInt(KEY_MAX_PROMPTS, policy.maxPromptsPerVersion)
            .putString(KEY_CHANNELS, JSONArray(policy.channels).toString())
            .putInt(KEY_REVISION, policy.revision)
            .apply()
    }

    private fun encodeMap(map: Map<String, String>): String =
        JSONObject(map as Map<*, *>).toString()

    private fun decodeMap(raw: String): Map<String, String> = runCatching {
        val json = JSONObject(raw)
        json.keys().asSequence().associateWith { key -> json.optString(key) }
    }.getOrDefault(emptyMap())

    private fun decodeList(raw: String): List<String> = runCatching {
        val array = JSONArray(raw)
        List(array.length()) { index -> array.optString(index) }
    }.getOrDefault(emptyList())

    private companion object {
        const val PREFS_NAME = "nudgey_update_policy"
        const val KEY_MIN = "min_supported"
        const val KEY_SOFT = "soft_prompt"
        const val KEY_LATEST = "latest"
        const val KEY_STORE_URL = "store_url"
        const val KEY_NOTES = "release_notes"
        const val KEY_MIN_CODE = "min_supported_code"
        const val KEY_SOFT_CODE = "soft_prompt_code"
        const val KEY_LATEST_CODE = "latest_code"
        const val KEY_LATEST_NAME = "latest_name"
        const val KEY_FORCE_ENABLED = "force_enabled"
        const val KEY_SOFT_ENABLED = "soft_enabled"
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
        const val KEY_FALLBACK_URL = "fallback_url"
        const val KEY_REMIND_HOURS = "remind_hours"
        const val KEY_MAX_PROMPTS = "max_prompts"
        const val KEY_CHANNELS = "channels"
        const val KEY_REVISION = "revision"
        const val NO_CODE = -1
    }
}
