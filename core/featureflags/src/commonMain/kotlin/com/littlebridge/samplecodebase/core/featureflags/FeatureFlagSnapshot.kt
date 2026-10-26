package com.littlebridge.samplecodebase.core.featureflags

/** Immutable, evaluated flag state. */
data class FeatureFlagSnapshot(
    val values: Map<String, Boolean>,
    val overriddenKeys: Set<String>,
) {
    fun isEnabled(feature: Feature): Boolean =
        values[feature.key] ?: feature.defaultValue

    fun isOverridden(feature: Feature): Boolean =
        feature.key in overriddenKeys
}
