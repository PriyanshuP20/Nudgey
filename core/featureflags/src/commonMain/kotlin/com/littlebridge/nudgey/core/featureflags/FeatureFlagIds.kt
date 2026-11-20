package com.littlebridge.nudgey.core.featureflags

import kotlin.random.Random

/** Stable, opaque identity helpers for rollout bucketing (never PII). */
object FeatureFlagIds {
    /** Disables network-backed features only; local screens keep working. */
    const val GLOBAL_KILL_SWITCH: String = "kill.global"

    fun newAnonymousId(): String = buildString {
        repeat(32) { append(HEX[Random.nextInt(HEX.length)]) }
    }

    private const val HEX = "0123456789abcdef"
}
