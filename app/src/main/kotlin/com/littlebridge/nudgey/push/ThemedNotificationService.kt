package com.littlebridge.nudgey.push

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.notification.NotificationKind
import com.littlebridge.nudgey.core.notification.NotificationService
import com.littlebridge.nudgey.focus.notification.currentNotificationAccent
import com.littlebridge.nudgey.focus.notification.currentNotificationIsOcean

/**
 * General (FCM / reminder) notification surface. Ocean themes get the ocean
 * small icon, aqua accent, and a living-reef big picture instead of the
 * forest/default system chrome.
 */
class ThemedNotificationService(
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

        val ocean = currentNotificationIsOcean(context)
        val smallIcon = when (kind) {
            NotificationKind.APP_LIMITS -> R.drawable.ic_app_limits_notification
            NotificationKind.GENERAL -> if (ocean) {
                R.drawable.ocean_ic_focus_notification
            } else {
                R.drawable.ic_focus_notification
            }
        }
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIcon)
            .setColor(currentNotificationAccent(context))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .apply {
                if (kind == NotificationKind.APP_LIMITS) {
                    setGroup(APP_LIMITS_NOTIFICATION_GROUP)
                }
            }
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)

        if (ocean) {
            val art = BitmapFactory.decodeResource(context.resources, R.drawable.ocean_notif_art_active)
            if (art != null) {
                builder
                    .setLargeIcon(art)
                    .setStyle(
                        NotificationCompat.BigPictureStyle()
                            .bigPicture(art)
                            .bigLargeIcon(null as Bitmap?),
                    )
            }
        }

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
            PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }

    private companion object {
        const val CHANNEL_ID = "sample_general"
    }
}
