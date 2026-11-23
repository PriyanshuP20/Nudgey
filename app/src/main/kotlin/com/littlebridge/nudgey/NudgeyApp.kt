package com.littlebridge.nudgey

import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestRepository
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.feature.forest.ForestSummaryCard
import com.littlebridge.nudgey.feature.forest.GrowingTreeScreen
import com.littlebridge.nudgey.feature.forest.ForestWorldScreen
import com.littlebridge.nudgey.feature.forest.MyForestScreen
import com.littlebridge.nudgey.feature.forest.forestTreePainter
import com.littlebridge.nudgey.feature.appgate.AppGatePermissions
import com.littlebridge.nudgey.feature.appgate.AppGateUsageReader
import com.littlebridge.nudgey.feature.appgate.AppGateMonitorControl
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.littlebridge.nudgey.core.domain.backup.CsvImportResult
import com.littlebridge.nudgey.core.domain.backup.CsvImportPreview
import com.littlebridge.nudgey.feature.focus.FocusStartRequests
import com.littlebridge.nudgey.feature.missions.missionProgressTitle
import com.littlebridge.nudgey.feature.missions.missionProgressDescription
import com.littlebridge.nudgey.feature.missions.MissionCenter
import com.littlebridge.nudgey.feature.home.TodayScreen
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import androidx.compose.material.icons.outlined.WbSunny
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.littlebridge.nudgey.core.common.MotionPreferences
import com.littlebridge.nudgey.core.common.ConnectivityMonitor
import com.littlebridge.nudgey.core.data.account.AccountLifecycleManager
import com.littlebridge.nudgey.core.data.account.ExportManager
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.designsystem.LocalHapticsEnabled
import com.littlebridge.nudgey.core.designsystem.LocalNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotion
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavItem
import com.littlebridge.nudgey.core.designsystem.component.NudgeyBottomNavigationBar
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyAppHealth
import com.littlebridge.nudgey.core.designsystem.component.LocalScreenReaderActive
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAppHealth
import com.littlebridge.nudgey.core.designsystem.component.NudgeyUndoHost
import com.littlebridge.nudgey.core.designsystem.component.NudgeyNavigationRail
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.domain.activity.ActivityContentRepository
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.content.StaticContentRepository
import com.littlebridge.nudgey.core.domain.content.MaintenanceRepository
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyRepository
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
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
import com.littlebridge.nudgey.navigation.shouldInterceptFocusBack
import com.littlebridge.nudgey.feature.focus.FocusViewModel
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.feature.focus.session.FocusSystemController
import com.littlebridge.nudgey.feature.home.HomeCheckInViewModel
import com.littlebridge.nudgey.feature.home.HomeScreen
import com.littlebridge.nudgey.feature.missions.MissionDetailScreen
import com.littlebridge.nudgey.feature.missions.MissionsScreen
import com.littlebridge.nudgey.feature.notifications.NotificationsScreen
import com.littlebridge.nudgey.feature.progress.ProgressDeepLink
import com.littlebridge.nudgey.feature.progress.ProgressScreen
import com.littlebridge.nudgey.feature.appgate.AppLimitsScreen
import com.littlebridge.nudgey.feature.settings.FocusModeSettingsScreen
import com.littlebridge.nudgey.feature.settings.HelpScreen
import com.littlebridge.nudgey.feature.settings.JournalScreen
import com.littlebridge.nudgey.feature.settings.ProfileScreen
import com.littlebridge.nudgey.feature.settings.SettingsScreen
import com.littlebridge.nudgey.focus.FocusSystemBars
import com.littlebridge.nudgey.localization.*
import com.littlebridge.nudgey.ui.FeatureDiagnosticsDialog
import com.littlebridge.nudgey.widget.TideWidgetProvider
import com.littlebridge.nudgey.widget.TideWidgetSnapshot
import com.littlebridge.nudgey.widget.TideWidgetStore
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
fun NudgeyApp() {
    val authRepository = koinInject<AuthRepository>()
    val featureFlags = koinInject<FeatureFlags>()
    val analytics = koinInject<AnalyticsService>()
    val crashReporter = koinInject<CrashReporter>()
    val syncCoordinator = koinInject<SyncCoordinator>()
    val systemBarsAppearance = koinInject<SystemBarsAppearance>()
    val motionPreferences = koinInject<MotionPreferences>()
    val reduceMotion by motionPreferences.reduceMotion.collectAsStateWithLifecycle()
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val remoteRefreshScope = rememberCoroutineScope()
    var lastRemoteRefreshAt by remember { mutableLongStateOf(0L) }
    var backendDegraded by remember { mutableStateOf(false) }
    var healthRetrying by remember { mutableStateOf(false) }
    var wasOnline by remember { mutableStateOf(isOnline) }

    suspend fun refreshRemoteState(force: Boolean) {
        val now = SystemClock.elapsedRealtime()
        if (!force && now - lastRemoteRefreshAt < REMOTE_REFRESH_MIN_INTERVAL_MS) return
        lastRemoteRefreshAt = now
        val remoteContent = featureFlags.isEnabled(Feature.CONTENT_REMOTE)
        val flagsResult = runCatching { featureFlags.refresh() }.getOrNull()
        // Server-driven content: keep the cached snapshot when a fetch fails.
        val activityContentOk = runCatching { contentRepository.refresh() }.getOrDefault(false)
        updatePolicyRepository.refresh()
        maintenanceRepository.refresh()
        val staticContentOk = runCatching { staticContentRepository.refresh() }.getOrDefault(false)
        if (isOnline) {
            backendDegraded = flagsResult == null ||
                flagsResult is ConfigRefreshResult.Failed ||
                (remoteContent && (!activityContentOk || !staticContentOk))
        }
    }

    LaunchedEffect(Unit) {
        authRepository.restore()
        analytics.logEvent("app_open")
        refreshRemoteState(force = true)
    }

    LaunchedEffect(isOnline) {
        if (isOnline && !wasOnline) {
            // Coming back online: refresh immediately and flush queued work
            // instead of waiting for the next resume or periodic sync.
            remoteRefreshScope.launch { refreshRemoteState(force = true) }
            syncCoordinator.requestSync()
        }
        wasOnline = isOnline
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                remoteRefreshScope.launch { refreshRemoteState(force = false) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(authState) {
        val userId = (authState as? AuthState.Authenticated)?.session?.user?.id
        analytics.setUserId(userId)
        crashReporter.setUserId(userId)
        if (authState is AuthState.Authenticated) {
            syncCoordinator.start()
        } else if (authState is AuthState.Unauthenticated) {
            systemBarsAppearance.setDarkSurface(true)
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
                    refreshRemoteState(force = true)
                    syncCoordinator.syncNow()
                } finally {
                    healthRetrying = false
                }
            }
        }
    }
    val currentRetryHealth = rememberUpdatedState(retryHealth)
    val appHealth = remember(
        isOnline,
        backendDegraded,
        syncError,
        syncStatus.pendingOperations,
        healthRetrying,
    ) {
        NudgeyAppHealth(
            offline = !isOnline,
            degraded = isOnline && backendDegraded,
            syncError = syncError,
            pendingOperations = syncStatus.pendingOperations,
            retrying = healthRetrying,
            onRetry = { currentRetryHealth.value() },
        )
    }

    CompositionLocalProvider(
        LocalReduceMotion provides reduceMotion,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalNudgeyAppHealth provides appHealth,
        LocalScreenReaderActive provides screenReaderActive,
        LocalNudgeyPosture provides posture,
    ) {
        when (authState) {
            AuthState.Unknown -> NudgeySplashScreen(animateReveal = false)
            AuthState.Unauthenticated -> LoginScreen(
                onRequestGoogleIdToken = { googleSignInClient.idToken() },
            )
            is AuthState.Authenticated -> MainScaffold()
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
private fun MainScaffold() {
    val navController = rememberNavController()
    val navBackdrop = rememberLayerBackdrop()
    val navReduceMotion = LocalReduceMotion.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val canNavigateBack = navController.previousBackStackEntry != null
    var progressDeepLink by remember { mutableStateOf<ProgressDeepLink?>(null) }
    var settingsDeepLinkRow by remember { mutableStateOf<String?>(null) }
    var showFeatureDiagnostics by remember { mutableStateOf(false) }

    val deepLinkController = koinInject<DeepLinkController>()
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
    val forestEnabled = flagSnapshot.isEnabled(Feature.LIVING_FOREST)
    val forestRepository = koinInject<ForestRepository>()
    val focusRepository = koinInject<FocusRepository>()
    val focusStartRequests = koinInject<FocusStartRequests>()
    val appGateRepository = koinInject<AppGateRepository>()
    val appGateMonitor = koinInject<AppGateMonitorControl>()
    val appGatePermissions = koinInject<AppGatePermissions>()
    val appGateUsageReader = koinInject<AppGateUsageReader>()
    val appGateActive = appGateEnabled &&
        appGatePermissions.usageAccessGranted() &&
        appGatePermissions.overlayGranted()
    LaunchedEffect(appGateEnabled) {
        if (!appGateEnabled) {
            runCatching { appGateMonitor.stop() }
        } else if (appGatePermissions.usageAccessGranted() && appGatePermissions.overlayGranted()) {
            if (appGateRepository.enabledRules().isNotEmpty()) {
                runCatching { appGateMonitor.start() }
            }
        }
    }
    val missionCenter = koinInject<MissionCenter>()
    val focusPreferences = koinInject<FocusPreferencesRepository>()
    val userDataManager = koinInject<UserDataManager>()
    val exportManager = koinInject<ExportManager>()
    val accountLifecycle = koinInject<AccountLifecycleManager>()
    val focusClock = koinInject<FocusSessionClock>()
    val focusSystemController = koinInject<FocusSystemController>()
    val systemBarsAppearance = koinInject<SystemBarsAppearance>()
    val contentRepository = koinInject<ActivityContentRepository>()
    val updatePolicyRepository = koinInject<UpdatePolicyRepository>()
    val staticContentRepository = koinInject<StaticContentRepository>()
    val completedFocusSessions by remember(focusRepository) {
        focusRepository.observeCompletedSessions()
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val forestState by remember(forestRepository) {
        forestRepository.observeState()
    }.collectAsStateWithLifecycle(initialValue = ForestState())
    val forestSummary = forestState.summary()
    val isForestTheme = nudgeyTheme().id.isForest
    LaunchedEffect(forestEnabled, completedFocusSessions.size) {
        if (forestEnabled) {
            runCatching { forestRepository.syncFromHistory() }
        }
    }
    val focusTodayEpochDay = focusClock.localEpochDay()
    val focusStats = remember(completedFocusSessions, focusTodayEpochDay) {
        FocusStatsCalculator.calculate(completedFocusSessions, focusTodayEpochDay)
    }
    val bestStreakDays = remember(completedFocusSessions) {
        FocusStatsCalculator.longestStreak(completedFocusSessions)
    }
    var dndAccessGranted by remember {
        mutableStateOf(focusSystemController.canSilenceNotifications())
    }
    var focusDefaultDuration by remember { mutableIntStateOf(FocusPreferences.DEFAULT_DURATION_MINUTES) }
    var focusDailyGoal by remember { mutableIntStateOf(FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS) }
    val widgetContext = LocalContext.current
    LaunchedEffect(
        focusStats.sessionsToday,
        focusStats.minutesToday,
        focusStats.streakDays,
        focusDailyGoal,
    ) {
        val snapshot = TideWidgetSnapshot(
            sessionsToday = focusStats.sessionsToday,
            dailyGoal = focusDailyGoal,
            streakDays = focusStats.streakDays,
            focusMinutesToday = focusStats.minutesToday,
        )
        TideWidgetStore.save(widgetContext, snapshot)
        TideWidgetProvider.refresh(widgetContext)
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
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshUsage()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            refreshUsage()
        }
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val appLimitsRemainingMinutes = enabledAppGateRules.sumOf { rule ->
        (rule.dailyLimitMinutes - (appGateUsage[rule.packageName] ?: 0)).coerceAtLeast(0)
    }
    val appLimitsTotalMinutes = enabledAppGateRules.sumOf { it.dailyLimitMinutes }
    val comingSoonMessage = stringResource(Res.string.home_coming_soon)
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
                scope.launch { profileAvatarStore.save(userId, uri.toString()) }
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

    var csvExportContent by remember { mutableStateOf<String?>(null) }
    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val content = csvExportContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) }
            }.onFailure {
                scope.launch { snackbarHostState.showSnackbar(exportFailedMessage) }
            }
        }
        csvExportContent = null
    }
    var importContent by remember { mutableStateOf<String?>(null) }
    var importPreview by remember { mutableStateOf<CsvImportPreview?>(null) }
    var importResult by remember { mutableStateOf<CsvImportResult?>(null) }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                if (text == null) {
                    snackbarHostState.showSnackbar(exportFailedMessage)
                } else {
                    importContent = text
                    importPreview = withContext(Dispatchers.IO) { userDataManager.previewImport(text) }
                }
            }
        }
    }
    val importDoneText = importResult?.let { result ->
        stringResource(
            Res.string.settings_import_done,
            result.importedSessions,
            result.importedReflections,
            result.skippedDuplicates,
        )
    }
    LaunchedEffect(importDoneText) {
        if (!importDoneText.isNullOrBlank()) {
            snackbarHostState.showSnackbar(importDoneText)
            importResult = null
        }
    }

    val configuration = LocalConfiguration.current
    val dateLocale = configuration.locales[0]
    val dateLabel = remember(dateLocale) {
        LocalDate.now()
            .format(DateTimeFormatter.ofPattern("EEEE, MMM d", dateLocale))
            .uppercase(dateLocale)
    }
    val greeting = stringResource(
        when (LocalTime.now().hour) {
            in 5..11 -> Res.string.home_greeting_morning
            in 12..16 -> Res.string.home_greeting_afternoon
            else -> Res.string.home_greeting_evening
        },
    )

    val onboardingGoal = remember(context) { OnboardingPreferences.goal(context) }
    var todayDismissedEpochDay by remember {
        mutableLongStateOf(OnboardingPreferences.todayDismissedEpochDay(context))
    }
    val todayAvailable = flagSnapshot.isEnabled(Feature.TODAY) &&
        onboardingGoal != null &&
        todayDismissedEpochDay != focusTodayEpochDay
    val missionsState by missionCenter.state.collectAsStateWithLifecycle()
    val nextMission = missionsState.dailyMissions.firstOrNull { !it.completed }

    val enabledRoutes = buildList {
        if (homeEnabled) add(AppRoute.Home.route)
        if (todayAvailable) add(AppRoute.Today.route)
        if (missionsEnabled) add(AppRoute.Missions.route)
        if (progressEnabled) add(AppRoute.Progress.route)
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

    LaunchedEffect(deepLinkTarget, homeEnabled, settingsEnabled, focusEnabled, missionsEnabled, progressEnabled, activitiesEnabled, notificationsEnabled) {
        val target = deepLinkTarget ?: return@LaunchedEffect
        val allowed = when (target.route) {
            AppRoute.Home.route -> homeEnabled
            AppRoute.Today.route -> todayAvailable
            AppRoute.Settings.route -> settingsEnabled
            AppRoute.Focus.route -> focusEnabled
            AppRoute.FocusSettings.route -> settingsEnabled && focusEnabled
            AppRoute.Profile.route -> settingsEnabled
            AppRoute.Journal.route -> settingsEnabled
            AppRoute.Help.route -> settingsEnabled
            AppRoute.AppLimits.route -> appGateEnabled && settingsEnabled
            AppRoute.ForestGrowing.route -> forestEnabled && isForestTheme
            AppRoute.ForestWorld.route -> forestEnabled && isForestTheme
            AppRoute.ForestCollection.route -> forestEnabled && isForestTheme
            AppRoute.Missions.route -> missionsEnabled
            AppRoute.Progress.route -> progressEnabled
            AppRoute.ActivityLanding.route -> activitiesEnabled
            AppRoute.ActivitiesAll.route -> activitiesEnabled
            AppRoute.Notifications.route -> notificationsEnabled
            else -> false
        }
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

    LaunchedEffect(currentRoute) {
        systemBarsAppearance.setDarkSurface(
            currentRoute == AppRoute.Home.route ||
                currentRoute == AppRoute.Today.route ||
                currentRoute == AppRoute.Settings.route ||
                currentRoute == AppRoute.GuestUpgrade.route ||
                currentRoute == AppRoute.FocusSettings.route ||
                currentRoute == AppRoute.Focus.route ||
                currentRoute == AppRoute.Profile.route ||
                currentRoute == AppRoute.Journal.route ||
                currentRoute == AppRoute.Help.route ||
                currentRoute == AppRoute.AppLimits.route ||
                currentRoute == AppRoute.ForestGrowing.route ||
                currentRoute == AppRoute.ForestWorld.route ||
                currentRoute == AppRoute.ForestCollection.route ||
                currentRoute == AppRoute.Missions.route ||
                currentRoute == AppRoute.Progress.route ||
                currentRoute?.startsWith("mission/") == true ||
                currentRoute?.startsWith("activities") == true ||
                currentRoute == AppRoute.Notifications.route,
        )
    }

    LaunchedEffect(
        currentRoute,
        homeEnabled,
        settingsEnabled,
        focusEnabled,
        missionsEnabled,
        progressEnabled,
        activitiesEnabled,
        notificationsEnabled,
        forestEnabled,
        isForestTheme,
    ) {
        if (currentRoute == null) return@LaunchedEffect
        val allowed = when {
            currentRoute.startsWith("mission/") -> missionsEnabled
            currentRoute.startsWith("activities") -> activitiesEnabled
            currentRoute == AppRoute.Notifications.route -> notificationsEnabled
            else -> when (currentRoute) {
                AppRoute.Home.route -> homeEnabled
                AppRoute.Today.route -> todayAvailable
                AppRoute.Settings.route -> settingsEnabled
                AppRoute.GuestUpgrade.route -> settingsEnabled
                AppRoute.Focus.route -> focusEnabled
                AppRoute.FocusSettings.route -> settingsEnabled && focusEnabled
                AppRoute.Profile.route -> settingsEnabled
                AppRoute.Journal.route -> settingsEnabled
                AppRoute.Help.route -> settingsEnabled
                AppRoute.AppLimits.route -> appGateEnabled && settingsEnabled
                AppRoute.ForestGrowing.route -> forestEnabled && isForestTheme
                AppRoute.ForestWorld.route -> forestEnabled && isForestTheme
                AppRoute.ForestCollection.route -> forestEnabled && isForestTheme
                AppRoute.Missions.route -> missionsEnabled
                AppRoute.Progress.route -> progressEnabled
                else -> false
            }
        }
        if (!allowed) {
            navController.navigate(startRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val navItems = buildList {
        if (homeEnabled) {
            add(
                NudgeyBottomNavItem(
                    id = "home",
                    label = stringResource(Res.string.nav_home),
                    icon = Icons.Filled.Home,
                    route = AppRoute.Home.route,
                ),
            )
        }
        if (todayAvailable) {
            add(
                NudgeyBottomNavItem(
                    id = "today",
                    label = stringResource(Res.string.nav_today),
                    icon = Icons.Outlined.WbSunny,
                    route = AppRoute.Today.route,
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
        currentRoute != AppRoute.ForestGrowing.route &&
        currentRoute != AppRoute.ForestWorld.route &&
        currentRoute != AppRoute.ForestCollection.route &&
        currentRoute?.startsWith("mission/") != true &&
        currentRoute?.startsWith("activities") != true &&
        currentRoute != AppRoute.Notifications.route &&
        currentRoute != AppRoute.GuestUpgrade.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                        contentDescription = "Remote config diagnostics",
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
            val wide = maxWidth > maxHeight && maxWidth >= 700.dp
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
                        fadeIn(tween(duration, easing = NudgeyMotion.StandardEasing)) +
                            slideInHorizontally(
                                animationSpec = tween(duration, easing = NudgeyMotion.StandardEasing),
                                initialOffsetX = {
                                    (it * NudgeyMotion.NavigationSlideFraction).toInt()
                                },
                            )
                    },
                    exitTransition = {
                        val duration = motionDuration(NudgeyMotion.Fast, navReduceMotion)
                        fadeOut(tween(duration, easing = NudgeyMotion.StandardEasing))
                    },
                    popEnterTransition = {
                        val duration = motionDuration(NudgeyMotion.Fast, navReduceMotion)
                        fadeIn(tween(duration, easing = NudgeyMotion.StandardEasing))
                    },
                    popExitTransition = {
                        val duration = motionDuration(NudgeyMotion.Standard, navReduceMotion)
                        fadeOut(tween(duration, easing = NudgeyMotion.StandardEasing)) +
                            slideOutHorizontally(
                                animationSpec = tween(duration, easing = NudgeyMotion.StandardEasing),
                                targetOffsetX = {
                                    (it * NudgeyMotion.NavigationSlideFraction).toInt()
                                },
                            )
                    },
                ) {
                composable(AppRoute.Home.route) {
                    FocusSystemBars()
                    val checkInViewModel: HomeCheckInViewModel = koinViewModel()
                    val checkInState by checkInViewModel.state.collectAsStateWithLifecycle()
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
                        checkInMood = checkInState.mood,
                        onCheckIn = checkInViewModel::checkIn,
                        bestStreakDays = bestStreakDays,
                        bottomContentPadding = contentBottomPadding,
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
                            }
                        },
                        onStartFocus = {
                            if (focusEnabled) {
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
                        appLimitsCount = if (appGateActive) enabledAppGateRules.size else 0,
                        appLimitsRemainingMinutes = appLimitsRemainingMinutes,
                        appLimitsTotalMinutes = appLimitsTotalMinutes,
                        onAppLimitsClick = {
                            if (appGateEnabled) {
                                navController.navigate(AppRoute.AppLimits.route) { launchSingleTop = true }
                            }
                        },
                        forestCard = if (forestEnabled && isForestTheme) {
                            {
                                ForestSummaryCard(
                                    summary = forestSummary,
                                    painter = forestTreePainter(
                                        forestSummary.species,
                                        forestSummary.stage,
                                    ),
                                    onClick = {
                                        navController.navigate(AppRoute.ForestGrowing.route) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onMyForest = {
                                        navController.navigate(AppRoute.ForestWorld.route) {
                                            launchSingleTop = true
                                        }
                                    },
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
                composable(AppRoute.Today.route) {
                    FocusSystemBars()
                    val activeGoal = onboardingGoal ?: return@composable
                    val checkInViewModel: HomeCheckInViewModel = koinViewModel()
                    val checkInState by checkInViewModel.state.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) { missionCenter.refresh() }
                    TodayScreen(
                        goal = activeGoal,
                        mood = checkInState.mood,
                        sessionsToday = focusStats.sessionsToday,
                        dailyGoalSessions = focusDailyGoal,
                        streakDays = focusStats.streakDays,
                        dateLabel = dateLabel,
                        missionTitle = nextMission?.let { missionProgressTitle(it) },
                        missionDescription = nextMission?.let { missionProgressDescription(it) },
                        onStartFocus = { minutes ->
                            if (focusEnabled) {
                                focusStartRequests.requestStart(minutes)
                                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onOpenActivity = { activityId ->
                            if (activitiesEnabled) {
                                navController.navigate(AppRoute.ActivityDetail.path(activityId)) {
                                    launchSingleTop = true
                                }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onOpenMission = {
                            val id = nextMission?.id
                            if (id != null && missionsEnabled) {
                                navController.navigate(AppRoute.MissionDetail.path(id)) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onDismiss = {
                            OnboardingPreferences.dismissToday(context, focusTodayEpochDay)
                            todayDismissedEpochDay = focusTodayEpochDay
                            navController.navigate(AppRoute.Home.route) {
                                popUpTo(AppRoute.Today.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        bottomContentPadding = contentBottomPadding,
                    )
                }
                composable(AppRoute.Notifications.route) {
                    FocusSystemBars()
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
                        selectedNotificationId = selectedNotificationId,
                        onSelectedNotificationChange = { selectedNotificationId = it },
                        onTwoPaneChange = { notificationsTwoPane = it },
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(startRoute) { launchSingleTop = true }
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
                                    }
                                }
                                NotificationAction.OpenActivityLanding -> {
                                    if (activitiesEnabled) {
                                        navController.navigate(AppRoute.ActivityLanding.route) {
                                            launchSingleTop = true
                                        }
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
                            }
                        },
                    )
                }
                composable(AppRoute.GuestUpgrade.route) {
                    FocusSystemBars()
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
                    FocusSystemBars()
                    SettingsScreen(
                        // SettingsPage adds the navigation-bar inset itself.
                        bottomContentPadding = FloatingNavContentPadding,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(startRoute) { launchSingleTop = true }
                            }
                        },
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
                        onAppLimitsClick = {
                            navController.navigate(AppRoute.AppLimits.route) { launchSingleTop = true }
                        },
                        onExportData = {
                            scope.launch {
                                val json = runCatching { exportManager.combinedExport() }.getOrNull()
                                if (json != null) {
                                    shareActivity(exportShareTitle, json)
                                } else {
                                    snackbarHostState.showSnackbar(exportFailedMessage)
                                }
                            }
                        },
                        onExportCsv = {
                            scope.launch {
                                csvExportContent = withContext(Dispatchers.IO) {
                                    userDataManager.exportCsv()
                                }
                                csvExportLauncher.launch("nudgey-sessions.csv")
                            }
                        },
                        onImportData = {
                            importLauncher.launch(
                                arrayOf(
                                    "text/csv",
                                    "text/comma-separated-values",
                                    "application/json",
                                    "text/plain",
                                ),
                            )
                        },
                        importPreview = importPreview,
                        onConfirmImport = {
                            val content = importContent
                            if (content != null) {
                                scope.launch {
                                    importPreview = null
                                    importContent = null
                                    importResult = withContext(Dispatchers.IO) {
                                        userDataManager.importData(content)
                                    }
                                }
                            }
                        },
                        onCancelImport = {
                            importPreview = null
                            importContent = null
                        },
                        onDeleteData = {
                            scope.launch {
                                runCatching { userDataManager.deleteAll() }
                                    .onSuccess { snackbarHostState.showSnackbar(dataDeletedMessage) }
                                    .onFailure { snackbarHostState.showSnackbar(exportFailedMessage) }
                            }
                        },
                        onDeleteAccount = {
                            val userId = (authRepository.authState.value as? AuthState.Authenticated)
                                ?.session?.user?.id
                            scope.launch {
                                accountLifecycle.deleteAccount("Deleted from Settings")
                                    .onSuccess {
                                        userId?.let { profileAvatarStore.clear(it) }
                                        snackbarHostState.showSnackbar(accountDeletedMessage)
                                    }
                                    .onFailure { snackbarHostState.showSnackbar(accountDeleteFailedMessage) }
                            }
                        },
                        onUpgradeGuest = {
                            navController.navigate(AppRoute.GuestUpgrade.route) {
                                launchSingleTop = true
                            }
                        },
                        onSimulateDeepLink = deepLinkController::handle,
                    )
                }
                composable(AppRoute.Profile.route) {
                    FocusSystemBars()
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
                composable(AppRoute.ForestGrowing.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Home.route) { launchSingleTop = true }
                        }
                    }
                    GrowingTreeScreen(
                        summary = forestSummary,
                        painter = forestTreePainter(forestSummary.species, forestSummary.stage),
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Home.route) { launchSingleTop = true }
                            }
                        },
                        onStartFocus = {
                            if (focusEnabled) {
                                focusStartRequests.requestStart(focusDefaultDuration)
                                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                        onMyForest = {
                            navController.navigate(AppRoute.ForestWorld.route) { launchSingleTop = true }
                        },
                    )
                }
                composable(AppRoute.ForestWorld.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.Home.route) { launchSingleTop = true }
                        }
                    }
                    ForestFilamentScreen(
                        state = forestState,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.Home.route) { launchSingleTop = true }
                            }
                        },
                        onCollection = {
                            navController.navigate(AppRoute.ForestCollection.route) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(AppRoute.ForestCollection.route) {
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppRoute.ForestWorld.route) { launchSingleTop = true }
                        }
                    }
                    MyForestScreen(
                        state = forestState,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(AppRoute.ForestWorld.route) { launchSingleTop = true }
                            }
                        },
                        onStartFocus = if (focusEnabled) {
                            {
                                focusStartRequests.requestStart(focusDefaultDuration)
                                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                            }
                        } else {
                            null
                        },
                    )
                }
                composable(AppRoute.Missions.route) {
                    FocusSystemBars()
                    BackHandler(enabled = !canNavigateBack) {
                        if (!navController.popBackStack()) {
                            navController.navigate(startRoute) { launchSingleTop = true }
                        }
                    }
                    MissionsScreen(
                        // MissionsPage adds the navigation-bar inset itself.
                        bottomContentPadding = FloatingNavContentPadding,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(startRoute) { launchSingleTop = true }
                            }
                        },
                        onMissionClick = { missionId ->
                            navController.navigate(AppRoute.MissionDetail.path(missionId)) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(AppRoute.Progress.route) {
                    FocusSystemBars()
                    ProgressScreen(
                        contentBottomPadding = contentBottomPadding,
                        deepLinkDestination = progressDeepLink,
                        onShareReport = shareActivity,
                        onStartFocus = {
                            if (focusEnabled) {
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
                        forestCard = if (forestEnabled && isForestTheme) {
                            {
                                ForestSummaryCard(
                                    summary = forestSummary,
                                    painter = forestTreePainter(
                                        forestSummary.species,
                                        forestSummary.stage,
                                    ),
                                    onClick = {
                                        navController.navigate(AppRoute.ForestGrowing.route) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onMyForest = {
                                        navController.navigate(AppRoute.ForestWorld.route) {
                                            launchSingleTop = true
                                        }
                                    },
                                    testTag = "progress_living_forest",
                                )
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
                    FocusSystemBars()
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
                        onStartFocus = {
                            if (focusEnabled) {
                                navController.navigate(AppRoute.Focus.route) { launchSingleTop = true }
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) }
                            }
                        },
                    )
                }
                composable(AppRoute.FocusSettings.route) {
                    FocusSystemBars()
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
                    FocusSystemBars()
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
                    FocusSystemBars()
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
                    FocusSystemBars()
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
                    FocusSystemBars()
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
                    FocusSystemBars()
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
                    FocusSystemBars()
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
                onClick = { featureFlags.clearOverrides() },
                modifier = Modifier.padding(top = NudgeySpacing.Large),
            ) {
                Text(stringResource(Res.string.reset_feature_overrides))
            }
        }
    }
}

/** Minimum interval between foreground configuration refreshes. */
private const val REMOTE_REFRESH_MIN_INTERVAL_MS = 60_000L
