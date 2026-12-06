package com.littlebridge.nudgey.feature.missions

import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.StaticContentSnapshot
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.mission.MissionStore
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MissionCenterStartupTest {

    @Test
    fun `observation waits for persisted claims before claiming`() = runTest {
        val today = 100L
        val focusDay = "mission_claim:d$today:FOCUS_25"
        val store = BlockingMissionStore(mapOf(focusDay to today.toString()))
        val repository = FakeFocusRepository()
        val scope = CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler))
        val center = MissionCenter(
            focusRepository = repository,
            store = store,
            dayProvider = FakeDay(today),
            contentRepository = FakeContent(),
            scope = scope,
        )
        try {
            runCurrent()
            store.entriesStarted.await()

            // A session arrives while the persisted claims are still loading.
            repository.completed.value = listOf(
                CompletedFocusSession(
                    id = "session-1",
                    durationMillis = 25 * 60_000L,
                    startedAtEpochMillis = 0L,
                    completedAtEpochMillis = 1L,
                    completedEpochDay = today,
                ),
            )
            runCurrent()

            assertEquals(
                emptyList(),
                store.writes,
                "no claim may be written before persisted claims are loaded",
            )

            store.releaseEntries.complete(Unit)
            runCurrent()

            assertTrue(center.state.value.loaded)
            assertEquals(50, center.state.value.totalXp)
            assertEquals(emptyList(), store.writes)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun `a claimed focus mission stays complete when the plan grows`() = runTest {
        val today = 100L
        val focusDay = "mission_claim:d$today:FOCUS_25"
        val store = BlockingMissionStore(mapOf(focusDay to today.toString())).apply {
            releaseEntries.complete(Unit)
        }
        val repository = FakeFocusRepository().apply {
            completed.value = listOf(
                CompletedFocusSession(
                    id = "short-session",
                    durationMillis = 10 * 60_000L,
                    startedAtEpochMillis = 0L,
                    completedAtEpochMillis = 1L,
                    completedEpochDay = today,
                ),
            )
        }
        val scope = CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler))
        val center = MissionCenter(
            focusRepository = repository,
            store = store,
            dayProvider = FakeDay(today),
            contentRepository = FakeContent(),
            scope = scope,
            planProvider = com.littlebridge.nudgey.core.domain.focus.FocusPlanProvider { 25 },
        )
        try {
            runCurrent()

            val focusMission = center.state.value.dailyMissions.first { it.definition.id == "FOCUS_25" }
            assertTrue(
                focusMission.completed,
                "a claim earned under the previous plan must stay complete",
            )
            assertEquals(50, center.state.value.totalXp)
        } finally {
            scope.cancel()
        }
    }

    private class BlockingMissionStore(
        private val persisted: Map<String, String>,
    ) : MissionStore {
        val writes = mutableListOf<Pair<String, String>>()
        val entriesStarted = CompletableDeferred<Unit>()
        val releaseEntries = CompletableDeferred<Unit>()

        override suspend fun read(key: String): String? = persisted[key]

        override suspend fun write(key: String, value: String) {
            writes += key to value
        }

        override suspend fun entries(prefix: String): Map<String, String> {
            entriesStarted.complete(Unit)
            releaseEntries.await()
            return persisted.filterKeys { it.startsWith(prefix) }
        }
    }

    private class FakeDay(private val day: Long) : CurrentDayProvider {
        override fun currentEpochDay(): Long = day
        override fun localHourOfDay(epochMillis: Long): Int = 12
    }

    private class FakeContent : StaticContentRepository {
        override val snapshot: StateFlow<StaticContentSnapshot> =
            MutableStateFlow(StaticContentSnapshot())

        override suspend fun refresh(): Boolean = false
    }

    private class FakeFocusRepository : FocusRepository {
        val completed = MutableStateFlow<List<CompletedFocusSession>>(emptyList())

        override fun observeCompletedSessions(): Flow<List<CompletedFocusSession>> = completed

        override suspend fun getActiveSession(): ActiveFocusSession? = null
        override fun observeActiveSession(): Flow<ActiveFocusSession?> = emptyFlow()
        override suspend fun saveActiveSession(session: ActiveFocusSession) = Unit
        override suspend fun clearActiveSession() = Unit
        override suspend fun completeSession(session: CompletedFocusSession): FocusStats =
            error("unused")

        override suspend fun latestUnacknowledgedCompletion(): CompletedFocusSession? = null
        override suspend fun acknowledgeCompletion(id: String) = Unit
        override suspend fun statsFor(epochDay: Long): FocusStats = FocusStats()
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
        override suspend fun focusReflection(sessionId: String): FocusReflection? = null
        override fun observeJournal(): Flow<List<FocusJournalEntry>> = emptyFlow()
    }
}
