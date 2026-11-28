package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.domain.activity.ActiveActivitySession
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionAnchor
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionAnchorStore
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.feature.activities.session.ActivitySessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ActivitySessionManagerTest {

    @Test
    fun pauseFreezesTimeAndResumeContinues() = runTest {
        val clock = FakeClock()
        val store = FakeStore()
        val manager = ActivitySessionManager(store, clock)

        manager.start("go-for-a-walk", 5)
        clock.elapsed += 30_000
        assertEquals(270_000, manager.remainingMillis())

        manager.pause()
        val pausedRemaining = manager.remainingMillis()
        clock.elapsed += 20_000
        assertEquals(pausedRemaining, manager.remainingMillis())

        manager.resume()
        clock.elapsed += 20_000
        assertTrue(manager.remainingMillis() < pausedRemaining)
    }

    @Test
    fun completionIsPersistedOnlyOnceAndClearsActiveSession() = runTest {
        val clock = FakeClock()
        val store = FakeStore()
        val manager = ActivitySessionManager(store, clock)

        manager.start("go-for-a-walk", 1)
        clock.elapsed += 60_000
        clock.epoch += 60_000

        val completed = manager.sync()
        assertNotNull(completed)
        assertEquals(1, store.completed.size)
        assertNull(store.active)
        assertNull(manager.sync())
        assertEquals(1, store.completed.size)
    }

    @Test
    fun cancelNeverCreatesACompletedRow() = runTest {
        val clock = FakeClock()
        val store = FakeStore()
        val manager = ActivitySessionManager(store, clock)

        manager.start("stretch", 1)
        clock.elapsed += 15_000
        manager.cancel()

        assertNull(store.active)
        assertTrue(store.completed.isEmpty())
    }

    @Test
    fun restoreUsesMonotonicAnchorWhenWallClockJumpsForward() = runTest {
        val clock = FakeClock(bootIdValue = "boot-1")
        val store = FakeStore()
        val anchors = FakeAnchorStore()
        ActivitySessionManager(store, clock, anchors).start("go-for-a-walk", 10)

        clock.elapsed += 120_000
        clock.epoch += 600_000L

        val restored = ActivitySessionManager(store, clock, anchors)
        assertNotNull(restored.restore())
        assertEquals(480_000L, restored.remainingMillis())
    }

    @Test
    fun restoreNeverExceedsDurationAfterBackwardClockJump() = runTest {
        val clock = FakeClock(bootIdValue = "boot-1")
        val store = FakeStore()
        val anchors = FakeAnchorStore()
        ActivitySessionManager(store, clock, anchors).start("go-for-a-walk", 10)

        clock.elapsed += 120_000
        clock.epoch -= 900_000L

        val restored = ActivitySessionManager(store, clock, anchors)
        assertNotNull(restored.restore())
        assertEquals(480_000L, restored.remainingMillis())
        assertTrue(restored.remainingMillis() <= 600_000L)
    }

    @Test
    fun restoreFallsBackToWallClockAfterReboot() = runTest {
        val clock = FakeClock(bootIdValue = "boot-1")
        val store = FakeStore()
        val anchors = FakeAnchorStore()
        ActivitySessionManager(store, clock, anchors).start("go-for-a-walk", 10)

        clock.elapsed += 120_000
        clock.epoch += 600_000L
        clock.bootIdValue = "boot-2"

        val restored = ActivitySessionManager(store, clock, anchors)
        assertNotNull(restored.restore())
        assertEquals(0L, restored.remainingMillis())
    }

    @Test
    fun restoreIgnoresForeignNamespaceAnchor() = runTest {
        val clock = FakeClock(bootIdValue = "boot-1")
        val store = FakeStore()
        val anchors = FakeAnchorStore()
        ActivitySessionManager(store, clock, anchors).start("go-for-a-walk", 10)
        val saved = requireNotNull(anchors.current)
        anchors.current = saved.copy(namespace = "focus_session")

        clock.elapsed += 120_000
        clock.epoch += 600_000L

        val restored = ActivitySessionManager(store, clock, anchors)
        assertNotNull(restored.restore())
        assertEquals(0L, restored.remainingMillis())
    }

    @Test
    fun pauseClearsAnchorAndRestoredPausedKeepsFrozenRemaining() = runTest {
        val clock = FakeClock(bootIdValue = "boot-1")
        val store = FakeStore()
        val anchors = FakeAnchorStore()
        val manager = ActivitySessionManager(store, clock, anchors)

        manager.start("stretch", 5)
        clock.elapsed += 30_000
        manager.pause()
        assertNull(anchors.current)

        val restored = ActivitySessionManager(store, clock, anchors)
        assertNotNull(restored.restore())
        assertEquals(270_000L, restored.remainingMillis())
    }

    @Test
    fun resumePersistsAnchorAndCancelClearsIt() = runTest {
        val clock = FakeClock(bootIdValue = "boot-1")
        val store = FakeStore()
        val anchors = FakeAnchorStore()
        val manager = ActivitySessionManager(store, clock, anchors)

        manager.start("stretch", 5)
        clock.elapsed += 30_000
        manager.pause()
        manager.resume()
        assertNotNull(anchors.current)

        manager.cancel()
        assertNull(anchors.current)
    }
}

private class FakeClock(
    var bootIdValue: String? = null,
) : ActivityClock {
    var elapsed: Long = 1_000_000L
    var epoch: Long = 1_700_000_000_000L

    override fun elapsedRealtimeMillis(): Long = elapsed
    override fun epochMillis(): Long = epoch
    override fun localEpochDay(): Long = epoch / 86_400_000L
    override fun bootId(): String? = bootIdValue
}

private class FakeAnchorStore : ActivitySessionAnchorStore {
    var current: ActivitySessionAnchor? = null

    override suspend fun load(): ActivitySessionAnchor? = current
    override suspend fun save(anchor: ActivitySessionAnchor) {
        current = anchor
    }

    override suspend fun clear() {
        current = null
    }
}

private class FakeStore : ActivityStore {
    var active: ActiveActivitySession? = null
    val completed = mutableListOf<CompletedActivitySession>()
    private val favorites = MutableStateFlow<Set<String>>(emptySet())
    private val activeFlow = MutableStateFlow<ActiveActivitySession?>(null)
    private val completedFlow = MutableStateFlow<List<CompletedActivitySession>>(emptyList())

    override fun observeFavoriteIds(): Flow<Set<String>> = favorites
    override suspend fun setFavorite(activityId: String, favorite: Boolean, nowEpochMillis: Long) {
        favorites.value = if (favorite) favorites.value + activityId else favorites.value - activityId
    }

    override fun observeActiveSession(): Flow<ActiveActivitySession?> = activeFlow
    override suspend fun getActiveSession(): ActiveActivitySession? = active

    override suspend fun saveActiveSession(session: ActiveActivitySession) {
        active = session
        activeFlow.value = session
    }

    override suspend fun clearActiveSession() {
        active = null
        activeFlow.value = null
    }

    override suspend fun completeSession(session: CompletedActivitySession) {
        if (completed.none { it.id == session.id }) completed += session
        completedFlow.value = completed.toList()
        active = null
        activeFlow.value = null
    }

    override suspend fun getCompletedSession(id: String): CompletedActivitySession? =
        completed.firstOrNull { it.id == id }

    override fun observeCompletedSessions(): Flow<List<CompletedActivitySession>> = completedFlow
}
