package com.littlebridge.nudgey

import com.littlebridge.nudgey.health.AppHealthController

import com.littlebridge.nudgey.account.rememberAccountTransferController

import com.littlebridge.nudgey.core.designsystem.component.WideNavigationMinWidth

import com.littlebridge.nudgey.feature.appgate.AppGatePermissions
import com.littlebridge.nudgey.feature.appgate.AppGateUsageReader
import com.littlebridge.nudgey.feature.appgate.AppGateMonitorControl
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.littlebridge.nudgey.core.domain.backup.CsvImportResult
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.feature.focus.FocusStartRequests
import com.littlebridge.nudgey.feature.missions.MissionCenter
import com.littlebridge.nudgey.feature.missions.MissionTab
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.littlebridge.nudgey.auth.GoogleSignInClient
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.MotionPreferences
import com.littlebridge.nudgey.core.common.ConnectivityMonitor
import com.littlebridge.nudgey.core.data.account.AccountLifecycleManager
import com.littlebridge.nudgey.core.data.account.ExportManager
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.sync.shouldRequestSyncOnAuthChange
import com.littlebridge.nudgey.core.designsystem.LocalHapticsEnabled
import com.littlebridge.nudgey.core.designsystem.LocalNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyWorldState
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavItem
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavigationBar
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyAppHealth
import com.littlebridge.nudgey.core.designsystem.component.LocalScreenReaderActive
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAppHealth
import com.littlebridge.nudgey.core.designsystem.component.NudgeyGlobalStatusBanner
import com.littlebridge.nudgey.core.designsystem.component.NudgeyUndoHost
import com.littlebridge.nudgey.core.designsystem.component.NudgeyNavigationRail
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.domain.focus.BreakType
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import com.littlebridge.nudgey.core.domain.progress.LeafBadgeVisitStore
import com.littlebridge.nudgey.core.domain.progress.LeafVisitMarker
import com.littlebridge.nudgey.core.domain.progress.PendingGrowthStore
import com.littlebridge.nudgey.core.featureflags.ConfigRefreshResult
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.navigation.AppRoute
import com.littlebridge.nudgey.deeplink.DeepLinkController
import com.littlebridge.nudgey.feature.activities.ActivityCompletionScreen
import com.littlebridge.nudgey.feature.activities.ActivityCompletionViewModel
import com.littlebridge.nudgey.feature.activities.ActivityDetailScreen
import com.littlebridge.nudgey.feature.activities.ActivityLandingScreen
import com.littlebridge.nudgey.feature.activities.ActivitySessionScreen
import com.littlebridge.nudgey.feature.activities.ActivitySessionViewModel
import com.littlebridge.nudgey.feature.activities.AllActivitiesScreen
import com.littlebridge.nudgey.feature.auth.GuestUpgradeScreen
import com.littlebridge.nudgey.feature.auth.LoginScreen
import com.littlebridge.nudgey.feature.focus.FocusRoute
import com.littlebridge.nudgey.feature.focus.FocusPhase
import com.littlebridge.nudgey.navigation.leafBadgeVisible
import com.littlebridge.nudgey.navigation.leafVisitedForCurrentEarn
import com.littlebridge.nudgey.navigation.shouldInterceptFocusBack
import com.littlebridge.nudgey.feature.focus.FocusViewModel
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import com.littlebridge.nudgey.feature.home.plannedFocusMinutes
import com.littlebridge.nudgey.feature.home.HomeScreen
import com.littlebridge.nudgey.feature.missions.MissionDetailScreen
import com.littlebridge.nudgey.feature.missions.MissionsScreen
import com.littlebridge.nudgey.feature.notifications.NotificationPreferencesScreen
import com.littlebridge.nudgey.feature.notifications.NotificationsScreen
import com.littlebridge.nudgey.feature.progress.ProgressDeepLink
import com.littlebridge.nudgey.feature.progress.ProgressScreen
import com.littlebridge.nudgey.feature.appgate.AppLimitsScreen
import com.littlebridge.nudgey.navigation.AppRouteGate
import com.littlebridge.nudgey.feature.settings.FocusModeSettingsScreen
import com.littlebridge.nudgey.feature.settings.HelpScreen
import com.littlebridge.nudgey.feature.settings.JournalScreen
import com.littlebridge.nudgey.feature.settings.ProfileScreen
import com.littlebridge.nudgey.feature.settings.SettingsScreen
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.ui.FeatureDiagnosticsDialog
import com.littlebridge.nudgey.widget.TideWidgetProvider
import com.littlebridge.nudgey.widget.TideWidgetSnapshot
import com.littlebridge.nudgey.widget.TideWidgetStore
import com.littlebridge.nudgey.world.ecosystemStageOrdinal
import com.littlebridge.nudgey.world.gatedWorldState
import com.littlebridge.nudgey.world.worldStateFor
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

private val FloatingNavContentPadding = 92.dp
private val FloatingNavSnackbarPadding = 88.dp

