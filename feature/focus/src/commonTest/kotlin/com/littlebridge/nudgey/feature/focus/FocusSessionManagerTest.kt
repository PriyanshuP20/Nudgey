package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.feature.focus.session.FocusSessionAnchor
import com.littlebridge.nudgey.feature.focus.session.FocusSessionAnchorStore
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

class FocusSessionManagerTest {

    @Test
    fun startUsesFullDurationAndZeroProgress() = runTest {
        val fixture = Fixture()
        val session = fixture.manager.start(25)

        assertEquals(25L * 60_000L, session.durationMillis)
        assertEquals(25L * 60_000L, fixture.manager.remainingMillis())
        assertEquals(0f, fixture.manager.progress())
        assertEquals(session, fixture.repository.active.value)
    }

    @Test
    fun pauseFreezesRemainingTimeAndResumeContinuesFromIt() = runTest {
        val fixture = Fixture()
        fixture.manager.start(25)
        fixture.clock.advance(elapsedMillis = 5 * 60_000L, epochMillis = 5 * 60_000L)
        assertEquals(20L * 60_000L, fixture.manager.remainingMillis())

        assertTrue(fixture.manager.pause())
        val pausedRemaining = fixture.manager.remainingMillis()
        fixture.clock.advance(elapsedMillis = 10 * 60_000L, epochMillis = 10 * 60_000L)
        assertEquals(pausedRemaining, fixture.manager.remainingMillis())
        assertEquals(0.2f, fixture.manager.progress(), absoluteTolerance = 0.0001f)

        assertTrue(fixture.manager.resume())
        fixture.clock.advance(elapsedMillis = 60_000L, epochMillis = 60_000L)
        assertEquals(19L * 60_000L, fixture.manager.remainingMillis())
        assertTrue(fixture.manager.progress() > 0.2f)
    }

    @Test
    fun completionIsRecordedExactlyOnce() = runTest {
        val fixture = Fixture()
        fixture.manager.start(1)
        fixture.clock.advance(elapsedMillis = 60_000L, epochMillis = 60_000L)

        val completion = assertNotNull(fixture.manager.sync())
        assertEquals(1, fixture.repository.completed.value.size)
        assertEquals(completion.session.id, fixture.repository.completed.value.single().id)
        assertNull(fixture.manager.active.value)
        assertNull(fixture.manager.sync())
        assertEquals(1, fixture.repository.completed.value.size)
    }

    @Test
    fun restoreDerivesRemainingFromPersistedEndTimestamp() = runTest {
        val fixture = Fixture()
        fixture.repository.active.value = ActiveFocusSession(
            id = "restored",
            status = FocusSessionStatus.RUNNING,
            durationMillis = 25L * 60_000L,
            startedAtEpochMillis = fixture.clock.epochMillis() - 5 * 60_000L,
            endsAtEpochMillis = fixture.clock.epochMillis() + 20 * 60_000L,
            remainingWhenPausedMillis = 25L * 60_000L,
        )

        val restored = assertNotNull(fixture.manager.restore())
        assertEquals("restored", restored.id)
        assertEquals(20L * 60_000L, fixture.manager.remainingMillis())
        assertEquals(0.2f, fixture.manager.progress(), absoluteTolerance = 0.0001f)
    }

    @Test
    fun restoringPausedSessionKeepsFrozenRemaining() = runTest {
        val fixture = Fixture()
        fixture.repository.active.value = ActiveFocusSession(
            id = "paused",
            status = FocusSessionStatus.PAUSED,
            durationMillis = 25L * 60_000L,
            startedAtEpochMillis = fixture.clock.epochMillis(),
            endsAtEpochMillis = fixture.clock.epochMillis(),
            remainingWhenPausedMillis = 7L * 60_000L,
        )

        fixture.manager.restore()
        fixture.clock.advance(elapsedMillis = 30_000L, epochMillis = 30_000L)
        assertEquals(7L * 60_000L, fixture.manager.remainingMillis())
    }

    @Test
    fun cancelDoesNotCreateACompletedSession() = runTest {
        val fixture = Fixture()
        fixture.manager.start(25)
        fixture.clock.advance(elapsedMillis = 10_000L, epochMillis = 10_000L)

        fixture.manager.cancel()

        assertNull(fixture.manager.active.value)
        assertNull(fixture.manager.sync())
        assertTrue(fixture.repository.completed.value.isEmpty())
        assertNull(fixture.repository.active.value)
    }

    @Test
    fun restoreUsesMonotonicAnchorWhenWallClockJumpsForward() = runTest {
        val fixture = Fixture()
        fixture.manager.start(25)
        fixture.clock.advance(elapsedMillis = 5 * 60_000L, epochMillis = 5 * 60_000L)

        // Process death: the monotonic clock keeps running, but the wall clock
        // moves forward by two hours before the app restarts.
        fixture.clock.advance(elapsedMillis = 0L, epochMillis = 2 * 60 * 60_000L)

        assertNotNull(fixture.manager.restore())
        assertEquals(20L * 60_000L, fixture.manager.remainingMillis())
    }

