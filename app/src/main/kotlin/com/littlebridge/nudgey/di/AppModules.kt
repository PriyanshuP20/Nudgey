package com.littlebridge.nudgey.di

import com.littlebridge.nudgey.feature.appgate.di.appGateModule
import com.littlebridge.nudgey.feature.appgate.InstalledAppsProvider
import com.littlebridge.nudgey.feature.appgate.AppGateUsageReader
import com.littlebridge.nudgey.feature.appgate.AppGatePermissions
import com.littlebridge.nudgey.feature.appgate.AppGateMonitorControl
import com.littlebridge.nudgey.appgate.AndroidInstalledAppsProvider
import com.littlebridge.nudgey.appgate.AndroidAppGateUsageReader
import com.littlebridge.nudgey.appgate.AndroidAppGatePermissions
import com.littlebridge.nudgey.appgate.AndroidAppGateMonitorControl
import com.littlebridge.nudgey.AppConfig
import com.littlebridge.nudgey.BuildConfig
import com.littlebridge.nudgey.OnboardingPreferences
import com.littlebridge.nudgey.R
import com.littlebridge.nudgey.core.domain.focus.FocusPlanProvider
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.feature.home.firstSessionMinutes
import com.littlebridge.nudgey.auth.AndroidProfileAvatarStore
import com.littlebridge.nudgey.auth.FirebaseAuthProvider
import com.littlebridge.nudgey.auth.SharedPreferencesSessionDataCleaner
import com.littlebridge.nudgey.audio.FocusVibrationCue
import com.littlebridge.nudgey.audio.SoundscapePlayer
import com.littlebridge.nudgey.auth.StubAuthProvider
import com.littlebridge.nudgey.locale.AndroidLocaleTagProvider
import com.littlebridge.nudgey.health.AppHealthController
import com.littlebridge.nudgey.activities.SharedPreferencesActivitySessionAnchorStore
import com.littlebridge.nudgey.core.domain.activity.ActivitySessionAnchorStore
import com.littlebridge.nudgey.navigation.AppRouteGate
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.analytics.NoOpAnalyticsService
import com.littlebridge.nudgey.core.analytics.NoOpCrashReporter
import com.littlebridge.nudgey.core.analytics.TelemetryConsent
import com.littlebridge.nudgey.core.analytics.TelemetryMode
import com.littlebridge.nudgey.core.analytics.firebase.FirebaseAnalyticsService
import com.littlebridge.nudgey.core.analytics.firebase.FirebaseCrashReporter
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.common.locale.LocaleTagProvider
import com.littlebridge.nudgey.core.navigation.DeepLinkGate
import com.littlebridge.nudgey.core.auth.di.authModule
import com.littlebridge.nudgey.core.auth.local.LocalAuthProvider
import com.littlebridge.nudgey.core.auth.local.LocalCredentialsStore
import com.littlebridge.nudgey.core.auth.local.AndroidPbkdf2PasswordHasher
import com.littlebridge.nudgey.core.auth.local.PasswordHasher
import com.littlebridge.nudgey.core.auth.local.SharedPreferencesLocalCredentialsStore
import com.littlebridge.nudgey.core.auth.provider.AuthProvider
import com.littlebridge.nudgey.core.auth.session.SessionStore
import com.littlebridge.nudgey.core.auth.session.SharedPreferencesSessionStore
import com.littlebridge.nudgey.core.common.AndroidAppDispatchers
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.AppEnvironment
import com.littlebridge.nudgey.core.common.ConnectivityMonitor
import com.littlebridge.nudgey.core.common.DeviceInfoProvider
import com.littlebridge.nudgey.core.common.NetworkConfig
import com.littlebridge.nudgey.core.common.PushTokenProvider
import com.littlebridge.nudgey.core.common.SessionDataCleaner
import com.littlebridge.nudgey.core.data.di.dataModule
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.content.UpdatePolicyCache
import com.littlebridge.nudgey.core.domain.content.MaintenanceCache
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import com.littlebridge.nudgey.core.domain.progress.EcosystemCelebrationStore
import com.littlebridge.nudgey.core.domain.progress.LeafBadgeVisitStore
import com.littlebridge.nudgey.core.domain.progress.GardenCelebrationStore
import com.littlebridge.nudgey.core.domain.progress.PendingGrowthStore
import com.littlebridge.nudgey.core.database.AndroidDatabaseDriverFactory
import com.littlebridge.nudgey.core.database.DatabaseDriverFactory
import com.littlebridge.nudgey.core.database.di.databaseModule
import com.littlebridge.nudgey.core.designsystem.theme.SharedPreferencesThemeStore
import com.littlebridge.nudgey.core.designsystem.theme.ThemeStore
import com.littlebridge.nudgey.core.designsystem.theme.di.themeModule
import com.littlebridge.nudgey.core.featureflags.FeatureContextProvider
import com.littlebridge.nudgey.core.featureflags.FeatureFlagLocalStore
import com.littlebridge.nudgey.core.featureflags.FeatureFlagProvider
import com.littlebridge.nudgey.config.ApiFeatureFlagProvider
import com.littlebridge.nudgey.config.AndroidFeatureContextProvider
import com.littlebridge.nudgey.core.featureflags.SharedPreferencesFeatureFlagStore
import com.littlebridge.nudgey.core.featureflags.di.featureFlagsModule
import com.littlebridge.nudgey.core.localization.AndroidLocaleProvider
import com.littlebridge.nudgey.core.localization.LanguageStore
import com.littlebridge.nudgey.core.localization.LocaleProvider
import com.littlebridge.nudgey.core.localization.SharedPreferencesLanguageStore
import com.littlebridge.nudgey.core.localization.di.localizationModule
import com.littlebridge.nudgey.core.navigation.di.navigationModule
import com.littlebridge.nudgey.core.network.AndroidHttpClientProvider
import com.littlebridge.nudgey.core.network.OkHttpTooling
import com.littlebridge.nudgey.web.AndroidUrlOpener
import com.littlebridge.nudgey.launcher.AndroidLauncherIconController
import com.littlebridge.nudgey.motion.SharedPreferencesMotionPreferences
import com.littlebridge.nudgey.network.AndroidConnectivityMonitor
import com.littlebridge.nudgey.progress.SharedPreferencesEcosystemCelebrationStore
import com.littlebridge.nudgey.progress.SharedPreferencesGardenCelebrationStore
import com.littlebridge.nudgey.progress.SharedPreferencesLeafBadgeVisitStore
import com.littlebridge.nudgey.progress.SharedPreferencesPendingGrowthStore
import com.littlebridge.nudgey.core.common.LauncherIconController
import com.littlebridge.nudgey.core.common.MotionPreferences
import com.littlebridge.nudgey.core.common.UrlOpener
import com.littlebridge.nudgey.tools.ChuckerNetworkTooling
import com.littlebridge.nudgey.core.network.HttpClientProvider
import com.littlebridge.nudgey.core.network.di.networkModule
import com.littlebridge.nudgey.core.notification.AndroidNotificationChannelStatusProvider
import com.littlebridge.nudgey.core.notification.AndroidNotificationPermissionController
import com.littlebridge.nudgey.core.notification.NotificationChannelStatusProvider
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import com.littlebridge.nudgey.core.notification.NotificationService
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestScheduler
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.device.AndroidDeviceInfoProvider
import com.littlebridge.nudgey.deeplink.DeepLinkController
import com.littlebridge.nudgey.focus.AndroidFocusClock
import com.littlebridge.nudgey.focus.SharedPreferencesFocusSessionAnchorStore
import com.littlebridge.nudgey.push.FirebasePushTokenProvider
import com.littlebridge.nudgey.notification.SharedPreferencesNotificationDigestSettings
import com.littlebridge.nudgey.notification.WorkManagerNotificationDigestScheduler
import com.littlebridge.nudgey.push.ThemedNotificationService
import com.littlebridge.nudgey.focus.AndroidFocusSystemController
import com.littlebridge.nudgey.feature.activities.di.activitiesModule
import com.littlebridge.nudgey.feature.auth.di.authFeatureModule
import com.littlebridge.nudgey.feature.focus.di.focusModule
import com.littlebridge.nudgey.feature.focus.session.FocusSessionAnchorStore
import com.littlebridge.nudgey.feature.focus.session.FocusSessionClock
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import com.littlebridge.nudgey.feature.home.di.homeModule
import com.littlebridge.nudgey.feature.missions.di.missionsModule
import com.littlebridge.nudgey.feature.notifications.di.notificationsModule
import com.littlebridge.nudgey.feature.progress.di.progressModule
import com.littlebridge.nudgey.feature.settings.di.settingsModule
import com.littlebridge.nudgey.telemetry.GatedAnalyticsService
import com.littlebridge.nudgey.telemetry.GatedCrashReporter
import com.littlebridge.nudgey.telemetry.SharedPreferencesTelemetryConsent
import com.littlebridge.nudgey.update.SharedPreferencesUpdatePolicyCache
import com.littlebridge.nudgey.update.SharedPreferencesMaintenanceCache
import com.littlebridge.nudgey.update.AppUpdateProvider
import com.littlebridge.nudgey.update.PlayAppUpdateProvider
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android platform bindings. Every abstraction is an interface defined in a
 * common module; the concrete implementation is chosen here. The iOS shell
 * provides the iOS equivalents (IosAppDispatchers, IosHttpClientProvider, ...).
 */
