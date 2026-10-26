package com.littlebridge.samplecodebase.core.featureflags

import kotlinx.coroutines.flow.StateFlow

/**
 * Single entry point for reading and overriding feature flags. The snapshot is
 * reactive, so UI/navigation updates immediately when flags change.
 */
interface FeatureFlags {
    val snapshot: StateFlow<FeatureFlagSnapshot>

    fun isEnabled(feature: Feature): Boolean = snapshot.value.isEnabled(feature)

    fun isOverridden(feature: Feature): Boolean = snapshot.value.isOverridden(feature)

    /** Fetches remote rules (best-effort) and re-evaluates. */
    suspend fun refresh()

    /** Debug-only local override (wins over remote rules). */
    fun setOverride(feature: Feature, enabled: Boolean)

    fun clearOverride(feature: Feature)

    fun clearOverrides()
}
