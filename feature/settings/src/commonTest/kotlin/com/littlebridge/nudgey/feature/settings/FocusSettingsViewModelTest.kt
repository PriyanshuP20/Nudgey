package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FocusSettingsViewModelTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `block notifications guard and persist`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val prefs = FakePreferences()
        val system = FakeSystem(silenceAccess = false)
        val viewModel = FocusSettingsViewModel(prefs, system)
        runCurrent()

        viewModel.setBlockNotifications(true)
        runCurrent()
        assertFalse(viewModel.uiState.value.blockNotifications)
        assertEquals(0, prefs.saveCount)

        system.silenceAccess = true
        viewModel.refreshPermissionState()
        viewModel.setBlockNotifications(true)
        runCurrent()
        assertTrue(viewModel.uiState.value.blockNotifications)
        assertTrue(prefs.saved.blockNotifications)
    }

    @Test
    fun `disabling block notifications restores active silencing`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val prefs = FakePreferences(FocusPreferences(blockNotifications = true))
        val system = FakeSystem(silenceAccess = true, silencingActive = true)
        val viewModel = FocusSettingsViewModel(prefs, system)
        runCurrent()

        viewModel.setBlockNotifications(false)
        runCurrent()

        assertFalse(viewModel.uiState.value.blockNotifications)
        assertTrue(system.restored)
    }

    @Test
    fun `keep me in focus needs notification permission and saves preference`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val prefs = FakePreferences()
        val system = FakeSystem(notificationsGranted = false)
        val viewModel = FocusSettingsViewModel(prefs, system)
        runCurrent()

        viewModel.setKeepMeInFocus(true)
        runCurrent()
        assertFalse(viewModel.uiState.value.keepMeInFocus)
        assertEquals(0, prefs.saveCount)

        system.notificationsGranted = true
        viewModel.refreshPermissionState()
        viewModel.setKeepMeInFocus(true)
        runCurrent()
        assertTrue(viewModel.uiState.value.keepMeInFocus)
        assertTrue(prefs.saved.keepMeInFocus)
    }

    @Test
    fun `disabling keep me in focus stops the focus reminder`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val prefs = FakePreferences(FocusPreferences(keepMeInFocus = true))
        val system = FakeSystem()
        val viewModel = FocusSettingsViewModel(prefs, system)
        runCurrent()

        viewModel.setKeepMeInFocus(false)
        runCurrent()

        assertFalse(viewModel.uiState.value.keepMeInFocus)
        assertTrue(system.reminderStopped)
    }

    private class FakePreferences(
        initial: FocusPreferences = FocusPreferences(),
    ) : FocusPreferencesRepository {
        var saved = initial
        var saveCount = 0
        override suspend fun load(): FocusPreferences = saved
        override suspend fun save(preferences: FocusPreferences) {
            saved = preferences
            saveCount += 1
        }
        override suspend fun applyRemote(preferences: FocusPreferences) = Unit
        override suspend fun setDefaultDurationMinutes(minutes: Int) = Unit
        override suspend fun setKeepMeInFocus(enabled: Boolean) = Unit
    }

    private class FakeSystem(
        var notificationsGranted: Boolean = true,
        var silenceAccess: Boolean = true,
        var silencingActive: Boolean = false,
    ) : FocusSystemController {
        var restored = false
        var reminderStopped = false
        override fun notificationsPermissionGranted(): Boolean = notificationsGranted
        override fun canSilenceNotifications(): Boolean = silenceAccess
        override fun isNotificationSilencingActive(): Boolean = silencingActive
        override fun silenceNotifications(): Boolean = true
        override fun restoreNotificationSilencing() {
            restored = true
            silencingActive = false
        }
        override fun openNotificationSilenceSettings() = Unit
        override fun openNotificationSettings() = Unit
        override fun startFocusReminder(): Boolean = true
        override fun stopFocusReminder() {
            reminderStopped = true
        }
        override fun scheduleBreakReminder(minutes: Int, completedAtEpochMillis: Long, completionId: String?) = Unit
        override fun setScreenStayAwake(enabled: Boolean) = Unit
        override fun cancelBreakReminder() = Unit
        override fun showCompletionNotification(session: CompletedFocusSession, stats: FocusStats) = Unit
    }
}
