package com.littlebridge.nudgey.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestScheduler
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class WorkManagerNotificationDigestScheduler(
    private val context: Context,
) : NotificationDigestScheduler {

    override fun schedule(preferences: NotificationDigestPreferences) {
        if (!preferences.enabled) {
            cancel()
            return
        }
        val periodDays = if (preferences.frequency == NotificationDigestFrequency.WEEKLY) 7L else 1L
        val now = LocalDateTime.now()
        val request = PeriodicWorkRequestBuilder<NotificationDigestWorker>(periodDays, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMillis(now, preferences), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            // Re-enqueue so a quiet-hours/frequency change applies the new
            // initial delay instead of preserving the previous enqueue time.
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request,
        )
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private companion object {
        const val WORK_NAME = "nudgey-notification-digest"
    }
}

/**
 * The digest normally lands at 09:00. When quiet hours are enabled, the fixed
 * 22:00–07:00 window would otherwise never affect delivery, so the digest is
 * released at the window's end instead. The worker still re-checks the window
 * at execution time for delayed runs.
 */
internal fun nextDigestRun(
    now: LocalDateTime,
    preferences: NotificationDigestPreferences,
): LocalDateTime {
    val deliveryHour = if (preferences.quietStartHour != preferences.quietEndHour) {
        preferences.quietEndHour.coerceIn(0, 23)
    } else {
        DEFAULT_DIGEST_HOUR
    }
    var next = now.toLocalDate().atTime(LocalTime.of(deliveryHour, 0))
    if (!next.isAfter(now)) next = next.plusDays(1)
    return next
}

/**
 * Delay to the next delivery with millisecond precision. Whole-minute
 * truncation would land the first run just *before* the quiet window end, and
 * the worker's quiet-hour check would then suppress every digest.
 */
internal fun initialDelayMillis(
    now: LocalDateTime,
    preferences: NotificationDigestPreferences,
): Long = Duration.between(now, nextDigestRun(now, preferences))
    .toMillis()
    .coerceAtLeast(1)

private const val DEFAULT_DIGEST_HOUR = 9