private val platformModule: Module = module {
    single<LocaleTagProvider> { AndroidLocaleTagProvider(get()) }
    single<AppRouteGate> { AppRouteGate() }
    single<DeepLinkGate> { get<AppRouteGate>() }
    single { AppHealthController(get(), get(), get(), get(), get()) }
    single<ActivitySessionAnchorStore> { SharedPreferencesActivitySessionAnchorStore(androidContext()) }
    single { AppEnvironment(BuildConfig.DEBUG) }
    single { NetworkConfig(AppConfig.apiBaseUrl) }
    single<AppDispatchers> { AndroidAppDispatchers() }

    // --- HTTP tooling (Chucker inspector in debug; no-op artifact in release) ---
    single<OkHttpTooling> { ChuckerNetworkTooling(androidContext()) }
    single<HttpClientProvider> { AndroidHttpClientProvider(tooling = get()) }
    single<DatabaseDriverFactory> { AndroidDatabaseDriverFactory(androidContext()) }
    single { SoundscapePlayer(androidContext()) }
    single { FocusVibrationCue(androidContext()) }
    single<FocusPlanProvider> {
        val context = androidContext()
        val preferences = get<FocusPreferencesRepository>()
        FocusPlanProvider {
            OnboardingPreferences.goal(context)
                ?.let(::firstSessionMinutes)
                ?: preferences.load().defaultDurationMinutes
        }
    }
    single<NotificationService> {
        val context = androidContext()
        ThemedNotificationService(
            context = context,
            channelName = context.getString(R.string.notification_channel_general),
            channelDescription = context.getString(R.string.notification_channel_general_description),
        )
    }
    single<NotificationPermissionController> {
        AndroidNotificationPermissionController(androidContext())
    }
    single<NotificationChannelStatusProvider> {
        AndroidNotificationChannelStatusProvider(androidContext())
    }
    single<NotificationDigestSettings> {
        SharedPreferencesNotificationDigestSettings(androidContext())
    }
    single<NotificationDigestScheduler> {
        WorkManagerNotificationDigestScheduler(androidContext())
    }

    // --- Feature flags ---------------------------------------------------------
    // Provider seam: swap InMemoryFeatureFlagProvider for Firebase Remote Config,
    // LaunchDarkly, Unleash or an HTTP provider. Rules are cached locally.
    single<FeatureFlagProvider> { ApiFeatureFlagProvider(get()) }
    single<FeatureFlagLocalStore> { SharedPreferencesFeatureFlagStore(androidContext()) }
    single<FeatureContextProvider> { AndroidFeatureContextProvider(get(), androidContext()) }
    // --------------------------------------------------------------------------

    // --- Localization ----------------------------------------------------------
    single<LanguageStore> { SharedPreferencesLanguageStore(androidContext()) }
    single<LocaleProvider> { AndroidLocaleProvider() }
    // --------------------------------------------------------------------------

    // --- Theme -----------------------------------------------------------------
    single<ThemeStore> { SharedPreferencesThemeStore(androidContext()) }
    single<LauncherIconController> { AndroidLauncherIconController(androidContext()) }
    // --------------------------------------------------------------------------

    // --- Web content (browser links: legal docs, help) -------------------------
    single<UrlOpener> { AndroidUrlOpener(androidContext()) }
    single<UpdatePolicyCache> { SharedPreferencesUpdatePolicyCache(androidContext()) }
    single<MaintenanceCache> { SharedPreferencesMaintenanceCache(androidContext()) }
    single<AppUpdateProvider> { PlayAppUpdateProvider(androidContext()) }
    // --------------------------------------------------------------------------

    // --- Config readout for the Settings showcase ------------------------------
    single { AppConfig.telemetryMode }
    // --------------------------------------------------------------------------

    // --- Telemetry (build-time mode + runtime Feature.TELEMETRY kill-switch) ---
    single<TelemetryConsent> { SharedPreferencesTelemetryConsent(androidContext()) }
    single<AnalyticsService> {
        val delegate: AnalyticsService = when (AppConfig.telemetryMode) {
            TelemetryMode.NONE -> NoOpAnalyticsService
            TelemetryMode.FIREBASE -> FirebaseAnalyticsService(androidContext())
        }
        GatedAnalyticsService(delegate, get(), get())
    }
    single<CrashReporter> {
        val delegate: CrashReporter = when (AppConfig.telemetryMode) {
            TelemetryMode.NONE -> NoOpCrashReporter
            TelemetryMode.FIREBASE -> FirebaseCrashReporter()
        }
        GatedCrashReporter(delegate, get(), get())
    }
    // --------------------------------------------------------------------------

    // --- Auth (selected by the `nudgey.authMode` flag) -----------------
    single { AppConfig.authMode }
    single<SessionStore> { SharedPreferencesSessionStore(androidContext()) }
    single<LocalCredentialsStore> { SharedPreferencesLocalCredentialsStore(androidContext()) }
    single<PasswordHasher> { AndroidPbkdf2PasswordHasher() }
    single<SessionDataCleaner> {
        SharedPreferencesSessionDataCleaner(androidContext(), get(), get(), get())
    }
    single<ProfileAvatarStore> { AndroidProfileAvatarStore(androidContext(), get()) }

    single<AuthProvider> {
        when (AppConfig.authMode) {
            // On-device (offline) auth.
            AuthMode.ON_DEVICE -> LocalAuthProvider(get(), get())
            // Remote Firebase Auth adapter.
            AuthMode.PROVIDER -> FirebaseAuthProvider()
            // Not used in OPEN mode; harmless fallback.
            AuthMode.OPEN -> StubAuthProvider()
        }
    }
    // --------------------------------------------------------------------------

    // --- Focus mode ------------------------------------------------------------
    single<FocusSessionAnchorStore> { SharedPreferencesFocusSessionAnchorStore(androidContext()) }
    single<FocusSessionClock> { AndroidFocusClock(androidContext()) }
    single<CurrentDayProvider> { AndroidFocusClock(androidContext()) }
    single<ActivityClock> { AndroidFocusClock(androidContext()) }
    single<DeviceInfoProvider> { AndroidDeviceInfoProvider(androidContext()) }
    single<PushTokenProvider> { FirebasePushTokenProvider() }
    single<FocusSystemController> { AndroidFocusSystemController(androidContext()) }
    // --------------------------------------------------------------------------

    single<GardenCelebrationStore> { SharedPreferencesGardenCelebrationStore(androidContext()) }
    single<EcosystemCelebrationStore> {
        SharedPreferencesEcosystemCelebrationStore(androidContext())
    }
    single<PendingGrowthStore> { SharedPreferencesPendingGrowthStore(androidContext()) }
    single<LeafBadgeVisitStore> { SharedPreferencesLeafBadgeVisitStore(androidContext()) }
    single<MotionPreferences> { SharedPreferencesMotionPreferences(androidContext()) }
    single<ConnectivityMonitor> { AndroidConnectivityMonitor(androidContext()) }

    single { DeepLinkController(get(), get()) }

    // App limits: Usage Access / overlay / installed apps live in the Android app.
    single { AndroidAppGateUsageReader(androidContext()) }
    single<AppGateUsageReader> { get<AndroidAppGateUsageReader>() }
    single { AndroidAppGatePermissions(androidContext(), get()) }
    single<AppGatePermissions> { get<AndroidAppGatePermissions>() }
    single { AndroidInstalledAppsProvider(androidContext()) }
    single<InstalledAppsProvider> { get<AndroidInstalledAppsProvider>() }
    single { AndroidAppGateMonitorControl(androidContext()) }
    single<AppGateMonitorControl> { get<AndroidAppGateMonitorControl>() }
}

/**
 * Every feature exposes its own Koin module; adding or removing a feature is as
 * simple as adding/removing its module here (and its `include` in settings.gradle.kts).
 */
val appModules: List<Module> = listOf(
    networkModule,
    databaseModule,
    dataModule,
    navigationModule,
    featureFlagsModule,
    localizationModule,
    themeModule,
    authModule(AppConfig.authMode),
    platformModule,
    authFeatureModule,
    settingsModule,
    focusModule,
    homeModule,
    missionsModule,
    progressModule,
    activitiesModule,
    notificationsModule,
    appGateModule,
)
