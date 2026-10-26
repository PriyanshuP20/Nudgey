package com.littlebridge.samplecodebase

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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.samplecodebase.core.designsystem.theme.AppTheme
import com.littlebridge.samplecodebase.core.designsystem.theme.ThemeController
import com.littlebridge.samplecodebase.core.designsystem.theme.ThemeMode
import com.littlebridge.samplecodebase.core.featureflags.Feature
import com.littlebridge.samplecodebase.core.featureflags.FeatureFlags
import com.littlebridge.samplecodebase.core.localization.LocaleController
import com.littlebridge.samplecodebase.core.localization.LocaleProvider
import com.littlebridge.samplecodebase.deeplink.DeepLinkController
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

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
        requestNotificationPermissionIfNeeded()
        handleDeepLink(intent)
        setContent {
            val language by localeController.current.collectAsStateWithLifecycle()
            val themeMode by themeController.mode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            localeProvider.Provide(language.tag) {
                AppTheme(darkTheme = darkTheme) {
                    SampleApp()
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
