package com.littlebridge.nudgey.push

import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.littlebridge.nudgey.sync.SyncWorker
import com.littlebridge.nudgey.core.common.AppLog
import com.littlebridge.nudgey.core.notification.NotificationService
import org.koin.core.context.GlobalContext

/**
 * Receives FCM token rotations and foreground/data messages. Background
 * notification payloads are rendered by the system; foreground messages and
 * data-only messages are posted through the shared notification service.
 */
class NudgeyMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        // Register/refresh the token through the worker so auth is restored
        // even if this callback wakes a fresh process.
        runCatching {
            WorkManager.getInstance(this)
                .enqueue(OneTimeWorkRequestBuilder<SyncWorker>().build())
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val digest = runCatching {
            koin<com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings>().load()
        }.getOrNull()
        val category = message.data["category"]?.lowercase()
        if (digest?.enabled == true && category != null) {
            val included = when (category) {
                "reminder", "reminders" -> digest.includeReminders
                "update", "updates", "announcement", "announcements" -> digest.includeUpdates
                "tip", "tips" -> digest.includeTips
                else -> false
            }
            if (included) return
        }

        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"] ?: return
        val deepLink = message.data["deepLink"] ?: message.data["deeplink"]
        val id = (message.messageId ?: "${System.currentTimeMillis()}").hashCode()
        AppLog.debug("NudgeyPush: received ${message.messageId}")
        runCatching { koin<NotificationService>().notify(id, title, body, deepLink) }
    }

    private inline fun <reified T : Any> koin(): T =
        GlobalContext.get().get<T>()
}
