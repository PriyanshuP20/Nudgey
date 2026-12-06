package com.littlebridge.nudgey.feature.notifications

import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NotificationActionResolverTest {

    @Test
    fun `activity action resolves to open`() {
        val resolved = resolveNotificationActions(
            notification = notification(NotificationAction.OpenActivity("walk")),
            permissionGranted = true,
            actionAvailable = true,
        )

        assertEquals(NotificationPrimaryAction.OPEN_ACTIVITY, resolved.primary)
        assertNull(resolved.secondary)
        assertFalse(resolved.isStale)
    }

    @Test
    fun `activity landing on a reminder resolves to start`() {
        val resolved = resolveNotificationActions(
            notification = notification(NotificationAction.OpenActivityLanding),
            permissionGranted = true,
            actionAvailable = true,
        )

        assertEquals(NotificationPrimaryAction.START_ACTIVITY, resolved.primary)
    }

    @Test
    fun `activity landing on an informational update resolves to open`() {
        val resolved = resolveNotificationActions(
            notification = notification(
                action = NotificationAction.OpenActivityLanding,
                category = NotificationCategory.UPDATE,
            ),
            permissionGranted = true,
            actionAvailable = true,
        )

        assertEquals(NotificationPrimaryAction.OPEN_ACTIVITY, resolved.primary)
    }

    @Test
    fun `focus action resolves to start focus`() {
        val resolved = resolveNotificationActions(
            notification = notification(NotificationAction.OpenFocus),
            permissionGranted = true,
            actionAvailable = true,
        )

        assertEquals(NotificationPrimaryAction.START_FOCUS, resolved.primary)
    }

    @Test
    fun `progress action resolves to view progress`() {
        val resolved = resolveNotificationActions(
            notification = notification(NotificationAction.OpenProgress),
            permissionGranted = true,
            actionAvailable = true,
        )

        assertEquals(NotificationPrimaryAction.VIEW_PROGRESS, resolved.primary)
    }

    @Test
    fun `informational notification has no button action`() {
        val resolved = resolveNotificationActions(
            notification = notification(NotificationAction.None),
            permissionGranted = true,
            actionAvailable = true,
        )

        assertNull(resolved.primary)
        assertNull(resolved.secondary)
        assertFalse(resolved.isStale)
    }

    @Test
    fun `revoked permission turns a reminder into view and dismiss`() {
        val resolved = resolveNotificationActions(
            notification = notification(NotificationAction.OpenActivityLanding),
            permissionGranted = false,
            actionAvailable = true,
        )

        assertEquals(NotificationPrimaryAction.VIEW_DETAIL, resolved.primary)
        assertEquals(NotificationPrimaryAction.DISMISS, resolved.secondary)
        assertEquals(NotificationStaleReason.PERMISSION_REVOKED, resolved.staleReason)
        assertTrue(resolved.isStale)
    }

    @Test
    fun `unavailable destination turns an action into view and dismiss`() {
        val resolved = resolveNotificationActions(
            notification = notification(NotificationAction.OpenActivity("gone")),
            permissionGranted = true,
            actionAvailable = false,
        )

        assertEquals(NotificationPrimaryAction.VIEW_DETAIL, resolved.primary)
        assertEquals(NotificationPrimaryAction.DISMISS, resolved.secondary)
        assertEquals(NotificationStaleReason.DESTINATION_UNAVAILABLE, resolved.staleReason)
    }

    @Test
    fun `revoked permission does not stale an informational update`() {
        val resolved = resolveNotificationActions(
            notification = notification(
                action = NotificationAction.None,
                category = NotificationCategory.UPDATE,
            ),
            permissionGranted = false,
            actionAvailable = true,
        )

        assertNull(resolved.primary)
        assertFalse(resolved.isStale)
    }

    private fun notification(
        action: NotificationAction,
        category: NotificationCategory = NotificationCategory.REMINDER,
    ) = AppNotification(
        id = "id",
        category = category,
        title = "Title",
        description = "Description",
        createdAtEpochMillis = 1_000L,
        createdEpochDay = 100L,
        read = false,
        action = action,
    )
}
