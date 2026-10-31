package com.littlebridge.nudgey.push

import com.google.firebase.messaging.FirebaseMessaging
import com.littlebridge.nudgey.core.common.PushTokenProvider
import kotlinx.coroutines.tasks.await

class FirebasePushTokenProvider : PushTokenProvider {
    override suspend fun token(): String? =
        runCatching { FirebaseMessaging.getInstance().token.await() }.getOrNull()

    override suspend fun subscribe(topics: List<String>) {
        val messaging = FirebaseMessaging.getInstance()
        topics.forEach { topic ->
            runCatching { messaging.subscribeToTopic(topic).await() }
        }
    }
}
