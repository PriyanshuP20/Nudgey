package com.littlebridge.nudgey.feature.notifications

import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationsViewModelTest {

    @Test
    fun `clear all emits an undo snapshot and restore re-adds the history`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val history = FakeHistory()
            history.seed(notification("a"), notification("b"))
            val viewModel = NotificationsViewModel(history, FakePermissions(), FakeClock(), FakeDigestSettings(), FakeDayProvider())

            val undoSnapshots = mutableListOf<List<AppNotification>>()
            val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.undoEvents.collect { undoSnapshots += it }
            }
            advanceUntilIdle()
            assertEquals(2, viewModel.state.value.notifications.size)

            viewModel.requestClearAll()
            advanceUntilIdle()

            assertEquals(emptyList(), history.items.value)
            assertEquals(1, undoSnapshots.size)
            assertEquals(listOf("a", "b"), undoSnapshots.single().map { it.id })

            viewModel.restoreCleared(undoSnapshots.single())
            advanceUntilIdle()

            assertEquals(listOf("a", "b"), history.items.value.map { it.id })

            collector.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `clear all on an empty history does not emit undo`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val history = FakeHistory()
            val viewModel = NotificationsViewModel(history, FakePermissions(), FakeClock(), FakeDigestSettings(), FakeDayProvider())

            val undoSnapshots = mutableListOf<List<AppNotification>>()
            val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.undoEvents.collect { undoSnapshots += it }
            }
            advanceUntilIdle()

            viewModel.requestClearAll()
            advanceUntilIdle()

            assertTrue(undoSnapshots.isEmpty())

            collector.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `mark all read emits the previous unread ids and undo restores them`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val history = FakeHistory()
            history.seed(
                notification("a"),
                notification("b").copy(read = true),
            )
            val viewModel = NotificationsViewModel(history, FakePermissions(), FakeClock(), FakeDigestSettings(), FakeDayProvider())

            val snapshots = mutableListOf<List<String>>()
            val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.markAllReadEvents.collect { snapshots += it }
            }
            advanceUntilIdle()

            viewModel.markAllRead()
            advanceUntilIdle()

            assertTrue(history.items.value.all { it.read })
            assertEquals(listOf(listOf("a")), snapshots)

            viewModel.restoreUnread(snapshots.single())
            advanceUntilIdle()

            assertEquals(listOf("a"), history.items.value.filter { !it.read }.map { it.id })

            collector.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `mark all read on an already-read history emits nothing`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val history = FakeHistory()
            history.seed(notification("a").copy(read = true))
            val viewModel = NotificationsViewModel(history, FakePermissions(), FakeClock(), FakeDigestSettings(), FakeDayProvider())

            val snapshots = mutableListOf<List<String>>()
            val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.markAllReadEvents.collect { snapshots += it }
            }
            advanceUntilIdle()

            viewModel.markAllRead()
            advanceUntilIdle()

            assertTrue(snapshots.isEmpty())

            collector.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `permission refresh reconciles with the platform controller`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val permissions = FakePermissions(granted = false, requestable = true)
            val viewModel = NotificationsViewModel(FakeHistory(), permissions, FakeClock(), FakeDigestSettings(), FakeDayProvider())
            advanceUntilIdle()

            assertEquals(false, viewModel.state.value.permissionGranted)
            assertEquals(true, viewModel.state.value.canRequestPermission)

            permissions.granted = true
            viewModel.refreshPermission()
            advanceUntilIdle()

            assertEquals(true, viewModel.state.value.permissionGranted)
            assertEquals(false, viewModel.state.value.canRequestPermission)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `not now survives a permission refresh`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val permissions = FakePermissions(granted = false, requestable = true)
            val viewModel = NotificationsViewModel(FakeHistory(), permissions, FakeClock(), FakeDigestSettings(), FakeDayProvider())
            advanceUntilIdle()

            viewModel.maybeLater()
            advanceUntilIdle()
            assertTrue(viewModel.state.value.permissionPromptDismissed)
            assertTrue(permissions.promptDismissedState)

            viewModel.refreshPermission()
            advanceUntilIdle()
            assertTrue(viewModel.state.value.permissionPromptDismissed)

            permissions.granted = true
            viewModel.refreshPermission()
            advanceUntilIdle()
            assertEquals(false, viewModel.state.value.permissionPromptDismissed)
            assertEquals(false, permissions.promptDismissedState)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `a previously requested permission exposes the rationale state`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val permissions = FakePermissions(granted = false, requestable = false, requested = true)
            val viewModel = NotificationsViewModel(FakeHistory(), permissions, FakeClock(), FakeDigestSettings(), FakeDayProvider())
            advanceUntilIdle()
            assertEquals(true, viewModel.state.value.permissionDenied)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `pull to refresh ignores a second pull while in flight`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val history = FakeHistory()
            history.seed(notification("a"))
            val viewModel = NotificationsViewModel(history, FakePermissions(), FakeClock(), FakeDigestSettings(), FakeDayProvider())
            advanceUntilIdle()
            assertEquals(1, history.observeCount)

            viewModel.refreshFromPull()
            runCurrent()
            assertTrue(viewModel.state.value.refreshing)

            viewModel.refreshFromPull()
            advanceUntilIdle()

            assertEquals(2, history.observeCount)
            assertEquals(false, viewModel.state.value.refreshing)
            assertEquals(listOf("a"), viewModel.state.value.notifications.map { it.id })
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `deleting one notification restores it exactly`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val history = FakeHistory()
            val original = notification("a").copy(title = "Exact copy", read = true)
            history.seed(original, notification("b"))
            val viewModel = NotificationsViewModel(history, FakePermissions(), FakeClock(), FakeDigestSettings(), FakeDayProvider())

            val undoSnapshots = mutableListOf<List<AppNotification>>()
            val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.undoEvents.collect { undoSnapshots += it }
            }
            advanceUntilIdle()

            viewModel.delete("a")
            advanceUntilIdle()

            assertEquals(1, undoSnapshots.size)
            assertEquals(original, undoSnapshots.single().single())
            assertEquals(listOf("b"), history.items.value.map { it.id })

            viewModel.restoreCleared(undoSnapshots.single())
            advanceUntilIdle()

            assertEquals(setOf("a", "b"), history.items.value.map { it.id }.toSet())
            assertEquals(original, history.items.value.first { it.id == "a" })

            collector.cancel()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `inside quiet hours the sleeping vine state is exposed`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = NotificationsViewModel(
                FakeHistory(),
                FakePermissions(),
                FakeClock(),
                FakeDigestSettings(
                    NotificationDigestPreferences(quietStartHour = 22, quietEndHour = 7),
                ),
                FakeDayProvider(hour = 23),
            )

            assertTrue(viewModel.state.value.quietHoursActive)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `outside quiet hours the vine stays awake`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = NotificationsViewModel(
                FakeHistory(),
                FakePermissions(),
                FakeClock(),
                FakeDigestSettings(
                    NotificationDigestPreferences(quietStartHour = 22, quietEndHour = 7),
                ),
                FakeDayProvider(hour = 12),
            )

            assertFalse(viewModel.state.value.quietHoursActive)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun notification(id: String) = AppNotification(
        id = id,
        category = NotificationCategory.REMINDER,
        title = id,
        description = "Description",
        createdAtEpochMillis = 1_793_000_000_000L,
        createdEpochDay = 20_755,
        read = false,
        action = NotificationAction.None,
    )

    private class FakeHistory : NotificationHistoryRepository {
        val items = MutableStateFlow<List<AppNotification>>(emptyList())
        var observeCount = 0
            private set

        fun seed(vararg notifications: AppNotification) {
            items.value = notifications.toList()
        }

        override fun observeAll(): Flow<List<AppNotification>> {
            observeCount++
            return items
        }

        override suspend fun add(notification: AppNotification) {
            items.update { current ->
                if (current.any { it.id == notification.id }) current else current + notification
            }
        }

        override suspend fun setRead(id: String, read: Boolean) {
            items.update { current ->
                current.map { if (it.id == id) it.copy(read = read) else it }
            }
        }

        override suspend fun markAllRead() {
            items.update { current -> current.map { it.copy(read = true) } }
        }

        override suspend fun delete(id: String) {
            items.update { current -> current.filterNot { it.id == id } }
        }

        override suspend fun clear(): List<AppNotification> {
            val removed = items.value
            items.value = emptyList()
            return removed
        }
    }

    private class FakePermissions(
        var granted: Boolean = false,
        var requestable: Boolean = false,
        var promptDismissedState: Boolean = false,
        var requested: Boolean = false,
    ) : NotificationPermissionController {
        override fun isGranted(): Boolean = granted
        override fun canRequestPermission(): Boolean = requestable && !granted
        override fun requestPermission() = Unit
        override fun openNotificationSettings() = Unit
        override fun wasRequested(): Boolean = requested
        override fun isPromptDismissed(): Boolean = promptDismissedState
        override fun setPromptDismissed(dismissed: Boolean) {
            promptDismissedState = dismissed
        }
    }

    private class FakeClock : ActivityClock {
        override fun elapsedRealtimeMillis(): Long = 0L
        override fun epochMillis(): Long = 1_793_000_000_000L
        override fun localEpochDay(): Long = 20_755
    }

    private class FakeDigestSettings(
        private val preferences: NotificationDigestPreferences = NotificationDigestPreferences(),
    ) : NotificationDigestSettings {
        override fun load(): NotificationDigestPreferences = preferences
        override fun save(preferences: NotificationDigestPreferences) = Unit
    }

    private class FakeDayProvider(private val hour: Int = 12) : CurrentDayProvider {
        override fun currentEpochDay(): Long = 20_755
        override fun localHourOfDay(epochMillis: Long): Int = hour
    }
}
