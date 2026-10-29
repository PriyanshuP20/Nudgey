package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.domain.activity.ActiveActivitySession
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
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
}

private class FakeClock : ActivityClock {
    var elapsed: Long = 1_000_000L
    var epoch: Long = 1_700_000_000_000L

    override fun elapsedRealtimeMillis(): Long = elapsed
    override fun epochMillis(): Long = epoch
    override fun localEpochDay(): Long = epoch / 86_400_000L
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
