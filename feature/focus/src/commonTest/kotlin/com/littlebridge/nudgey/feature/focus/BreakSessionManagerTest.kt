package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.domain.focus.ActiveBreakSession
import com.littlebridge.nudgey.core.domain.focus.BreakRepository
import com.littlebridge.nudgey.core.domain.focus.BreakType
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BreakSessionManagerTest {

    @Test
    fun breakStartsPausesResumesAndClears() = runTest {
        val clock = FakeBreakClock()
        val repository = FakeBreakRepository()
        val manager = BreakSessionManager(repository, clock)

        val started = manager.start(BreakType.SHORT, 5)
        assertEquals(300_000L, started.durationMillis)
        assertEquals(300_000L, manager.remainingMillis())

        clock.elapsed += 30_000L
        assertTrue(manager.pause())
        val pausedRemaining = manager.remainingMillis()
        clock.elapsed += 20_000L
        assertEquals(pausedRemaining, manager.remainingMillis())

        assertTrue(manager.resume())
        clock.elapsed += 20_000L
        assertTrue(manager.remainingMillis() < pausedRemaining)

        manager.clear()
        assertNull(repository.active)
    }

    @Test
    fun breakCanBeRestoredFromPersistence() = runTest {
        val clock = FakeBreakClock()
        val repository = FakeBreakRepository()
        val manager = BreakSessionManager(repository, clock)
        manager.start(BreakType.LONG, 10)

        val restored = BreakSessionManager(repository, clock).restore()
        assertNotNull(restored)
        assertEquals(BreakType.LONG, restored.type)
        assertEquals(600_000L, restored.durationMillis)
    }
}

private class FakeBreakClock : FocusSessionClock {
    var elapsed: Long = 1_000_000L
    var epoch: Long = 1_700_000_000_000L

    override fun elapsedRealtimeMillis(): Long = elapsed
    override fun epochMillis(): Long = epoch
    override fun localEpochDay(): Long = epoch / 86_400_000L
}

private class FakeBreakRepository : BreakRepository {
    var active: ActiveBreakSession? = null

    override suspend fun getActiveBreak(): ActiveBreakSession? = active

    override suspend fun saveActiveBreak(session: ActiveBreakSession) {
        active = session
    }

    override suspend fun clearActiveBreak() {
        active = null
    }
}
