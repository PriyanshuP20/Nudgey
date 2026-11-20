package com.littlebridge.nudgey.core.data

import com.littlebridge.nudgey.core.data.content.BackendMaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.MaintenanceCache
import com.littlebridge.nudgey.core.domain.content.MaintenancePolicy
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlagSnapshot
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.network.api.nudgey.ContentConfigDto
import com.littlebridge.nudgey.core.network.api.nudgey.MaintenancePolicyDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BackendMaintenanceRepositoryTest {

    @Test
    fun `successful refresh maps and caches the policy`() = runTest {
        val cache = FakeCache()
        val repository = repository(FakeFlags(remote = true), cache) {
            config(
                revision = 7,
                maintenance = MaintenancePolicyDto(
                    enabled = true,
                    message = mapOf("en" to "Back at 10"),
                    recoveryAtEpochMillis = 1_700_000_000_000,
                    retryAfterSeconds = 30,
                ),
            )
        }

        val policy = assertNotNull(repository.refresh())

        assertTrue(policy.enabled)
        assertEquals("Back at 10", policy.message["en"])
        assertEquals(30, policy.retryAfterSeconds)
        assertEquals(7, policy.revision)
        assertEquals(1_000L, policy.fetchedAtEpochMillis)
        assertEquals(policy, cache.saved)
        assertTrue(policy.isActive(nowEpochMillis = 2_000L))
    }

    @Test
    fun `a valid config without maintenance clears the cached state`() = runTest {
        val cache = FakeCache().apply {
            saved = MaintenancePolicy(
                enabled = true,
                message = emptyMap(),
                recoveryAtEpochMillis = null,
                retryAfterSeconds = 60,
                revision = 3,
                fetchedAtEpochMillis = 1_000,
            )
        }
        val repository = repository(FakeFlags(remote = true), cache) {
            config(revision = 4, maintenance = null)
        }

        val policy = assertNotNull(repository.refresh())

        assertFalse(policy.enabled)
        assertEquals(4, policy.revision)
        assertFalse(policy.isActive(nowEpochMillis = 2_000L))
    }

    @Test
    fun `offline refresh keeps the cached policy`() = runTest {
        val cache = FakeCache().apply {
            saved = MaintenancePolicy(
                enabled = true,
                message = mapOf("en" to "Cached"),
                recoveryAtEpochMillis = null,
                retryAfterSeconds = 45,
                revision = 3,
                fetchedAtEpochMillis = 1_000,
            )
        }
        val repository = repository(FakeFlags(remote = true), cache) { error("offline") }

        assertEquals("Cached", assertNotNull(repository.refresh()).message["en"])
        assertEquals(3, repository.policy.value?.revision)
    }

    @Test
    fun `remote content disabled keeps the cached policy`() = runTest {
        val cache = FakeCache().apply {
            saved = MaintenancePolicy(
                enabled = true,
                message = emptyMap(),
                recoveryAtEpochMillis = null,
                retryAfterSeconds = 60,
                revision = 2,
                fetchedAtEpochMillis = 1_000,
            )
        }
        val repository = repository(FakeFlags(remote = false), cache) {
            error("should not be called")
        }

        assertEquals(2, assertNotNull(repository.refresh()).revision)
    }

    @Test
    fun `no cache and no config yields no policy`() = runTest {
        val repository = repository(FakeFlags(remote = true), cache = null) { null }

        assertNull(repository.policy.value)
        assertNull(repository.refresh())
    }

    @Test
    fun `cached enabled state expires after the ttl`() {
        val policy = MaintenancePolicy(
            enabled = true,
            message = emptyMap(),
            recoveryAtEpochMillis = null,
            retryAfterSeconds = 60,
            revision = 1,
            fetchedAtEpochMillis = 0,
        )

        assertTrue(policy.isActive(nowEpochMillis = MaintenancePolicy.CACHE_TTL_MILLIS))
        assertFalse(policy.isActive(nowEpochMillis = MaintenancePolicy.CACHE_TTL_MILLIS + 1))
    }

    private fun repository(
        flags: FeatureFlags,
        cache: MaintenanceCache?,
        fetch: suspend () -> ContentConfigDto?,
    ) = BackendMaintenanceRepository(
        fetchConfig = fetch,
        featureFlags = flags,
        cache = cache,
        now = { 1_000L },
    )

    private fun config(revision: Int, maintenance: MaintenancePolicyDto?) = ContentConfigDto(
        revision = revision,
        maintenance = maintenance,
    )

    private class FakeCache : MaintenanceCache {
        var saved: MaintenancePolicy? = null

        override fun load(): MaintenancePolicy? = saved
        override fun save(policy: MaintenancePolicy) {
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
