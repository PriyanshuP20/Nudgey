package com.littlebridge.nudgey.core.featureflags

import android.content.Context

/** Android store for cached config, debug overrides and the anonymous rollout id. */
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

    override fun cachedConfig(): CachedFeatureConfig? {
        prefs.getString(KEY_CONFIG, null)?.let { raw ->
            FeatureFlagCodec.decodeConfig(raw)?.let { return it }
        }
        val legacy = prefs.getString(KEY_RULES, null)?.let(FeatureFlagCodec::decodeRules)
            ?: return null
        return CachedFeatureConfig(rules = legacy)
    }

    override fun saveConfig(config: CachedFeatureConfig) {
        prefs.edit()
            .putString(KEY_CONFIG, FeatureFlagCodec.encodeConfig(config))
            .putString(KEY_RULES, FeatureFlagCodec.encodeRules(config.rules))
            .apply()
    }

    override fun clearCachedConfig() {
        prefs.edit().remove(KEY_CONFIG).remove(KEY_RULES).apply()
    }

    override fun cachedRules(): List<FeatureFlagRule> =
        prefs.getString(KEY_CONFIG, null)?.let(FeatureFlagCodec::decodeConfig)?.rules
            ?: prefs.getString(KEY_RULES, null)?.let(FeatureFlagCodec::decodeRules)
            ?: emptyList()

    override fun saveCachedRules(rules: List<FeatureFlagRule>) {
        val current = cachedConfig() ?: CachedFeatureConfig()
        saveConfig(current.copy(rules = rules))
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
        const val PREFS_NAME = "nudgey_feature_flags"
        const val KEY_ANONYMOUS_ID = "anonymous_id"
        const val KEY_CONFIG = "cached_config_v1"
        const val KEY_RULES = "cached_rules"
        const val KEY_OVERRIDES = "overrides"
    }
}
