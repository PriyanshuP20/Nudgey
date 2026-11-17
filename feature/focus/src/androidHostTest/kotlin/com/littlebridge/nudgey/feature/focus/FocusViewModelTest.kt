package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.analytics.NoOpAnalyticsService
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSystemController
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FocusViewModelTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun tickerCompletionTransitionsToCompletedAndAcknowledges() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        repository.active.value = ActiveFocusSession(
            id = "session",
            status = FocusSessionStatus.RUNNING,
            durationMillis = 60_000L,
            startedAtEpochMillis = clock.epochMillis(),
            endsAtEpochMillis = clock.epochMillis() + 60_000L,
            remainingWhenPausedMillis = 60_000L,
        )
        val manager = FocusSessionManager(repository, clock)
        val breakManager = BreakSessionManager(repository, clock)
        val system = FakeSystem()
        val startRequests = FocusStartRequests()
        val notificationHistory = FakeNotificationHistory()
        val viewModel = FocusViewModel(
            sessionManager = manager,
            repository = repository,
            preferences = FakePreferences(),
            system = system,
            analytics = NoOpAnalyticsService,
            startRequests = startRequests,
            notificationHistory = notificationHistory,
            breakManager = breakManager,
        )

        runCurrent()
        clock.advance(elapsedMillis = 61_000L, epochMillis = 61_000L)
        advanceUntilIdle()

        assertEquals(FocusPhase.COMPLETED, viewModel.uiState.value.phase)
        assertEquals(1, repository.completed.value.size)
        assertEquals(emptyList(), repository.acknowledged)
        assertEquals(null, repository.active.value)
        assertTrue(system.breakRemindersScheduled >= 1)
        assertTrue(system.completionNotifications >= 1)

        viewModel.continueAfterCompletion()
        advanceUntilIdle()

        assertEquals(listOf("session"), repository.acknowledged)
    }

    @Test
    fun tickerAdvancesRemainingTimeWithoutCompletingEarly() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val manager = FocusSessionManager(repository, clock)
        manager.start(25)
        val breakManager = BreakSessionManager(repository, clock)
        val system = FakeSystem()
        val notificationHistory = FakeNotificationHistory()
        val viewModel = FocusViewModel(
            sessionManager = manager,
            repository = repository,
            preferences = FakePreferences(),
            system = system,
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = notificationHistory,
            breakManager = breakManager,
        )

        runCurrent()
        clock.advance(elapsedMillis = 5 * 60_000L, epochMillis = 5 * 60_000L)
        advanceTimeBy(550L)
        runCurrent()

        assertEquals(FocusPhase.RUNNING, viewModel.uiState.value.phase)
        assertEquals(20L * 60_000L, viewModel.uiState.value.remainingMillis)
        assertTrue(repository.completed.value.isEmpty())

        viewModel.confirmEndSession()
        advanceUntilIdle()
        assertTrue(repository.completed.value.isEmpty())
    }

    private class FakeClock(
        private var elapsed: Long = 1_700_000_000_000L,
        private var epoch: Long = 1_700_000_000_000L,
        private var day: Long = 20_000L,
    ) : FocusSessionClock {
        override fun elapsedRealtimeMillis(): Long = elapsed
        override fun epochMillis(): Long = epoch
        override fun localEpochDay(): Long = day

        fun advance(elapsedMillis: Long, epochMillis: Long) {
            elapsed += elapsedMillis
            epoch += epochMillis
        }
    }

    private class FakePreferences : FocusPreferencesRepository {
        override suspend fun load() = FocusPreferences(defaultDurationMinutes = 25, autoStartBreak = false)
        override suspend fun save(preferences: FocusPreferences) = Unit
        override suspend fun applyRemote(preferences: FocusPreferences) = Unit
        override suspend fun setDefaultDurationMinutes(minutes: Int) = Unit
        override suspend fun setKeepMeInFocus(enabled: Boolean) = Unit
    }

    private class FakeSystem : FocusSystemController {
        var breakRemindersScheduled = 0
        var completionNotifications = 0

        override fun notificationsPermissionGranted(): Boolean = true
        override fun canSilenceNotifications(): Boolean = true
        override fun isNotificationSilencingActive(): Boolean = false
        override fun silenceNotifications(): Boolean = true
        override fun restoreNotificationSilencing() = Unit
        override fun openNotificationSilenceSettings() = Unit
        override fun openNotificationSettings() = Unit
        override fun startFocusReminder(): Boolean = true
        override fun stopFocusReminder() = Unit
        override fun scheduleBreakReminder(minutes: Int) {
            breakRemindersScheduled += 1
        }

        override fun setScreenStayAwake(enabled: Boolean) = Unit
        override fun cancelBreakReminder() = Unit
        override fun showCompletionNotification(session: CompletedFocusSession, stats: FocusStats) {
            completionNotifications += 1
        }
    }

    private class FakeFocusRepository : FocusRepository, com.littlebridge.nudgey.core.domain.focus.BreakRepository {
        val active = MutableStateFlow<ActiveFocusSession?>(null)
        val completed = MutableStateFlow<List<CompletedFocusSession>>(emptyList())
        val acknowledged = mutableListOf<String>()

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
            completed.value.firstOrNull { it.id !in acknowledged }

        override suspend fun acknowledgeCompletion(id: String) {
            acknowledged += id
        }

        override fun observeCompletedSessions(): Flow<List<CompletedFocusSession>> = completed

        override suspend fun statsFor(epochDay: Long): FocusStats =
            FocusStatsCalculator.calculate(completed.value, epochDay)

        override suspend fun getActiveBreak(): com.littlebridge.nudgey.core.domain.focus.ActiveBreakSession? = null
        override suspend fun saveActiveBreak(session: com.littlebridge.nudgey.core.domain.focus.ActiveBreakSession) = Unit
        override suspend fun clearActiveBreak() = Unit
    }

    private class FakeNotificationHistory : NotificationHistoryRepository {
        val notifications = mutableListOf<AppNotification>()
        override fun observeAll() = MutableStateFlow(notifications.toList())
        override suspend fun add(notification: AppNotification) { notifications += notification }
        override suspend fun setRead(id: String, read: Boolean) = Unit
        override suspend fun markAllRead() = Unit
        override suspend fun delete(id: String) = Unit
        override suspend fun clear(): List<AppNotification> = emptyList()
    }
}
