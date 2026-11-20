package com.littlebridge.nudgey.core.featureflags

import kotlinx.serialization.json.JsonElement

/** Immutable, evaluated flag and parameter state. */
data class FeatureFlagSnapshot(
    val values: Map<String, Boolean>,
    val overriddenKeys: Set<String>,
    val configValues: Map<String, JsonElement> = emptyMap(),
    val killSwitches: Set<String> = emptySet(),
    val revision: Long = 0,
    val rules: Map<String, FeatureFlagRule> = emptyMap(),
) {
    fun isEnabled(feature: Feature): Boolean =
        values[feature.key] ?: feature.defaultValue

    fun isOverridden(feature: Feature): Boolean =
        feature.key in overriddenKeys

    /** Parses + validates the remote value; falls back to the registered default. */
    fun <T> value(param: FeatureParam<T>): T {
        val parsed = configValues[param.key]?.let(param::parse) ?: return param.defaultValue
        return if (param.isValid(parsed)) parsed else param.defaultValue
    }
}
