package com.littlebridge.nudgey.feature.appgate

import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlagSnapshot
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The monitor used to require usage access **and** overlay access, so a user who
 * never granted overlays got no nudges at all. Usage access is now the only hard
 * requirement: interventions degrade to notifications.
 */
class AppGateEligibilityTest {

    private val rule = AppLimitRule(
        id = "limited",
        packageName = "com.example.limited",
        appLabel = "Limited",
        mode = AppLimitMode.NUDGE,
        dailyLimitMinutes = 30,
    )

    @Test
    fun `monitoring runs with usage access alone so nudges survive a missing overlay`() {
        val eligibility = eligibility(usage = true, overlay = false, rules = listOf(rule))

        assertTrue(eligibility.hasUsageAccess())
        assertFalse(eligibility.canOverlay())
        assertTrue(eligibility.canMonitor(listOf(rule)))
    }

    @Test
    fun `monitoring stays off without usage access even when overlays are granted`() {
        val eligibility = eligibility(usage = false, overlay = true, rules = listOf(rule))

        assertFalse(eligibility.canMonitor(listOf(rule)))
    }

    @Test
    fun `disabled rules do not start the monitor`() {
        val disabled = rule.copy(enabled = false)
        val eligibility = eligibility(usage = true, overlay = true, rules = listOf(disabled))

        assertFalse(eligibility.canMonitor(listOf(disabled)))
        assertFalse(eligibility.canMonitor(emptyList()))
    }

    @Test
    fun `feature kill switch still wins over granted permissions`() {
        val eligibility = eligibility(usage = true, overlay = true, rules = listOf(rule), featureEnabled = false)

        assertFalse(eligibility.canMonitor(listOf(rule)))
    }

    private fun eligibility(
        usage: Boolean,
        overlay: Boolean,
        rules: List<AppLimitRule>,
        featureEnabled: Boolean = true,
    ): AppGateEligibility = AppGateEligibility(
        featureFlags = FakeFlags(featureEnabled),
        permissions = FakePermissions(usage, overlay),
        repository = FakeRepository(rules),
    )

    private class FakeFlags(enabled: Boolean) : FeatureFlags {
        override val snapshot = MutableStateFlow(
            FeatureFlagSnapshot(
                values = mapOf(
                    Feature.APP_GATE.key to enabled,
                    Feature.APP_GATE_HARD.key to true,
                ),
                overriddenKeys = emptySet(),
            ),
        )

        override suspend fun refresh(): ConfigRefreshResult = ConfigRefreshResult.NotModified

        override fun setOverride(feature: Feature, enabled: Boolean) = Unit

        override fun clearOverride(feature: Feature) = Unit

        override fun clearOverrides() = Unit
    }

    private class FakePermissions(
        private val usage: Boolean,
        private val overlay: Boolean,
    ) : AppGatePermissions {
        override fun usageAccessGranted(): Boolean = usage

        override fun overlayGranted(): Boolean = overlay

        override fun notificationsGranted(): Boolean = true

        override fun requestNotifications() = error("not used")

        override fun openUsageAccessSettings() = error("not used")

        override fun openOverlaySettings() = error("not used")
    }

    private class FakeRepository(private val rules: List<AppLimitRule>) : AppGateRepository {
        override fun observeRules(): Flow<List<AppLimitRule>> = flowOf(rules)

        override suspend fun rules(): List<AppLimitRule> = rules

        override suspend fun enabledRules(): List<AppLimitRule> = rules.filter { it.enabled }

        override suspend fun rule(packageName: String): AppLimitRule? =
            rules.firstOrNull { it.packageName == packageName }

        override suspend fun upsert(rule: AppLimitRule) = error("not used")

        override suspend fun delete(packageName: String) = error("not used")

        override suspend fun setEnabled(packageName: String, enabled: Boolean) = error("not used")

        override suspend fun setSnooze(packageName: String, untilEpochMillis: Long) = error("not used")

        override suspend fun setGrace(packageName: String, untilEpochMillis: Long) = error("not used")

        override suspend fun setPauseUntil(packageName: String, untilEpochMillis: Long) = error("not used")

        override suspend fun saveUsage(epochDay: Long, packageName: String, minutes: Int) = error("not used")

        override suspend fun usageFor(epochDay: Long): Map<String, Int> = error("not used")

        override suspend fun recordEvent(event: AppGateEvent) = error("not used")

        override suspend fun events(limit: Int): List<AppGateEvent> = error("not used")

        override suspend fun snoozeCountForDay(packageName: String, epochDay: Long): Int = error("not used")
    }
}
