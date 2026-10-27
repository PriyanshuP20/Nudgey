package com.littlebridge.nudgey

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.navigation.AppRoute
import com.littlebridge.nudgey.deeplink.DeepLinkController
import com.littlebridge.nudgey.feature.auth.LoginScreen
import com.littlebridge.nudgey.feature.focus.FocusRoute
import com.littlebridge.nudgey.feature.focus.FocusViewModel
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.feature.home.HomeScreen
import com.littlebridge.nudgey.feature.settings.SettingsScreen
import com.littlebridge.nudgey.focus.FocusSystemBars
import com.littlebridge.nudgey.localization.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val FloatingNavContentPadding = 92.dp
private val FloatingNavSnackbarPadding = 88.dp

@Composable
fun NudgeyApp() {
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
        AuthState.Unknown -> NudgeySplashScreen(animateReveal = false)
        AuthState.Unauthenticated -> LoginScreen()
        is AuthState.Authenticated -> MainScaffold()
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
    val focusEnabled = flagSnapshot.isEnabled(Feature.FOCUS)
    val focusRepository = koinInject<FocusRepository>()
    val focusClock = koinInject<FocusSessionClock>()
    val completedFocusSessions by remember(focusRepository) {
        focusRepository.observeCompletedSessions()
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val focusTodayEpochDay = focusClock.localEpochDay()
    val focusStats = remember(completedFocusSessions, focusTodayEpochDay) {
        FocusStatsCalculator.calculate(completedFocusSessions, focusTodayEpochDay)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val comingSoonMessage = stringResource(Res.string.home_coming_soon)
    val allCaughtUpMessage = stringResource(Res.string.home_all_caught_up)

    val configuration = LocalConfiguration.current
    val dateLocale = configuration.locales[0]
    val dateLabel = remember(dateLocale) {
        LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE, MMM d", dateLocale))
            .uppercase(dateLocale)
    }

    val enabledRoutes = buildList {
        if (homeEnabled) add(AppRoute.Home.route)
        if (settingsEnabled) add(AppRoute.Settings.route)
    }

    if (enabledRoutes.isEmpty()) {
        NoFeaturesEnabled()
        return
    }
    val startRoute = enabledRoutes.first()

    fun navigateToTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(deepLinkTarget, homeEnabled, settingsEnabled, focusEnabled) {
        val target = deepLinkTarget ?: return@LaunchedEffect
        val allowed = when (target.route) {
            AppRoute.Home.route -> homeEnabled
            AppRoute.Settings.route -> settingsEnabled
            AppRoute.Focus.route -> focusEnabled
            else -> false
        }
        if (allowed) navController.navigate(target.route) { launchSingleTop = true }
        deepLinkController.consume()
    }

    LaunchedEffect(currentRoute, homeEnabled, settingsEnabled, focusEnabled) {
        if (currentRoute == null) return@LaunchedEffect
        val allowed = when (currentRoute) {
            AppRoute.Home.route -> homeEnabled
            AppRoute.Settings.route -> settingsEnabled
            AppRoute.Focus.route -> focusEnabled
            else -> false
        }
        if (!allowed) {
            navController.navigate(startRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val navItems = listOf(
        NudgeyNavItem(stringResource(Res.string.nav_home), Icons.Filled.Home, AppRoute.Home.route),
        NudgeyNavItem(stringResource(Res.string.nav_missions), Icons.Outlined.TrackChanges, null),
        NudgeyNavItem(stringResource(Res.string.nav_progress), Icons.Outlined.BarChart, null),
        NudgeyNavItem(stringResource(Res.string.nav_settings), Icons.Outlined.Settings, AppRoute.Settings.route),
    )

    val navigationBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottomPadding = FloatingNavContentPadding + navigationBarsBottom

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = FloatingNavSnackbarPadding + navigationBarsBottom),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = startRoute,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(AppRoute.Home.route) {
                    HomeScreen(
                        dateLabel = dateLabel,
                        focusMinutesToday = focusStats.minutesToday,
                        streakDays = focusStats.streakDays,
                        bottomContentPadding = contentBottomPadding,
                        onNotificationsClick = {
                            scope.launch { snackbarHostState.showSnackbar(allCaughtUpMessage) }
                        },
                        onProfileClick = {
                            if (settingsEnabled) navigateToTopLevel(AppRoute.Settings.route)
                        },
                        onStartFocus = {
                            if (focusEnabled) {
                                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onSeeAllActivities = {
                            scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                        },
                        onActivityClick = {
                            scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                        },
                    )
                }
                composable(AppRoute.Settings.route) {
                    SettingsScreen(
                        bottomContentPadding = contentBottomPadding,
                        onSimulateDeepLink = deepLinkController::handle,
                    )
                }
                composable(AppRoute.Focus.route) {
                    val focusViewModel: FocusViewModel = koinViewModel()
                    FocusSystemBars()
                    BackHandler { focusViewModel.requestClose() }
                    FocusRoute(
                        viewModel = focusViewModel,
                        onExit = {
                            if (!navController.popBackStack()) {
                                navController.navigate(startRoute) {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                    )
                }
            }

            if (currentRoute != AppRoute.Focus.route) {
                NudgeyBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    items = navItems,
                    selectedRoute = currentRoute,
                    onSelect = { item ->
                        when (item.route) {
                            AppRoute.Home.route -> if (homeEnabled) navigateToTopLevel(item.route)
                            AppRoute.Settings.route -> if (settingsEnabled) navigateToTopLevel(item.route)
                            else -> scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                        }
                    },
                )
            }
        }
    }
}

private data class NudgeyNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String?,
)

@Composable
private fun NudgeyBottomBar(
    items: List<NudgeyNavItem>,
    selectedRoute: String?,
    onSelect: (NudgeyNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 0.dp,
            shadowElevation = 12.dp,
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = item.route != null && item.route == selectedRoute
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "navContentColor",
                    )
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                        label = "navPillColor",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillColor)
                            .clickable { onSelect(item) }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                }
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