    @Test
    fun restoreFallsBackToWallClockAfterReboot() = runTest {
        val fixture = Fixture()
        fixture.manager.start(25)
        fixture.clock.advance(elapsedMillis = 5 * 60_000L, epochMillis = 5 * 60_000L)

        // A reboot resets elapsedRealtime, so the saved monotonic anchor is no
        // longer valid. The wall clock (jumped forward) is authoritative.
        fixture.clock.reboot(bootId = "boot-2")
        fixture.clock.advance(elapsedMillis = 0L, epochMillis = 3 * 60 * 60_000L)

        assertNotNull(fixture.manager.restore())
        assertEquals(0L, fixture.manager.remainingMillis())
    }

    @Test
    fun restoreNeverExceedsSessionDurationAfterBackwardClockJump() = runTest {
        val fixture = Fixture()
        fixture.manager.start(25)
        fixture.clock.advance(elapsedMillis = 5 * 60_000L, epochMillis = 5 * 60_000L)
        fixture.clock.reboot(bootId = "boot-2")
        fixture.clock.advance(elapsedMillis = 0L, epochMillis = -60 * 60_000L)

        assertNotNull(fixture.manager.restore())
        assertEquals(25L * 60_000L, fixture.manager.remainingMillis())
    }

    @Test
    fun formattedTimeRoundsUpUntilTheNextWholeSecond() {
        assertEquals("25:00", formatFocusTime(25L * 60_000L))
        assertEquals("01:01", formatFocusTime(61_000L))
        assertEquals("00:01", formatFocusTime(1L))
        assertEquals("00:00", formatFocusTime(0L))
    }

    private class Fixture {
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val anchors = FakeAnchorStore()
        val manager = FocusSessionManager(repository, clock, anchors)
    }

    private class FakeClock(
        private var elapsed: Long = 1_700_000_000_000L,
        private var epoch: Long = 1_700_000_000_000L,
        private var day: Long = 20_000L,
    ) : FocusSessionClock {
        private var boot: String? = "boot-1"

        override fun elapsedRealtimeMillis(): Long = elapsed
        override fun epochMillis(): Long = epoch
        override fun localEpochDay(): Long = day
        override fun bootId(): String? = boot

        fun advance(elapsedMillis: Long, epochMillis: Long) {
            elapsed += elapsedMillis
            epoch += epochMillis
        }

        fun reboot(bootId: String) {
            boot = bootId
            elapsed = 0L
        }
    }

    private class FakeAnchorStore : FocusSessionAnchorStore {
        var saved: FocusSessionAnchor? = null

        override suspend fun load(): FocusSessionAnchor? = saved
        override suspend fun save(anchor: FocusSessionAnchor) {
            saved = anchor
        }

        override suspend fun clear() {
            saved = null
        }
    }

    private class FakeFocusRepository : FocusRepository {
        val active = MutableStateFlow<ActiveFocusSession?>(null)
        val completed = MutableStateFlow<List<CompletedFocusSession>>(emptyList())

        override suspend fun getActiveSession(): ActiveFocusSession? = active.value

        override fun observeActiveSession(): Flow<ActiveFocusSession?> = active

        override suspend fun saveActiveSession(session: ActiveFocusSession) {
            active.value = session
        }

        override suspend fun clearActiveSession() {
            active.value = null
        }

        override suspend fun completeSession(session: CompletedFocusSession): FocusStats {
            if (completed.value.none { it.id == session.id }) {
                completed.value = completed.value + session
            }
            active.value = null
            return FocusStatsCalculator.calculate(completed.value, session.completedEpochDay)
        }

        override suspend fun latestUnacknowledgedCompletion(): CompletedFocusSession? =
            completed.value.firstOrNull()

        override suspend fun acknowledgeCompletion(id: String) = Unit

        override fun observeCompletedSessions(): Flow<List<CompletedFocusSession>> = completed

        override suspend fun statsFor(epochDay: Long): FocusStats =
            FocusStatsCalculator.calculate(completed.value, epochDay)

        override suspend fun saveFocusIntention(
            sessionId: String,
            intention: String?,
            energy: FocusEnergy?,
        ) = Unit

        override suspend fun saveFocusReflectionMood(
            sessionId: String,
            mood: FocusReflectionMood,
        ) = Unit

        override suspend fun saveFocusReflectionTag(sessionId: String, tag: String?) = Unit

        override fun observeJournal(): Flow<List<FocusJournalEntry>> =
            kotlinx.coroutines.flow.flowOf(emptyList())

        override suspend fun focusReflection(sessionId: String): FocusReflection? = null
    }
}
