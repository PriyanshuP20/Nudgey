package com.littlebridge.nudgey.appgate

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.littlebridge.nudgey.MainActivity
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateAction
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGatePolicyEngine
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.domain.backup.LiveSessionRegistry
import com.littlebridge.nudgey.core.domain.backup.LiveSessionStopper
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.notification.NotificationKind
import com.littlebridge.nudgey.core.notification.NotificationService
import com.littlebridge.nudgey.focus.notification.currentNotificationAccent
import com.littlebridge.nudgey.push.APP_LIMITS_NOTIFICATION_GROUP
import com.littlebridge.nudgey.feature.appgate.AppGateActions
import com.littlebridge.nudgey.feature.appgate.AppGateEligibility
import com.littlebridge.nudgey.feature.appgate.AppGateUsageReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.concurrent.Volatile
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AppGateMonitorService : Service(), KoinComponent {

    private val repository: AppGateRepository by inject()
    private val usageReader: AppGateUsageReader by inject()
    private val eligibility: AppGateEligibility by inject()
    private val actions: AppGateActions by inject()
    private val focusRepository: FocusRepository by inject()
    private val clock: ActivityClock by inject()
    private val notificationService: NotificationService by inject()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var loopJob: Job? = null
    private var lastUsageSave = 0L
    // Cooldowns are per package and expire by time; switching apps must not erase them.
    private val lastShown = mutableMapOf<String, Long>()
    private val notifiedPackages = mutableSetOf<String>()

    private val deletionStopper = object : LiveSessionStopper {
        override val priority = 0

        override suspend fun stop() {
            // Join the monitor loop so it cannot save usage or record an event
            // after the user's local data has been deleted.
            stopSelf()
            loopJob?.cancelAndJoin()
            ServiceCompat.stopForeground(
                this@AppGateMonitorService,
                ServiceCompat.STOP_FOREGROUND_REMOVE,
            )
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        LiveSessionRegistry.register(deletionStopper)
        createChannel()
        startForegroundSafely()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (loopJob?.isActive != true) {
            loopJob = scope.launch { monitorLoop() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        LiveSessionRegistry.unregister(deletionStopper)
        loopJob?.cancel()
        scope.cancel()
        AppGateOverlayState.clear()
        super.onDestroy()
    }

    private suspend fun monitorLoop() {
        val powerManager = getSystemService(PowerManager::class.java)
        while (scope.isActive) {
            if (!eligibility.isFeatureEnabled()) {
                stopSelf()
                return
            }
            val rulesResult = runCatching { repository.enabledRules() }
            if (rulesResult.isFailure) {
                // A transient read failure (DB locked during sync/import) must
                // not end monitoring; retry until the rules can be read again.
                delay(RULE_RETRY_MILLIS)
                continue
            }
            val rules = rulesResult.getOrDefault(emptyList())
            if (rules.isEmpty()) {
                stopSelf()
                return
            }
            if (!eligibility.hasUsageAccess()) {
                delay(5_000)
                continue
            }
            if (powerManager?.isInteractive == false) {
                // No usage accrues while the screen is off; idle instead of scanning events.
                delay(SCREEN_OFF_POLL_MILLIS)
                continue
            }
            val foreground = usageReader.foregroundPackage()
            if (!foreground.isNullOrBlank()) {
                evaluate(rules, foreground)
            }
            delay(POLL_MILLIS)
        }
    }

    private suspend fun evaluate(rules: List<AppLimitRule>, foreground: String) {
        if (foreground == packageName) return
        val now = clock.epochMillis()
        val usage = usageReader.usageTodayMinutes(rules.mapTo(mutableSetOf()) { it.packageName })
        val focusActive = runCatching { focusRepository.getActiveSession() != null }.getOrDefault(false)
        // Only a removed rule makes its cooldown irrelevant; time-based expiry
        // is applied below for every remaining rule.
        lastShown.keys.removeAll { pkg -> rules.none { it.packageName == pkg } }
        if (now - lastUsageSave > USAGE_SAVE_INTERVAL_MS) {
            val day = clock.localEpochDay()
            usage.forEach { (pkg, minutes) ->
                runCatching { repository.saveUsage(day, pkg, minutes) }
            }
            lastUsageSave = now
        }

        // Remind once a day when a limited app is close to its budget. This must
        // run before the intervention branch: at 10 minutes left the engine
        // correctly returns NONE.
        val today = clock.localEpochDay()
        rules.filter { it.packageName == foreground }.forEach { rule ->
            val remaining = (rule.dailyLimitMinutes - (usage[rule.packageName] ?: 0)).coerceAtLeast(0)
            if (remaining in 1..TEN_MINUTES) {
                val key = "ten:$today:${rule.packageName}"
                if (notifiedPackages.add(key)) {
                    notificationService.notify(
                        id = NOTIFICATION_TEN_MIN_ID + rule.packageName.hashCode(),
                        title = getString(R.string.app_gate_ten_min_title, rule.appLabel),
                        body = getString(R.string.app_gate_ten_min_body, remaining),
                        deepLink = "nudgey://app-limits",
                        kind = NotificationKind.APP_LIMITS,
                    )
                }
            }
        }

        rules.filter { it.packageName == foreground }.forEach { rule ->
            val usedMinutes = usage[rule.packageName] ?: 0
            val effectiveRule = if (
                rule.mode == AppLimitMode.PREVENT &&
                !eligibility.isHardModeEnabled()
            ) {
                rule.copy(mode = AppLimitMode.NUDGE)
            } else {
                rule
            }
            val action = AppGatePolicyEngine.decide(
                rule = effectiveRule,
                usageMinutes = usedMinutes,
                foregroundPackage = foreground,
                focusActive = focusActive,
                nowEpochMillis = now,
            )
            if (action == AppGateAction.NONE) return@forEach
            val overlayAvailable = eligibility.canOverlay()
            if (overlayAvailable && AppGateOverlayState.isVisibleFor(rule.packageName)) return@forEach
            val cooldown = when (action) {
                AppGateAction.OPEN_PAUSE -> 15 * 60_000L
                AppGateAction.NUDGE -> 5 * 60_000L
                // Prevent must re-assert promptly when the user backgrounds the
                // gate and returns to the limited app.
                AppGateAction.HARD_GATE -> HARD_GATE_COOLDOWN_MS
                AppGateAction.NONE -> 0L
            }
            if (now - (lastShown[rule.packageName] ?: 0L) < cooldown) return@forEach
            // Without overlay access the system blocks background activity
            // launches, so fall through to the notification path instead of
            // trying and failing. The nudge still reaches the user.
            val overlayShown = overlayAvailable && launchOverlay(rule, action, usedMinutes)
            val limitKey = "limit:$today:${rule.packageName}"
            // Only notify when the overlay could not carry the intervention:
            // a notification arriving while (or seconds after) the gate is on
            // screen is the "timing is off" complaint.
            if (!overlayShown && notifiedPackages.add(limitKey)) {
                notificationService.notify(
                    id = NOTIFICATION_LIMIT_ID + rule.packageName.hashCode(),
                    title = getString(R.string.app_gate_limit_notification_title, rule.appLabel),
                    body = getString(R.string.app_gate_limit_notification_body, rule.dailyLimitMinutes),
                    deepLink = "nudgey://app-limits",
                    kind = NotificationKind.APP_LIMITS,
                )
            }
            lastShown[rule.packageName] = now
            if (action == AppGateAction.OPEN_PAUSE) {
                runCatching { repository.setPauseUntil(rule.packageName, now + PAUSE_COOLDOWN_MS) }
                actions.record(rule.packageName, AppGateEventType.OPEN_PAUSE_SHOWN)
            } else if (action == AppGateAction.NUDGE || !overlayAvailable) {
                // Without an overlay a HARD_GATE can only surface as a nudge.
                actions.record(rule.packageName, AppGateEventType.LIMIT_NUDGE_SHOWN)
            } else {
                actions.record(rule.packageName, AppGateEventType.LIMIT_GATE_SHOWN)
            }
        }
    }

    private fun launchOverlay(rule: AppLimitRule, action: AppGateAction, usageMinutes: Int): Boolean {
        AppGateOverlayState.markVisible(rule.packageName)
        val intent = Intent(this, AppGateOverlayActivity::class.java)
            .putExtra(AppGateOverlayActivity.EXTRA_PACKAGE, rule.packageName)
            .putExtra(AppGateOverlayActivity.EXTRA_LABEL, rule.appLabel)
            .putExtra(AppGateOverlayActivity.EXTRA_KIND, action.name)
            .putExtra(AppGateOverlayActivity.EXTRA_USAGE_MINUTES, usageMinutes)
            .putExtra(AppGateOverlayActivity.EXTRA_LIMIT_MINUTES, rule.dailyLimitMinutes)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
            )
        return runCatching { startActivity(intent) }
            .onFailure {
                Log.w(TAG, "Unable to show app gate overlay", it)
                AppGateOverlayState.clear(rule.packageName)
            }
            .isSuccess
    }

    private fun startForegroundSafely() {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_leaf)
            .setColor(currentNotificationAccent(this))
            .setContentTitle(getString(R.string.app_gate_monitor_title))
            .setContentText(getString(R.string.app_gate_monitor_body))
            .setContentIntent(open)
            .setGroup(APP_LIMITS_NOTIFICATION_GROUP)
            .setGroupSummary(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }.onFailure {
            Log.e(TAG, "App limits monitor foreground start failed", it)
            stopSelf()
        }
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.app_gate_monitor_channel),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                setShowBadge(false)
                setSound(null, null)
            },
        )
    }

    companion object {
        const val ACTION_START = "com.littlebridge.nudgey.appgate.START"
        const val ACTION_STOP = "com.littlebridge.nudgey.appgate.STOP"
        const val CHANNEL_ID = "nudgey_app_limits"
        const val NOTIFICATION_ID = 4300
        private const val TAG = "AppGateMonitor"
        // Foreground can only be sampled on a poll, so this is the hard bound on
        // how late an intervention can appear after an app is opened. 3 s keeps
        // the nudge feeling immediate; the previous 12 s read as "very late".
        private const val POLL_MILLIS = 3_000L
        private const val SCREEN_OFF_POLL_MILLIS = 30_000L
        private const val RULE_RETRY_MILLIS = 15_000L
        private const val HARD_GATE_COOLDOWN_MS = 5_000L
        private const val USAGE_SAVE_INTERVAL_MS = 60_000L
        private const val PAUSE_COOLDOWN_MS = 30 * 60_000L
        private const val TEN_MINUTES = 10
        private const val NOTIFICATION_TEN_MIN_ID = 4400
        private const val NOTIFICATION_LIMIT_ID = 4500
    }
}
