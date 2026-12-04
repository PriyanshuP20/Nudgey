package com.littlebridge.nudgey.core.featureflags

import platform.Foundation.NSUserDefaults

/** iOS store for cached config, debug overrides and the anonymous rollout id. */
class UserDefaultsFeatureFlagStore : FeatureFlagLocalStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun anonymousId(): String {
        defaults.stringForKey(KEY_ANONYMOUS_ID)?.let { return it }
        val id = FeatureFlagIds.newAnonymousId()
        defaults.setObject(id, KEY_ANONYMOUS_ID)
        return id
    }

    override fun cachedConfig(): CachedFeatureConfig? {
        defaults.stringForKey(KEY_CONFIG)?.let { raw ->
            FeatureFlagCodec.decodeConfig(raw)?.let { return it }
        }
        val legacy = defaults.stringForKey(KEY_RULES)?.let(FeatureFlagCodec::decodeRules)
            ?: return null
        return CachedFeatureConfig(rules = legacy)
    }

    override fun saveConfig(config: CachedFeatureConfig) {
        defaults.setObject(FeatureFlagCodec.encodeConfig(config), KEY_CONFIG)
        defaults.setObject(FeatureFlagCodec.encodeRules(config.rules), KEY_RULES)
    }

    override fun clearCachedConfig() {
        defaults.removeObjectForKey(KEY_CONFIG)
        defaults.removeObjectForKey(KEY_RULES)
    }

    override fun cachedRules(): List<FeatureFlagRule> =
        defaults.stringForKey(KEY_CONFIG)?.let(FeatureFlagCodec::decodeConfig)?.rules
            ?: defaults.stringForKey(KEY_RULES)?.let(FeatureFlagCodec::decodeRules)
            ?: emptyList()

    override fun saveCachedRules(rules: List<FeatureFlagRule>) {
        val current = cachedConfig() ?: CachedFeatureConfig()
        saveConfig(current.copy(rules = rules))
    }

    override fun overrides(): Map<String, Boolean> =
        defaults.stringForKey(KEY_OVERRIDES)?.let(FeatureFlagCodec::decodeOverrides) ?: emptyMap()

    override fun setOverride(key: String, enabled: Boolean) {
        val updated = overrides().toMutableMap().apply { put(key, enabled) }
        defaults.setObject(FeatureFlagCodec.encodeOverrides(updated), KEY_OVERRIDES)
    }

    override fun clearOverride(key: String) {
        val updated = overrides().toMutableMap().apply { remove(key) }
        defaults.setObject(FeatureFlagCodec.encodeOverrides(updated), KEY_OVERRIDES)
    }

    override fun clearOverrides() {
        defaults.removeObjectForKey(KEY_OVERRIDES)
    }

    private companion object {
        const val KEY_ANONYMOUS_ID = "nudgey_featureflags_anonymous_id"
        const val KEY_CONFIG = "nudgey_featureflags_config_v1"
        const val KEY_RULES = "nudgey_featureflags_rules"
        const val KEY_OVERRIDES = "nudgey_featureflags_overrides"
    }
}
