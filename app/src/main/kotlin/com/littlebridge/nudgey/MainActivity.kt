@file:OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package com.littlebridge.nudgey

import android.app.ActivityManager
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.littlebridge.nudgey.core.common.MotionPreferences
import com.littlebridge.nudgey.core.designsystem.LocalIntensityMode
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotion
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotionResolved
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.resolveReduceMotion
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyAmbientClock
import com.littlebridge.nudgey.core.designsystem.motion.NudgeyAmbientMotionConfig
import com.littlebridge.nudgey.core.designsystem.motion.rememberNudgeyAmbientClock
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.ThemeStore
import com.littlebridge.nudgey.update.AppPolicyGate
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.feature.home.firstSessionMinutes
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.notification.AndroidNotificationPermissionController
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import com.littlebridge.nudgey.core.localization.LocaleProvider
import com.littlebridge.nudgey.deeplink.DeepLinkController
import com.littlebridge.nudgey.feature.focus.FocusStartRequests
import com.littlebridge.nudgey.focus.AndroidFocusSystemController
import com.littlebridge.nudgey.focus.notification.FocusNotificationContract
import com.littlebridge.nudgey.focus.notification.FocusNotificationFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val SPLASH_DURATION_MS = 1_400L

class MainActivity : ComponentActivity(), KoinComponent {

