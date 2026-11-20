package com.littlebridge.nudgey.core.data

import com.littlebridge.nudgey.core.data.content.BackendUpdatePolicyRepository
import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyCache
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlagSnapshot
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.AppUpdatePolicyDto
import com.littlebridge.nudgey.core.network.api.nudgey.ContentConfigDto
import com.littlebridge.nudgey.core.network.api.nudgey.PlatformUpdateDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BackendUpdatePolicyRepositoryTest {

    @Test
    fun `successful refresh populates and persists the policy`() = runTest {
        val cache = FakeCache()
        val repository = repository(FakeFlags(remote = true), cache) { config() }

        val policy = assertNotNull(repository.refresh())

        assertEquals("1.2.0", policy.minSupportedVersion)
        assertEquals("1.2.0", cache.saved?.minSupportedVersion)
        assertEquals("1.2.0", repository.policy.value?.minSupportedVersion)
    }

    @Test
    fun `offline refresh keeps the cached policy`() = runTest {
        val cache = FakeCache()
        val online = repository(FakeFlags(remote = true), cache) { config() }
        assertNotNull(online.refresh())

        val offline = repository(FakeFlags(remote = true), cache) { error("offline") }

        assertEquals("1.2.0", offline.policy.value?.minSupportedVersion)
        assertEquals("1.2.0", assertNotNull(offline.refresh()).minSupportedVersion)
    }

    @Test
    fun `disabled remote content still serves the cached policy`() = runTest {
        val cache = FakeCache()
        val online = repository(FakeFlags(remote = true), cache) { config() }
        assertNotNull(online.refresh())

        val disabled = repository(FakeFlags(remote = false), cache) { error("should not be called") }

        assertEquals("1.2.0", assertNotNull(disabled.refresh()).minSupportedVersion)
        assertEquals("1.2.0", disabled.policy.value?.minSupportedVersion)
    }

    @Test
    fun `empty config does not overwrite a cached policy`() = runTest {
        val cache = FakeCache()
        val online = repository(FakeFlags(remote = true), cache) { config() }
        assertNotNull(online.refresh())

        val empty = repository(FakeFlags(remote = true), cache) { ContentConfigDto() }

        assertEquals("1.2.0", assertNotNull(empty.refresh()).minSupportedVersion)
        assertEquals("1.2.0", cache.saved?.minSupportedVersion)
    }

    @Test
    fun `no cache and no config yields no policy`() = runTest {
        val repository = repository(FakeFlags(remote = true), cache = null) { null }

        assertNull(repository.policy.value)
        assertNull(repository.refresh())
    }

    @Test
    fun `refresh maps version codes and policy controls`() = runTest {
        val repository = repository(FakeFlags(remote = true), cache = null) {
            ContentConfigDto(
                revision = 12,
                updatePolicy = AppUpdatePolicyDto(
                    android = PlatformUpdateDto(
                        minSupportedVersionCode = 5,
                        softPromptVersionCode = 7,
                        latestVersionCode = 9,
                        latestVersionName = "1.4.0",
                        forceUpdateEnabled = true,
                        softUpdateEnabled = false,
                        title = mapOf("en" to "Update"),
                        message = mapOf("en" to "Please update"),
                        fallbackUrl = "https://example.com",
                        remindAfterHours = 12,
                        maxPromptsPerVersion = 2,
                        channels = listOf("play"),
                    ),
                ),
            )
        }

        val policy = assertNotNull(repository.refresh())

        assertEquals(5, policy.minSupportedVersionCode)
        assertEquals(7, policy.softPromptVersionCode)
        assertEquals(9, policy.latestVersionCode)
        assertEquals("1.4.0", policy.latestVersionName)
        assertTrue(policy.forceUpdateEnabled)
        assertFalse(policy.softUpdateEnabled)
        assertEquals("Please update", policy.message["en"])
        assertEquals("https://example.com", policy.fallbackUrl)
        assertEquals(12, policy.remindAfterHours)
        assertEquals(2, policy.maxPromptsPerVersion)
        assertEquals(listOf("play"), policy.channels)
        assertEquals(12, policy.revision)
    }

    private fun repository(
        flags: FeatureFlags,
        cache: UpdatePolicyCache?,
        fetch: suspend () -> ContentConfigDto?,
    ) = BackendUpdatePolicyRepository(fetchConfig = fetch, featureFlags = flags, cache = cache)

    private fun config() = ContentConfigDto(
        updatePolicy = AppUpdatePolicyDto(
            android = PlatformUpdateDto(
                minSupportedVersion = "1.2.0",
                softPromptVersion = "1.2.0",
                latestVersion = "1.2.0",
                storeUrl = "https://play.google.com/store/apps/details?id=com.littlebridge.nudgey",
                releaseNotes = listOf("Fixes"),
            ),
        ),
    )

    private class FakeCache : UpdatePolicyCache {
        var saved: AppUpdatePolicy? = null

        override fun load(): AppUpdatePolicy? = saved
        override fun save(policy: AppUpdatePolicy) {
            saved = policy
        }
    }

    private class FakeFlags(remote: Boolean) : FeatureFlags {
        override val snapshot: StateFlow<FeatureFlagSnapshot> = MutableStateFlow(
            FeatureFlagSnapshot(
                values = mapOf(Feature.CONTENT_REMOTE.key to remote),
                overriddenKeys = emptySet(),
            ),
        )

        override suspend fun refresh(): ConfigRefreshResult = ConfigRefreshResult.NotModified
        override fun setOverride(feature: Feature, enabled: Boolean) = Unit
        override fun clearOverride(feature: Feature) = Unit
        override fun clearOverrides() = Unit
    }
}
