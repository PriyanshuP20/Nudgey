package com.littlebridge.nudgey.focus.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.View
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.littlebridge.nudgey.MainActivity
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import kotlin.math.roundToInt

/**
 * Builds Nudgey's custom notification surfaces. All four states share two
 * RemoteViews layouts so spacing, typography, and action behavior stay aligned.
 */
class FocusNotificationFactory(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    init {
        ensureChannels()
    }

    fun buildActive(
        session: ActiveFocusSession,
        remainingMillis: Long,
    ): Notification {
        val paused = session.status == FocusSessionStatus.PAUSED
        val progress = focusNotificationProgressPercent(session.durationMillis, remainingMillis)
        val ocean = currentNotificationIsOcean(context)
        val content = Content(
            header = activeHeader(progress, paused, ocean),
            title = string(R.string.focus_notification_active_title).let {
                if (paused) string(R.string.focus_notification_paused_title) else it
            },
            message = if (paused) {
                string(R.string.focus_notification_paused_text)
            } else {
                string(R.string.focus_notification_active_message)
            },
            remaining = formatRemaining(remainingMillis),
            progress = progress,
            timerIcon = if (paused) R.drawable.ic_notification_pause else R.drawable.ic_notification_leaf,
            art = if (paused) R.drawable.notif_art_paused else R.drawable.notif_art_active,
            primary = ActionSpec(
                icon = if (paused) R.drawable.ic_notification_play else R.drawable.ic_notification_pause,
                label = if (paused) {
                    string(R.string.focus_notification_action_resume)
                } else {
                    string(R.string.focus_notification_action_pause)
                },
                pendingIntent = receiverIntent(
                    action = if (paused) {
                        FocusNotificationContract.ACTION_RESUME
                    } else {
                        FocusNotificationContract.ACTION_PAUSE
                    },
                    requestCode = if (paused) REQUEST_RESUME else REQUEST_PAUSE,
                ),
            ),
            secondary = ActionSpec(
                icon = R.drawable.ic_notification_end,
                label = string(R.string.focus_notification_action_end),
                pendingIntent = receiverIntent(
                    action = FocusNotificationContract.ACTION_END,
                    requestCode = REQUEST_END,
                ),
            ),
            contentIntent = activityIntent(
                deepLink = FocusNotificationContract.DEEP_LINK_FOCUS,
                requestCode = REQUEST_OPEN_ACTIVE,
            ),
            channel = FocusNotificationContract.CHANNEL_FOCUS,
            ongoing = true,
            category = NotificationCompat.CATEGORY_PROGRESS,
            priority = NotificationCompat.PRIORITY_LOW,
            silent = true,
            remainingMillis = remainingMillis.coerceAtLeast(0L),
            paused = paused,
        )
        return build(content)
    }

    fun buildPreparing(): Notification = build(
        Content(
            header = header(R.string.focus_notification_mode_focus),
            title = string(R.string.focus_notification_preparing_title),
            message = string(R.string.focus_notification_preparing_message),
            remaining = null,
            progress = null,
            timerIcon = R.drawable.ic_notification_leaf,
            art = R.drawable.notif_art_active,
            primary = null,
            secondary = null,
            contentIntent = activityIntent(
                deepLink = FocusNotificationContract.DEEP_LINK_FOCUS,
                requestCode = REQUEST_OPEN_ACTIVE,
            ),
            channel = FocusNotificationContract.CHANNEL_FOCUS,
            ongoing = true,
            category = NotificationCompat.CATEGORY_PROGRESS,
            priority = NotificationCompat.PRIORITY_LOW,
            silent = true,
        ),
    )

    fun buildCompleted(
        session: CompletedFocusSession,
        stats: FocusStats,
    ): Notification {
        val minutes = (session.durationMillis / 60_000L).toInt()
        val body = context.resources.getQuantityString(
            R.plurals.focus_notification_complete_text,
            minutes,
            minutes,
        )
        val sessionsToday = context.resources.getQuantityString(
            R.plurals.focus_notification_total_today,
            stats.sessionsToday,
            stats.sessionsToday,
        )
        return build(
            Content(
                header = header(R.string.focus_notification_mode_focus),
                title = string(R.string.focus_notification_complete_title),
                message = "$body $sessionsToday",
                remaining = null,
                progress = null,
                timerIcon = R.drawable.ic_notification_leaf,
                art = R.drawable.notif_art_completed,
                primary = ActionSpec(
                    icon = R.drawable.ic_notification_progress,
                    label = string(R.string.focus_notification_action_view_progress),
                    pendingIntent = activityIntent(
                        deepLink = FocusNotificationContract.DEEP_LINK_PROGRESS,
                        requestCode = REQUEST_VIEW_PROGRESS,
                    ),
                ),
                secondary = ActionSpec(
                    icon = R.drawable.ic_notification_restart,
                    label = string(R.string.focus_notification_action_start_another),
                    pendingIntent = startAnotherIntent(session.id),
                ),
                contentIntent = activityIntent(
                    deepLink = FocusNotificationContract.DEEP_LINK_FOCUS,
                    requestCode = REQUEST_OPEN_COMPLETED,
                ),
                channel = FocusNotificationContract.CHANNEL_UPDATES,
                ongoing = false,
                category = NotificationCompat.CATEGORY_STATUS,
                priority = NotificationCompat.PRIORITY_DEFAULT,
                silent = false,
            ),
        )
    }

    fun buildBreakReminder(): Notification = build(
        Content(
            header = header(R.string.focus_notification_mode_break),
            title = string(R.string.focus_notification_break_title),
            message = string(R.string.focus_notification_break_message),
            remaining = null,
            progress = null,
            timerIcon = R.drawable.ic_notification_leaf,
            art = R.drawable.notif_art_break,
            primary = ActionSpec(
                icon = R.drawable.ic_notification_play,
                label = string(R.string.focus_notification_action_start_focus),
                pendingIntent = startFocusIntent(),
            ),
            secondary = ActionSpec(
                icon = R.drawable.ic_notification_dismiss,
                label = string(R.string.focus_notification_action_dismiss),
                pendingIntent = receiverIntent(
                    action = FocusNotificationContract.ACTION_DISMISS_BREAK,
                    requestCode = REQUEST_DISMISS_BREAK,
                ),
            ),
            contentIntent = activityIntent(
                deepLink = FocusNotificationContract.DEEP_LINK_HOME,
                requestCode = REQUEST_OPEN_BREAK,
            ),
            channel = FocusNotificationContract.CHANNEL_BREAKS,
            ongoing = false,
            category = NotificationCompat.CATEGORY_REMINDER,
            priority = NotificationCompat.PRIORITY_DEFAULT,
            silent = false,
        ),
    )

    fun showBreakReminder() {
        notifySafely(FocusNotificationContract.BREAK_NOTIFICATION_ID, buildBreakReminder())
    }

    fun cancelBreakReminder() {
        manager.cancel(FocusNotificationContract.BREAK_NOTIFICATION_ID)
    }

    fun cancelCompletion() {
        manager.cancel(FocusNotificationContract.COMPLETION_NOTIFICATION_ID)
    }

    fun cancelOngoing() {
        manager.cancel(FocusNotificationContract.ONGOING_NOTIFICATION_ID)
    }

    fun postCompletion(session: CompletedFocusSession, stats: FocusStats) {
        notifySafely(
            FocusNotificationContract.COMPLETION_NOTIFICATION_ID,
            buildCompleted(session, stats),
        )
    }

    fun updateOngoing(notification: Notification) {
        notifySafely(FocusNotificationContract.ONGOING_NOTIFICATION_ID, notification)
    }

    fun notifySafely(id: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!manager.areNotificationsEnabled()) return
        runCatching { manager.notify(id, notification) }
    }

    fun formatRemaining(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis.coerceAtLeast(0L) + 999L) / 1_000L
        return "${(totalSeconds / 60L).toString().padStart(2, '0')}:${
            (totalSeconds % 60L).toString().padStart(2, '0')
        }"
    }

    private fun build(content: Content): Notification {
        val theme = currentNotificationThemeId(context)
        val collapsed = bindCollapsed(content, theme)
        val expanded = bindExpanded(content, theme)
        val builder = NotificationCompat.Builder(context, content.channel)
            .setSmallIcon(notificationSmallIcon(theme))
            .setContentTitle(content.title)
            .setContentText(content.message)
            .setContentIntent(content.contentIntent)
            .setCustomContentView(collapsed)
            .setCustomBigContentView(expanded)
            .setShowWhen(false)
            .setWhen(System.currentTimeMillis())
            .setCategory(content.category)
            .setPriority(content.priority)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setColorized(false)
            .setColor(currentNotificationAccent(context))
            .setOnlyAlertOnce(true)
            .setOngoing(content.ongoing)
            .setAutoCancel(!content.ongoing)
            .setSilent(content.silent)
        // System-provided action buttons, so Pause/Resume and End remain
        // available on the lock screen and in compact notification layouts
        // where the custom expanded RemoteViews are not shown.
        content.primary?.let { builder.addAction(it.icon, it.label, it.pendingIntent) }
        content.secondary?.let { builder.addAction(it.icon, it.label, it.pendingIntent) }
        return builder.build()
    }

    private fun bindCollapsed(content: Content, theme: ThemeId): android.widget.RemoteViews {
        val layout = notificationCollapsedLayout(theme)
        return android.widget.RemoteViews(context.packageName, layout).apply {
            setTextViewText(R.id.notification_collapsed_header, content.header)
            setTextViewText(R.id.notification_collapsed_title, content.title)
            setTextViewText(R.id.notification_collapsed_message, content.message)
            if (content.remaining != null && content.progress != null) {
                setViewVisibility(R.id.notification_collapsed_timer, View.VISIBLE)
                setViewVisibility(R.id.notification_collapsed_progress, View.VISIBLE)
                setViewVisibility(R.id.notification_collapsed_message, View.GONE)
                bindCountdown(
                    viewId = R.id.notification_collapsed_remaining,
                    content = content,
                )
                setTextColor(R.id.notification_collapsed_remaining, currentNotificationAccent(context))
                setImageViewResource(
                    R.id.notification_collapsed_timer_icon,
                    notificationTimerIcon(theme, content.timerIcon),
                )
                setProgressBar(R.id.notification_collapsed_progress, 100, content.progress, false)
            } else {
                setViewVisibility(R.id.notification_collapsed_timer, View.GONE)
                setViewVisibility(R.id.notification_collapsed_progress, View.GONE)
                setViewVisibility(R.id.notification_collapsed_message, View.VISIBLE)
            }
        }
    }

    private fun bindExpanded(content: Content, theme: ThemeId): android.widget.RemoteViews {
        val layout = notificationExpandedLayout(theme)
        return android.widget.RemoteViews(context.packageName, layout).apply {
            setTextViewText(R.id.notification_expanded_header, content.header)
            setTextViewText(R.id.notification_expanded_title, content.title)
            setTextViewText(R.id.notification_expanded_message, content.message)
            setImageViewResource(R.id.notification_expanded_art, notificationArt(theme, content.art))

            if (content.remaining != null && content.progress != null) {
                setViewVisibility(R.id.notification_expanded_timer, View.VISIBLE)
                setViewVisibility(R.id.notification_expanded_progress, View.VISIBLE)
                bindCountdown(
                    viewId = R.id.notification_expanded_remaining,
                    content = content,
                )
                setTextColor(R.id.notification_expanded_remaining, currentNotificationAccent(context))
                setTextViewText(
                    R.id.notification_expanded_remaining_label,
                    string(R.string.focus_notification_left),
                )
                setImageViewResource(
                    R.id.notification_expanded_timer_icon,
                    notificationTimerIcon(theme, content.timerIcon),
                )
                setProgressBar(R.id.notification_expanded_progress, 100, content.progress, false)
            } else {
                setViewVisibility(R.id.notification_expanded_timer, View.GONE)
                setViewVisibility(R.id.notification_expanded_progress, View.GONE)
            }

            if (content.primary != null && content.secondary != null) {
                setViewVisibility(R.id.notification_expanded_actions, View.VISIBLE)
                bindAction(
                    content.primary,
                    R.id.notification_action_primary,
                    R.id.notification_action_primary_icon,
                    R.id.notification_action_primary_label,
                    theme,
                )
                bindAction(
                    content.secondary,
                    R.id.notification_action_secondary,
                    R.id.notification_action_secondary_icon,
                    R.id.notification_action_secondary_label,
                    theme,
                )
            } else {
                setViewVisibility(R.id.notification_expanded_actions, View.GONE)
            }
        }
    }

    /**
     * A Chronometer is rendered by SystemUI, so seconds tick without waking
     * the service. Paused sessions stop the chronometer and pin the static
     * formatted remaining text; running sessions let SystemUI count down.
     */
    private fun android.widget.RemoteViews.bindCountdown(
        viewId: Int,
        content: Content,
    ) {
        val remaining = content.remainingMillis ?: return
        val base = SystemClock.elapsedRealtime() + remaining
        setChronometerCountDown(viewId, true)
        setChronometer(viewId, base, null, !content.paused)
        if (content.paused) {
            setTextViewText(viewId, content.remaining.orEmpty())
        }
    }

    private fun android.widget.RemoteViews.bindAction(
        action: ActionSpec,
        rootId: Int,
        iconId: Int,
        labelId: Int,
        theme: ThemeId,
    ) {
        setImageViewResource(iconId, notificationActionIcon(theme, action.icon))
        setTextViewText(labelId, action.label)
        setOnClickPendingIntent(rootId, action.pendingIntent)
        setContentDescription(rootId, action.label)
    }

    private fun activeHeader(progress: Int, paused: Boolean, ocean: Boolean): String {
        if (!ocean) return header(R.string.focus_notification_mode_focus)
        val tide = when {
            paused -> R.string.focus_notification_tide_drifting
            progress < 25 -> R.string.focus_notification_tide_settling
            progress < 60 -> R.string.focus_notification_tide_riding
            progress < 90 -> R.string.focus_notification_tide_deep
            else -> R.string.focus_notification_tide_ashore
        }
        return context.getString(
            R.string.focus_notification_header,
            context.getString(R.string.focus_notification_mode_focus),
            context.getString(tide),
        )
    }

    private fun header(modeRes: Int): String = context.getString(
        R.string.focus_notification_header,
        context.getString(modeRes),
        context.getString(R.string.focus_notification_now),
    )

    private fun string(resId: Int): String = context.getString(resId)

    private fun receiverIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, FocusNotificationActionReceiver::class.java).apply {
            this.action = action
            setPackage(context.packageName)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun startAnotherIntent(completedId: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = FocusNotificationContract.ACTION_START_ANOTHER
            putExtra(FocusNotificationContract.EXTRA_COMPLETED_ID, completedId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_START_ANOTHER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun startFocusIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = FocusNotificationContract.ACTION_START_FOCUS
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_START_FOCUS,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun activityIntent(deepLink: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(deepLink)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannels() {
        val systemManager = context.getSystemService(NotificationManager::class.java) ?: return
        systemManager.createNotificationChannel(
            NotificationChannel(
                FocusNotificationContract.CHANNEL_FOCUS,
                string(R.string.focus_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = string(R.string.focus_notification_channel_description)
                setShowBadge(false)
            },
        )
        systemManager.createNotificationChannel(
            NotificationChannel(
                FocusNotificationContract.CHANNEL_UPDATES,
                string(R.string.focus_notification_updates_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = string(R.string.focus_notification_updates_channel_description)
                setShowBadge(true)
            },
        )
        systemManager.createNotificationChannel(
            NotificationChannel(
                FocusNotificationContract.CHANNEL_BREAKS,
                string(R.string.focus_notification_breaks_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = string(R.string.focus_notification_breaks_channel_description)
                setShowBadge(true)
            },
        )
    }

    private data class Content(
        val header: String,
        val title: String,
        val message: String,
        val remaining: String?,
        val progress: Int?,
        val timerIcon: Int,
        val art: Int,
        val primary: ActionSpec?,
        val secondary: ActionSpec?,
        val contentIntent: PendingIntent,
        val channel: String,
        val ongoing: Boolean,
        val category: String,
        val priority: Int,
        val silent: Boolean,
        val remainingMillis: Long? = null,
        val paused: Boolean = false,
    )

    private data class ActionSpec(
        val icon: Int,
        val label: String,
        val pendingIntent: PendingIntent,
    )

    private companion object {
        const val REQUEST_PAUSE = 3110
        const val REQUEST_RESUME = 3111
        const val REQUEST_END = 3112
        const val REQUEST_DISMISS_BREAK = 3113
        const val REQUEST_START_ANOTHER = 3114
        const val REQUEST_START_FOCUS = 3115
        const val REQUEST_VIEW_PROGRESS = 3116
        const val REQUEST_OPEN_ACTIVE = 3117
        const val REQUEST_OPEN_COMPLETED = 3118
        const val REQUEST_OPEN_BREAK = 3119
    }
}

internal fun focusNotificationProgressPercent(durationMillis: Long, remainingMillis: Long): Int {
    if (durationMillis <= 0L) return 0
    return (
        100f - remainingMillis.coerceAtLeast(0L).toFloat() / durationMillis.toFloat() * 100f
        ).roundToInt().coerceIn(0, 100)
}

/** Status-bar small icon. Fire and Ocean carry their own marks; others keep the leaf. */
internal fun notificationSmallIcon(theme: ThemeId): Int = when {
    theme.isFire -> R.drawable.fire_ic_focus_notification
    theme.isOcean -> R.drawable.ocean_ic_focus_notification
    else -> R.drawable.ic_focus_notification
}

internal fun notificationCollapsedLayout(theme: ThemeId): Int = when {
    theme.isFire -> R.layout.notification_focus_collapsed_fire
    theme.isOcean -> R.layout.notification_focus_collapsed_ocean
    else -> R.layout.notification_focus_collapsed
}

internal fun notificationExpandedLayout(theme: ThemeId): Int = when {
    theme.isFire -> R.layout.notification_focus_expanded_fire
    theme.isOcean -> R.layout.notification_focus_expanded_ocean
    else -> R.layout.notification_focus_expanded
}

/** Maps the shared focus state artwork to the identity's state art. */
internal fun notificationArt(theme: ThemeId, resId: Int): Int = when {
    theme.isFire -> when (resId) {
        R.drawable.notif_art_active -> R.drawable.fire_notif_art_active
        R.drawable.notif_art_paused -> R.drawable.fire_notif_art_paused
        R.drawable.notif_art_break -> R.drawable.fire_notif_art_break
        R.drawable.notif_art_completed -> R.drawable.fire_notif_art_completed
        else -> resId
    }
    theme.isOcean -> when (resId) {
        R.drawable.notif_art_active -> R.drawable.ocean_notif_art_active
        R.drawable.notif_art_paused -> R.drawable.ocean_notif_art_paused
        R.drawable.notif_art_break -> R.drawable.ocean_notif_art_break
        R.drawable.notif_art_completed -> R.drawable.ocean_notif_art_completed
        else -> resId
    }
    else -> resId
}

internal fun notificationTimerIcon(theme: ThemeId, resId: Int): Int = when {
    theme.isFire -> when (resId) {
        R.drawable.ic_notification_leaf -> R.drawable.fire_ic_notification_ember
        R.drawable.ic_notification_pause -> R.drawable.fire_ic_notification_pause
        R.drawable.ic_notification_play -> R.drawable.fire_ic_notification_play
        R.drawable.ic_notification_end -> R.drawable.fire_ic_notification_end
        R.drawable.ic_notification_progress -> R.drawable.fire_ic_notification_progress
        R.drawable.ic_notification_restart -> R.drawable.fire_ic_notification_restart
        R.drawable.ic_notification_dismiss -> R.drawable.fire_ic_notification_dismiss
        else -> resId
    }
    theme.isOcean && resId == R.drawable.ic_notification_leaf -> R.drawable.ocean_ic_notification_wave
    else -> resId
}

/** Fire and Ocean use identity action glyphs; Forest/neutral keep the shipped set. */
internal fun notificationActionIcon(theme: ThemeId, resId: Int): Int = when {
    theme.isFire -> when (resId) {
        R.drawable.ic_notification_pause -> R.drawable.fire_ic_notification_pause
        R.drawable.ic_notification_play -> R.drawable.fire_ic_notification_play
        R.drawable.ic_notification_end -> R.drawable.fire_ic_notification_end
        R.drawable.ic_notification_progress -> R.drawable.fire_ic_notification_progress
        R.drawable.ic_notification_restart -> R.drawable.fire_ic_notification_restart
        R.drawable.ic_notification_dismiss -> R.drawable.fire_ic_notification_dismiss
        else -> resId
    }
    theme.isOcean -> when (resId) {
        R.drawable.ic_notification_pause -> R.drawable.ocean_ic_notification_pause
        R.drawable.ic_notification_play -> R.drawable.ocean_ic_notification_play
        R.drawable.ic_notification_end -> R.drawable.ocean_ic_notification_end
        R.drawable.ic_notification_progress -> R.drawable.ocean_ic_notification_progress
        R.drawable.ic_notification_restart -> R.drawable.ocean_ic_notification_restart
        R.drawable.ic_notification_dismiss -> R.drawable.ocean_ic_notification_dismiss
        else -> resId
    }
    else -> resId
}
