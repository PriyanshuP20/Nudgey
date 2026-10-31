package com.littlebridge.nudgey.api.notifications

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.http.notFound
import com.littlebridge.nudgey.api.http.serviceUnavailable
import com.littlebridge.nudgey.api.util.Validation
import kotlinx.serialization.json.Json
import java.util.UUID

class NotificationService(
    private val database: Database,
    private val pushSender: PushSender,
    private val json: Json,
    private val repository: NotificationRepository = NotificationRepository(json),
) {
    fun list(userId: UUID, cursorRaw: String?, limit: Int): NotificationPage {
        database.requireOperational()
        val cursor = repository.decodeCursor(cursorRaw)
        return database.withConnection { connection -> repository.list(connection, userId, cursor, limit) }
    }

    fun markRead(userId: UUID, announcementIdRaw: String?): NotificationReadResponse {
        database.requireOperational()
        val announcementId = Validation.uuid(announcementIdRaw, "notificationId")
        val readAt = database.withConnection { connection ->
            repository.markRead(connection, userId, announcementId)
        } ?: notFound("Notification not found")
        return NotificationReadResponse(readAtEpochMillis = readAt.toEpochMilli())
    }

    fun sendTest(userId: UUID): TestNotificationResponse {
        database.requireOperational()
        if (!pushSender.enabled) {
            serviceUnavailable("FCM delivery is not configured (service account required)")
        }
        val token = database.withConnection { connection -> repository.latestFcmToken(connection, userId) }
            ?: badRequest("register a device with an FCM token first")
        val messageId = pushSender.send(
            token = token,
            title = "Nudgey test notification",
            body = "Notifications are working.",
        )
        return TestNotificationResponse(messageId = messageId)
    }
}
