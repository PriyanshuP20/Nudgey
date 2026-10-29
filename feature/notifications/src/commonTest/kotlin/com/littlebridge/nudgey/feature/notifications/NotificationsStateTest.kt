package com.littlebridge.nudgey.feature.notifications

import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationsStateTest {

    private val notifications = listOf(
        notification("reminder", NotificationCategory.REMINDER, read = false),
        notification("update", NotificationCategory.UPDATE, read = true),
        notification("tip", NotificationCategory.TIP, read = true),
    )

    @Test
    fun allCategoryShowsEveryNotification() {
        val state = NotificationsUiState(
            notifications = notifications,
            todayEpochDay = 20_755,
        )
        assertEquals(notifications, state.visibleNotifications)
        assertEquals(1, state.unreadCount)
    }

    @Test
    fun categoryFilterOnlyShowsMatchingNotifications() {
        val state = NotificationsUiState(
            notifications = notifications,
            selectedCategory = NotificationCategory.UPDATE,
        )
        assertEquals(listOf("update"), state.visibleNotifications.map { it.id })
    }

    @Test
    fun categoryWithNoNotificationsIsEmpty() {
        val state = NotificationsUiState(
            notifications = notifications.filter { it.category != NotificationCategory.TIP },
            selectedCategory = NotificationCategory.TIP,
        )
        assertEquals(emptyList(), state.visibleNotifications)
    }

    private fun notification(
        id: String,
        category: NotificationCategory,
        read: Boolean,
    ) = AppNotification(
        id = id,
        category = category,
        title = id,
        description = "Description",
        createdAtEpochMillis = 1_793_000_000_000L,
        createdEpochDay = 20_755,
        read = read,
        action = NotificationAction.None,
    )
}
