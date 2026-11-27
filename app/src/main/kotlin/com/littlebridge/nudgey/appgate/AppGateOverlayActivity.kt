package com.littlebridge.nudgey.appgate

import android.graphics.Color
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.littlebridge.nudgey.MainActivity
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.LocaleProvider
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.feature.appgate.AppGateOverlayKind
import com.littlebridge.nudgey.feature.appgate.AppGateOverlayScreen
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AppGateOverlayActivity : ComponentActivity(), KoinComponent {

    private val repository: AppGateRepository by inject()
    private val featureFlags: FeatureFlags by inject()
    private val themeController: ThemeController by inject()
    private val localeController: LocaleController by inject()
    private val localeProvider: LocaleProvider by inject()
    private val clock: ActivityClock by inject()
    private var overlayPackage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val packageName = intent.getStringExtra(EXTRA_PACKAGE)
        if (packageName == null || !featureFlags.isEnabled(Feature.APP_GATE)) {
            finish()
            return
        }
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        WindowCompat.setDecorFitsSystemWindows(window, false)
        overlayPackage = packageName
        AppGateOverlayState.markVisible(packageName)
        val kind = runCatching {
            AppGateOverlayKind.valueOf(intent.getStringExtra(EXTRA_KIND) ?: "")
        }.getOrDefault(AppGateOverlayKind.NUDGE)

        setContent {
            val choice by themeController.choice.collectAsStateWithLifecycle()
            val language by localeController.current.collectAsStateWithLifecycle()
            var rule by remember { mutableStateOf<AppLimitRule?>(null) }
            var snoozeAvailable by remember { mutableStateOf(true) }
            LaunchedEffect(packageName) {
                rule = runCatching { repository.rule(packageName) }.getOrNull()
                if (rule == null) {
                    finish()
                    return@LaunchedEffect
                }
                snoozeAvailable = snoozesToday(packageName) < AppLimitRule.MAX_SNOOZES_PER_DAY
            }
            localeProvider.Provide(language.tag) {
                AppTheme(choice = choice) {
                    rule?.let { loaded ->
                        AppGateOverlayScreen(
                            appLabel = loaded.appLabel,
                            kind = kind,
                            usageMinutes = intent.getIntExtra(EXTRA_USAGE_MINUTES, 0),
                            limitMinutes = intent.getIntExtra(EXTRA_LIMIT_MINUTES, loaded.dailyLimitMinutes),
                            onStartFocus = {
                                lifecycleScope.launch {
                                    pauseAndRecord(loaded.packageName)
                                    openFocus()
                                }
                            },
                            onSnooze = { snooze(loaded.packageName, AppLimitRule.DEFAULT_SNOOZE_MINUTES) },
                            onContinue = if (kind == AppGateOverlayKind.NUDGE) {
                                { allowBriefly(loaded.packageName) }
                            } else {
                                null
                            },
                            onDismiss = { finish() },
                            snoozeAvailable = snoozeAvailable,
                            openPauseSeconds = loaded.openPauseSeconds,
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val next = intent.getStringExtra(EXTRA_PACKAGE)
        AppGateOverlayState.clear(overlayPackage)
        overlayPackage = next
        if (next == null || !featureFlags.isEnabled(Feature.APP_GATE)) {
            finish()
            return
        }
        AppGateOverlayState.markVisible(next)
        setIntent(intent)
        recreate()
    }

    override fun onResume() {
        super.onResume()
        if (!featureFlags.isEnabled(Feature.APP_GATE)) finish()
    }

    override fun onDestroy() {
        AppGateOverlayState.clear(overlayPackage)
        super.onDestroy()
    }

    private fun snooze(packageName: String, minutes: Int) {
        lifecycleScope.launch {
            if (snoozesToday(packageName) >= AppLimitRule.MAX_SNOOZES_PER_DAY) {
                finish()
                return@launch
            }
            val now = clock.epochMillis()
            runCatching { repository.setSnooze(packageName, now + minutes * 60_000L) }
            record(packageName, AppGateEventType.SNOOZED)
            finish()
        }
    }

    private suspend fun snoozesToday(packageName: String): Int {
        val today = clock.localEpochDay()
        return runCatching {
            repository.events(500).count {
                it.packageName == packageName &&
                    it.type == AppGateEventType.SNOOZED &&
                    it.epochDay == today
            }
        }.getOrDefault(0)
    }

    private fun allowBriefly(packageName: String) {
        lifecycleScope.launch {
            val now = clock.epochMillis()
            runCatching { repository.setGrace(packageName, now + 2 * 60_000L) }
            record(packageName, AppGateEventType.CONTINUED_ANYWAY)
            finish()
        }
    }

    /** Writes before the focus screen opens so finishing this activity cannot cancel them. */
    private suspend fun pauseAndRecord(packageName: String) {
        runCatching {
            repository.setGrace(packageName, clock.epochMillis() + 5 * 60_000L)
        }
        record(packageName, AppGateEventType.FOCUS_STARTED)
    }

    private suspend fun record(packageName: String, type: AppGateEventType) {
        runCatching {
            repository.recordEvent(
                AppGateEvent(
                    packageName = packageName,
                    type = type,
                    timestampEpochMillis = clock.epochMillis(),
                    epochDay = clock.localEpochDay(),
                ),
            )
        }
    }

    private fun openFocus() {
        val intent = android.content.Intent(this, MainActivity::class.java).apply {
            action = android.content.Intent.ACTION_VIEW
            data = Uri.parse("nudgey://focus")
            addFlags(
                android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        }
        startActivity(intent)
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE = "app_gate_package"
        const val EXTRA_LABEL = "app_gate_label"
        const val EXTRA_KIND = "app_gate_kind"
        const val EXTRA_USAGE_MINUTES = "app_gate_usage"
        const val EXTRA_LIMIT_MINUTES = "app_gate_limit"
    }
}
