package com.littlebridge.nudgey.health

import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityContentSnapshot
import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import com.littlebridge.nudgey.core.domain.content.MaintenancePolicy
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.StaticContentSnapshot
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlagSnapshot
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A failed remote config fetch at launch (a cold backend, a timeout) marks the
 * shell degraded, and the banner then stays up until something refreshes the
 * health snapshot again. These tests pin the self-healing behaviour.
 */
class AppHealthControllerTest {

    @Test
    fun `a degraded backend clears itself once a later refresh succeeds`() = runTest {
        val flags = ScriptedFeatureFlags(
            ConfigRefreshResult.Failed(IllegalStateException("cold start")),
            ConfigRefreshResult.Failed(IllegalStateException("still warming")),
            ConfigRefreshResult.NotModified,
        )
        val controller = controller(flags)

        controller.refresh(force = true, isOnline = true)
        assertTrue(
            "a failed config fetch must mark the backend degraded",
            controller.backendDegraded.value,
        )

        controller.recheckWhileDegraded(online = { true })

        assertFalse(controller.backendDegraded.value)
        assertEquals("one launch attempt plus two rechecks", 3, flags.refreshCount)
    }

    @Test
    fun `recheck stops without retrying while offline`() = runTest {
        val flags = ScriptedFeatureFlags(
            ConfigRefreshResult.Failed(IllegalStateException("cold start")),
            ConfigRefreshResult.NotModified,
        )
        val controller = controller(flags)

        controller.refresh(force = true, isOnline = true)
        controller.recheckWhileDegraded(online = { false })

        assertTrue(controller.backendDegraded.value)
        assertEquals(1, flags.refreshCount)
    }

    @Test
    fun `a successful launch refresh never marks the backend degraded`() = runTest {
        val flags = ScriptedFeatureFlags(ConfigRefreshResult.NotModified)
        val controller = controller(flags)

        controller.refresh(force = true, isOnline = true)

        assertFalse(controller.backendDegraded.value)
    }

    @Test
    fun `recheck does nothing while the backend is healthy`() = runTest {
        val flags = ScriptedFeatureFlags(ConfigRefreshResult.NotModified)
        val controller = controller(flags)

        controller.refresh(force = true, isOnline = true)
        controller.recheckWhileDegraded(online = { true })

        assertEquals(1, flags.refreshCount)
    }

    @Test
    fun `recheck stops when the device goes offline mid-loop`() = runTest {
        val flags = ScriptedFeatureFlags(
            ConfigRefreshResult.Failed(IllegalStateException("cold start")),
            ConfigRefreshResult.Failed(IllegalStateException("still offline")),
        )
        val controller = controller(flags)
        var onlineChecks = 0

        controller.refresh(force = true, isOnline = true)
        controller.recheckWhileDegraded(
            online = {
                onlineChecks++
                onlineChecks == 1
            },
        )

        assertTrue(controller.backendDegraded.value)
        assertEquals("launch attempt plus one recheck", 2, flags.refreshCount)
    }

    @Test
    fun `refresh honours the throttle unless forced`() = runTest {
        var now = 100_000L
        val flags = ScriptedFeatureFlags(
            ConfigRefreshResult.NotModified,
            ConfigRefreshResult.NotModified,
            ConfigRefreshResult.NotModified,
        )
        val controller = controller(flags, elapsedRealtime = { now })

        controller.refresh(force = false, isOnline = true)
        now += 10_000
        controller.refresh(force = false, isOnline = true)
        now += 20_000
        controller.refresh(force = false, isOnline = true)
        controller.refresh(force = true, isOnline = true)

        assertEquals("the 10 s call is throttled, the 30 s and forced ones are not", 3, flags.refreshCount)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `overlapping refreshes are serialized`() = runTest {
        val flags = GatedFeatureFlags()
        val controller = controller(flags)

        val first = launch { controller.refresh(force = true, isOnline = true) }
        runCurrent()
        val second = launch { controller.refresh(force = true, isOnline = true) }
        runCurrent()

        assertEquals("the second refresh must wait for the first", 1, flags.refreshCount)

        flags.release()
        first.join()
        second.join()

        assertEquals(2, flags.refreshCount)
    }

    private fun controller(
        flags: FeatureFlags,
        elapsedRealtime: () -> Long = { 0L },
    ) = AppHealthController(
        featureFlags = flags,
        contentRepository = OkActivityContent,
        updatePolicyRepository = OkUpdatePolicy,
        maintenanceRepository = OkMaintenance,
        staticContentRepository = OkStaticContent,
        elapsedRealtime = elapsedRealtime,
    )
}

private class ScriptedFeatureFlags(vararg results: ConfigRefreshResult) : FeatureFlags {
    private val script = results.toList()
    private var cursor = 0

    var refreshCount = 0
        private set

    override val snapshot: StateFlow<FeatureFlagSnapshot> =
        MutableStateFlow(FeatureFlagSnapshot(values = emptyMap(), overriddenKeys = emptySet()))

    override suspend fun refresh(): ConfigRefreshResult {
        val result = script[minOf(cursor, script.lastIndex)]
        cursor++
        refreshCount++
        return result
    }

    override fun setOverride(feature: Feature, enabled: Boolean) = Unit

    override fun clearOverride(feature: Feature) = Unit

    override fun clearOverrides() = Unit
}

private object OkActivityContent : ActivityContentRepository {
    override val snapshot = MutableStateFlow(ActivityContentSnapshot())
    override suspend fun refresh(): Boolean = true
}

private object OkUpdatePolicy : UpdatePolicyRepository {
    override val policy = MutableStateFlow<AppUpdatePolicy?>(null)
    override suspend fun refresh(): AppUpdatePolicy? = null
}

private object OkMaintenance : MaintenanceRepository {
    override val policy = MutableStateFlow<MaintenancePolicy?>(null)
    override suspend fun refresh(): MaintenancePolicy? = null
}

private object OkStaticContent : StaticContentRepository {
    override val snapshot = MutableStateFlow(StaticContentSnapshot())
    override suspend fun refresh(): Boolean = true
}

private class GatedFeatureFlags : FeatureFlags {
    private val gate = CompletableDeferred<Unit>()

    var refreshCount = 0
        private set

    override val snapshot: StateFlow<FeatureFlagSnapshot> =
        MutableStateFlow(FeatureFlagSnapshot(values = emptyMap(), overriddenKeys = emptySet()))

    fun release() = gate.complete(Unit)

    override suspend fun refresh(): ConfigRefreshResult {
        refreshCount++
        gate.await()
        return ConfigRefreshResult.NotModified
    }

    override fun setOverride(feature: Feature, enabled: Boolean) = Unit

    override fun clearOverride(feature: Feature) = Unit

    override fun clearOverrides() = Unit
}
