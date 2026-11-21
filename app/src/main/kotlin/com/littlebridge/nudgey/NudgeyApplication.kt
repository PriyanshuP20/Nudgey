package com.littlebridge.nudgey

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestScheduler
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.analytics.TelemetryConsent
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.di.appModules
import com.littlebridge.nudgey.sync.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import java.util.concurrent.TimeUnit
import okio.Path.Companion.toOkioPath

class NudgeyApplication : Application(), SingletonImageLoader.Factory {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@NudgeyApplication)
            modules(appModules)
        }
        // Restore auth even when the process was started by background work.
        appScope.launch {
            runCatching { GlobalContext.get().get<AuthRepository>().restore() }
        }
        val koin = GlobalContext.get()
        val telemetryEnabled = koin.get<TelemetryConsent>().isGranted()
        koin.get<AnalyticsService>().setCollectionEnabled(telemetryEnabled)
        koin.get<CrashReporter>().setCollectionEnabled(telemetryEnabled)
        schedulePeriodicSync()
        runCatching {
            koin.get<NotificationDigestScheduler>().schedule(
                koin.get<NotificationDigestSettings>().load(),
            )
        }
    }

    /**
     * One process-wide Coil loader for profile and future remote art, so the
     * same bitmap is not decoded twice for two surfaces.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.15)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(64L * 1024 * 1024)
                    .build()
            }
            .build()

    private fun schedulePeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "nudgey-periodic-sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
