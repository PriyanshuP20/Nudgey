package com.littlebridge.nudgey.core.notification

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Reads the real Android channel state instead of inferring it from app prefs. */
class AndroidNotificationChannelStatusProvider(
    context: Context,
) : NotificationChannelStatusProvider {

    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(NotificationManager::class.java)

    override fun channels(): List<NotificationChannelStatus> = manager
        ?.notificationChannels
        .orEmpty()
        .filter { channel ->
            channel.id.startsWith("nudgey") || channel.id == GENERIC_CHANNEL_ID
        }
        .map { channel ->
            NotificationChannelStatus(
                id = channel.id,
                name = channel.name?.toString().orEmpty().ifBlank { channel.id },
                enabled = channel.importance != NotificationManager.IMPORTANCE_NONE,
                importance = channel.importance,
            )
        }
        .sortedBy { it.name.lowercase() }

    override fun openChannelSettings(channelId: String) {
        val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, appContext.packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(intent) }
    }

    private companion object {
        const val GENERIC_CHANNEL_ID = "sample_general"
    }
}