@Composable
fun NudgeyApp(
    initialFocusMinutes: Int? = null,
    onInitialFocusConsumed: () -> Unit = {},
    launchAsGuest: Boolean = false,
    onGuestLaunchHandled: () -> Unit = {},
) {
    val authRepository = koinInject<AuthRepository>()
    val featureFlags = koinInject<FeatureFlags>()
    val appHealthController = koinInject<AppHealthController>()
    val analytics = koinInject<AnalyticsService>()
    val crashReporter = koinInject<CrashReporter>()
    val syncCoordinator = koinInject<SyncCoordinator>()
    val syncStore = koinInject<SyncStore>()
    val motionPreferences = koinInject<MotionPreferences>()
    val hapticsEnabled by motionPreferences.hapticsEnabled.collectAsStateWithLifecycle()
    val posture = rememberNudgeyPosture()
    val contentRepository = koinInject<ActivityContentRepository>()
    val updatePolicyRepository = koinInject<UpdatePolicyRepository>()
    val maintenanceRepository = koinInject<MaintenanceRepository>()
    val staticContentRepository = koinInject<StaticContentRepository>()
    val connectivityMonitor = koinInject<ConnectivityMonitor>()
    val isOnline by connectivityMonitor.isOnline.collectAsStateWithLifecycle()
    val syncStatus by syncCoordinator.status.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val googleSignInClient = remember(context) { GoogleSignInClient(context) }
    val accessibilityManager = remember(context) {
        context.getSystemService(AccessibilityManager::class.java)
    }
    var screenReaderActive by remember {
        mutableStateOf(accessibilityManager?.isTouchExplorationEnabled == true)
    }
    DisposableEffect(accessibilityManager) {
        val manager = accessibilityManager
        if (manager == null) {
            onDispose { }
        } else {
            val listener = AccessibilityManager.TouchExplorationStateChangeListener { active ->
                screenReaderActive = active
            }
            manager.addTouchExplorationStateChangeListener(listener)
            onDispose { manager.removeTouchExplorationStateChangeListener(listener) }
        }
    }
    val authState by authRepository.authState.collectAsStateWithLifecycle()
    var guestLaunchAttempted by rememberSaveable { mutableStateOf(false) }
    var guestLaunchActive by remember { mutableStateOf(false) }
    LaunchedEffect(launchAsGuest) {
        if (!launchAsGuest) return@LaunchedEffect
        val restored = authRepository.authState.filter { it !is AuthState.Unknown }.first()
        if (restored is AuthState.Unauthenticated && !guestLaunchAttempted) {
            guestLaunchAttempted = true
            guestLaunchActive = true
            runCatching { authRepository.signInAsGuest() }
            guestLaunchActive = false
        }
        onGuestLaunchHandled()
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val remoteRefreshScope = rememberCoroutineScope()
    val backendDegraded by appHealthController.backendDegraded.collectAsStateWithLifecycle()
    var healthRetrying by remember { mutableStateOf(false) }
    var wasOnline by remember { mutableStateOf(isOnline) }

    LaunchedEffect(Unit) {
        authRepository.restore()
        analytics.logEvent("app_open")
        appHealthController.refresh(force = true, isOnline = isOnline)
    }

    LaunchedEffect(isOnline) {
        if (isOnline && !wasOnline) {
            // Coming back online: refresh immediately and flush queued work
            // instead of waiting for the next resume or manual retry.
            remoteRefreshScope.launch { appHealthController.refresh(force = true, isOnline = isOnline) }
            syncCoordinator.requestSync()
        }
        wasOnline = isOnline
    }

    val currentOnline = rememberUpdatedState(isOnline)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                remoteRefreshScope.launch {
                    appHealthController.refresh(force = false, isOnline = currentOnline.value)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Health is only recomputed when something asks for it. While the backend
    // is marked degraded, keep re-checking so a cold start or one transient
    // timeout cannot leave the banner up for the rest of the session. The
    // recheck pauses with the lifecycle instead of polling in the background.
    LaunchedEffect(backendDegraded, isOnline) {
        if (backendDegraded && isOnline) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                appHealthController.recheckWhileDegraded(online = { currentOnline.value })
            }
        }
    }

    var previousAuthState by remember { mutableStateOf<AuthState?>(null) }
    LaunchedEffect(authState) {
        val previous = previousAuthState
        previousAuthState = authState
        val authenticated = authState as? AuthState.Authenticated
        val guestSession = authenticated?.session?.user?.isGuest == true
        val userId = authenticated?.session?.user?.id
        analytics.setUserId(userId)
        crashReporter.setUserId(userId)
        val restoredPending = if (
            authenticated != null &&
            !guestSession &&
            (previous == null || previous is AuthState.Unknown)
        ) {
            syncStore.pendingCount()
        } else {
            0
        }
        if (guestSession) {
            // Guest mode is local-only: no sync request and no sync banner.
            syncCoordinator.onLocalGuestSession()
        } else if (shouldRequestSyncOnAuthChange(previous, authState, restoredPending)) {
            // Real sign-in/account-switch transitions flush unconditionally. A
            // cold-start restore only syncs when persisted outbox work exists,
            // so an empty outbox never wakes the backend.
            syncCoordinator.requestSync()
        }
    }

    val syncError = isOnline &&
        syncStatus.lastError != null &&
        syncStatus.pendingOperations > 0
    val retryHealth: () -> Unit = {
        if (!healthRetrying) {
            healthRetrying = true
            remoteRefreshScope.launch {
                try {
                    appHealthController.refresh(force = true, isOnline = isOnline)
                    syncCoordinator.syncNow()
                } finally {
                    healthRetrying = false
                }
            }
        }
    }
    val currentRetryHealth = rememberUpdatedState(retryHealth)

    // World-presence signals, collected once at the app root. These were
    // previously collected inside MainScaffold (for Home/widget use) and are
    // hoisted here so the root CompositionLocalProvider below can publish
    // them as LocalNudgeyWorldState to the whole tree; MainScaffold receives
    // the same values as parameters. Sessions come from the same repository
    // flow ProgressViewModel reads — no new data-layer queries.
    val focusRepository = koinInject<FocusRepository>()
    val focusClock = koinInject<FocusSessionClock>()
    val dispatchers = koinInject<AppDispatchers>()
    val completedFocusSessions by remember(focusRepository) {
        focusRepository.observeCompletedSessions()
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val focusTodayEpochDay = focusClock.localEpochDay()
    var focusStats by remember {
        mutableStateOf(FocusStatsCalculator.calculate(emptyList(), focusTodayEpochDay))
    }
    var bestStreakDays by remember { mutableIntStateOf(0) }
    LaunchedEffect(completedFocusSessions, focusTodayEpochDay) {
        val sessions = completedFocusSessions
        val day = focusTodayEpochDay
        val (stats, streak) = withContext(dispatchers.default) {
            FocusStatsCalculator.calculate(sessions, day) to
                FocusStatsCalculator.longestStreak(sessions)
        }
        focusStats = stats
        bestStreakDays = streak
    }
    val themeController = koinInject<ThemeController>()
    val themeChoice by themeController.choice.collectAsStateWithLifecycle()
    val resolvedThemeId = themeChoice.resolve(isSystemInDarkTheme())
    val worldState = remember(focusStats, completedFocusSessions.size, resolvedThemeId) {
        worldStateFor(
            sessionsToday = focusStats.sessionsToday,
            sessionsThisWeek = focusStats.sessionsThisWeek,
            streakDays = focusStats.streakDays,
            stageOrdinal = ecosystemStageOrdinal(completedFocusSessions.size),
            themeId = resolvedThemeId,
        )
    }
    // Collection above stays unconditional, but only the provided value is
    // gated: explicitly unauthenticated surfaces (login) get the empty
    // default so they never render the previous user's local sessions.
    // Unknown (session restore in flight) keeps the real state for splash.
    val providedWorldState = remember(
        worldState,
        authState !is AuthState.Unauthenticated,
    ) {
        gatedWorldState(
            authenticated = authState !is AuthState.Unauthenticated,
            state = worldState,
        )
    }
    val appHealth = remember(
        isOnline,
        syncError,
        syncStatus.pendingOperations,
        healthRetrying,
    ) {
        NudgeyAppHealth(
            offline = !isOnline,
            syncError = syncError,
            pendingOperations = syncStatus.pendingOperations,
            retrying = healthRetrying,
            onRetry = { currentRetryHealth.value() },
        )
    }

    CompositionLocalProvider(
        LocalHapticsEnabled provides hapticsEnabled,
        LocalNudgeyAppHealth provides appHealth,
        LocalScreenReaderActive provides screenReaderActive,
        LocalNudgeyPosture provides posture,
        LocalNudgeyWorldState provides providedWorldState,
    ) {
        when (authState) {
            AuthState.Unknown -> NudgeySplashScreen(animateReveal = false)
            AuthState.Unauthenticated -> if (
                guestLaunchActive || (launchAsGuest && !guestLaunchAttempted)
            ) {
                NudgeySplashScreen(animateReveal = false)
            } else {
                LoginScreen(
                    onRequestGoogleIdToken = { googleSignInClient.idToken() },
                )
            }
            is AuthState.Authenticated -> MainScaffold(
                completedFocusSessions = completedFocusSessions,
                focusStats = focusStats,
                bestStreakDays = bestStreakDays,
                initialFocusMinutes = initialFocusMinutes,
                onInitialFocusConsumed = onInitialFocusConsumed,
            )
        }
    }
}

/**
 * Authenticated area. Every destination and entry point is gated by a [Feature]
 * flag; disabling one removes its bottom-bar entry, redirects away from it, and
 * blocks deep links to it.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun MainScaffold(
    completedFocusSessions: List<CompletedFocusSession>,
    focusStats: FocusStats,
    bestStreakDays: Int,
    initialFocusMinutes: Int? = null,
    onInitialFocusConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()
    val navBackdrop = rememberLayerBackdrop()
    val navReduceMotion = rememberReduceMotion()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val canNavigateBack = navController.previousBackStackEntry != null
    var progressDeepLink by remember { mutableStateOf<ProgressDeepLink?>(null) }
    var settingsDeepLinkRow by remember { mutableStateOf<String?>(null) }
    var showFeatureDiagnostics by remember { mutableStateOf(false) }
    var missionsChapterName by rememberSaveable { mutableStateOf("") }
    var initialFocusHandled by rememberSaveable { mutableStateOf(false) }

    val deepLinkController = koinInject<DeepLinkController>()
    val appRouteGate = koinInject<AppRouteGate>()
    val deepLinkTarget by deepLinkController.pending.collectAsStateWithLifecycle()
    val featureFlags = koinInject<FeatureFlags>()
    val flagSnapshot by featureFlags.snapshot.collectAsStateWithLifecycle()
    val homeEnabled = flagSnapshot.isEnabled(Feature.HOME)
    val settingsEnabled = flagSnapshot.isEnabled(Feature.SETTINGS)
    val focusEnabled = flagSnapshot.isEnabled(Feature.FOCUS)
    val missionsEnabled = flagSnapshot.isEnabled(Feature.MISSIONS)
    val progressEnabled = flagSnapshot.isEnabled(Feature.PROGRESS)
    val activitiesEnabled = flagSnapshot.isEnabled(Feature.ACTIVITIES)
    val notificationsEnabled = flagSnapshot.isEnabled(Feature.NOTIFICATIONS)
    val appGateEnabled = flagSnapshot.isEnabled(Feature.APP_GATE)
    val analytics = koinInject<AnalyticsService>()
    val notificationHistory = koinInject<NotificationHistoryRepository>()
    val notificationHistoryItems by remember(notificationHistory) {
        notificationHistory.observeAll()
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val notificationUnreadCount = remember(notificationHistoryItems) {
        notificationHistoryItems.count { !it.read }
    }
    val focusStartRequests = koinInject<FocusStartRequests>()
    val appGateRepository = koinInject<AppGateRepository>()
    val appGateMonitor = koinInject<AppGateMonitorControl>()
    val appGatePermissions = koinInject<AppGatePermissions>()
    val appGateUsageReader = koinInject<AppGateUsageReader>()
    // Overlay access is only an enhancement: without it the monitor falls back
    // to notifications, so usage access is the only hard requirement here.
    val appGateActive = appGateEnabled && appGatePermissions.usageAccessGranted()
    LaunchedEffect(appGateEnabled) {
        if (!appGateEnabled) {
            runCatching { appGateMonitor.stop() }
        }
    }
    val missionCenter = koinInject<MissionCenter>()
    val focusPreferences = koinInject<FocusPreferencesRepository>()
    val userDataManager = koinInject<UserDataManager>()
    val exportManager = koinInject<ExportManager>()
    val accountLifecycle = koinInject<AccountLifecycleManager>()
    val focusSystemController = koinInject<FocusSystemController>()
    val focusSessionManager = koinInject<FocusSessionManager>()
    val breakSessionManager = koinInject<BreakSessionManager>()
    val contentRepository = koinInject<ActivityContentRepository>()
    val updatePolicyRepository = koinInject<UpdatePolicyRepository>()
    val staticContentRepository = koinInject<StaticContentRepository>()
    // focusStats / bestStreakDays / completedFocusSessions are hoisted to
    // NudgeyApp (world-presence root) and received as parameters above.
    val dispatchers = koinInject<AppDispatchers>()
    var dndAccessGranted by remember {
        mutableStateOf(focusSystemController.canSilenceNotifications())
    }
    var focusDefaultDuration by remember { mutableIntStateOf(FocusPreferences.DEFAULT_DURATION_MINUTES) }
    var focusDailyGoal by remember { mutableIntStateOf(FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS) }
    val widgetContext = LocalContext.current
    val widgetThemeController = koinInject<ThemeController>()
    val widgetThemeChoice by widgetThemeController.choice.collectAsStateWithLifecycle()
    val widgetThemeId = widgetThemeChoice.resolve(isSystemInDarkTheme())
    val widgetPalette = nudgeyTheme().palette
    LaunchedEffect(
        focusStats.sessionsToday,
        focusStats.minutesToday,
        focusStats.streakDays,
        focusStats.sessionsThisWeek,
        completedFocusSessions.size,
        focusDailyGoal,
        widgetThemeId,
    ) {
        val snapshot = TideWidgetSnapshot(
            sessionsToday = focusStats.sessionsToday,
            dailyGoal = focusDailyGoal,
            streakDays = focusStats.streakDays,
            focusMinutesToday = focusStats.minutesToday,
            sessionsThisWeek = focusStats.sessionsThisWeek,
            stageOrdinal = ecosystemStageOrdinal(completedFocusSessions.size),
            accentColor = widgetPalette.accent.toArgb(),
        )
        withContext(dispatchers.io) {
            TideWidgetStore.save(widgetContext, snapshot)
            TideWidgetProvider.refresh(widgetContext)
        }
    }
    LaunchedEffect(currentRoute) {
        if (currentRoute == AppRoute.Home.route) {
            val preferences = runCatching { focusPreferences.load() }.getOrNull()
            focusDefaultDuration = preferences?.defaultDurationMinutes
                ?: FocusPreferences.DEFAULT_DURATION_MINUTES
            focusDailyGoal = preferences?.dailyGoalSessions
                ?: FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val appGateRulesFlow = remember(appGateRepository) { appGateRepository.observeRules() }
    val appGateRules by appGateRulesFlow
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val enabledAppGateRules = remember(appGateRules) { appGateRules.filter { it.enabled } }
    val appGateTrackedPackages = remember(enabledAppGateRules) {
        enabledAppGateRules.mapTo(mutableSetOf()) { it.packageName }
    }
    var appGateUsage by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    DisposableEffect(lifecycleOwner, appGateEnabled, appGateTrackedPackages) {
        fun refreshUsage() {
            if (!appGateEnabled || appGateTrackedPackages.isEmpty()) {
                appGateUsage = emptyMap()
                return
            }
            scope.launch {
                appGateUsage = withContext(Dispatchers.IO) {
                    runCatching { appGateUsageReader.usageTodayMinutes(appGateTrackedPackages) }
                        .getOrDefault(emptyMap())
                }
            }
        }
        fun syncMonitor() {
            if (!appGateEnabled || appGateTrackedPackages.isEmpty()) return
            scope.launch {
                val usageGranted = withContext(Dispatchers.IO) {
                    appGatePermissions.usageAccessGranted()
                }
                if (usageGranted) runCatching { appGateMonitor.start() }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshUsage()
                syncMonitor()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            refreshUsage()
            syncMonitor()
        }
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val appLimitsRemainingMinutes = enabledAppGateRules.sumOf { rule ->
        (rule.dailyLimitMinutes - (appGateUsage[rule.packageName] ?: 0)).coerceAtLeast(0)
    }
    val appLimitsTotalMinutes = enabledAppGateRules.sumOf { it.dailyLimitMinutes }
    val appLimitsApps = remember(enabledAppGateRules) {
        enabledAppGateRules.map { it.appLabel }
    }
    val comingSoonMessage = stringResource(Res.string.home_coming_soon)
    val avatarSaveFailedMessage = stringResource(Res.string.settings_avatar_save_failed)
    val allCaughtUpMessage = stringResource(Res.string.home_all_caught_up)
    val exportFailedMessage = stringResource(Res.string.settings_export_failed)
    val dataDeletedMessage = stringResource(Res.string.settings_data_deleted)
    val accountDeletedMessage = stringResource(Res.string.settings_account_deleted)
    val accountDeleteFailedMessage = stringResource(Res.string.settings_account_delete_failed)
    val exportShareTitle = stringResource(Res.string.settings_export_share_title)
    val context = LocalContext.current
    val googleSignInClient = remember(context) { GoogleSignInClient(context) }
    val profileAvatarStore = koinInject<ProfileAvatarStore>()
    val authRepository = koinInject<AuthRepository>()
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val userId = (authRepository.authState.value as? AuthState.Authenticated)
                ?.session?.user?.id
            if (!userId.isNullOrBlank()) {
                scope.launch {
                    val saved = profileAvatarStore.save(userId, uri.toString())
                    if (saved == null) {
                        snackbarHostState.showSnackbar(avatarSaveFailedMessage)
                    }
                }
            }
        }
    }
    val shareActivity: (String, String) -> Unit = { title, text ->
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, title))
    }

    val accountTransfer = rememberAccountTransferController(
        userDataManager = userDataManager,
        exportManager = exportManager,
        accountLifecycle = accountLifecycle,
        authRepository = authRepository,
        profileAvatarStore = profileAvatarStore,
        scope = scope,
        snackbarHostState = snackbarHostState,
        exportFailedMessage = exportFailedMessage,
        exportShareTitle = exportShareTitle,
        dataDeletedMessage = dataDeletedMessage,
        accountDeletedMessage = accountDeletedMessage,
        accountDeleteFailedMessage = accountDeleteFailedMessage,
        shareActivity = shareActivity,
    )

    val configuration = LocalConfiguration.current
    val dateLocale = configuration.locales[0]
    val dateLabel = remember(dateLocale) {
        LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE, MMM d", dateLocale))
            .uppercase(dateLocale)
    }
    val greeting = stringResource(greetingResourceFor(LocalTime.now().hour))

    var onboardingGoal by remember { mutableStateOf(OnboardingPreferences.goal(context)) }
    val missionsState by missionCenter.state.collectAsStateWithLifecycle()

    val enabledRoutes = buildList {
        if (homeEnabled) add(AppRoute.Home.route)
        if (missionsEnabled) add(AppRoute.Missions.route)
        if (progressEnabled) add(AppRoute.Progress.route)
        if (settingsEnabled) add(AppRoute.Settings.route)
    }

    if (enabledRoutes.isEmpty()) {
        NoFeaturesEnabled()
        return
    }
    val startRoute = enabledRoutes.first()

    fun isRouteAllowed(route: String): Boolean = when {
        route.startsWith("mission/") -> missionsEnabled
        route.startsWith("activities") -> activitiesEnabled
        else -> when (route) {
            AppRoute.Home.route -> homeEnabled
            AppRoute.Settings.route -> settingsEnabled
            AppRoute.GuestUpgrade.route -> settingsEnabled
            AppRoute.Focus.route -> focusEnabled
            AppRoute.FocusSettings.route -> settingsEnabled && focusEnabled
            AppRoute.Profile.route -> settingsEnabled
            AppRoute.Journal.route -> settingsEnabled
            AppRoute.Help.route -> settingsEnabled
            AppRoute.AppLimits.route -> appGateEnabled && settingsEnabled
            AppRoute.Missions.route -> missionsEnabled
            AppRoute.Progress.route -> progressEnabled
            AppRoute.Notifications.route -> notificationsEnabled
            AppRoute.NotificationSettings.route -> notificationsEnabled
            else -> false
        }
    }

    LaunchedEffect(
        homeEnabled,
        settingsEnabled,
        focusEnabled,
        missionsEnabled,
        progressEnabled,
        activitiesEnabled,
        notificationsEnabled,
        appGateEnabled,
    ) {
        appRouteGate.update { route -> isRouteAllowed(route) }
    }

    // A goal chosen during onboarding can ask the shell to open Focus with a
    // recommended length. Wait until Focus is actually on screen before emitting
    // the request: FocusStartRequests is not replayed, so emitting earlier would
    // silently drop the very first session.
    LaunchedEffect(initialFocusMinutes, currentRoute, focusEnabled) {
        val minutes = initialFocusMinutes ?: return@LaunchedEffect
        if (initialFocusHandled) return@LaunchedEffect
        if (!focusEnabled) {
            initialFocusHandled = true
            onInitialFocusConsumed()
            return@LaunchedEffect
        }
        if (currentRoute == AppRoute.Focus.route) {
            focusStartRequests.requestStart(minutes)
            initialFocusHandled = true
            onInitialFocusConsumed()
        } else {
            navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
        }
    }

    fun navigateToTopLevel(route: String) {
        if (route == navController.graph.startDestinationRoute) {
            // Returning to the start destination: popUpTo(start)+restoreState is
            // a no-op when the target IS the start destination, so pop explicitly.
            navController.popBackStack(route, inclusive = false)
        } else {
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun openFocusFromMission() {
        if (focusEnabled) {
            focusStartRequests.requestStart(plannedFocusMinutes(onboardingGoal, focusDefaultDuration))
            navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
        } else {
            scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
        }
    }

    fun openBreakFromMission() {
        if (!focusEnabled) {
            scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
            return
        }
        scope.launch {
            // A live focus session already owns the Focus screen; do not replace
            // it with a break. Otherwise start the existing short-break flow and
            // let FocusViewModel restore it on arrival.
            if (focusSessionManager.active.value != null) {
                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                return@launch
            }
            val started = runCatching {
                // Restore a persisted break before deciding to create one; the
                // Focus view model may not have initialized yet.
                breakSessionManager.restore()
                val startedNew = breakSessionManager.active.value == null
                if (startedNew) {
                    val minutes = focusPreferences.load().shortBreakMinutes
                    breakSessionManager.start(BreakType.SHORT, minutes)
                    analytics.logEvent(
                        "focus_break_started",
                        mapOf("minutes" to minutes, "long_break" to false),
                    )
                }
                // The break owns the reminder window now; never let a stale
                // post-focus reminder fire during it.
                focusSystemController.cancelBreakReminder()
            }
            if (started.isSuccess) {
                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
            } else {
                snackbarHostState.showSnackbar(comingSoonMessage)
            }
        }
    }

    fun openAppLimitsFromMission() {
        if (appGateEnabled && settingsEnabled) {
            navController.navigate(AppRoute.AppLimits.route) { launchSingleTop = true }
        } else {
            scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
        }
    }

    LaunchedEffect(deepLinkTarget, homeEnabled, settingsEnabled, focusEnabled, missionsEnabled, progressEnabled, activitiesEnabled, notificationsEnabled, appGateEnabled) {
        val target = deepLinkTarget ?: return@LaunchedEffect
        val allowed = isRouteAllowed(target.route)
        if (allowed) {
            if (target.route == AppRoute.Progress.route) {
                progressDeepLink = when (target.arguments["destination"]) {
                    "streak" -> ProgressDeepLink.STREAK
                    "garden" -> ProgressDeepLink.GARDEN
                    else -> null
                }
            }
            if (target.route == AppRoute.Settings.route) {
                settingsDeepLinkRow = target.arguments["settings_row"]
            }
            navController.navigate(target.route) { launchSingleTop = true }
        }
        deepLinkController.consume()
    }

    LaunchedEffect(currentRoute, homeEnabled, settingsEnabled, focusEnabled, missionsEnabled, progressEnabled, activitiesEnabled, notificationsEnabled, appGateEnabled, startRoute) {
        if (currentRoute == null) return@LaunchedEffect
        val allowed = isRouteAllowed(currentRoute)
        if (!allowed) {
            navController.navigate(startRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Leaf badge on Progress: sprouts when growth is earned (a pending Focus
    // completion in PendingGrowthStore, or the first 3/3 week) and clears when
    // Progress is opened. Signals reuse the hoisted app-level focus stats and
    // the pending-growth store — no new data-layer queries. The visited flag
    // is saveable so rotation/process death cannot resurrect a cleared badge,
    // and it re-arms only on a newly earned session or weekly completion.
    // The persisted LeafBadgeVisitStore marker also survives swipe-kill /
    // force-stop: it covers only the exact earn (session count + week) it was
    // marked at, so the same earn stays cleared across restarts while a new
    // earn (higher count or new week) sprouts again.
    val pendingGrowthStore = koinInject<PendingGrowthStore>()
    val leafBadgeVisitStore = koinInject<LeafBadgeVisitStore>()
    val leafClock = koinInject<FocusSessionClock>()
    val currentWeekStart = remember(leafClock) {
        FocusStatsCalculator.weekStart(leafClock.localEpochDay())
    }
    var pendingGrowth by remember { mutableStateOf(false) }
    var leafVisitedSinceEarn by rememberSaveable { mutableStateOf(false) }
    var leafSessionCountSeen by rememberSaveable { mutableIntStateOf(-1) }
    var leafWeeklyCompleteSeen by rememberSaveable { mutableStateOf(false) }
    var leafVisitMarker by remember { mutableStateOf(leafBadgeVisitStore.visitedMarker()) }
    // The shipped 3-session week, matching weeklyTarget passed to HomeScreen.
    val weeklyComplete = focusStats.sessionsThisWeek >= 3
    LaunchedEffect(completedFocusSessions, currentRoute) {
        pendingGrowth = pendingGrowthStore.hasPending()
    }
    LaunchedEffect(completedFocusSessions.size, weeklyComplete, currentRoute) {
        val newSessionEarned = leafSessionCountSeen >= 0 &&
            completedFocusSessions.size > leafSessionCountSeen
        val newWeeklyEarned = weeklyComplete && !leafWeeklyCompleteSeen
        // An earn landing while Progress is already open (e.g. the async stats
        // pass on cold start) must not re-arm the leaf for after the visit.
        if ((newSessionEarned || newWeeklyEarned) && currentRoute != AppRoute.Progress.route) {
            leafVisitedSinceEarn = false
        }
        leafSessionCountSeen = completedFocusSessions.size
        leafWeeklyCompleteSeen = weeklyComplete
    }
    // Any entry to Progress — tab select, deep link, or in-app CTA — is the
    // visit that clears the leaf, in-process and in the persisted marker.
    // Keyed on the session count too, so a count landing while Progress is
    // open (cold-start load, sync) is marked at the earn actually visited.
    LaunchedEffect(currentRoute, completedFocusSessions.size) {
        if (currentRoute == AppRoute.Progress.route) {
            leafVisitedSinceEarn = true
            val marker = LeafVisitMarker(
                completedSessions = completedFocusSessions.size,
                weekStartEpochDay = currentWeekStart,
            )
            leafBadgeVisitStore.markVisited(marker.completedSessions, marker.weekStartEpochDay)
            leafVisitMarker = marker
        }
    }
    val showLeafBadge = leafBadgeVisible(
        pendingGrowth = pendingGrowth,
        weeklyComplete = weeklyComplete,
        visitedSinceEarn = leafVisitedSinceEarn ||
            currentRoute == AppRoute.Progress.route ||
            leafVisitedForCurrentEarn(
                marker = leafVisitMarker,
                completedSessions = completedFocusSessions.size,
                weekStartEpochDay = currentWeekStart,
            ),
    )

    val navItems = buildList {
        if (homeEnabled) {
            add(
                NudgeyBottomNavItem(
                    id = "home",
                    label = stringResource(Res.string.nav_home),
                    icon = Icons.Filled.Home,
                    route = AppRoute.Home.route,
                    // Home owns the notification entry point. Keep the unread
                    // count visible in both the bottom bar and the wide rail.
                    badgeCount = if (notificationsEnabled) notificationUnreadCount else 0,
                    badgeContentDescription = stringResource(Res.string.notifications_unread),
                ),
            )
        }
        if (missionsEnabled) {
            add(
                NudgeyBottomNavItem(
                    id = "missions",
                    label = stringResource(Res.string.nav_missions),
                    icon = Icons.Outlined.TrackChanges,
                    route = AppRoute.Missions.route,
                ),
            )
        }
        if (progressEnabled) {
            add(
                NudgeyBottomNavItem(
                    id = "progress",
                    label = stringResource(Res.string.nav_progress),
                    icon = Icons.Outlined.BarChart,
                    route = AppRoute.Progress.route,
                    // Leaf, not a count: sprouts on earned growth, clears on visit.
                    badgeLeaf = showLeafBadge,
                    badgeContentDescription = stringResource(Res.string.nav_progress_new_growth),
                ),
            )
        }
        if (settingsEnabled) {
            add(
                NudgeyBottomNavItem(
                    id = "settings",
                    label = stringResource(Res.string.nav_settings),
                    icon = Icons.Outlined.Settings,
                    route = AppRoute.Settings.route,
                ),
            )
        }
    }

    val navigationBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottomPadding = FloatingNavContentPadding + navigationBarsBottom
    val showNavigation = currentRoute != AppRoute.Focus.route &&
        currentRoute != AppRoute.FocusSettings.route &&
        currentRoute != AppRoute.Profile.route &&
        currentRoute != AppRoute.Journal.route &&
        currentRoute != AppRoute.Help.route &&
        currentRoute != AppRoute.AppLimits.route &&
        currentRoute?.startsWith("mission/") != true &&
        currentRoute?.startsWith("activities") != true &&
        currentRoute != AppRoute.Notifications.route &&
        currentRoute != AppRoute.NotificationSettings.route &&
        currentRoute != AppRoute.GuestUpgrade.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            // Shell-owned so the health banner stays put while destinations scroll.
            NudgeyGlobalStatusBanner(
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                        ),
                    )
                    .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Small),
            )
        },
        floatingActionButton = {
            if (BuildConfig.DEBUG && currentRoute == AppRoute.Settings.route) {
                FloatingActionButton(
                    onClick = { showFeatureDiagnostics = true },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = FloatingNavContentPadding),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BugReport,
                        contentDescription = stringResource(
                            com.littlebridge.nudgey.localization.Res.string.diagnostics_content_description,
                        ),
                    )
                }
            }
        },
        snackbarHost = {
            NudgeyUndoHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = FloatingNavSnackbarPadding + navigationBarsBottom),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val wide = maxWidth > maxHeight && maxWidth >= WideNavigationMinWidth
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = if (wide && showNavigation) 88.dp else 0.dp),
            ) {
                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                val sharedScope = this
                NavHost(
                    navController = navController,
                    startDestination = startRoute,
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(navBackdrop),
                    enterTransition = {
                        val duration = motionDuration(NudgeyMotion.Standard, navReduceMotion)
                        fadeIn(tween(duration, easing = NudgeyMotion.EnterEasing)) +
                            slideInHorizontally(
                                animationSpec = tween(duration, easing = NudgeyMotion.EnterEasing),
                                initialOffsetX = {
                                    (it * NudgeyMotion.NavigationSlideFraction).toInt()
                                },
                            )
                    },
                    exitTransition = {
                        val duration = motionDuration(NudgeyMotion.Fast, navReduceMotion)
                        fadeOut(tween(duration, easing = NudgeyMotion.ExitEasing))
                    },
                    popEnterTransition = {
                        val duration = motionDuration(NudgeyMotion.Fast, navReduceMotion)
                        fadeIn(tween(duration, easing = NudgeyMotion.StandardEasing))
                    },
                    popExitTransition = {
                        val duration = motionDuration(NudgeyMotion.Standard, navReduceMotion)
                        fadeOut(tween(duration, easing = NudgeyMotion.ExitEasing)) +
                            slideOutHorizontally(
                                animationSpec = tween(duration, easing = NudgeyMotion.ExitEasing),
                                targetOffsetX = {
                                    (it * NudgeyMotion.NavigationSlideFraction).toInt()
                                },
                            )
                    },
                ) {
                composable(AppRoute.Home.route) {
                    val sharedTransition = NudgeySharedTransition(sharedScope, this)
                    HomeScreen(
                        sharedTransition = sharedTransition,
                        dateLabel = dateLabel,
                        greeting = greeting,
                        sessionsToday = focusStats.sessionsToday,
                        dailyGoalSessions = focusDailyGoal,
                        focusMinutesToday = focusStats.minutesToday,
                        streakDays = focusStats.streakDays,
                        totalFocusSessions = completedFocusSessions.size,
                        focusDurationMinutes = focusDefaultDuration,
                        onboardingGoal = onboardingGoal,
                        sessionsThisWeek = focusStats.sessionsThisWeek,
                        weeklyTarget = 3,
                        bestStreakDays = bestStreakDays,
                        bottomContentPadding = contentBottomPadding,
                        unreadCount = if (notificationsEnabled) notificationUnreadCount else 0,
                        onNotificationsClick = {
                            if (notificationsEnabled) {
                                navController.navigate(AppRoute.Notifications.route) {
                                    launchSingleTop = true
                                }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(allCaughtUpMessage) }
                            }
                        },
                        onProfileClick = {
                            if (settingsEnabled) {
                                navController.navigate(AppRoute.Profile.route) { launchSingleTop = true }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onStartFocus = { minutes ->
                            if (focusEnabled) {
                                focusStartRequests.requestStart(minutes)
                                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onSeeAllActivities = {
                            if (activitiesEnabled) {
                                navController.navigate(AppRoute.ActivityLanding.route) {
                                    launchSingleTop = true
                                }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onActivityClick = { activityId ->
                            if (activitiesEnabled) {
                                navController.navigate(AppRoute.ActivityDetail.path(activityId)) {
                                    launchSingleTop = true
                                }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        appLimitsEnabled = appGateEnabled,
                        appLimitsCount = if (appGateActive) enabledAppGateRules.size else 0,
                        appLimitsRemainingMinutes = appLimitsRemainingMinutes,
                        appLimitsTotalMinutes = appLimitsTotalMinutes,
                        appLimitsApps = if (appGateActive) appLimitsApps else emptyList(),
                        onAppLimitsClick = {
                            if (appGateEnabled) {
                                navController.navigate(AppRoute.AppLimits.route) { launchSingleTop = true }
                            }
                        },
                    )
                }
                composable(AppRoute.Notifications.route) {
                    var selectedNotificationId by rememberSaveable { mutableStateOf<String?>(null) }
                    var notificationsTwoPane by remember { mutableStateOf(false) }
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(startRoute) { launchSingleTop = true }
                        }
                    }
                    // On a two-pane tablet, back first returns to the list
                    // instead of leaving Notifications.
                    BackHandler(enabled = notificationsTwoPane && selectedNotificationId != null) {
                        selectedNotificationId = null
                    }
                    NotificationsScreen(
                        bottomContentPadding = FloatingNavContentPadding,
                        selectedNotificationId = selectedNotificationId,
                        onSelectedNotificationChange = { selectedNotificationId = it },
                        onTwoPaneChange = { notificationsTwoPane = it },
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(startRoute) { launchSingleTop = true }
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(AppRoute.NotificationSettings.route) {
                                launchSingleTop = true
                            }
                        },
                        isActionAvailable = { action ->
                            when (action) {
                                is NotificationAction.OpenActivity,
                                NotificationAction.OpenActivityLanding,
                                -> activitiesEnabled
                                NotificationAction.OpenFocus -> focusEnabled
                                NotificationAction.OpenProgress -> progressEnabled
                                NotificationAction.None -> true
                            }
                        },
                        onAction = { action ->
                            when (action) {
                                is NotificationAction.OpenActivity -> {
                                    if (activitiesEnabled) {
                                        navController.navigate(
                                            AppRoute.ActivityDetail.path(action.activityId),
                                        ) {
                                            launchSingleTop = true
                                        }
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                                    }
                                }
                                NotificationAction.OpenActivityLanding -> {
                                    if (activitiesEnabled) {
                                        navController.navigate(AppRoute.ActivityLanding.route) {
                                            launchSingleTop = true
                                        }
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                                    }
                                }
                                NotificationAction.OpenFocus -> {
                                    if (focusEnabled) {
                                        navController.navigate(AppRoute.Focus.route) {
                                            launchSingleTop = true
                                        }
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                                    }
                                }
                                NotificationAction.OpenProgress -> {
                                    if (progressEnabled) {
                                        navController.navigate(AppRoute.Progress.route) {
                                            launchSingleTop = true
                                        }
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                                    }
                                }
                                NotificationAction.None -> Unit
                            }
                        },
                        onOpenRecommendation = { activityId ->
                            if (activitiesEnabled) {
                                navController.navigate(AppRoute.ActivityDetail.path(activityId)) {
                                    launchSingleTop = true
                                }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                    )
                }
                composable(AppRoute.NotificationSettings.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Notifications.route) {
                                launchSingleTop = true
                            }
                        }
                    }
                    NotificationPreferencesScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Notifications.route) {
                                    launchSingleTop = true
                                }
                            }
                        },
                    )
                }
                composable(AppRoute.GuestUpgrade.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                        }
                    }
                    GuestUpgradeScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                            }
                        },
                        onUpgraded = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                            }
                        },
                        onRequestGoogleIdToken = { googleSignInClient.idToken() },
                    )
                }
                composable(AppRoute.Settings.route) {
                    SettingsScreen(
                        // SettingsPage adds the navigation-bar inset itself.
                        bottomContentPadding = FloatingNavContentPadding,
                        onFocusModeClick = {
                            navController.navigate(AppRoute.FocusSettings.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenDndSettings = focusSystemController::openNotificationSilenceSettings,
                        initialRow = settingsDeepLinkRow,
                        onRowHandled = { settingsDeepLinkRow = null },
                        dndAccessGranted = dndAccessGranted,
                        onRefreshDndAccess = {
                            dndAccessGranted = focusSystemController.canSilenceNotifications()
                        },
                        onOpenSystemNotificationSettings = focusSystemController::openNotificationSettings,
                        onProfileClick = {
                            navController.navigate(AppRoute.Profile.route) { launchSingleTop = true }
                        },
                        onHelpClick = {
                            navController.navigate(AppRoute.Help.route) { launchSingleTop = true }
                        },
                        appLimitsEnabled = appGateEnabled,
                        appLimitsCount = if (appGateEnabled) enabledAppGateRules.size else 0,
                        onAppLimitsClick = {
                            navController.navigate(AppRoute.AppLimits.route) { launchSingleTop = true }
                        },
                        onExportData = accountTransfer.onExportData,
                        onExportCsv = accountTransfer.onExportCsv,
                        onImportData = accountTransfer.onImportData,
                        importPreview = accountTransfer.importPreview,
                        importing = accountTransfer.importing,
                        onConfirmImport = accountTransfer.onConfirmImport,
                        onCancelImport = accountTransfer.onCancelImport,
                        onDeleteData = accountTransfer.onDeleteData,
                        onDeleteAccount = accountTransfer.onDeleteAccount,
                        onUpgradeGuest = {
                            navController.navigate(AppRoute.GuestUpgrade.route) {
                                launchSingleTop = true
                            }
                        },
                        onboardingGoal = onboardingGoal,
                        onGoalChange = { goal ->
                            OnboardingPreferences.setGoal(context, goal)
                            onboardingGoal = goal
                        },
                        streakDays = focusStats.streakDays,
                        sessionsToday = focusStats.sessionsToday,
                        bestStreakDays = bestStreakDays,
                        onSimulateDeepLink = deepLinkController::handle,
                    )
                }
                composable(AppRoute.Profile.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                        }
                    }
                    ProfileScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                            }
                        },
                        onPickAvatar = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        onOpenJournal = {
                            navController.navigate(AppRoute.Journal.route) { launchSingleTop = true }
                        },
                    )
                }
                composable(AppRoute.Journal.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Profile.route) { launchSingleTop = true }
                        }
                    }
                    JournalScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Profile.route) { launchSingleTop = true }
                            }
                        },
                    )
                }
                composable(AppRoute.Help.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                        }
                    }
                    HelpScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                            }
                        },
                    )
                }
                composable(AppRoute.AppLimits.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                        }
                    }
                    AppLimitsScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                            }
                        },
                    )
                }
                composable(AppRoute.Missions.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(startRoute) { launchSingleTop = true }
                        }
                    }
                    val missionsChapter = MissionTab.entries.firstOrNull {
                        it.name == missionsChapterName
                    }
                    BackHandler(enabled = missionsChapter != null) {
                        missionsChapterName = ""
                    }
                    MissionsScreen(
                        // MissionsPage adds the navigation-bar inset itself.
                        bottomContentPadding = FloatingNavContentPadding,
                        selectedChapter = missionsChapter,
                        onChapterChange = { missionsChapterName = it?.name ?: "" },
                        onMissionClick = { missionId ->
                            navController.navigate(AppRoute.MissionDetail.path(missionId)) {
                                launchSingleTop = true
                            }
                        },
                        onStartFocus = ::openFocusFromMission,
                        onStartBreak = ::openBreakFromMission,
                        onOpenAppLimits = ::openAppLimitsFromMission,
                    )
                }
                composable(AppRoute.Progress.route) {
                    ProgressScreen(
                        contentBottomPadding = contentBottomPadding,
                        deepLinkDestination = progressDeepLink,
                        onShareReport = shareActivity,
                        onStartFocus = {
                            if (focusEnabled) {
                                focusStartRequests.requestStart(
                                    plannedFocusMinutes(onboardingGoal, focusDefaultDuration),
                                )
                                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onDeepLinkHandled = { progressDeepLink = null },
                        onOpenProfile = if (settingsEnabled) {
                            {
                                navController.navigate(AppRoute.Profile.route) {
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            null
                        },
                    )
                }
                composable(
                    route = AppRoute.MissionDetail.route,
                    arguments = listOf(navArgument("missionId") { type = NavType.StringType }),
                ) { entry ->
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Missions.route) { launchSingleTop = true }
                        }
                    }
                    MissionDetailScreen(
                        missionId = entry.arguments?.getString("missionId"),
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Missions.route) { launchSingleTop = true }
                            }
                        },
                        onStartFocus = ::openFocusFromMission,
                        onStartBreak = ::openBreakFromMission,
                        onOpenAppLimits = ::openAppLimitsFromMission,
                    )
                }
                composable(AppRoute.FocusSettings.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                        }
                    }
                    FocusModeSettingsScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Settings.route) { launchSingleTop = true }
                            }
                        },
                    )
                }
                composable(AppRoute.ActivityLanding.route) {
                    val sharedTransition = NudgeySharedTransition(sharedScope, this)
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(startRoute) { launchSingleTop = true }
                        }
                    }
                    ActivityLandingScreen(
                        sharedTransition = sharedTransition,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(startRoute) { launchSingleTop = true }
                            }
                        },
                        onOpenAll = {
                            navController.navigate(AppRoute.ActivitiesAll.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenActivity = { activityId ->
                            navController.navigate(AppRoute.ActivityDetail.path(activityId)) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(AppRoute.ActivitiesAll.route) {
                    val sharedTransition = NudgeySharedTransition(sharedScope, this)
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.ActivityLanding.route) { launchSingleTop = true }
                        }
                    }
                    AllActivitiesScreen(
                        sharedTransition = sharedTransition,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.ActivityLanding.route) { launchSingleTop = true }
                            }
                        },
                        onOpenActivity = { activityId ->
                            navController.navigate(AppRoute.ActivityDetail.path(activityId)) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(
                    route = AppRoute.ActivityDetail.route,
                    arguments = listOf(navArgument("activityId") { type = NavType.StringType }),
                ) { entry ->
                    val sharedTransition = NudgeySharedTransition(sharedScope, this)
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.ActivityLanding.route) { launchSingleTop = true }
                        }
                    }
                    ActivityDetailScreen(
                        sharedTransition = sharedTransition,
                        activityId = entry.arguments?.getString("activityId"),
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.ActivityLanding.route) { launchSingleTop = true }
                            }
                        },
                        onStartActivity = { activityId ->
                            navController.navigate(AppRoute.ActivitySession.path(activityId)) {
                                launchSingleTop = true
                            }
                        },
                        onShare = shareActivity,
                    )
                }
                composable(
                    route = AppRoute.ActivitySession.route,
                    arguments = listOf(navArgument("activityId") { type = NavType.StringType }),
                ) { entry ->
                    val activityId = entry.arguments?.getString("activityId")
                    val sessionViewModel: ActivitySessionViewModel = koinViewModel()
                    BackHandler { sessionViewModel.requestEnd() }
                    if (activityId != null) {
                        ActivitySessionScreen(
                            activityId = activityId,
                            viewModel = sessionViewModel,
                            onCompleted = { sessionId ->
                                navController.navigate(
                                    AppRoute.ActivityCompletion.path(activityId, sessionId),
                                ) {
                                    popUpTo(AppRoute.ActivitySession.path(activityId)) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onEnded = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppRoute.ActivityLanding.route) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                        )
                    }
                }
                composable(
                    route = AppRoute.ActivityCompletion.route,
                    arguments = listOf(
                        navArgument("activityId") { type = NavType.StringType },
                        navArgument("sessionId") { type = NavType.StringType },
                    ),
                ) { entry ->
                    val activityId = entry.arguments?.getString("activityId")
                    val sessionId = entry.arguments?.getString("sessionId")
                    val completionViewModel: ActivityCompletionViewModel = koinViewModel()
                    fun backToLanding() {
                        navController.navigate(AppRoute.ActivityLanding.route) {
                            popUpTo(AppRoute.ActivityLanding.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                    BackHandler { backToLanding() }
                    ActivityCompletionScreen(
                        activityId = activityId,
                        sessionId = sessionId,
                        viewModel = completionViewModel,
                        onBack = { backToLanding() },
                        onDone = {
                            navController.navigate(startRoute) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onFindAnother = { backToLanding() },
                        onShare = shareActivity,
                    )
                }
                composable(AppRoute.Focus.route) {
                    val focusViewModel: FocusViewModel = koinViewModel()
                    val focusState by focusViewModel.uiState.collectAsStateWithLifecycle()
                    // Only intercept back while a session is live, where ending
                    // needs confirmation. An idle Focus screen lets the system
                    // run the predictive-back preview into Home.
                    BackHandler(enabled = shouldInterceptFocusBack(focusState.phase)) {
                        focusViewModel.requestClose()
                    }
                    val sharedTransition = NudgeySharedTransition(sharedScope, this)
                    FocusRoute(
                        viewModel = focusViewModel,
                        sharedTransition = sharedTransition,
                        onShare = shareActivity,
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
                }
            }

            if (wide && showNavigation) {
                NudgeyNavigationRail(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight(),
                    items = navItems,
                    selectedRoute = currentRoute,
                    onSelect = { item -> navigateToTopLevel(item.route) },
                )
            } else if (showNavigation) {
                NudgeyBottomNavigationBar(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    items = navItems,
                    selectedRoute = currentRoute,
                    backdrop = navBackdrop,
                    onSelect = { item -> navigateToTopLevel(item.route) },
                )
            }
        }
    }

    if (showFeatureDiagnostics) {
        FeatureDiagnosticsDialog { showFeatureDiagnostics = false }
    }
}

@Composable
private fun NoFeaturesEnabled() {
    val featureFlags = koinInject<FeatureFlags>()
    Column(
        modifier = Modifier.fillMaxSize().padding(NudgeySpacing.XXLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nudgeyStaticGlass(
                    shape = RoundedCornerShape(NudgeyRadius.XLarge),
                    tintTop = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    tintBottom = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
                    shadowRadius = 16.dp,
                    sheenAlpha = 0.05f,
                )
                .padding(NudgeySpacing.XXLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.all_features_disabled),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = { featureFlags.resetAll() },
                modifier = Modifier.padding(top = NudgeySpacing.Large),
            ) {
                Text(stringResource(Res.string.reset_feature_overrides))
            }
        }
    }
}

/** Minimum interval between foreground configuration refreshes. */
private const val REMOTE_REFRESH_MIN_INTERVAL_MS = 60_000L