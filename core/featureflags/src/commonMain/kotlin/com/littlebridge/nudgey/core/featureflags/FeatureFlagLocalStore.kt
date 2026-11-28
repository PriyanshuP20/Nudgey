package com.littlebridge.nudgey.core.featureflags

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

const val FEATURE_CONFIG_SCHEMA_VERSION: Int = 1

/**
 * One atomic cache entry: the whole evaluated config plus the ETag used to
 * revalidate it. Keeping the revision lets the engine distinguish "unchanged"
 * from "valid empty" and replace stale rules even when the new rule set is empty.
 */
@Serializable
data class CachedFeatureConfig(
    val schemaVersion: Int = FEATURE_CONFIG_SCHEMA_VERSION,
    val revision: Long = 0,
    val etag: String? = null,
    val rules: List<FeatureFlagRule> = emptyList(),
    val values: Map<String, JsonElement> = emptyMap(),
    val killSwitches: Set<String> = emptySet(),
    val fetchedAtEpochMillis: Long = 0L,
)

/**
 * Local persistence for config state: cached rules/values/ETag, debug overrides
 * and the stable anonymous id used for deterministic rollout bucketing.
 *
 * Implementations are platform-specific (SharedPreferences / NSUserDefaults) and
 * bound via DI — no expect/actual.
 */
interface FeatureFlagLocalStore {
    /** Stable, non-PII id used only for rollout bucketing. */
    fun anonymousId(): String

    fun cachedRules(): List<FeatureFlagRule>
    fun saveCachedRules(rules: List<FeatureFlagRule>)

    /** Full cache entry (revision + ETag + typed values + kill switches). */
    fun cachedConfig(): CachedFeatureConfig?

    fun saveConfig(config: CachedFeatureConfig)

    /** Removes cached remote rules/values/kill switches, keeping local overrides. */
    fun clearCachedConfig()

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

    fun encodeConfig(config: CachedFeatureConfig): String =
        json.encodeToString(config)

    fun decodeConfig(raw: String): CachedFeatureConfig? =
        runCatching { json.decodeFromString<CachedFeatureConfig>(raw) }.getOrNull()

    fun encodeOverrides(overrides: Map<String, Boolean>): String =
        json.encodeToString(overrides)

    fun decodeOverrides(raw: String): Map<String, Boolean> =
        runCatching { json.decodeFromString<Map<String, Boolean>>(raw) }.getOrDefault(emptyMap())
}
