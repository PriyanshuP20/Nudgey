package com.littlebridge.nudgey.feature.focus

import com.littlebridge.nudgey.core.analytics.NoOpAnalyticsService
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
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
    fun `vibration focus cue starts the reminder service even with zero audio volume`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val system = FakeSystem()
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = FakePreferences(
                focusSound = FocusSound.VIBRATION,
                focusSoundVolume = 0,
            ),
            system = system,
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )

        runCurrent()
        viewModel.startFocus()
        runCurrent()

        assertTrue(system.reminderStarts > 0)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `focus screen sound and volume changes persist and refresh the cue`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val system = FakeSystem()
        val preferences = FakePreferences(
            focusSound = FocusSound.FOREST,
            focusSoundVolume = 55,
        )
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = preferences,
            system = system,
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )

        runCurrent()
        assertEquals(FocusSound.FOREST, viewModel.uiState.value.focusSound)
        assertEquals(55, viewModel.uiState.value.focusSoundVolume)

        viewModel.startFocus()
        runCurrent()
        val startsBeforeChange = system.reminderStarts

        viewModel.setFocusSound(FocusSound.RAIN)
        viewModel.setFocusSoundVolume(80)
        runCurrent()

        assertEquals(FocusSound.RAIN, viewModel.uiState.value.focusSound)
        assertEquals(80, viewModel.uiState.value.focusSoundVolume)
        assertEquals(FocusSound.RAIN, preferences.current.focusSound)
        assertEquals(80, preferences.current.focusSoundVolume)
        assertTrue(system.reminderStarts > startsBeforeChange)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `focus screen mute toggles volume and keeps the session service alive`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val system = FakeSystem()
        val preferences = FakePreferences(
            focusSound = FocusSound.RAIN,
            focusSoundVolume = 60,
        )
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = preferences,
            system = system,
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )

        runCurrent()
        viewModel.startFocus()
        runCurrent()
        val startsBeforeMute = system.reminderStarts

        viewModel.toggleFocusSoundMuted()
        runCurrent()

        assertEquals(0, viewModel.uiState.value.focusSoundVolume)
        assertEquals(0, preferences.current.focusSoundVolume)
        assertTrue(system.reminderStarts > startsBeforeMute)
        assertEquals(0, system.reminderStops)

        viewModel.toggleFocusSoundMuted()
        runCurrent()

        assertEquals(60, viewModel.uiState.value.focusSoundVolume)
        assertEquals(60, preferences.current.focusSoundVolume)

        // Choosing another audible sound while muted restores the last level.
        viewModel.toggleFocusSoundMuted()
        runCurrent()
        viewModel.setFocusSound(FocusSound.OCEAN)
        runCurrent()

        assertEquals(FocusSound.OCEAN, viewModel.uiState.value.focusSound)
        assertEquals(60, viewModel.uiState.value.focusSoundVolume)
        assertEquals(60, preferences.current.focusSoundVolume)
        viewModel.viewModelScope.cancel()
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
    fun `starting a session silences notifications when blockNotifications is on`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val system = FakeSystem()
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = FakePreferences(blockNotifications = true),
            system = system,
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )

        runCurrent()
        viewModel.startFocus()
        runCurrent()

        assertEquals(1, system.silenceCalls)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `starting a session leaves notifications alone when blockNotifications is off`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val system = FakeSystem()
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = FakePreferences(blockNotifications = false),
            system = system,
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )

        runCurrent()
        viewModel.startFocus()
        runCurrent()

        assertEquals(0, system.silenceCalls)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `pending start request auto-starts instead of stopping on ready`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val requests = FocusStartRequests()
        requests.requestStart(40)
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = FakePreferences(),
            system = FakeSystem(),
            analytics = NoOpAnalyticsService,
            startRequests = requests,
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )

        runCurrent()

        assertEquals(FocusPhase.RUNNING, viewModel.uiState.value.phase)
        assertEquals(40, viewModel.uiState.value.durationMinutes)
        assertEquals(40 * 60_000L, viewModel.uiState.value.remainingMillis)
        assertTrue(repository.active.value != null)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `auto break waits for completion summary and exits after skip`() = runTest {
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
        val breakManager = BreakSessionManager(repository, clock)
        val viewModel = FocusViewModel(
            sessionManager = FocusSessionManager(repository, clock),
            repository = repository,
            preferences = FakePreferences(autoStartBreak = true),
            system = FakeSystem(),
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = breakManager,
        )

        runCurrent()
        clock.advance(elapsedMillis = 61_000L, epochMillis = 61_000L)
        advanceTimeBy(1_300L)
        runCurrent()

        assertEquals(FocusPhase.COMPLETED, viewModel.uiState.value.phase)
        assertEquals(emptyList(), repository.acknowledged)

        viewModel.continueAfterCompletion()
        runCurrent()

        assertEquals(FocusPhase.BREAK, viewModel.uiState.value.phase)
        assertEquals(emptyList(), repository.acknowledged)

        viewModel.skipBreak()
        runCurrent()
        runCurrent()

        assertEquals(listOf("session"), repository.acknowledged)
        assertEquals(null, breakManager.active.value)
        viewModel.viewModelScope.cancel()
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

    @Test
    fun `starting a focus session stores the draft intention and energy`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val manager = FocusSessionManager(repository, clock)
        val viewModel = FocusViewModel(
            sessionManager = manager,
            repository = repository,
            preferences = FakePreferences(),
            system = FakeSystem(),
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )
        runCurrent()

        viewModel.setIntention("  Finish the draft  ")
        viewModel.setEnergy(FocusEnergy.HIGH)
        viewModel.startFocus()
        runCurrent()

        val sessionId = requireNotNull(repository.active.value?.id)
        assertEquals(FocusPhase.RUNNING, viewModel.uiState.value.phase)
        assertEquals(
            FocusReflection(
                sessionId = sessionId,
                intention = "Finish the draft",
                energy = FocusEnergy.HIGH,
            ),
            repository.reflections[sessionId],
        )
        assertEquals("Finish the draft", viewModel.uiState.value.intention)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `completion loads the reflection and saving the mood persists it`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val clock = FakeClock()
        val repository = FakeFocusRepository()
        val session = ActiveFocusSession(
            id = "session-reflect",
            status = FocusSessionStatus.RUNNING,
            durationMillis = 60_000L,
            startedAtEpochMillis = clock.epochMillis(),
            endsAtEpochMillis = clock.epochMillis() + 60_000L,
            remainingWhenPausedMillis = 60_000L,
        )
        repository.active.value = session
        repository.reflections[session.id] = FocusReflection(
            sessionId = session.id,
            intention = "Read one chapter",
            energy = FocusEnergy.STEADY,
            mood = FocusReflectionMood.OKAY,
        )
        val manager = FocusSessionManager(repository, clock)
        val viewModel = FocusViewModel(
            sessionManager = manager,
            repository = repository,
            preferences = FakePreferences(),
            system = FakeSystem(),
            analytics = NoOpAnalyticsService,
            startRequests = FocusStartRequests(),
            notificationHistory = FakeNotificationHistory(),
            breakManager = BreakSessionManager(repository, clock),
        )
        runCurrent()

        clock.advance(elapsedMillis = 61_000L, epochMillis = 61_000L)
        advanceUntilIdle()

        assertEquals(FocusPhase.COMPLETED, viewModel.uiState.value.phase)
        assertEquals("Read one chapter", viewModel.uiState.value.intention)
        assertEquals(FocusEnergy.STEADY, viewModel.uiState.value.energy)
        assertEquals(FocusReflectionMood.OKAY, viewModel.uiState.value.reflectionMood)

        viewModel.saveReflection(FocusReflectionMood.FOCUSED)
        advanceUntilIdle()

        assertEquals(FocusReflectionMood.FOCUSED, viewModel.uiState.value.reflectionMood)
        assertEquals(
            FocusReflectionMood.FOCUSED,
            repository.reflections[session.id]?.mood,
        )
        viewModel.viewModelScope.cancel()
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

    private class FakePreferences(
        blockNotifications: Boolean = false,
        autoStartBreak: Boolean = false,
        focusSound: FocusSound = FocusSound.FOREST,
        focusSoundVolume: Int = FocusPreferences.DEFAULT_FOCUS_SOUND_VOLUME,
    ) : FocusPreferencesRepository {
        var current = FocusPreferences(
            defaultDurationMinutes = 25,
            autoStartBreak = autoStartBreak,
            blockNotifications = blockNotifications,
            focusSound = focusSound,
            focusSoundVolume = focusSoundVolume,
        )
        override suspend fun load() = current
        override suspend fun save(preferences: FocusPreferences) {
            current = preferences
        }
        override suspend fun applyRemote(preferences: FocusPreferences) {
            current = preferences
        }
        override suspend fun setDefaultDurationMinutes(minutes: Int) = Unit
        override suspend fun setKeepMeInFocus(enabled: Boolean) = Unit
    }

    private class FakeSystem : FocusSystemController {
        var breakRemindersScheduled = 0
        var completionNotifications = 0
        var silenceCalls = 0
        var reminderStarts = 0
        var reminderStops = 0

        override fun notificationsPermissionGranted(): Boolean = true
        override fun canSilenceNotifications(): Boolean = true
        override fun isNotificationSilencingActive(): Boolean = false
        override fun silenceNotifications(): Boolean {
            silenceCalls += 1
            return true
        }
        override fun restoreNotificationSilencing() = Unit
        override fun openNotificationSilenceSettings() = Unit
        override fun openNotificationSettings() = Unit
        override fun startFocusReminder(): Boolean {
            reminderStarts += 1
            return true
        }
        override fun stopFocusReminder() {
            reminderStops += 1
        }
        override fun scheduleBreakReminder(
            minutes: Int,
            completedAtEpochMillis: Long,
            completionId: String?,
        ) {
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

        val reflections = mutableMapOf<String, FocusReflection>()

        override suspend fun saveFocusIntention(
            sessionId: String,
            intention: String?,
            energy: FocusEnergy?,
        ) {
            val existing = reflections[sessionId] ?: FocusReflection(sessionId)
            reflections[sessionId] = existing.copy(intention = intention, energy = energy)
        }

        override suspend fun saveFocusReflectionMood(
            sessionId: String,
            mood: FocusReflectionMood,
        ) {
            val existing = reflections[sessionId] ?: FocusReflection(sessionId)
            reflections[sessionId] = existing.copy(mood = mood)
        }

        override suspend fun saveFocusReflectionTag(sessionId: String, tag: String?) {
            val existing = reflections[sessionId] ?: FocusReflection(sessionId)
            reflections[sessionId] = existing.copy(tag = tag)
        }

        override fun observeJournal(): Flow<List<FocusJournalEntry>> =
            kotlinx.coroutines.flow.flowOf(emptyList())

        override suspend fun focusReflection(sessionId: String): FocusReflection? =
            reflections[sessionId]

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
