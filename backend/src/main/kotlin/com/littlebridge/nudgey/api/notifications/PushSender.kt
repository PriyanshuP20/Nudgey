package com.littlebridge.nudgey.api.notifications

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.Notification
import com.littlebridge.nudgey.api.config.AppConfig
import com.littlebridge.nudgey.api.http.serviceUnavailable
import org.slf4j.LoggerFactory
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream

class PushSender(private val config: AppConfig) {
    private val log = LoggerFactory.getLogger(PushSender::class.java)

    val enabled: Boolean
        get() = !config.firebaseServiceAccount.isNullOrBlank() && !config.firebaseProjectId.isNullOrBlank()

    fun send(token: String, title: String, body: String): String {
        if (!enabled) serviceUnavailable("FCM delivery is not configured (service account required)")
        val messaging = messaging() ?: serviceUnavailable("FCM delivery is not configured")
        val message = Message.builder()
            .setToken(token)
            .setNotification(
                Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build(),
            )
            .build()
        return try {
            messaging.send(message)
        } catch (t: Throwable) {
            log.warn("FCM send failed: {}", t.message)
            serviceUnavailable("FCM delivery failed")
        }
    }

    /**
     * Data-only config refresh ping. Best-effort: returns null when FCM is not
     * configured or delivery fails; callers must never block a publish on it.
     */
    fun sendData(topic: String, data: Map<String, String>): String? {
        if (!enabled) return null
        val messaging = messaging() ?: return null
        val message = Message.builder()
            .setTopic(topic)
            .putAllData(data)
            .build()
        return try {
            messaging.send(message)
        } catch (t: Throwable) {
            log.warn("FCM data send failed: {}", t.message)
            null
        }
    }

    @Volatile
    private var messagingInstance: FirebaseMessaging? = null

    private fun messaging(): FirebaseMessaging? {
        messagingInstance?.let { return it }
        val serviceAccount = config.firebaseServiceAccount ?: return null
        val projectId = config.firebaseProjectId ?: return null
        synchronized(this) {
            messagingInstance?.let { return it }
            val stream = if (serviceAccount.trimStart().startsWith("{")) {
                ByteArrayInputStream(serviceAccount.toByteArray(Charsets.UTF_8))
            } else {
                FileInputStream(File(serviceAccount))
            }
            val credentials = stream.use { GoogleCredentials.fromStream(it) }
            val app = FirebaseApp.initializeApp(
                FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setProjectId(projectId)
                    .build(),
                "nudgey-messaging",
            )
            return FirebaseMessaging.getInstance(app).also { messagingInstance = it }
        }
    }
}
