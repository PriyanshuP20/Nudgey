package com.littlebridge.nudgey

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import androidx.work.WorkManager
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestScheduler
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.analytics.TelemetryConsent
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.di.appModules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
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
        cancelLegacyPeriodicSync()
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

    /**
     * Sync is event-driven (writes, connectivity return, manual retry); remove
     * the old 15-minute periodic worker that woke the free backend and radio
     * even when nothing changed.
     */
    private fun cancelLegacyPeriodicSync() {
        runCatching {
            WorkManager.getInstance(this).cancelUniqueWork(LEGACY_PERIODIC_SYNC_WORK)
        }
    }

    private companion object {
        const val LEGACY_PERIODIC_SYNC_WORK = "nudgey-periodic-sync"
    }
}
