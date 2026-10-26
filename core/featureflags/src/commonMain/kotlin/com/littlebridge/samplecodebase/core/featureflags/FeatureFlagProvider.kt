package com.littlebridge.samplecodebase.core.featureflags

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * The **plug-in seam** for flag rules. Implement once per backend and bind it in DI:
 * Firebase Remote Config, LaunchDarkly, Unleash, or a custom `/feature-flags` API.
 * Returning an empty list means "use cached rules / defaults".
 */
interface FeatureFlagProvider {
    val id: String
    suspend fun fetchRules(anonymousId: String): List<FeatureFlagRule>
}

/** Default provider: no remote rules; flags resolve to defaults + local overrides. */
class NoOpFeatureFlagProvider : FeatureFlagProvider {
    override val id: String = "noop"
    override suspend fun fetchRules(anonymousId: String): List<FeatureFlagRule> = emptyList()
}

/** In-memory provider for demos and tests. */
class InMemoryFeatureFlagProvider(
    initialRules: List<FeatureFlagRule> = emptyList(),
) : FeatureFlagProvider {
    private val rules = MutableStateFlow(initialRules)
    override val id: String = "in_memory"
    override suspend fun fetchRules(anonymousId: String): List<FeatureFlagRule> = rules.value

    fun setRules(newRules: List<FeatureFlagRule>) {
        rules.value = newRules
    }
}
