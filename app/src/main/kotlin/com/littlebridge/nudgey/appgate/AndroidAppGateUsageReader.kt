package com.littlebridge.nudgey.appgate

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import com.littlebridge.nudgey.feature.appgate.AppGateUsageReader
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class AndroidAppGateUsageReader(
    context: Context,
) : AppGateUsageReader {

    private val appContext = context.applicationContext
    private val usageManager = appContext.getSystemService(UsageStatsManager::class.java)

    /**
     * Event-based foreground tracker. We only promote on resume events and
     * clear on screen-off. Stop/pause events are deliberately ignored: Android
     * emits them for every activity transition inside the same app (for
     * example ChromeLauncherActivity -> ChromeTabbedActivity), so treating them
     * as "left the app" loses the foreground package exactly when a limit is
     * due. Switching to another app promotes that app instead.
     */
    private var lastForegroundPackage: String? = null
    private var initialised = false

    fun hasUsageAccess(): Boolean {
        val appOps = appContext.getSystemService(AppOpsManager::class.java)
        val mode = appOps?.let {
            runCatching {
                it.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    appContext.packageName,
                )
            }.getOrNull()
        }
        return when (mode) {
            AppOpsManager.MODE_ALLOWED -> true
            AppOpsManager.MODE_IGNORED, AppOpsManager.MODE_ERRORED -> false
            // MODE_DEFAULT (or an unreadable mode): a package update can reset
            // the recorded AppOps row while the grant is still live, which made
            // the UI claim "usage access is not granted" until the user toggled
            // it off and on again. A readable usage query proves access even
            // when the recorded mode says default.
            else -> probeUsageAccess()
        }
    }

    /**
     * True when the system actually serves usage data. Denied access returns an
     * empty list, so a non-empty answer is proof enough; the probe window is a
     * day to keep a granted-but-idle device from flapping.
     */
    private fun probeUsageAccess(): Boolean = runCatching {
        val manager = usageManager ?: return false
        val now = System.currentTimeMillis()
        manager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            now - PROBE_WINDOW_MS,
            now,
        ).orEmpty().isNotEmpty()
    }.getOrDefault(false)

    override fun usageTodayMinutes(packageNames: Set<String>): Map<String, Int> {
        if (packageNames.isEmpty() || !hasUsageAccess() || usageManager == null) return emptyMap()
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()

        // The system aggregate is the source of truth: it keeps counting while
        // an app stays in the foreground, whereas the event log can lag behind.
        val stats = runCatching {
            usageManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, now)
        }.getOrDefault(emptyList())
        if (stats.isNotEmpty()) {
            // Build the package -> total foreground millis map in one pass.
            // The previous per-package rescan was O(packages x stats) on every
            // poll, which is the dominant cost of this reader.
            val millisByPackage = HashMap<String, Long>(stats.size)
            stats.forEach { stat ->
                val pkg = stat.packageName ?: return@forEach
                val previous = millisByPackage[pkg] ?: 0L
                if (stat.totalTimeInForeground > previous) {
                    millisByPackage[pkg] = stat.totalTimeInForeground
                }
            }
            return packageNames.associateWith { pkg ->
                TimeUnit.MILLISECONDS.toMinutes(millisByPackage[pkg] ?: 0L).toInt()
            }
        }

        // Rare fallback when aggregate stats are not available yet.
        val fromEvents = usageFromEvents(start, now, packageNames)
        return packageNames.associateWith { pkg ->
            TimeUnit.MILLISECONDS.toMinutes(fromEvents[pkg] ?: 0L).toInt()
        }
    }

    @Synchronized
    override fun foregroundPackage(): String? {
        if (!hasUsageAccess() || usageManager == null) return null
        val now = System.currentTimeMillis()
        return runCatching {
            val start = if (initialised) {
                now - FOREGROUND_LOOKBACK_MS
            } else {
                initialised = true
                now - INITIAL_LOOKBACK_MS
            }
            val events = usageManager.queryEvents(start, now)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                when (event.eventType) {
                    UsageEvents.Event.SCREEN_NON_INTERACTIVE,
                    UsageEvents.Event.KEYGUARD_SHOWN,
                    -> {
                        lastForegroundPackage = null
                        continue
                    }
                }
                val pkg = event.packageName ?: continue
                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED,
                    UsageEvents.Event.MOVE_TO_FOREGROUND,
                    -> lastForegroundPackage = pkg
                }
            }
            lastForegroundPackage
        }.getOrNull()
    }

    private fun usageFromEvents(
        start: Long,
        now: Long,
        packageNames: Set<String>,
    ): Map<String, Long> {
        val intervals = mutableMapOf<String, Long>()
        val open = mutableMapOf<String, Long>()
        return runCatching {
            val events = usageManager!!.queryEvents(start, now)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                if (pkg !in packageNames) continue
                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED,
                    UsageEvents.Event.MOVE_TO_FOREGROUND,
                    -> if (open[pkg] == null) open[pkg] = event.timeStamp
                    UsageEvents.Event.ACTIVITY_PAUSED,
                    UsageEvents.Event.MOVE_TO_BACKGROUND,
                    UsageEvents.Event.ACTIVITY_STOPPED,
                    -> {
                        val since = open.remove(pkg) ?: continue
                        intervals[pkg] = (intervals[pkg] ?: 0L) +
                            (event.timeStamp - since).coerceAtLeast(0L)
                    }
                }
            }
            open.forEach { (pkg, since) ->
                intervals[pkg] = (intervals[pkg] ?: 0L) + (now - since).coerceAtLeast(0L)
            }
            intervals
        }.getOrDefault(emptyMap())
    }

    private companion object {
        const val FOREGROUND_LOOKBACK_MS = 60_000L
        const val INITIAL_LOOKBACK_MS = 24 * 60 * 60_000L
        const val PROBE_WINDOW_MS = 24 * 60 * 60_000L
    }
}
