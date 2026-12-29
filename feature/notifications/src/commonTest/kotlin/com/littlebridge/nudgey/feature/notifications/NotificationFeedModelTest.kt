package com.littlebridge.nudgey.feature.notifications

import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationFeedModelTest {

    private val today = 100L
    private val yesterday = today - 1

    @Test
    fun `partitions unread actionable, unread informational and read history`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification("attention", read = false, action = NotificationAction.OpenFocus),
                notification(
                    "knowing",
                    read = false,
                    action = NotificationAction.None,
                    category = NotificationCategory.UPDATE,
                ),
                notification("read", read = true, action = NotificationAction.OpenFocus),
            ),
            selectedCategory = null,
            todayEpochDay = today,
        )

        assertEquals(
            listOf(
                NotificationSection.NEEDS_ATTENTION,
                NotificationSection.WORTH_KNOWING,
                NotificationSection.EARLIER,
            ),
            feed.sections.map { it.section },
        )
        assertEquals(listOf("attention"), feed.sections[0].clusters.map { it.representative.id })
        assertEquals(listOf("knowing"), feed.sections[1].clusters.map { it.representative.id })
        assertEquals(listOf("read"), feed.sections[2].dayGroups.single().clusters.map { it.representative.id })
        assertEquals(1, feed.needsAttentionCount)
        assertEquals(1, feed.worthKnowingCount)
        assertEquals(2, feed.unreadCount)
    }

    @Test
    fun `keeps repeated notifications as individual actionable items in one cluster`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification("break-2", title = "Time for a mindful break", createdAt = 2_000L),
                notification("break-1", title = "Time for a mindful break", createdAt = 1_000L),
            ),
            selectedCategory = null,
            todayEpochDay = today,
        )

        val cluster = feed.sections.single().clusters.single()
        assertEquals(2, cluster.count)
        assertEquals(2, cluster.unreadCount)
        assertTrue(cluster.isRepeated)
        assertEquals(listOf("break-2", "break-1"), cluster.notifications.map { it.id })
        assertEquals("break-2", cluster.representative.id)
        assertEquals(2_000L, cluster.notifications.first().createdAtEpochMillis)
        assertEquals(1_000L, cluster.notifications.last().createdAtEpochMillis)
        assertEquals(
            listOf(NotificationAction.OpenFocus, NotificationAction.OpenFocus),
            cluster.notifications.map { it.action },
        )
        assertEquals(
            listOf("break-2", "break-1"),
            feed.sections.single().clusters.flatMap { it.notifications }.map { it.id },
        )
    }

    @Test
    fun `groups repeated descriptions that differ only by numbers`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification(
                    "focus-25",
                    title = "Time for a mindful break",
                    description = "You focused for 25 min. Take a short walk.",
                    action = NotificationAction.OpenActivityLanding,
                ),
                notification(
                    "focus-50",
                    title = "Time for a mindful break",
                    description = "You focused for 50 min. Take a short walk.",
                    action = NotificationAction.OpenActivityLanding,
                ),
            ),
            selectedCategory = null,
            todayEpochDay = today,
        )

        assertEquals(1, feed.sections.single().clusters.size)
        assertEquals(2, feed.sections.single().clusters.single().count)
    }

    @Test
    fun `does not cluster different destinations or categories`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification("walk", action = NotificationAction.OpenActivity("walk")),
                notification("music", action = NotificationAction.OpenActivity("music")),
                notification("tip", category = NotificationCategory.TIP),
            ),
            selectedCategory = null,
            todayEpochDay = today,
        )

        assertEquals(3, feed.sections.single().clusters.size)
    }

    @Test
    fun `filter counts use the whole history`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification("reminder", category = NotificationCategory.REMINDER),
                notification("update", category = NotificationCategory.UPDATE),
                notification("tip", category = NotificationCategory.TIP),
                notification("tip-2", category = NotificationCategory.TIP),
            ),
            selectedCategory = NotificationCategory.TIP,
            todayEpochDay = today,
        )

        assertEquals(4, feed.filterCounts.all)
        assertEquals(1, feed.filterCounts.reminders)
        assertEquals(1, feed.filterCounts.updates)
        assertEquals(2, feed.filterCounts.tips)
        assertEquals(2, feed.filterCounts.countFor(NotificationCategory.TIP))
        assertEquals(4, feed.filterCounts.countFor(null))
    }

    @Test
    fun `category filter limits sections but not filter counts`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification("reminder", category = NotificationCategory.REMINDER),
                notification("update", category = NotificationCategory.UPDATE),
            ),
            selectedCategory = NotificationCategory.UPDATE,
            todayEpochDay = today,
        )

        assertEquals(listOf("update"), feed.sections.flatMap { section ->
            section.clusters.flatMap { cluster -> cluster.notifications.map { it.id } }
        })
        assertEquals(2, feed.filterCounts.all)
        assertEquals(1, feed.needsAttentionCount)
    }

    @Test
    fun `feed contains only notifications visible under the active filter`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification("reminder", category = NotificationCategory.REMINDER),
                notification("update", category = NotificationCategory.UPDATE),
            ),
            selectedCategory = NotificationCategory.UPDATE,
            todayEpochDay = today,
        )

        assertTrue(feed.contains("update"))
        assertFalse(feed.contains("reminder"))
    }

    @Test
    fun `earlier keeps day grouping`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification("today-read", read = true, createdDay = today),
                notification("yesterday-read", read = true, createdDay = yesterday),
                notification("older-read", read = true, createdDay = today - 5),
            ),
            selectedCategory = null,
            todayEpochDay = today,
        )

        val earlier = feed.sections.single()
        assertEquals(NotificationSection.EARLIER, earlier.section)
        assertEquals(
            listOf(
                NotificationDayBucket.TODAY,
                NotificationDayBucket.YESTERDAY,
                NotificationDayBucket.OLDER,
            ),
            earlier.dayGroups.map { it.bucket },
        )
    }

    @Test
    fun `clusters repeated read items separately per day`() {
        val feed = buildNotificationFeed(
            notifications = listOf(
                notification(
                    "today-read",
                    read = true,
                    createdDay = today,
                    title = "Same title",
                ),
                notification(
                    "yesterday-read",
                    read = true,
                    createdDay = yesterday,
                    title = "Same title",
                ),
            ),
            selectedCategory = null,
            todayEpochDay = today,
        )

        val earlier = feed.sections.single()
        assertEquals(2, earlier.dayGroups.size)
        assertFalse(earlier.dayGroups.any { group -> group.clusters.single().isRepeated })
    }

    @Test
    fun `every notification appears exactly once`() {
        val notifications = listOf(
            notification("a", read = false, action = NotificationAction.OpenFocus),
            notification("b", read = false, action = NotificationAction.None),
            notification("c", read = true, action = NotificationAction.None),
            notification("d", read = false, action = NotificationAction.OpenProgress, category = NotificationCategory.UPDATE),
        )
        val feed = buildNotificationFeed(notifications, null, today)

        val ids = feed.sections.flatMap { section ->
            section.clusters.flatMap { cluster -> cluster.notifications.map { it.id } } +
                section.dayGroups.flatMap { group ->
                    group.clusters.flatMap { cluster -> cluster.notifications.map { it.id } }
                }
        }
        assertEquals(notifications.map { it.id }.sorted(), ids.sorted())
    }

    private fun notification(
        id: String,
        title: String = id,
        description: String = "Description",
        category: NotificationCategory = NotificationCategory.REMINDER,
        read: Boolean = false,
        action: NotificationAction = NotificationAction.OpenFocus,
        createdAt: Long = 1_000L,
        createdDay: Long = today,
    ) = AppNotification(
        id = id,
        category = category,
        title = title,
        description = description,
        createdAtEpochMillis = createdAt,
        createdEpochDay = createdDay,
        read = read,
        action = action,
    )
}
