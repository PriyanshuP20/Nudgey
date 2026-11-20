package com.littlebridge.nudgey.config

import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureContext
import com.littlebridge.nudgey.core.featureflags.FeatureFlagFetch
import com.littlebridge.nudgey.core.featureflags.FeatureFlagPayload
import com.littlebridge.nudgey.core.featureflags.FeatureFlagProvider
import com.littlebridge.nudgey.core.featureflags.FeatureFlagRule
import com.littlebridge.nudgey.core.network.api.nudgey.ConfigFetchResult
import com.littlebridge.nudgey.core.network.api.nudgey.ContentConfigDto
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

/**
 * Maps `/v1/content/config` onto the flag engine.
 *
 * Explicit `rules` win over the legacy boolean `flags` map. Unknown keys are
 * ignored by the engine; values and kill switches are carried through.
 */
class ApiFeatureFlagProvider(
    private val api: NudgeyApi,
) : FeatureFlagProvider {
    override val id: String = "api"

    override suspend fun fetchConfig(context: FeatureContext, etag: String?): FeatureFlagFetch {
        val result = api.configFetch(
            etag = etag,
            versionCode = context.versionCode,
            versionName = context.versionName,
            platform = context.platform,
            channel = context.channel,
        )
        return when (result) {
            ConfigFetchResult.NotModified -> FeatureFlagFetch.NotModified
            is ConfigFetchResult.Updated ->
                FeatureFlagFetch.Payload(result.config.toFeatureFlagPayload(result.etag))
        }
    }
}

internal fun ContentConfigDto.toFeatureFlagPayload(etag: String?): FeatureFlagPayload {
    val rules = linkedMapOf<String, FeatureFlagRule>()

    this.rules.forEach { dto ->
        rules[dto.key] = FeatureFlagRule(
            key = dto.key,
            enabled = dto.enabled,
            rolloutPercentage = dto.rollout,
            allowlist = dto.allowlist,
            prerequisites = dto.prerequisites,
            killSwitch = dto.killSwitch,
            minVersionCode = dto.minVersionCode,
            maxVersionCode = dto.maxVersionCode,
            platforms = dto.platforms,
            channels = dto.channels,
        )
    }

    Feature.entries.forEach { feature ->
        if (feature.key !in rules) {
            flags[feature.key]?.let { enabled ->
                rules[feature.key] = FeatureFlagRule(key = feature.key, enabled = enabled)
            }
        }
    }
    // Legacy aliases kept for configs written before feature.* keys existed.
    flags["sync.enable"]?.let { enabled ->
        if (Feature.SYNC.key !in rules) {
            rules[Feature.SYNC.key] = FeatureFlagRule(Feature.SYNC.key, enabled = enabled)
        }
    }
    flags["backend.enable"]?.let { enabled ->
        if (Feature.BACKEND.key !in rules) {
            rules[Feature.BACKEND.key] = FeatureFlagRule(Feature.BACKEND.key, enabled = enabled)
        }
    }

    return FeatureFlagPayload(
        schemaVersion = schemaVersion,
        revision = revision.toLong(),
        etag = etag,
        rules = rules.values.toList(),
        values = values,
        killSwitches = killSwitches.killSwitchKeys(),
    )
}

/** Accepts the legacy object map and the new string array. */
internal fun JsonElement?.killSwitchKeys(): Set<String> = when (this) {
    is JsonArray -> mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.toSet()
    is JsonObject -> filterValues { (it as? JsonPrimitive)?.booleanOrNull == true }.keys
    else -> emptySet()
}
