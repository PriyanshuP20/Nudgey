package com.littlebridge.nudgey.feature.settings

import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DigestPreferencesUpdateTest {

    @Test
    fun `digest updates preserve fields written by the preferences screen`() {
        val store = FakeSettings(
            NotificationDigestPreferences(
                includeTips = true,
                quietStartHour = 0,
                quietEndHour = 0,
            ),
        )

        val updated = updateDigestPreferences(store) { it.copy(includeTips = false) }

        assertFalse(updated.includeTips)
        assertEquals(0, store.saved.quietStartHour)
        assertEquals(0, store.saved.quietEndHour)
    }

    private class FakeSettings(var saved: NotificationDigestPreferences) : NotificationDigestSettings {
        override fun load(): NotificationDigestPreferences = saved
        override fun save(preferences: NotificationDigestPreferences) {
            saved = preferences
        }
    }
}
