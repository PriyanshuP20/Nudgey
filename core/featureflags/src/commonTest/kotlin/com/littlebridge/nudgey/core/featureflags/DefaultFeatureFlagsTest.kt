package com.littlebridge.nudgey.core.featureflags

import com.littlebridge.nudgey.core.common.AppDispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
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
        assertFalse(flags.isEnabled(Feature.TODAY))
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
    fun killSwitchCannotBeBypassedByOverride() = runTest {
        provider.setPayload(payload(killSwitches = setOf(Feature.HOME.key)))
        flags.refresh()

        flags.setOverride(Feature.HOME, enabled = true)

        assertFalse(flags.isEnabled(Feature.HOME))
    }

    @Test
    fun globalKillSwitchDisablesOnlyNetworkBackedFeatures() = runTest {
        provider.setPayload(payload(killSwitches = setOf(FeatureFlagIds.GLOBAL_KILL_SWITCH)))
        flags.refresh()

        assertFalse(flags.isEnabled(Feature.BACKEND))
        assertFalse(flags.isEnabled(Feature.SYNC))
        assertTrue(flags.isEnabled(Feature.HOME))
        assertTrue(flags.isEnabled(Feature.SETTINGS))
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
    fun versionBoundsAreRespected() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, minVersionCode = 10, maxVersionCode = 20)))
        val old = flagsWithContext(versionCode = 9)
        val current = flagsWithContext(versionCode = 15)
        val future = flagsWithContext(versionCode = 21)

        old.refresh()
        current.refresh()
        future.refresh()

        assertFalse(old.isEnabled(Feature.HOME))
        assertTrue(current.isEnabled(Feature.HOME))
        assertFalse(future.isEnabled(Feature.HOME))
    }

    @Test
    fun channelTargetingDoesNotExcludeClientsWithNoChannel() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, channels = listOf("play"))))

        val oldBuild = flagsWithContext(versionCode = 1, channel = null)
        val playBuild = flagsWithContext(versionCode = 1, channel = "play")
        val sideloadBuild = flagsWithContext(versionCode = 1, channel = "sideload")

        oldBuild.refresh()
        playBuild.refresh()
        sideloadBuild.refresh()

        assertTrue(oldBuild.isEnabled(Feature.HOME))
        assertTrue(playBuild.isEnabled(Feature.HOME))
        assertFalse(sideloadBuild.isEnabled(Feature.HOME))
    }

    @Test
    fun typedValuesUseDefaultsAndRemoteValues() = runTest {
        assertEquals(25, flags.value(FeatureParams.FOCUS_DEFAULT_MINUTES))

        provider.setPayload(
            payload(
                values = mapOf(
                    FeatureParams.FOCUS_DEFAULT_MINUTES.key to JsonPrimitive(45),
                    FeatureParams.FOCUS_SOUND.key to JsonPrimitive("ocean"),
                ),
            ),
        )
        flags.refresh()

        assertEquals(45, flags.value(FeatureParams.FOCUS_DEFAULT_MINUTES))
        assertEquals("ocean", flags.value(FeatureParams.FOCUS_SOUND))
    }

    @Test
    fun invalidTypedValueIsRejectedAndDefaultRemains() = runTest {
        provider.setPayload(
            payload(
                values = mapOf(
                    FeatureParams.FOCUS_DEFAULT_MINUTES.key to JsonPrimitive(999),
                ),
            ),
        )

        val result = flags.refresh()

        assertIs<ConfigRefreshResult.Invalid>(result)
        assertEquals(25, flags.value(FeatureParams.FOCUS_DEFAULT_MINUTES))
    }

    @Test
    fun cachedRulesAreUsedWhenProviderFails() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, enabled = false)))
        flags.refresh()

        val failing = DefaultFeatureFlags(
            provider = object : FeatureFlagProvider {
                override val id = "failing"
                override suspend fun fetchConfig(
                    context: FeatureContext,
                    etag: String?,
                ): FeatureFlagFetch = error("offline")
            },
            store = store,
            dispatchers = TestDispatchers(),
        )
        assertIs<ConfigRefreshResult.Failed>(failing.refresh())

        assertFalse(failing.isEnabled(Feature.HOME))
    }

    @Test
    fun notModifiedKeepsCurrentConfig() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, enabled = false)))
        flags.refresh()
        assertFalse(flags.isEnabled(Feature.HOME))

        val scripted = DefaultFeatureFlags(
            provider = object : FeatureFlagProvider {
                override val id = "scripted"
                override suspend fun fetchConfig(
                    context: FeatureContext,
                    etag: String?,
                ): FeatureFlagFetch = FeatureFlagFetch.NotModified
            },
            store = store,
            dispatchers = TestDispatchers(),
        )

        assertIs<ConfigRefreshResult.NotModified>(scripted.refresh())
        assertFalse(scripted.isEnabled(Feature.HOME))
    }

    @Test
    fun validEmptyConfigClearsCachedRules() = runTest {
        provider.setRules(listOf(rule(Feature.HOME, enabled = false)))
        flags.refresh()
        assertFalse(flags.isEnabled(Feature.HOME))

        provider.setPayload(FeatureFlagPayload(revision = 2))
        val result = flags.refresh()

        assertIs<ConfigRefreshResult.Empty>(result)
        assertTrue(flags.isEnabled(Feature.HOME))
    }

    @Test
    fun prerequisiteCyclesAreRejected() = runTest {
        provider.setRules(
            listOf(
                FeatureFlagRule(key = Feature.HOME.key, prerequisites = listOf(Feature.SETTINGS.key)),
                FeatureFlagRule(key = Feature.SETTINGS.key, prerequisites = listOf(Feature.HOME.key)),
            ),
        )

        val result = flags.refresh()

        assertIs<ConfigRefreshResult.Invalid>(result)
        assertTrue(flags.isEnabled(Feature.HOME))
    }

    @Test
    fun unsupportedSchemaIsRejected() = runTest {
        provider.setPayload(payload(schemaVersion = FEATURE_CONFIG_SCHEMA_VERSION + 1))

        val result = flags.refresh()

        assertIs<ConfigRefreshResult.Invalid>(result)
    }

    private fun flagsWithContext(
        versionCode: Int?,
        channel: String? = "play",
    ) = DefaultFeatureFlags(
        provider = provider,
        store = store,
        dispatchers = TestDispatchers(),
        contextProvider = FeatureContextProvider {
            FeatureContext(
                anonymousId = store.anonymousId(),
                versionCode = versionCode,
                platform = "android",
                channel = channel,
            )
        },
    )

    private fun payload(
        schemaVersion: Int = FEATURE_CONFIG_SCHEMA_VERSION,
        revision: Long = 1,
        rules: List<FeatureFlagRule> = emptyList(),
        values: Map<String, kotlinx.serialization.json.JsonElement> = emptyMap(),
        killSwitches: Set<String> = emptySet(),
    ) = FeatureFlagPayload(
        schemaVersion = schemaVersion,
        revision = revision,
        rules = rules,
        values = values,
        killSwitches = killSwitches,
    )

    private fun rule(
        feature: Feature,
        enabled: Boolean = true,
        rolloutPercentage: Int = 100,
        allowlist: List<String> = emptyList(),
        prerequisites: List<String> = emptyList(),
        minVersionCode: Int? = null,
        maxVersionCode: Int? = null,
        platforms: List<String> = emptyList(),
        channels: List<String> = emptyList(),
    ) = FeatureFlagRule(
        key = feature.key,
        enabled = enabled,
        rolloutPercentage = rolloutPercentage,
        allowlist = allowlist,
        prerequisites = prerequisites,
        minVersionCode = minVersionCode,
        maxVersionCode = maxVersionCode,
        platforms = platforms,
        channels = channels,
    )

    private class FakeStore : FeatureFlagLocalStore {
        private val id = FeatureFlagIds.newAnonymousId()
        private var config: CachedFeatureConfig? = null
        private val overrides = mutableMapOf<String, Boolean>()

        override fun anonymousId(): String = id
        override fun cachedRules(): List<FeatureFlagRule> = config?.rules ?: emptyList()
        override fun saveCachedRules(rules: List<FeatureFlagRule>) {
            config = (config ?: CachedFeatureConfig()).copy(rules = rules)
        }

        override fun cachedConfig(): CachedFeatureConfig? = config
        override fun saveConfig(config: CachedFeatureConfig) { this.config = config }
        override fun clearCachedConfig() { config = null }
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
