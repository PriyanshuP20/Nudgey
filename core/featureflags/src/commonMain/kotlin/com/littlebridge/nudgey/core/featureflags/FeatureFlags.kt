package com.littlebridge.nudgey.core.featureflags

import kotlinx.coroutines.flow.StateFlow

/**
 * Single entry point for reading and overriding feature flags. The snapshot is
 * reactive, so UI/navigation updates immediately when flags or values change.
 */
interface FeatureFlags {
    val snapshot: StateFlow<FeatureFlagSnapshot>

    fun isEnabled(feature: Feature): Boolean = snapshot.value.isEnabled(feature)

    fun isOverridden(feature: Feature): Boolean = snapshot.value.isOverridden(feature)

    /** Typed remote parameter with validation + compile-time default fallback. */
    fun <T> value(param: FeatureParam<T>): T = snapshot.value.value(param)

    /** Fetches remote config (best-effort) and re-evaluates. */
    suspend fun refresh(): ConfigRefreshResult

    /** Last-known pipeline health for the debug diagnostics panel. */
    fun diagnostics(): FeatureFlagDiagnostics = FeatureFlagDiagnostics()

    /** Stable, non-PII rollout id; empty when a store does not expose one. */
    fun anonymousId(): String = ""

    /** Debug-only local override (wins over remote rules, never over kill switches). */
    fun setOverride(feature: Feature, enabled: Boolean)

    fun clearOverride(feature: Feature)

    fun clearOverrides()

    /** Escape hatch: clears overrides and cached remote config, restoring defaults. */
    fun resetAll() = clearOverrides()
}

sealed interface ConfigRefreshResult {
    data class Updated(val revision: Long) : ConfigRefreshResult

    data object NotModified : ConfigRefreshResult

    /** A valid config with no rules/values/kill switches cleared the cache. */
    data object Empty : ConfigRefreshResult

    data class Invalid(val reason: String) : ConfigRefreshResult

    data class Failed(val error: Throwable?) : ConfigRefreshResult
}
