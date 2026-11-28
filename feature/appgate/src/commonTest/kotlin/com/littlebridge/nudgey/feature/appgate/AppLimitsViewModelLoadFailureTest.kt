@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
package com.littlebridge.nudgey.feature.appgate

import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlagSnapshot
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppLimitsViewModelLoadFailureTest {

    @Test
    fun `failed load surfaces error state and retry clears it`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeRepository(fail = true)
            val viewModel = viewModel(repository)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.loaded)
            assertTrue(viewModel.state.value.failed)

            repository.fail = false
            viewModel.refresh()
            // The installed-app read runs on Dispatchers.IO; real I/O work is
            // outside the test dispatcher's virtual clock, so let it settle.
            repeat(100) {
                advanceUntilIdle()
                if (!viewModel.state.value.failed) return@repeat
                Thread.sleep(10)
            }

            assertFalse(viewModel.state.value.failed)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun viewModel(repository: AppGateRepository): AppLimitsViewModel {
        val permissions = object : AppGatePermissions {
            override fun usageAccessGranted(): Boolean = true
            override fun overlayGranted(): Boolean = true
            override fun openUsageAccessSettings() = Unit
            override fun openOverlaySettings() = Unit
        }
        val clock = object : ActivityClock {
            override fun elapsedRealtimeMillis(): Long = 0L
            override fun epochMillis(): Long = 1_793_000_000_000L
            override fun localEpochDay(): Long = 20_000L
        }
        val flags = object : FeatureFlags {
            override val snapshot = MutableStateFlow(FeatureFlagSnapshot(emptyMap(), emptySet()))
            override suspend fun refresh(): ConfigRefreshResult = ConfigRefreshResult.NotModified
            override fun setOverride(feature: Feature, enabled: Boolean) = Unit
            override fun clearOverride(feature: Feature) = Unit
            override fun clearOverrides() = Unit
        }
        return AppLimitsViewModel(
            repository = repository,
            usageReader = object : AppGateUsageReader {
                override fun usageTodayMinutes(packageNames: Set<String>): Map<String, Int> = emptyMap()
                override fun foregroundPackage(): String? = null
            },
            installedAppsProvider = object : InstalledAppsProvider {
                override suspend fun launchableApps(): List<InstalledApp> = emptyList()
            },
            permissions = permissions,
            monitorControl = object : AppGateMonitorControl {
                override fun start() = Unit
                override fun stop() = Unit
            },
            clock = clock,
            eligibility = AppGateEligibility(flags, permissions, repository),
            actions = AppGateActions(repository, clock),
        )
    }

    private class FakeRepository(var fail: Boolean) : AppGateRepository {
        private val rules = MutableStateFlow<List<AppLimitRule>>(emptyList())

        override fun observeRules(): Flow<List<AppLimitRule>> = flowOf(emptyList())
        override suspend fun rules(): List<AppLimitRule> {
            if (fail) error("rules unavailable")
            return rules.value
        }

        override suspend fun enabledRules(): List<AppLimitRule> = rules.value.filter { it.enabled }
        override suspend fun rule(packageName: String): AppLimitRule? = rules.value.firstOrNull { it.packageName == packageName }
        override suspend fun upsert(rule: AppLimitRule) = Unit
        override suspend fun delete(packageName: String) = Unit
        override suspend fun setEnabled(packageName: String, enabled: Boolean) = Unit
        override suspend fun setSnooze(packageName: String, untilEpochMillis: Long) = Unit
        override suspend fun setGrace(packageName: String, untilEpochMillis: Long) = Unit
        override suspend fun setPauseUntil(packageName: String, untilEpochMillis: Long) = Unit
        override suspend fun saveUsage(epochDay: Long, packageName: String, minutes: Int) = Unit
        override suspend fun usageFor(epochDay: Long): Map<String, Int> = emptyMap()
        override suspend fun recordEvent(event: AppGateEvent) = Unit
        override suspend fun events(limit: Int): List<AppGateEvent> = emptyList()
        override suspend fun snoozeCountForDay(packageName: String, epochDay: Long): Int = 0
    }
}
