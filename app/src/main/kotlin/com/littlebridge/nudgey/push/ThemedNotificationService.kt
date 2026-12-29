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
import com.littlebridge.nudgey.focus.notification.currentNotificationIsFire
import com.littlebridge.nudgey.focus.notification.currentNotificationIsOcean

/**
 * General (FCM / reminder) notification surface. Ocean themes get the ocean
 * small icon, aqua accent, and a living-reef big picture; Ember/Fire themes get
 * the flame mark and a molten big picture. Forest and the neutral themes keep
 * the default system chrome.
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
        val fire = currentNotificationIsFire(context)
        val smallIcon = when (kind) {
            // The status bar masks small icons to a silhouette, so use the app's
            // leaf mark rather than the old hourglass. Fire uses its flame mark.
            NotificationKind.APP_LIMITS -> if (fire) {
                R.drawable.fire_ic_focus_notification
            } else {
                R.drawable.ic_notification_leaf
            }
            NotificationKind.GENERAL -> when {
                fire -> R.drawable.fire_ic_focus_notification
                ocean -> R.drawable.ocean_ic_focus_notification
                else -> R.drawable.ic_focus_notification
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
                    // The colourful app icon, as requested, in the notification
                    // body. Small icons cannot be colourful on Android.
                    launcherIcon()?.let(::setLargeIcon)
                }
            }
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)

        // Fire only enriches GENERAL pushes; APP_LIMITS keeps its launcher mark.
        val bigPicture = when {
            fire && kind == NotificationKind.GENERAL -> R.drawable.fire_notif_art_active
            ocean -> R.drawable.ocean_notif_art_active
            else -> null
        }
        if (bigPicture != null) {
            val art = BitmapFactory.decodeResource(context.resources, bigPicture)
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

    /** The real launcher mark, for the notification body; null when unavailable. */
    private fun launcherIcon(): Bitmap? = runCatching {
        val drawable = androidx.core.content.ContextCompat.getDrawable(
            context,
            R.mipmap.ic_launcher,
        ) ?: return null
        val size = context.resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_width)
        Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = android.graphics.Canvas(bitmap)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
        }
    }.getOrNull()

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
