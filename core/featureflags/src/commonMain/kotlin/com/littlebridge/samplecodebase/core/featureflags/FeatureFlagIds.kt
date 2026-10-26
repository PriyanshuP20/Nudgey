package com.littlebridge.samplecodebase.core.featureflags

import kotlin.random.Random

/** Stable, opaque identity helpers for rollout bucketing (never PII). */
object FeatureFlagIds {
    fun newAnonymousId(): String = buildString {
        repeat(32) { append(HEX[Random.nextInt(HEX.length)]) }
    }

    private const val HEX = "0123456789abcdef"
}
