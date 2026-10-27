package com.littlebridge.nudgey

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.designsystem.theme.ThemeMode
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.LocaleProvider
import com.littlebridge.nudgey.deeplink.DeepLinkController
import kotlinx.coroutines.delay
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val SPLASH_DURATION_MS = 1_400L
private const val ONBOARDING_PREFS = "nudgey_onboarding"
private const val KEY_VALUE_PROPS_SEEN = "value_props_seen"

class MainActivity : ComponentActivity(), KoinComponent {

    private val deepLinkController: DeepLinkController by inject()
    private val featureFlags: FeatureFlags by inject()
    private val localeController: LocaleController by inject()
    private val localeProvider: LocaleProvider by inject()
    private val themeController: ThemeController by inject()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* handled by service state */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val showSplashOnStart = savedInstanceState == null
        val hasSeenValueProps = getSharedPreferences(ONBOARDING_PREFS, MODE_PRIVATE)
            .getBoolean(KEY_VALUE_PROPS_SEEN, false)
        handleDeepLink(intent)
        setContent {
            val language by localeController.current.collectAsStateWithLifecycle()
            val themeMode by themeController.mode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            var showSplash by rememberSaveable { mutableStateOf(showSplashOnStart) }
            var showValueProps by rememberSaveable { mutableStateOf(!hasSeenValueProps) }

            LaunchedEffect(Unit) {
                if (showSplash) {
                    delay(SPLASH_DURATION_MS)
                    showSplash = false
                }
            }

            LaunchedEffect(showSplash, showValueProps) {
                if (!showSplash && !showValueProps) {
                    requestNotificationPermissionIfNeeded()
                }
            }

            val useDarkStatusBarIcons = !showSplash && (!darkTheme || showValueProps)
            val useDarkNavigationBarIcons = !darkTheme && !showSplash && !showValueProps
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = useDarkStatusBarIcons
                    isAppearanceLightNavigationBars = useDarkNavigationBarIcons
                }
            }
            localeProvider.Provide(language.tag) {
                AppTheme(darkTheme = darkTheme) {
                    when {
                        showSplash -> NudgeySplashScreen()
                        showValueProps -> ValuePropositionScreen(
                            onContinue = {
                                getSharedPreferences(ONBOARDING_PREFS, MODE_PRIVATE)
                                    .edit()
                                    .putBoolean(KEY_VALUE_PROPS_SEEN, true)
                                    .apply()
                                showValueProps = false
                            },
                        )
                        else -> NudgeyApp()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        deepLinkController.handle(intent?.data?.toString())
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (!featureFlags.isEnabled(Feature.NOTIFICATIONS)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
