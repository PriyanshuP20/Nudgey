package com.littlebridge.samplecodebase.core.featureflags

import kotlinx.serialization.Serializable

/**
 * A remote flag rule. Evaluation order: allowlist → prerequisites → rollout.
 * [rolloutPercentage] is deterministic per `anonymousId + key` so a user does not
 * flap between enabled/disabled.
 */
@Serializable
data class FeatureFlagRule(
    val key: String,
    val enabled: Boolean = true,
    val rolloutPercentage: Int = 100,
    val allowlist: List<String> = emptyList(),
    val prerequisites: List<String> = emptyList(),
)
