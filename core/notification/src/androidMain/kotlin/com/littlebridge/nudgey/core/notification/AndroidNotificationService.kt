package com.littlebridge.nudgey.core.notification

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Android notification implementation. Bound by the Android app shell. */
class AndroidNotificationService(
    private val context: Context,
    private val channelName: String,
    private val channelDescription: String,
) : NotificationService {

    private val manager = NotificationManagerCompat.from(context)

    init {
        ensureChannel()
    }

    override fun ensureChannel() {
        val channel = NotificationChannelCompat
            .Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(channelName)
            .setDescription(channelDescription)
            .build()
        manager.createNotificationChannel(channel)
    }

    override fun notify(
        id: Int,
        title: String,
        body: String,
        deepLink: String?,
        kind: NotificationKind,
    ) {
        if (!areNotificationsEnabled()) return

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        contentIntent(id, deepLink)?.let(builder::setContentIntent)

        try {
            manager.notify(id, builder.build())
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS was revoked between the check and the post.
        }
    }

    override fun areNotificationsEnabled(): Boolean = manager.areNotificationsEnabled()

    private fun contentIntent(id: Int, deepLink: String?) =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { launch ->
            val intent = launch.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                if (!deepLink.isNullOrBlank()) {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse(deepLink)
                }
            }
            android.app.PendingIntent.getActivity(
                context,
                id,
                intent,
                android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }

    private companion object {
        const val CHANNEL_ID = "sample_general"
    }
}
