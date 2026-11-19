package com.littlebridge.nudgey.core.domain.notification

import kotlinx.coroutines.flow.Flow

enum class NotificationCategory { REMINDER, UPDATE, TIP }

/** Validated, typed destinations for in-app notification actions. */
sealed interface NotificationAction {
    data object None : NotificationAction
    data object OpenFocus : NotificationAction
    data object OpenProgress : NotificationAction
    data object OpenActivityLanding : NotificationAction
    data class OpenActivity(val activityId: String) : NotificationAction
}

data class AppNotification(
    val id: String,
    val category: NotificationCategory,
    val title: String,
    val description: String,
    val createdAtEpochMillis: Long,
    val createdEpochDay: Long,
    val read: Boolean,
    val action: NotificationAction,
)

/** Persisted in-app notification history, separate from the system tray. */
interface NotificationHistoryRepository {
    fun observeAll(): Flow<List<AppNotification>>
    suspend fun add(notification: AppNotification)
    suspend fun setRead(id: String, read: Boolean)
    suspend fun markAllRead()
    suspend fun delete(id: String)
    /** Clears the history atomically and returns the removed rows for undo. */
    suspend fun clear(): List<AppNotification>
}
