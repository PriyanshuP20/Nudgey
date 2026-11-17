package com.littlebridge.nudgey.core.data.notification

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SqlDelightNotificationHistoryRepository(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
) : NotificationHistoryRepository {

    private val queries get() = database.notificationsQueries

    override fun observeAll(): Flow<List<AppNotification>> =
        queries.selectAppNotifications(::mapNotification)
            .asFlow()
            .mapToList(dispatchers.io)

    private fun mapNotification(
        id: String,
        category: String,
        title: String,
        description: String,
        createdAt: Long,
        createdDay: Long,
        read: Long,
        actionType: String,
        actionTarget: String?,
    ): AppNotification = AppNotification(
        id = id,
        category = NotificationCategory.entries.firstOrNull { it.name == category }
            ?: NotificationCategory.UPDATE,
        title = title,
        description = description,
        createdAtEpochMillis = createdAt,
        createdEpochDay = createdDay,
        read = read != 0L,
        action = decodeAction(actionType, actionTarget),
    )

    override suspend fun add(notification: AppNotification): Unit = withContext(dispatchers.io) {
        val (type, target) = encodeAction(notification.action)
        queries.insertAppNotification(
            id = notification.id,
            category = notification.category.name,
            title = notification.title,
            description = notification.description,
            created_at_epoch_ms = notification.createdAtEpochMillis,
            created_epoch_day = notification.createdEpochDay,
            is_read = if (notification.read) 1L else 0L,
            action_type = type,
            action_target = target,
        )
        // Keep the feed bounded (B-10/F-05).
        queries.pruneAppNotifications(NOTIFICATION_RETENTION)
    }

    override suspend fun setRead(id: String, read: Boolean): Unit = withContext(dispatchers.io) {
        queries.setAppNotificationRead(if (read) 1L else 0L, id)
    }

    override suspend fun markAllRead(): Unit = withContext(dispatchers.io) {
        queries.markAllAppNotificationsRead()
    }

    override suspend fun delete(id: String): Unit = withContext(dispatchers.io) {
        queries.deleteAppNotification(id)
    }

    override suspend fun clear(): List<AppNotification> = withContext(dispatchers.io) {
        val removed = queries.selectAppNotifications(::mapNotification).executeAsList()
        queries.deleteAllAppNotifications()
        removed
    }

    private fun encodeAction(action: NotificationAction): Pair<String, String?> = when (action) {
        NotificationAction.None -> "NONE" to null
        NotificationAction.OpenFocus -> "FOCUS" to null
        NotificationAction.OpenProgress -> "PROGRESS" to null
        NotificationAction.OpenActivityLanding -> "ACTIVITY_LANDING" to null
        is NotificationAction.OpenActivity -> "ACTIVITY" to action.activityId
    }

    private companion object {
        const val NOTIFICATION_RETENTION = 500L
    }

    private fun decodeAction(type: String, target: String?): NotificationAction = when (type) {
        "FOCUS" -> NotificationAction.OpenFocus
        "PROGRESS" -> NotificationAction.OpenProgress
        "ACTIVITY_LANDING" -> NotificationAction.OpenActivityLanding
        "ACTIVITY" -> target?.takeIf { it.isNotBlank() }
            ?.let(NotificationAction::OpenActivity)
            ?: NotificationAction.None
        else -> NotificationAction.None
    }
}
