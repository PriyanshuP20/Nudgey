package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.domain.activity.ActiveActivitySession
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityContentSnapshot
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.supportedLanguages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ActivityCompletionLoadFailureTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `failed session lookup is exposed as a load failure`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = FakeStore().apply { failSessionLookup = true }
        val viewModel = newViewModel(store)

        viewModel.load("go-for-a-walk", "completion-1")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.loadFailed)
        assertFalse(state.loaded)
        assertNull(state.session)
        assertNull(state.error)
    }

    @Test
    fun `retry after a failed load restores the completion`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = FakeStore().apply { failSessionLookup = true }
        val viewModel = newViewModel(store)

        viewModel.load("go-for-a-walk", "completion-1")
        advanceUntilIdle()
        assertTrue(viewModel.state.value.loadFailed)

        store.failSessionLookup = false
        val completed = completedSession()
        store.completed += completed
        store.completedFlow.value = listOf(completed)

        viewModel.load("go-for-a-walk", "completion-1")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.loadFailed)
        assertTrue(state.loaded)
        assertEquals("completion-1", state.session?.id)
        assertEquals(1, state.stats.streakDays)
    }

    @Test
    fun `failed stats lookup is exposed as a load failure`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val session = completedSession()
        val store = FakeStore().apply {
            completed += session
            completedFlow.value = listOf(session)
            failStats = true
        }
        val viewModel = newViewModel(store)

        viewModel.load("go-for-a-walk", "completion-1")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.loadFailed)
        assertFalse(state.loaded)
    }

    private fun completedSession() = CompletedActivitySession(
        id = "completion-1",
        activityId = "go-for-a-walk",
        durationMillis = 5 * 60_000L,
        startedAtEpochMillis = 0L,
        completedAtEpochMillis = 5 * 60_000L,
        completedEpochDay = 20_000L,
    )

    private fun newViewModel(store: FakeStore) = ActivityCompletionViewModel(
        store = store,
        clock = FakeClock(),
        contentRepository = FakeContent(),
        localeController = FakeLocale(),
    )

    private class FakeClock : ActivityClock {
        override fun elapsedRealtimeMillis(): Long = 0L
        override fun epochMillis(): Long = 1_793_000_000_000L
        override fun localEpochDay(): Long = 20_000L
    }

    private class FakeContent : ActivityContentRepository {
        override val snapshot = MutableStateFlow(ActivityContentSnapshot())
        override suspend fun refresh(): Boolean = false
    }

    private class FakeLocale : LocaleController {
        override val current = MutableStateFlow(supportedLanguages.first())
        override fun setLanguage(language: AppLanguage) {
            current.value = language
        }
    }

    private class FakeStore : ActivityStore {
        val completed = mutableListOf<CompletedActivitySession>()
        val favorites = MutableStateFlow<Set<String>>(emptySet())
        val active = MutableStateFlow<ActiveActivitySession?>(null)
        val completedFlow = MutableStateFlow<List<CompletedActivitySession>>(emptyList())
        var failSessionLookup = false
        var failStats = false

        override fun observeFavoriteIds(): Flow<Set<String>> = favorites

        override suspend fun setFavorite(activityId: String, favorite: Boolean, nowEpochMillis: Long) {
            favorites.value = if (favorite) favorites.value + activityId else favorites.value - activityId
        }

        override fun observeActiveSession(): Flow<ActiveActivitySession?> = active

        override suspend fun getActiveSession(): ActiveActivitySession? = active.value

        override suspend fun saveActiveSession(session: ActiveActivitySession) = Unit

        override suspend fun clearActiveSession() {
            active.value = null
        }

        override suspend fun completeSession(session: CompletedActivitySession) {
            if (completed.none { it.id == session.id }) completed += session
            completedFlow.value = completed.toList()
        }

        override suspend fun getCompletedSession(id: String): CompletedActivitySession? {
            if (failSessionLookup) error("session lookup failed")
            return completed.firstOrNull { it.id == id }
        }

        override fun observeCompletedSessions(): Flow<List<CompletedActivitySession>> =
            if (failStats) flow { error("stats lookup failed") } else completedFlow
    }
}
