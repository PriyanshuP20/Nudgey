package com.littlebridge.nudgey.feature.activities

import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActiveActivitySession
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityContentSnapshot
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionStatus
import com.littlebridge.nudgey.core.domain.activity.ActivityStore
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.supportedLanguages
import com.littlebridge.nudgey.feature.activities.session.ActivitySessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ActivitySessionViewModelRestoreTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `restored session for another activity is surfaced without being cancelled`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = FakeStore()
        val clock = FakeClock()
        val manager = ActivitySessionManager(store, clock)
        store.active = ActiveActivitySession(
            id = "session-stretch",
            activityId = "stretch",
            status = ActivitySessionStatus.RUNNING,
            durationMillis = 5 * 60_000L,
            startedAtEpochMillis = clock.epochMillis(),
            endsAtEpochMillis = clock.epochMillis() + 5 * 60_000L,
            remainingWhenPausedMillis = 5 * 60_000L,
        )
        val viewModel = ActivitySessionViewModel(
            manager = manager,
            startOptions = ActivityStartOptions(),
            notificationHistory = FakeNotificationHistory(),
            contentRepository = FakeContent(),
            localeController = FakeLocale(),
        )

        viewModel.start("go-for-a-walk")
        runCurrent()

        val state = viewModel.state.value
        assertTrue(state.loaded)
        assertEquals("stretch", state.activity?.id)
        assertEquals(ActivitySessionError.ACTIVE_SESSION_IN_PROGRESS, state.error)
        assertEquals("stretch", store.active?.activityId)
        assertEquals("stretch", manager.active.value?.activityId)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `requested activity starts when no session is active`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = FakeStore()
        val manager = ActivitySessionManager(store, FakeClock())
        val viewModel = ActivitySessionViewModel(
            manager = manager,
            startOptions = ActivityStartOptions(),
            notificationHistory = FakeNotificationHistory(),
            contentRepository = FakeContent(),
            localeController = FakeLocale(),
        )

        viewModel.start("go-for-a-walk")
        runCurrent()

        val state = viewModel.state.value
        assertEquals("go-for-a-walk", state.activity?.id)
        assertEquals(null, state.error)
        assertEquals("go-for-a-walk", store.active?.activityId)
        viewModel.viewModelScope.cancel()
    }

    private class FakeClock : ActivityClock {
        var elapsed: Long = 1_000_000L

        override fun elapsedRealtimeMillis(): Long = elapsed
        override fun epochMillis(): Long = 1_700_000_000_000L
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

    private class FakeNotificationHistory : NotificationHistoryRepository {
        override fun observeAll(): Flow<List<AppNotification>> = flowOf(emptyList())
        override suspend fun add(notification: AppNotification) = Unit
        override suspend fun setRead(id: String, read: Boolean) = Unit
        override suspend fun markAllRead() = Unit
        override suspend fun delete(id: String) = Unit
        override suspend fun clear(): List<AppNotification> = emptyList()
    }

    private class FakeStore : ActivityStore {
        var active: ActiveActivitySession? = null
        private val favorites = MutableStateFlow<Set<String>>(emptySet())
        private val activeFlow = MutableStateFlow<ActiveActivitySession?>(null)
        private val completedFlow = MutableStateFlow<List<CompletedActivitySession>>(emptyList())

        override fun observeFavoriteIds(): Flow<Set<String>> = favorites
        override suspend fun setFavorite(activityId: String, favorite: Boolean, nowEpochMillis: Long) = Unit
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
            active = null
            activeFlow.value = null
        }

        override suspend fun getCompletedSession(id: String): CompletedActivitySession? = null
        override fun observeCompletedSessions(): Flow<List<CompletedActivitySession>> = completedFlow
    }
}
