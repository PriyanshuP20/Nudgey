package com.littlebridge.samplecodebase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.littlebridge.samplecodebase.core.analytics.AnalyticsService
import com.littlebridge.samplecodebase.core.analytics.CrashReporter
import com.littlebridge.samplecodebase.core.auth.model.AuthState
import com.littlebridge.samplecodebase.core.auth.repository.AuthRepository
import com.littlebridge.samplecodebase.core.featureflags.Feature
import com.littlebridge.samplecodebase.core.featureflags.FeatureFlags
import com.littlebridge.samplecodebase.core.navigation.AppRoute
import com.littlebridge.samplecodebase.deeplink.DeepLinkController
import com.littlebridge.samplecodebase.feature.auth.LoginScreen
import com.littlebridge.samplecodebase.feature.home.HomeScreen
import com.littlebridge.samplecodebase.feature.settings.SettingsScreen
import com.littlebridge.samplecodebase.localization.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun SampleApp() {
    val authRepository = koinInject<AuthRepository>()
    val featureFlags = koinInject<FeatureFlags>()
    val analytics = koinInject<AnalyticsService>()
    val crashReporter = koinInject<CrashReporter>()
    val authState by authRepository.authState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        authRepository.restore()
        featureFlags.refresh()
        analytics.logEvent("app_open")
    }

    LaunchedEffect(authState) {
        val userId = (authState as? AuthState.Authenticated)?.session?.user?.id
        analytics.setUserId(userId)
        crashReporter.setUserId(userId)
    }

    when (authState) {
        AuthState.Unknown -> LoadingScreen()
        AuthState.Unauthenticated -> LoginScreen()
        is AuthState.Authenticated -> MainScaffold()
    }
}

@Composable
private fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/**
 * Authenticated area. Every destination and entry point is gated by a [Feature]
 * flag; disabling one removes its bottom-bar entry, redirects away from it, and
 * blocks deep links to it.
 */
@Composable
private fun MainScaffold() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val deepLinkController = koinInject<DeepLinkController>()
    val deepLinkTarget by deepLinkController.pending.collectAsStateWithLifecycle()

    val featureFlags = koinInject<FeatureFlags>()
    val flagSnapshot by featureFlags.snapshot.collectAsStateWithLifecycle()
    val homeEnabled = flagSnapshot.isEnabled(Feature.HOME)
    val settingsEnabled = flagSnapshot.isEnabled(Feature.SETTINGS)

    val enabledRoutes = buildList {
        if (homeEnabled) add(AppRoute.Home.route)
        if (settingsEnabled) add(AppRoute.Settings.route)
    }

    if (enabledRoutes.isEmpty()) {
        NoFeaturesEnabled()
        return
    }
    val startRoute = enabledRoutes.first()

    LaunchedEffect(deepLinkTarget, homeEnabled, settingsEnabled) {
        val target = deepLinkTarget ?: return@LaunchedEffect
        val allowed = when (target.route) {
            AppRoute.Home.route -> homeEnabled
            AppRoute.Settings.route -> settingsEnabled
            else -> false
        }
        if (allowed) navController.navigate(target.route) { launchSingleTop = true }
        deepLinkController.consume()
    }

    LaunchedEffect(currentRoute, homeEnabled, settingsEnabled) {
        if (currentRoute == null) return@LaunchedEffect
        val allowed = when (currentRoute) {
            AppRoute.Home.route -> homeEnabled
            AppRoute.Settings.route -> settingsEnabled
            else -> false
        }
        if (!allowed) {
            navController.navigate(startRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                if (homeEnabled) {
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.Home.route,
                        onClick = {
                            navController.navigate(AppRoute.Home.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = stringResource(Res.string.nav_home),
                            )
                        },
                        label = { Text(stringResource(Res.string.nav_home)) },
                    )
                }
                if (settingsEnabled) {
                    NavigationBarItem(
                        selected = currentRoute == AppRoute.Settings.route,
                        onClick = {
                            navController.navigate(AppRoute.Settings.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = stringResource(Res.string.nav_settings),
                            )
                        },
                        label = { Text(stringResource(Res.string.nav_settings)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AppRoute.Home.route) {
                HomeScreen(
                    onOpenSettings = {
                        navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                    },
                )
            }
            composable(AppRoute.Settings.route) {
                SettingsScreen(onSimulateDeepLink = deepLinkController::handle)
            }
        }
    }
}

@Composable
private fun NoFeaturesEnabled() {
    val featureFlags = koinInject<FeatureFlags>()
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.all_features_disabled),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = { featureFlags.clearOverrides() },
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text(stringResource(Res.string.reset_feature_overrides))
        }
    }
}
