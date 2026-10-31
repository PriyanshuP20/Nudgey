package com.littlebridge.nudgey.core.common

/**
 * Platform push-notification seam. Android binds Firebase Messaging; other
 * platforms can bind a no-op implementation.
 */
interface PushTokenProvider {
    /** Current FCM registration token, or null when push is unavailable. */
    suspend fun token(): String?

    /** Subscribes this installation to backend topic names. */
    suspend fun subscribe(topics: List<String>)
}
