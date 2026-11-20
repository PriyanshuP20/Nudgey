package com.littlebridge.nudgey.core.featureflags

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.JsonElement

/** One remote config payload. Unknown keys are ignored by the evaluator. */
data class FeatureFlagPayload(
    val schemaVersion: Int = FEATURE_CONFIG_SCHEMA_VERSION,
    val revision: Long = 0,
    val etag: String? = null,
    val rules: List<FeatureFlagRule> = emptyList(),
    val values: Map<String, JsonElement> = emptyMap(),
    val killSwitches: Set<String> = emptySet(),
)

sealed interface FeatureFlagFetch {
    data class Payload(val payload: FeatureFlagPayload) : FeatureFlagFetch

    data object NotModified : FeatureFlagFetch
}

/**
 * The **plug-in seam** for remote config. Implement once per backend and bind it in DI:
 * Firebase Remote Config, LaunchDarkly, Unleash, or the Nudgey `/content/config` API.
 */
interface FeatureFlagProvider {
    val id: String

    suspend fun fetchConfig(context: FeatureContext, etag: String?): FeatureFlagFetch
}

/** Default provider: no remote config; flags resolve to defaults + local overrides. */
class NoOpFeatureFlagProvider : FeatureFlagProvider {
    override val id: String = "noop"

    override suspend fun fetchConfig(context: FeatureContext, etag: String?): FeatureFlagFetch =
        FeatureFlagFetch.Payload(FeatureFlagPayload())
}

/** In-memory provider for demos and tests. */
class InMemoryFeatureFlagProvider(
    initialRules: List<FeatureFlagRule> = emptyList(),
) : FeatureFlagProvider {
    private val payload = MutableStateFlow(FeatureFlagPayload(rules = initialRules))

    override val id: String = "in_memory"

    override suspend fun fetchConfig(context: FeatureContext, etag: String?): FeatureFlagFetch =
        FeatureFlagFetch.Payload(payload.value)

    fun setRules(newRules: List<FeatureFlagRule>) {
        payload.value = payload.value.copy(rules = newRules)
    }

    fun setPayload(newPayload: FeatureFlagPayload) {
        payload.value = newPayload
    }
}
