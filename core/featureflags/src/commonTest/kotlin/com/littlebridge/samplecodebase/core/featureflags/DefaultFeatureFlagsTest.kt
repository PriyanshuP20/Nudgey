package com.littlebridge.samplecodebase.core.featureflags

import com.littlebridge.samplecodebase.core.common.AppDispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultFeatureFlagsTest {

    private val store = FakeStore()
    private val provider = InMemoryFeatureFlagProvider()
    private val flags = DefaultFeatureFlags(provider, store, TestDispatchers())

    @Test
    fun defaultsApplyWhenNoRulesExist() {
        assertTrue(flags.isEnabled(Feature.HOME))
        assertTrue(flags.isEnabled(Feature.SETTINGS))
        assertFalse(flags.isOverridden(Feature.HOME))
    }

    @Test
    fun remoteRuleCanDisableAFeature() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, enabled = false)))

        flags.refresh()

        assertFalse(flags.isEnabled(Feature.HOME))
    }

    @Test
    fun localOverrideWinsOverRemoteRule() = runTest {
        provider.setRules(listOf(rule(Feature.SETTINGS, enabled = false)))
        flags.refresh()

        flags.setOverride(Feature.SETTINGS, enabled = true)

        assertTrue(flags.isEnabled(Feature.SETTINGS))
        assertTrue(flags.isOverridden(Feature.SETTINGS))

        flags.clearOverride(Feature.SETTINGS)
        assertFalse(flags.isEnabled(Feature.SETTINGS))
    }

    @Test
    fun failedPrerequisiteDisablesDependentFlag() = runTest {
        provider.setRules(
            listOf(
                rule(Feature.HOME, enabled = false),
                rule(Feature.SETTINGS, prerequisites = listOf(Feature.HOME.key)),
            ),
        )

        flags.refresh()

        assertFalse(flags.isEnabled(Feature.SETTINGS))
    }

    @Test
    fun allowlistEnablesRegardlessOfRollout() = runTest {
        provider.setRules(
            listOf(
                FeatureFlagRule(
                    key = Feature.DEEP_LINKS.key,
                    enabled = true,
                    rolloutPercentage = 0,
                    allowlist = listOf(store.anonymousId()),
                ),
            ),
        )

        flags.refresh()

        assertTrue(flags.isEnabled(Feature.DEEP_LINKS))
    }

    @Test
    fun rolloutZeroDisablesAndHundredEnables() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, rolloutPercentage = 0)))
        flags.refresh()
        assertFalse(flags.isEnabled(Feature.HOME))

        provider.setRules(listOf(rule(Feature.HOME, rolloutPercentage = 100)))
        flags.refresh()
        assertTrue(flags.isEnabled(Feature.HOME))
    }

    @Test
    fun cachedRulesAreUsedWhenProviderReturnsNothing() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, enabled = false)))
        flags.refresh()

        provider.setRules(emptyList())
        val offlineFlags = DefaultFeatureFlags(provider, store, TestDispatchers())
        offlineFlags.refresh()

        assertFalse(offlineFlags.isEnabled(Feature.HOME))
    }

    @Test
    fun prerequisiteCyclesDisableTheFlag() = runTest {
        provider.setRules(
            listOf(
                FeatureFlagRule(
                    key = Feature.HOME.key,
                    enabled = true,
                    prerequisites = listOf(Feature.SETTINGS.key),
                ),
                FeatureFlagRule(
                    key = Feature.SETTINGS.key,
                    enabled = true,
                    prerequisites = listOf(Feature.HOME.key),
                ),
            ),
        )

        flags.refresh()

        assertFalse(flags.isEnabled(Feature.HOME))
        assertFalse(flags.isEnabled(Feature.SETTINGS))
    }

    private fun rule(
        feature: Feature,
        enabled: Boolean = true,
        rolloutPercentage: Int = 100,
        allowlist: List<String> = emptyList(),
        prerequisites: List<String> = emptyList(),
    ) = FeatureFlagRule(
        key = feature.key,
        enabled = enabled,
        rolloutPercentage = rolloutPercentage,
        allowlist = allowlist,
        prerequisites = prerequisites,
    )

    private class FakeStore : FeatureFlagLocalStore {
        private val id = FeatureFlagIds.newAnonymousId()
        private var rules: List<FeatureFlagRule> = emptyList()
        private val overrides = mutableMapOf<String, Boolean>()

        override fun anonymousId(): String = id
        override fun cachedRules(): List<FeatureFlagRule> = rules
        override fun saveCachedRules(rules: List<FeatureFlagRule>) { this.rules = rules }
        override fun overrides(): Map<String, Boolean> = overrides.toMap()
        override fun setOverride(key: String, enabled: Boolean) { overrides[key] = enabled }
        override fun clearOverride(key: String) { overrides.remove(key) }
        override fun clearOverrides() { overrides.clear() }
    }

    private class TestDispatchers : AppDispatchers {
        override val main: CoroutineDispatcher = UnconfinedTestDispatcher()
        override val io: CoroutineDispatcher = UnconfinedTestDispatcher()
        override val default: CoroutineDispatcher = UnconfinedTestDispatcher()
    }
}
