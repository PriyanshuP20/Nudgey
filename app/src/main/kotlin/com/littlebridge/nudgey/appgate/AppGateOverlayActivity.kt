package com.littlebridge.nudgey.appgate

import android.graphics.Color
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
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
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.LocaleProvider
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.feature.appgate.AppGateActions
import com.littlebridge.nudgey.feature.appgate.AppGateEligibility
import com.littlebridge.nudgey.feature.appgate.AppGateOverlayKind
import com.littlebridge.nudgey.feature.appgate.AppGateOverlayScreen
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AppGateOverlayActivity : ComponentActivity(), KoinComponent {

    private val repository: AppGateRepository by inject()
    private val eligibility: AppGateEligibility by inject()
    private val actions: AppGateActions by inject()
    private val themeController: ThemeController by inject()
    private val localeController: LocaleController by inject()
    private val localeProvider: LocaleProvider by inject()
    private var overlayPackage: String? = null
    private var overlayKind: AppGateOverlayKind = AppGateOverlayKind.NUDGE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val packageName = intent.getStringExtra(EXTRA_PACKAGE)
        if (packageName == null || !eligibility.isFeatureEnabled()) {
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
        overlayKind = kind
        // Prevent is a hard gate: back must not dismiss it. Snooze and Focus are
        // the sanctioned exits, and both are bounded.
        if (kind == AppGateOverlayKind.HARD_GATE) {
            onBackPressedDispatcher.addCallback(
                this,
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() = Unit
                },
            )
        }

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
                snoozeAvailable = actions.canSnooze(packageName)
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
        if (next == null || !eligibility.isFeatureEnabled()) {
            finish()
            return
        }
        AppGateOverlayState.markVisible(next)
        setIntent(intent)
        recreate()
    }

    override fun onResume() {
        super.onResume()
        if (!eligibility.isFeatureEnabled()) finish()
    }

    override fun onStop() {
        super.onStop()
        // A hard gate that leaves the screen (Home/recents) must stop suppressing
        // the monitor, otherwise returning to the app is ungated until the
        // process restarts. The monitor re-asserts on its next foreground poll.
        if (overlayKind == AppGateOverlayKind.HARD_GATE) {
            AppGateOverlayState.clear(overlayPackage)
        }
    }

    override fun onDestroy() {
        AppGateOverlayState.clear(overlayPackage)
        super.onDestroy()
    }

    private fun snooze(packageName: String, minutes: Int) {
        lifecycleScope.launch {
            actions.snooze(packageName, minutes)
            finish()
        }
    }

    private fun allowBriefly(packageName: String) {
        lifecycleScope.launch {
            actions.applyGrace(
                packageName,
                AppLimitRule.DEFAULT_GRACE_MINUTES,
                AppGateEventType.CONTINUED_ANYWAY,
            )
            finish()
        }
    }

    /** Writes before the focus screen opens so finishing this activity cannot cancel them. */
    private suspend fun pauseAndRecord(packageName: String) {
        actions.applyGrace(packageName, FOCUS_GRACE_MINUTES, AppGateEventType.FOCUS_STARTED)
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
        private const val FOCUS_GRACE_MINUTES = 5
    }
}
