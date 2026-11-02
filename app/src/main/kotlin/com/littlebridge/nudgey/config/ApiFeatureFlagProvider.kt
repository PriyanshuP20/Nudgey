package com.littlebridge.nudgey.config

import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlagProvider
import com.littlebridge.nudgey.core.featureflags.FeatureFlagRule
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi

/** Maps the backend content config kill switches onto app feature flags. */
class ApiFeatureFlagProvider(
    private val api: NudgeyApi,
) : FeatureFlagProvider {
    override val id: String = "api"
    override suspend fun fetchRules(anonymousId: String): List<FeatureFlagRule> {
        val flags = api.config().flags
        val resolved = linkedMapOf<Feature, Boolean>()
        // Full feature map (task_13): every flag can be managed server-side.
        Feature.entries.forEach { feature ->
            flags[feature.key]?.let { resolved[feature] = it }
        }
        // Legacy aliases kept for configs written before feature.* keys existed.
        flags["sync.enable"]?.let { if (Feature.SYNC !in resolved) resolved[Feature.SYNC] = it }
        flags["backend.enable"]?.let { if (Feature.BACKEND !in resolved) resolved[Feature.BACKEND] = it }
        return resolved.map { (feature, enabled) -> FeatureFlagRule(feature.key, enabled) }
    }
}
