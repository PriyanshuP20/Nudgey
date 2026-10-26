package com.littlebridge.samplecodebase.core.featureflags

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Local persistence for flag state: cached remote rules, debug overrides and the
 * stable anonymous id used for deterministic rollout bucketing.
 *
 * Implementations are platform-specific (SharedPreferences / NSUserDefaults) and
 * bound via DI — no expect/actual.
 */
interface FeatureFlagLocalStore {
    /** Stable, non-PII id used only for rollout bucketing. */
    fun anonymousId(): String

    fun cachedRules(): List<FeatureFlagRule>
    fun saveCachedRules(rules: List<FeatureFlagRule>)

    fun overrides(): Map<String, Boolean>
    fun setOverride(key: String, enabled: Boolean)
    fun clearOverride(key: String)
    fun clearOverrides()
}

internal object FeatureFlagCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encodeRules(rules: List<FeatureFlagRule>): String =
        json.encodeToString(rules)

    fun decodeRules(raw: String): List<FeatureFlagRule> =
        runCatching { json.decodeFromString<List<FeatureFlagRule>>(raw) }.getOrDefault(emptyList())

    fun encodeOverrides(overrides: Map<String, Boolean>): String =
        json.encodeToString(overrides)

    fun decodeOverrides(raw: String): Map<String, Boolean> =
        runCatching { json.decodeFromString<Map<String, Boolean>>(raw) }.getOrDefault(emptyMap())
}
