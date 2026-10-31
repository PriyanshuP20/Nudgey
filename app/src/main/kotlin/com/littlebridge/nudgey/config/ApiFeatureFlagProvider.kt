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
        return buildList {
            flags["sync.enable"]?.let { add(FeatureFlagRule(Feature.SYNC.key, enabled = it)) }
            flags["backend.enable"]?.let { add(FeatureFlagRule(Feature.BACKEND.key, enabled = it)) }
        }
    }
}
