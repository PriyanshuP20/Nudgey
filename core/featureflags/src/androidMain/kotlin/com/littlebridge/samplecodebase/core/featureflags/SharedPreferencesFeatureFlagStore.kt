package com.littlebridge.samplecodebase.core.featureflags

import android.content.Context

/** Android store for cached rules, debug overrides and the anonymous rollout id. */
class SharedPreferencesFeatureFlagStore(
    context: Context,
) : FeatureFlagLocalStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun anonymousId(): String {
        prefs.getString(KEY_ANONYMOUS_ID, null)?.let { return it }
        val id = FeatureFlagIds.newAnonymousId()
        prefs.edit().putString(KEY_ANONYMOUS_ID, id).apply()
        return id
    }

    override fun cachedRules(): List<FeatureFlagRule> =
        prefs.getString(KEY_RULES, null)?.let(FeatureFlagCodec::decodeRules) ?: emptyList()

    override fun saveCachedRules(rules: List<FeatureFlagRule>) {
        prefs.edit().putString(KEY_RULES, FeatureFlagCodec.encodeRules(rules)).apply()
    }

    override fun overrides(): Map<String, Boolean> =
        prefs.getString(KEY_OVERRIDES, null)?.let(FeatureFlagCodec::decodeOverrides) ?: emptyMap()

    override fun setOverride(key: String, enabled: Boolean) {
        val updated = overrides().toMutableMap().apply { put(key, enabled) }
        prefs.edit().putString(KEY_OVERRIDES, FeatureFlagCodec.encodeOverrides(updated)).apply()
    }

    override fun clearOverride(key: String) {
        val updated = overrides().toMutableMap().apply { remove(key) }
        prefs.edit().putString(KEY_OVERRIDES, FeatureFlagCodec.encodeOverrides(updated)).apply()
    }

    override fun clearOverrides() {
        prefs.edit().remove(KEY_OVERRIDES).apply()
    }

    private companion object {
        const val PREFS_NAME = "samplecodebase_feature_flags"
        const val KEY_ANONYMOUS_ID = "anonymous_id"
        const val KEY_RULES = "cached_rules"
        const val KEY_OVERRIDES = "overrides"
    }
}
