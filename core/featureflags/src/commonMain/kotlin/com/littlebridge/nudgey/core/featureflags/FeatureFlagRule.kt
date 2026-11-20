package com.littlebridge.nudgey.core.featureflags

import kotlinx.serialization.Serializable

/**
 * A remote flag rule. Evaluation order:
 * kill switch -> debug override -> version/platform/channel -> allowlist ->
 * prerequisites -> deterministic rollout.
 *
 * [rolloutPercentage] is deterministic per `anonymousId + key` so a user does
 * not flap between enabled/disabled. Version/platform/channel constraints are
 * applied only when the runtime context supplies them, preserving behavior for
 * older builds that send no metadata.
 */
@Serializable
data class FeatureFlagRule(
    val key: String,
    val enabled: Boolean = true,
    val rolloutPercentage: Int = 100,
    val allowlist: List<String> = emptyList(),
    val prerequisites: List<String> = emptyList(),
    /** Emergency disable: wins over local/debug overrides. */
    val killSwitch: Boolean = false,
    val minVersionCode: Int? = null,
    val maxVersionCode: Int? = null,
    val platforms: List<String> = emptyList(),
    val channels: List<String> = emptyList(),
) {
    init {
        require(rolloutPercentage in 0..100) { "$key: rollout must be 0..100" }
        if (minVersionCode != null && maxVersionCode != null) {
            require(minVersionCode <= maxVersionCode) { "$key: minVersionCode > maxVersionCode" }
        }
    }
}
