package com.littlebridge.nudgey.feature.notifications

import androidx.compose.runtime.Immutable
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory

/** The three scannable bands of the notification feed. */
enum class NotificationSection {
    NEEDS_ATTENTION,
    WORTH_KNOWING,
    EARLIER,
}

/** Day labels retained inside the read-history band. */
enum class NotificationDayBucket {
    TODAY,
    YESTERDAY,
    OLDER,
}

/**
 * One presentation cluster. [notifications] always keeps every original item,
 * newest first, so expanding the cluster can restore each item's own read
 * state, timestamp and action without touching the database.
 */
@Immutable
data class NotificationCluster(
    val key: String,
    val notifications: List<AppNotification>,
    val dayBucket: NotificationDayBucket? = null,
) {
    val representative: AppNotification get() = notifications.first()
    val count: Int get() = notifications.size
    val unreadCount: Int get() = notifications.count { !it.read }
    val isRepeated: Boolean get() = notifications.size > 1
}

@Immutable
data class NotificationDayGroup(
    val bucket: NotificationDayBucket,
    val clusters: List<NotificationCluster>,
)

@Immutable
data class NotificationFeedSection(
    val section: NotificationSection,
    val clusters: List<NotificationCluster> = emptyList(),
    val dayGroups: List<NotificationDayGroup> = emptyList(),
)

@Immutable
data class NotificationFilterCounts(
    val all: Int = 0,
    val reminders: Int = 0,
    val updates: Int = 0,
    val tips: Int = 0,
) {
    fun countFor(category: NotificationCategory?): Int = when (category) {
        null -> all
        NotificationCategory.REMINDER -> reminders
        NotificationCategory.UPDATE -> updates
        NotificationCategory.TIP -> tips
    }
}

@Immutable
data class NotificationFeed(
    val sections: List<NotificationFeedSection>,
    val filterCounts: NotificationFilterCounts,
    val needsAttentionCount: Int,
    val worthKnowingCount: Int,
    val unreadCount: Int,
    val readCount: Int,
) {
    val isEmpty: Boolean get() = sections.isEmpty()

    /** Whether this notification survives the active category filter. */
    fun contains(notificationId: String): Boolean = sections.any { section ->
        section.clusters.any { cluster ->
            cluster.notifications.any { it.id == notificationId }
        } || section.dayGroups.any { group ->
            group.clusters.any { cluster ->
                cluster.notifications.any { it.id == notificationId }
            }
        }
    }
}

/**
 * Builds the visible feed without mutating history. Filter counts always
 * describe the complete history so a selected category never changes the
 * numbers on the other chips.
 */
fun buildNotificationFeed(
    notifications: List<AppNotification>,
    selectedCategory: NotificationCategory?,
    todayEpochDay: Long,
): NotificationFeed {
    val filterCounts = NotificationFilterCounts(
        all = notifications.size,
        reminders = notifications.count { it.category == NotificationCategory.REMINDER },
        updates = notifications.count { it.category == NotificationCategory.UPDATE },
        tips = notifications.count { it.category == NotificationCategory.TIP },
    )
    val visible = if (selectedCategory == null) {
        notifications
    } else {
        notifications.filter { it.category == selectedCategory }
    }

    val sections = NotificationSection.entries.mapNotNull { section ->
        val matching = visible.filter { it.section() == section }
        if (matching.isEmpty()) return@mapNotNull null
        if (section == NotificationSection.EARLIER) {
            val clusters = cluster(matching, todayEpochDay, includeDay = true)
            NotificationFeedSection(
                section = section,
                dayGroups = NotificationDayBucket.entries.mapNotNull { bucket ->
                    val bucketClusters = clusters.filter { it.dayBucket == bucket }
                    if (bucketClusters.isEmpty()) null else NotificationDayGroup(bucket, bucketClusters)
                },
            )
        } else {
            NotificationFeedSection(
                section = section,
                clusters = cluster(matching, todayEpochDay, includeDay = false),
            )
        }
    }

    return NotificationFeed(
        sections = sections,
        filterCounts = filterCounts,
        needsAttentionCount = visible.count { it.section() == NotificationSection.NEEDS_ATTENTION },
        worthKnowingCount = visible.count { it.section() == NotificationSection.WORTH_KNOWING },
        unreadCount = notifications.count { !it.read },
        readCount = notifications.count { it.read },
    )
}

private fun AppNotification.section(): NotificationSection = when {
    // Unread reminders always deserve attention, even informational ones.
    !read && (action != NotificationAction.None || category == NotificationCategory.REMINDER) ->
        NotificationSection.NEEDS_ATTENTION
    !read -> NotificationSection.WORTH_KNOWING
    else -> NotificationSection.EARLIER
}

private fun cluster(
    notifications: List<AppNotification>,
    todayEpochDay: Long,
    includeDay: Boolean,
): List<NotificationCluster> = notifications
    .groupBy { notification ->
        val bucket = if (includeDay) notification.dayBucket(todayEpochDay) else null
        notification.clusterKey(bucket)
    }
    .map { (key, items) ->
        val sorted = items.sortedWith(
            compareByDescending<AppNotification> { it.createdAtEpochMillis }
                .thenByDescending { it.id },
        )
        NotificationCluster(
            key = key,
            notifications = sorted,
            dayBucket = if (includeDay) sorted.first().dayBucket(todayEpochDay) else null,
        )
    }
    .sortedWith(
        compareByDescending<NotificationCluster> { it.representative.createdAtEpochMillis }
            .thenByDescending { it.key },
    )

private fun AppNotification.dayBucket(todayEpochDay: Long): NotificationDayBucket = when (createdEpochDay) {
    todayEpochDay -> NotificationDayBucket.TODAY
    todayEpochDay - 1 -> NotificationDayBucket.YESTERDAY
    else -> NotificationDayBucket.OLDER
}

private fun AppNotification.clusterKey(bucket: NotificationDayBucket?): String {
    val actionKey = when (val target = action) {
        NotificationAction.None -> "none"
        NotificationAction.OpenFocus -> "focus"
        NotificationAction.OpenProgress -> "progress"
        NotificationAction.OpenActivityLanding -> "activity-landing"
        is NotificationAction.OpenActivity -> "activity:${target.activityId}"
    }
    val normalizedTitle = title.trim().lowercase().replace(WHITESPACE, " ")
    val normalizedBody = description.trim().lowercase()
        .replace(NUMBERS, "#")
        .replace(WHITESPACE, " ")
    return listOf(
        category.name,
        normalizedTitle,
        normalizedBody,
        actionKey,
        bucket?.name ?: "-",
    ).joinToString("|")
}

private val NUMBERS = Regex("\\d+")
private val WHITESPACE = Regex("\\s+")
