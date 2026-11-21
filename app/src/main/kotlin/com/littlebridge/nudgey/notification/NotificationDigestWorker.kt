package com.littlebridge.nudgey.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.notification.NotificationService
import kotlinx.coroutines.flow.first
import org.koin.core.context.GlobalContext
import java.time.LocalTime

class NotificationDigestWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = runCatching {
        val koin = GlobalContext.get()
        val settings = koin.get<NotificationDigestSettings>().load()
        if (!settings.enabled) return@runCatching Result.success()
        val service = koin.get<NotificationService>()
        if (!service.areNotificationsEnabled()) return@runCatching Result.success()
        if (settings.isQuietHour(LocalTime.now().hour)) return@runCatching Result.success()
        val items = koin.get<NotificationHistoryRepository>()
            .observeAll()
            .first()
            .filter { !it.read && settings.includes(it.category) }
            .take(8)
        if (items.isEmpty()) return@runCatching Result.success()
        val categoryNames = items.map { it.category.name.lowercase() }
            .distinct()
            .joinToString(", ")
        val body = applicationContext.getString(
            R.string.notification_digest_body,
            items.size,
            categoryNames,
        )
        service.notify(
            id = DIGEST_NOTIFICATION_ID,
            title = applicationContext.getString(R.string.notification_digest_title),
            body = body,
            deepLink = "nudgey://notifications",
        )
        Result.success()
    }.getOrElse { Result.retry() }

    companion object {
        const val DIGEST_NOTIFICATION_ID = 4200
    }
}
