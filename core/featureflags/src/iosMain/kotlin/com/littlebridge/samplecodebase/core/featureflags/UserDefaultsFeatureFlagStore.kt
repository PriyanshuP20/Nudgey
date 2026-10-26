package com.littlebridge.samplecodebase.core.featureflags

import platform.Foundation.NSUserDefaults

/** iOS store for cached rules, debug overrides and the anonymous rollout id. */
class UserDefaultsFeatureFlagStore : FeatureFlagLocalStore {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun anonymousId(): String {
        defaults.stringForKey(KEY_ANONYMOUS_ID)?.let { return it }
        val id = FeatureFlagIds.newAnonymousId()
        defaults.setObject(id, KEY_ANONYMOUS_ID)
        return id
    }

    override fun cachedRules(): List<FeatureFlagRule> =
        defaults.stringForKey(KEY_RULES)?.let(FeatureFlagCodec::decodeRules) ?: emptyList()

    override fun saveCachedRules(rules: List<FeatureFlagRule>) {
        defaults.setObject(FeatureFlagCodec.encodeRules(rules), KEY_RULES)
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
        const val KEY_ANONYMOUS_ID = "samplecodebase_featureflags_anonymous_id"
        const val KEY_RULES = "samplecodebase_featureflags_rules"
        const val KEY_OVERRIDES = "samplecodebase_featureflags_overrides"
    }
}
