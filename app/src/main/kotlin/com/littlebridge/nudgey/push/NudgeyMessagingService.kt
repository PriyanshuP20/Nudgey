package com.littlebridge.nudgey.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.notification.NotificationService
import org.koin.core.context.GlobalContext

/**
 * Receives FCM token rotations and foreground/data messages. Background
 * notification payloads are rendered by the system; foreground messages and
 * data-only messages are posted through the shared notification service.
 */
class NudgeyMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        runCatching { koin<SyncCoordinator>().requestSync() }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"] ?: return
        val deepLink = message.data["deepLink"] ?: message.data["deeplink"]
        val id = (message.messageId ?: "${System.currentTimeMillis()}").hashCode()
        runCatching { koin<NotificationService>().notify(id, title, body, deepLink) }
    }

    private inline fun <reified T : Any> koin(): T =
        GlobalContext.get().get<T>()
}
