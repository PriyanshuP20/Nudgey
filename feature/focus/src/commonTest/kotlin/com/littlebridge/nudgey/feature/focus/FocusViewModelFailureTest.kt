package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.domain.focus.ActiveBreakSession
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.BreakRepository
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSystemController
import androidx.lifecycle.viewModelScope
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FocusViewModelFailureTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cancel failure is logged, surfaced and does not exit Focus`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = TestClock()
        val repository = TestRepository(clock)
        val analytics = TestAnalytics()
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = TestPreferences(),
            system = TestSystem(),
            analytics = analytics,
            startRequests = FocusStartRequests(),
            notificationHistory = TestNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )
        var exitCount = 0
        val exitCollector = launch { viewModel.exitEvents.collect { exitCount++ } }
        runCurrent()

        repository.failClear = true
        viewModel.confirmEndSession()
        advanceUntilIdle()

        assertEquals(FocusError.COMPLETE_FAILED, viewModel.uiState.value.error)
        assertEquals(0, exitCount)
        assertTrue(
            analytics.events.any { (name, params) ->
                name == "focus_operation_failed" && params["operation"] == "cancelFocusSession"
            },
        )
        exitCollector.cancel()
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `start request during completion glow is applied after the glow settles`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = TestClock()
        val repository = TestRepository(clock)
        val startRequests = FocusStartRequests()
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = TestPreferences(),
            system = TestSystem(),
            analytics = TestAnalytics(),
            startRequests = startRequests,
            notificationHistory = TestNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )
        runCurrent()

        clock.advance(61_000L)
        viewModel.pauseOrResume()
        runCurrent()

        assertEquals(FocusPhase.COMPLETING, viewModel.uiState.value.phase)

        startRequests.requestStart(durationMinutes = 40)
        runCurrent()

        // The queued request must not be applied mid-glow.
        assertEquals(FocusPhase.COMPLETING, viewModel.uiState.value.phase)
        assertEquals(1, viewModel.uiState.value.durationMinutes)

        advanceTimeBy(700L)
        runCurrent()

        assertEquals(FocusPhase.READY, viewModel.uiState.value.phase)
        assertEquals(40, viewModel.uiState.value.durationMinutes)
        assertEquals(40 * 60_000L, viewModel.uiState.value.remainingMillis)
        viewModel.viewModelScope.cancel()
    }

    private class TestClock : FocusSessionClock {
        private var elapsed = 1_700_000_000_000L
        private var epoch = 1_700_000_000_000L

        override fun elapsedRealtimeMillis(): Long = elapsed
        override fun epochMillis(): Long = epoch
        override fun localEpochDay(): Long = 20_000L

        fun advance(millis: Long) {
            elapsed += millis
            epoch += millis
        }
    }

    private class TestRepository(clock: TestClock) : FocusRepository, BreakRepository {
        val active = MutableStateFlow<ActiveFocusSession?>(
            ActiveFocusSession(
                id = "session",
                status = FocusSessionStatus.RUNNING,
                durationMillis = 60_000L,
                startedAtEpochMillis = clock.epochMillis(),
                endsAtEpochMillis = clock.epochMillis() + 60_000L,
                remainingWhenPausedMillis = 60_000L,
            ),
        )
        var failClear = false

        override suspend fun getActiveSession(): ActiveFocusSession? = active.value
        override fun observeActiveSession(): Flow<ActiveFocusSession?> = active
        override suspend fun saveActiveSession(session: ActiveFocusSession) {
            active.value = session
        }

        override suspend fun clearActiveSession() {
            if (failClear) error("clear failed")
            active.value = null
        }

        override suspend fun completeSession(session: CompletedFocusSession): FocusStats = FocusStats()
        override suspend fun latestUnacknowledgedCompletion(): CompletedFocusSession? = null
        override suspend fun acknowledgeCompletion(id: String) = Unit
        override fun observeCompletedSessions(): Flow<List<CompletedFocusSession>> = MutableStateFlow(emptyList())
        override suspend fun statsFor(epochDay: Long): FocusStats = FocusStats()
        override suspend fun saveFocusIntention(sessionId: String, intention: String?, energy: FocusEnergy?) = Unit
        override suspend fun saveFocusReflectionMood(sessionId: String, mood: FocusReflectionMood) = Unit
        override suspend fun saveFocusReflectionTag(sessionId: String, tag: String?) = Unit
        override suspend fun focusReflection(sessionId: String): FocusReflection? = null
        override fun observeJournal(): Flow<List<FocusJournalEntry>> = flowOf(emptyList())
        override suspend fun getActiveBreak(): ActiveBreakSession? = null
        override suspend fun saveActiveBreak(session: ActiveBreakSession) = Unit
        override suspend fun clearActiveBreak() = Unit
    }

    private class TestPreferences : FocusPreferencesRepository {
        override suspend fun load(): FocusPreferences = FocusPreferences(
            defaultDurationMinutes = 25,
            autoStartBreak = false,
        )

        override suspend fun save(preferences: FocusPreferences) = Unit
        override suspend fun applyRemote(preferences: FocusPreferences) = Unit
        override suspend fun setDefaultDurationMinutes(minutes: Int) = Unit
        override suspend fun setKeepMeInFocus(enabled: Boolean) = Unit
    }

    private class TestSystem : FocusSystemController {
        override fun notificationsPermissionGranted(): Boolean = true
        override fun canSilenceNotifications(): Boolean = true
        override fun isNotificationSilencingActive(): Boolean = false
        override fun silenceNotifications(): Boolean = true
        override fun restoreNotificationSilencing() = Unit
        override fun openNotificationSilenceSettings() = Unit
        override fun openNotificationSettings() = Unit
        override fun startFocusReminder(): Boolean = true
        override fun stopFocusReminder() = Unit
        override fun scheduleBreakReminder(
            minutes: Int,
            completedAtEpochMillis: Long,
            completionId: String?,
        ) = Unit
        override fun setScreenStayAwake(enabled: Boolean) = Unit
        override fun cancelBreakReminder() = Unit
        override fun showCompletionNotification(session: CompletedFocusSession, stats: FocusStats) = Unit
    }

    private class TestAnalytics : AnalyticsService {
        val events = mutableListOf<Pair<String, Map<String, Any>>>()

        override fun logEvent(name: String, params: Map<String, Any>) {
            events += name to params
        }

        override fun setUserId(userId: String?) = Unit
        override fun setUserProperty(name: String, value: String?) = Unit
    }

    private class TestNotificationHistory : NotificationHistoryRepository {
        override fun observeAll(): Flow<List<AppNotification>> = MutableStateFlow(emptyList())
        override suspend fun add(notification: AppNotification) = Unit
        override suspend fun setRead(id: String, read: Boolean) = Unit
        override suspend fun markAllRead() = Unit
        override suspend fun delete(id: String) = Unit
        override suspend fun clear(): List<AppNotification> = emptyList()
    }
}
