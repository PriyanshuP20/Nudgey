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
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ActivityCompletionViewModelTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `load restores the completed session and today stats`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = FakeStore()
        val clock = FakeClock(day = 20_000L)
        store.completed += CompletedActivitySession(
            id = "completion-1",
            activityId = "go-for-a-walk",
            durationMillis = 5 * 60_000L,
            startedAtEpochMillis = clock.epochMillis() - 5 * 60_000L,
            completedAtEpochMillis = clock.epochMillis(),
            completedEpochDay = 20_000L,
        )
        store.completedFlow.value = store.completed.toList()
        val viewModel = ActivityCompletionViewModel(
            store = store,
            clock = clock,
            contentRepository = FakeContent(),
            localeController = FakeLocale(),
        )

        viewModel.load("go-for-a-walk", "completion-1")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.loaded)
        assertEquals("go-for-a-walk", state.activity?.id)
        assertEquals("completion-1", state.session?.id)
        assertEquals(1, state.stats.completedToday)
        assertEquals(1, state.stats.streakDays)
    }

    @Test
    fun `missing completion still loads the activity fallback`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = ActivityCompletionViewModel(
            store = FakeStore(),
            clock = FakeClock(day = 20_000L),
            contentRepository = FakeContent(),
            localeController = FakeLocale(),
        )

        viewModel.load("go-for-a-walk", "unknown")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.loaded)
        assertEquals("go-for-a-walk", state.activity?.id)
        assertEquals(null, state.session)
    }

    @Test
    fun `favorite toggle updates state and surfaces write failures`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = FakeStore()
        val viewModel = ActivityCompletionViewModel(
            store = store,
            clock = FakeClock(day = 20_000L),
            contentRepository = FakeContent(),
            localeController = FakeLocale(),
        )
        advanceUntilIdle()

        viewModel.toggleFavorite("go-for-a-walk")
        advanceUntilIdle()
        assertEquals(setOf("go-for-a-walk"), viewModel.state.value.favoriteIds)
        assertEquals(null, viewModel.state.value.error)

        store.failFavorites = true
        viewModel.toggleFavorite("go-for-a-walk")
        advanceUntilIdle()
        assertEquals(ActivityUiError.FAVORITE_FAILED, viewModel.state.value.error)
    }

    private class FakeClock(
        private val epoch: Long = 1_793_000_000_000L,
        private val day: Long,
    ) : ActivityClock {
        override fun elapsedRealtimeMillis(): Long = 0L
        override fun epochMillis(): Long = epoch
        override fun localEpochDay(): Long = day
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
        var failFavorites = false

        override fun observeFavoriteIds(): Flow<Set<String>> = favorites

        override suspend fun setFavorite(activityId: String, favorite: Boolean, nowEpochMillis: Long) {
            if (failFavorites) error("favorite write failed")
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

        override suspend fun getCompletedSession(id: String): CompletedActivitySession? =
            completed.firstOrNull { it.id == id }

        override fun observeCompletedSessions(): Flow<List<CompletedActivitySession>> = completedFlow
    }
}
