package com.littlebridge.samplecodebase.core.featureflags

import com.littlebridge.samplecodebase.core.common.AppDispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Default evaluation engine.
 *
 * Precedence: **local override** → **remote rule** (allowlist → prerequisites →
 * deterministic rollout) → **compile-time default**.
 *
 * Remote rules are cached so the app behaves offline and on first launch.
 */
class DefaultFeatureFlags(
    private val provider: FeatureFlagProvider,
    private val store: FeatureFlagLocalStore,
    private val dispatchers: AppDispatchers,
) : FeatureFlags {

    private val _snapshot = MutableStateFlow(evaluate())
    override val snapshot: StateFlow<FeatureFlagSnapshot> = _snapshot.asStateFlow()

    override suspend fun refresh() = withContext(dispatchers.io) {
        val anonymousId = store.anonymousId()
        val rules = runCatching { provider.fetchRules(anonymousId) }.getOrDefault(emptyList())
        if (rules.isNotEmpty()) store.saveCachedRules(rules)
        _snapshot.value = evaluate()
    }

    override fun setOverride(feature: Feature, enabled: Boolean) {
        store.setOverride(feature.key, enabled)
        _snapshot.value = evaluate()
    }

    override fun clearOverride(feature: Feature) {
        store.clearOverride(feature.key)
        _snapshot.value = evaluate()
    }

    override fun clearOverrides() {
        store.clearOverrides()
        _snapshot.value = evaluate()
    }

    private fun evaluate(): FeatureFlagSnapshot {
        val rules = store.cachedRules().associateBy { it.key }
        val overrides = store.overrides()
        val anonymousId = store.anonymousId()
        val cache = mutableMapOf<String, Boolean>()

        fun resolve(key: String, visiting: Set<String>): Boolean {
            cache[key]?.let { return it }
            if (key in visiting) return false // prerequisite cycle → disabled

            val feature = Feature.fromKey(key)
            val rule = rules[key]
            val resolved = if (rule == null) {
                feature?.defaultValue ?: false
            } else {
                val prerequisitesMet = rule.prerequisites.all { resolve(it, visiting + key) }
                when {
                    !rule.enabled -> false
                    rule.allowlist.isNotEmpty() && anonymousId in rule.allowlist -> true
                    !prerequisitesMet -> false
                    rule.rolloutPercentage <= 0 -> false
                    rule.rolloutPercentage >= 100 -> true
                    else -> bucket(anonymousId, key) < rule.rolloutPercentage
                }
            }
            cache[key] = resolved
            return resolved
        }

        val values = Feature.entries.associate { feature ->
            feature.key to (overrides[feature.key] ?: resolve(feature.key, emptySet()))
        }
        return FeatureFlagSnapshot(values = values, overriddenKeys = overrides.keys)
    }

    private fun bucket(anonymousId: String, key: String): Int =
        (("$anonymousId:$key").hashCode() and Int.MAX_VALUE) % 100
}