    private val deepLinkController: DeepLinkController by inject()
    private val localeController: LocaleController by inject()
    private val localeProvider: LocaleProvider by inject()
    private val themeController: ThemeController by inject()
    private val themeStore: ThemeStore by inject()
    private val focusRepository: FocusRepository by inject()
    private val focusStartRequests: FocusStartRequests by inject()
    private val motionPreferences: MotionPreferences by inject()
    private val actionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val notificationPermissionController: NotificationPermissionController by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply the persisted theme's window background before the first frame
        // so cold starts never flash the wrong identity (task_10 D-13).
        applyPersistedThemeToWindow()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val showSplashOnStart = savedInstanceState == null
        val hasSeenValueProps = OnboardingPreferences.hasSeen(this)
        handleNotificationAction(intent)
        handleDeepLink(intent)
        setContent {
            // Resolve system "Remove animations" once at the shell root, merge
            // it with the persisted app preference, and provide the result to
            // the whole tree (splash, onboarding and the app). Downstream
            // rememberReduceMotion() calls then read the local directly instead
            // of each registering their own platform observers.
            val appReduceMotion by motionPreferences.reduceMotion.collectAsStateWithLifecycle()
            val intensityMode by motionPreferences.intensityMode.collectAsStateWithLifecycle()
            val platformReduceMotion = rememberReduceMotion()
            val resolvedReduceMotion = resolveReduceMotion(appReduceMotion, platformReduceMotion)
            // One environmental rhythm for every living surface (splash,
            // onboarding and the app shell). Consumers derive their own phase
            // from it and read it only inside draw scopes.
            val ambientClock = rememberNudgeyAmbientClock(
                NudgeyAmbientMotionConfig(reducedMotion = resolvedReduceMotion),
            )
            CompositionLocalProvider(
                LocalReduceMotionResolved provides true,
                LocalReduceMotion provides resolvedReduceMotion,
                LocalIntensityMode provides intensityMode,
                LocalNudgeyAmbientClock provides ambientClock,
            ) {
                val language by localeController.current.collectAsStateWithLifecycle()
                val themeChoice by themeController.choice.collectAsStateWithLifecycle()
                val resolvedTheme = themeChoice.resolve(isSystemInDarkTheme())
                val darkTheme = when (resolvedTheme) {
                    ThemeId.FOREST,
                    ThemeId.FIRE,
                    ThemeId.OCEAN,
                    ThemeId.DARK,
                    ThemeId.DARK_PLAIN,
                    -> true
                    ThemeId.OCEAN_LIGHT, ThemeId.LIGHT -> false
                }
                val reduceMotion = LocalReduceMotion.current
                var showSplash by rememberSaveable { mutableStateOf(showSplashOnStart) }
                var splashDeadline by rememberSaveable { mutableLongStateOf(0L) }
                var showValueProps by rememberSaveable { mutableStateOf(!hasSeenValueProps) }
                // A goal chosen in onboarding is enacted in one focused card before
                // the shell opens. Both flags are saved so rotation and process
                // death never replay onboarding or strand the user on this card.
                var showFirstSession by rememberSaveable { mutableStateOf(false) }
                var firstSessionGoalName by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingFocusMinutes by rememberSaveable { mutableStateOf<Int?>(null) }
                // Finishing onboarding enters the app as a guest right away
                // (local-first), instead of dropping a new user on Login.
                var launchAsGuest by rememberSaveable { mutableStateOf(false) }
                val firstSessionGoal = remember(firstSessionGoalName) {
                    firstSessionGoalName?.let { name ->
                        runCatching { OnboardingGoal.valueOf(name) }.getOrNull()
                    }
                }

                LaunchedEffect(Unit) {
                    if (!showSplash) return@LaunchedEffect
                    // An absolute deadline survives rotation: a recreation only
                    // waits out the remainder instead of restarting the splash.
                    val deadline = if (splashDeadline == 0L) {
                        (SystemClock.elapsedRealtime() + SPLASH_DURATION_MS).also { splashDeadline = it }
                    } else splashDeadline
                    delay((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
                    showSplash = false
                }

                // Bar polarity follows the resolved theme, not screen-level dark
                // flags (those were forest-era assumptions; value props are the
                // only light surface inside a dark theme). Splash included: the
                // splash backdrop is themed too. The dark Ember onboarding art
                // keeps light icons, so only non-Fire onboarding forces dark ones.
                val onboardingSurface = showValueProps || showFirstSession
                val useDarkStatusBarIcons = when {
                    onboardingSurface && resolvedTheme.isFire -> false
                    else -> !darkTheme || onboardingSurface
                }
                // Follow the pinned bar color below: Ocean Light and Simple
                // Light stay light even while the onboarding surface is shown.
                val useDarkNavigationBarIcons = when (resolvedTheme) {
                    ThemeId.OCEAN_LIGHT, ThemeId.LIGHT -> true
                    else -> false
                }
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = useDarkStatusBarIcons
                        isAppearanceLightNavigationBars = useDarkNavigationBarIcons
                    }
                    // Edge-to-edge: the app's own background must show behind the
                    // system navigation bar. Pinning a solid colour here painted
                    // an opaque strip over it (the "not displaying behind the nav
                    // bar" report). Keep the bar transparent and its scrim off.
                    window.navigationBarColor = android.graphics.Color.TRANSPARENT
                    window.statusBarColor = android.graphics.Color.TRANSPARENT
                    window.isNavigationBarContrastEnforced = false
                }
                localeProvider.Provide(language.tag) {
                    val lowRam = remember {
                        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).isLowRamDevice
                    }
                    CompositionLocalProvider(LocalNudgeyLowRam provides lowRam) {
                        AppTheme(
                            choice = themeChoice,
                            tablet = resources.configuration.screenWidthDp >= 840,
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                // Keep the launch surface, the chosen-goal card and
                                // the first app frame in one transition so the mark
                                // never rescales or hard-cuts between stages.
                                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                                    val sharedScope = this
                                    AnimatedContent(
                                        targetState = when {
                                            showSplash -> 0
                                            showValueProps -> 1
                                            showFirstSession && firstSessionGoal != null -> 3
                                            else -> 2
                                        },
                                        transitionSpec = {
                                            val duration = motionDuration(NudgeyMotion.Fast, reduceMotion)
                                            fadeIn(animationSpec = tween(duration)) togetherWith
                                                fadeOut(animationSpec = tween(duration))
                                        },
                                        label = "launchCrossfade",
                                    ) { stage ->
                                        when (stage) {
                                            0 -> NudgeySplashScreen()
                                            1 -> ValuePropositionScreen(
                                                onContinue = { goal ->
                                                    OnboardingPreferences.markSeen(this@MainActivity)
                                                    if (goal != null) {
                                                        OnboardingPreferences.setGoal(this@MainActivity, goal)
                                                        firstSessionGoalName = goal.name
                                                        showFirstSession = true
                                                    } else {
                                                        // Skipping still stores a gentle default so the
                                                        // promise of a personal plan stays true.
                                                        OnboardingPreferences.setGoal(
                                                            this@MainActivity,
                                                            OnboardingGoal.BUILD_HABIT,
                                                        )
                                                        firstSessionGoalName = null
                                                        showFirstSession = false
                                                    }
                                                    launchAsGuest = true
                                                    showValueProps = false
                                                },
                                                sharedTransition = NudgeySharedTransition(sharedScope, this),
                                            )
                                            3 -> firstSessionGoal?.let { goal ->
                                                FirstSessionScreen(
                                                    goal = goal,
                                                    onStart = {
                                                        showFirstSession = false
                                                        firstSessionGoalName = null
                                                        pendingFocusMinutes = firstSessionMinutes(goal)
                                                        launchAsGuest = true
                                                    },
                                                    onSkip = {
                                                        showFirstSession = false
                                                        firstSessionGoalName = null
                                                        launchAsGuest = true
                                                    },
                                                    sharedTransition = NudgeySharedTransition(sharedScope, this),
                                                )
                                            } ?: NudgeyApp()
                                            else -> NudgeyApp(
                                                initialFocusMinutes = pendingFocusMinutes,
                                                onInitialFocusConsumed = { pendingFocusMinutes = null },
                                                launchAsGuest = launchAsGuest,
                                                onGuestLaunchHandled = { launchAsGuest = false },
                                            )
                                        }
                                    }
                                }
                                AppPolicyGate()
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Resolves the persisted theme choice synchronously (pre-composition) and
     * applies a matching window-background overlay style, so the cold-start
     * frame already wears the right identity (task_10 D-13).
     */
    private fun applyPersistedThemeToWindow() {
        val choice = ThemeChoice.fromStored(themeStore.load())
        val resolved = choice.resolve(isSystemDarkMode())
        setTheme(
            when (resolved) {
                ThemeId.FOREST -> R.style.Theme_Nudgey_WindowBg_Forest
                ThemeId.FIRE -> R.style.Theme_Nudgey_WindowBg_Fire
                ThemeId.OCEAN -> R.style.Theme_Nudgey_WindowBg_Ocean
                ThemeId.OCEAN_LIGHT -> R.style.Theme_Nudgey_WindowBg_OceanLight
                ThemeId.LIGHT -> R.style.Theme_Nudgey_WindowBg_Light
                ThemeId.DARK -> R.style.Theme_Nudgey_WindowBg_Dark
                ThemeId.DARK_PLAIN -> R.style.Theme_Nudgey_WindowBg_PlainDark
            },
        )
    }

    private fun isSystemDarkMode(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    override fun onResume() {
        super.onResume()
        (notificationPermissionController as? AndroidNotificationPermissionController)
            ?.attachActivity(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationAction(intent)
        handleDeepLink(intent)
    }

    override fun onDestroy() {
        actionScope.cancel()
        super.onDestroy()
    }

    private fun handleDeepLink(intent: Intent?) {
        deepLinkController.handle(intent?.data?.toString())
    }

    private fun handleNotificationAction(intent: Intent?) {
        val action = intent?.action ?: return
        if (action != FocusNotificationContract.ACTION_START_ANOTHER &&
            action != FocusNotificationContract.ACTION_START_FOCUS
        ) {
            return
        }
        val completedId = intent.getStringExtra(FocusNotificationContract.EXTRA_COMPLETED_ID)
        actionScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    if (completedId != null) {
                        focusRepository.acknowledgeCompletion(completedId)
                    } else {
                        focusRepository.latestUnacknowledgedCompletion()?.let {
                            focusRepository.acknowledgeCompletion(it.id)
                        }
                    }
                }
            }
            FocusNotificationFactory(applicationContext).cancelCompletion()
            AndroidFocusSystemController(applicationContext).cancelBreakReminder()
            focusStartRequests.requestStart()
            deepLinkController.handle(FocusNotificationContract.DEEP_LINK_FOCUS)
        }
    }
}
