package com.littlebridge.nudgey.feature.notifications

import com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestScheduler
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.notification.NotificationChannelStatus
import com.littlebridge.nudgey.core.notification.NotificationChannelStatusProvider
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationPreferencesViewModelTest {

    @Test
    fun `loads permission, channels and digest`() {
        val viewModel = viewModel(
            permissions = FakePermissions(granted = true),
            channels = FakeChannels(
                listOf(
                    NotificationChannelStatus("nudgey_breaks", "Mindful breaks", enabled = true, importance = 3),
                ),
            ),
            digest = NotificationDigestPreferences(enabled = true, frequency = NotificationDigestFrequency.WEEKLY),
        )

        val state = viewModel.state.value
        assertTrue(state.loaded)
        assertTrue(state.permissionGranted)
        assertEquals(1, state.channels.size)
        assertEquals(NotificationDigestFrequency.WEEKLY, state.digest.frequency)
        assertTrue(state.digest.enabled)
    }

    @Test
    fun `category toggle persists and reschedules the digest`() {
        val settings = FakeDigestSettings(NotificationDigestPreferences(enabled = true))
        val scheduler = FakeScheduler()
        val viewModel = viewModel(settings = settings, scheduler = scheduler)

        viewModel.setIncludeTips(false)

        assertFalse(settings.saved.includeTips)
        assertEquals(settings.saved, scheduler.scheduled)
    }

    @Test
    fun `disabling summaries schedules the disabled policy`() {
        val settings = FakeDigestSettings(NotificationDigestPreferences(enabled = true))
        val scheduler = FakeScheduler()
        val viewModel = viewModel(settings = settings, scheduler = scheduler)

        viewModel.setDigestEnabled(false)

        assertFalse(settings.saved.enabled)
        assertFalse(scheduler.scheduled?.enabled ?: true)
    }

    @Test
    fun `quiet hours toggle uses the enforced overnight window`() {
        val settings = FakeDigestSettings(NotificationDigestPreferences(quietStartHour = 0, quietEndHour = 0))
        val viewModel = viewModel(settings = settings)

        viewModel.setQuietHoursEnabled(true)

        assertEquals(22, settings.saved.quietStartHour)
        assertEquals(7, settings.saved.quietEndHour)
        assertTrue(settings.saved.isQuietHour(2))
    }

    @Test
    fun `channel load failure is surfaced instead of looking like an empty list`() {
        val viewModel = viewModel(channels = FakeChannels(emptyList(), fail = true))

        assertTrue(viewModel.state.value.channelsFailed)
    }

    @Test
    fun `refresh picks up a permission grant`() {
        val permissions = FakePermissions(granted = false)
        val viewModel = viewModel(permissions = permissions)
        assertFalse(viewModel.state.value.permissionGranted)

        permissions.granted = true
        viewModel.refresh()

        assertTrue(viewModel.state.value.permissionGranted)
    }

    private fun viewModel(
        permissions: FakePermissions = FakePermissions(),
        settings: FakeDigestSettings = FakeDigestSettings(NotificationDigestPreferences()),
        scheduler: FakeScheduler = FakeScheduler(),
        channels: FakeChannels = FakeChannels(emptyList()),
        digest: NotificationDigestPreferences? = null,
    ): NotificationPreferencesViewModel {
        digest?.let { settings.saved = it }
        return NotificationPreferencesViewModel(
            permissionController = permissions,
            digestSettings = settings,
            digestScheduler = scheduler,
            channelStatusProvider = channels,
        )
    }

    private class FakePermissions(var granted: Boolean = false) : NotificationPermissionController {
        override fun isGranted(): Boolean = granted
        override fun canRequestPermission(): Boolean = !granted
        override fun requestPermission() = Unit
        override fun openNotificationSettings() = Unit
        override fun wasRequested(): Boolean = false
        override fun isPromptDismissed(): Boolean = false
        override fun setPromptDismissed(dismissed: Boolean) = Unit
    }

    private class FakeDigestSettings(var saved: NotificationDigestPreferences) : NotificationDigestSettings {
        override fun load(): NotificationDigestPreferences = saved
        override fun save(preferences: NotificationDigestPreferences) {
            saved = preferences
        }
    }

    private class FakeScheduler : NotificationDigestScheduler {
        var scheduled: NotificationDigestPreferences? = null
        override fun schedule(preferences: NotificationDigestPreferences) {
            scheduled = preferences
        }
        override fun cancel() = Unit
    }

    private class FakeChannels(
        private val items: List<NotificationChannelStatus>,
        private val fail: Boolean = false,
    ) : NotificationChannelStatusProvider {
        override fun channels(): List<NotificationChannelStatus> {
            if (fail) error("channel read failed")
            return items
        }
        override fun openChannelSettings(channelId: String) = Unit
    }
}
