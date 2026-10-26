package com.littlebridge.samplecodebase.di

import com.littlebridge.samplecodebase.AppConfig
import com.littlebridge.samplecodebase.BuildConfig
import com.littlebridge.samplecodebase.R
import com.littlebridge.samplecodebase.auth.StubAuthProvider
import com.littlebridge.samplecodebase.core.analytics.AnalyticsService
import com.littlebridge.samplecodebase.core.analytics.CrashReporter
import com.littlebridge.samplecodebase.core.analytics.NoOpAnalyticsService
import com.littlebridge.samplecodebase.core.analytics.NoOpCrashReporter
import com.littlebridge.samplecodebase.core.analytics.TelemetryMode
import com.littlebridge.samplecodebase.core.analytics.firebase.FirebaseAnalyticsService
import com.littlebridge.samplecodebase.core.analytics.firebase.FirebaseCrashReporter
import com.littlebridge.samplecodebase.core.auth.AuthMode
import com.littlebridge.samplecodebase.core.auth.di.authModule
import com.littlebridge.samplecodebase.core.auth.local.LocalAuthProvider
import com.littlebridge.samplecodebase.core.auth.local.LocalCredentialsStore
import com.littlebridge.samplecodebase.core.auth.local.SharedPreferencesLocalCredentialsStore
import com.littlebridge.samplecodebase.core.auth.provider.AuthProvider
import com.littlebridge.samplecodebase.core.auth.session.SessionStore
import com.littlebridge.samplecodebase.core.auth.session.SharedPreferencesSessionStore
import com.littlebridge.samplecodebase.core.common.AndroidAppDispatchers
import com.littlebridge.samplecodebase.core.common.AppDispatchers
import com.littlebridge.samplecodebase.core.common.AppEnvironment
import com.littlebridge.samplecodebase.core.common.NetworkConfig
import com.littlebridge.samplecodebase.core.data.di.dataModule
import com.littlebridge.samplecodebase.core.database.AndroidDatabaseDriverFactory
import com.littlebridge.samplecodebase.core.database.DatabaseDriverFactory
import com.littlebridge.samplecodebase.core.database.di.databaseModule
import com.littlebridge.samplecodebase.core.designsystem.theme.SharedPreferencesThemeStore
import com.littlebridge.samplecodebase.core.designsystem.theme.ThemeStore
import com.littlebridge.samplecodebase.core.designsystem.theme.di.themeModule
import com.littlebridge.samplecodebase.core.featureflags.FeatureFlagLocalStore
import com.littlebridge.samplecodebase.core.featureflags.FeatureFlagProvider
import com.littlebridge.samplecodebase.core.featureflags.InMemoryFeatureFlagProvider
import com.littlebridge.samplecodebase.core.featureflags.SharedPreferencesFeatureFlagStore
import com.littlebridge.samplecodebase.core.featureflags.di.featureFlagsModule
import com.littlebridge.samplecodebase.core.localization.AndroidLocaleProvider
import com.littlebridge.samplecodebase.core.localization.LanguageStore
import com.littlebridge.samplecodebase.core.localization.LocaleProvider
import com.littlebridge.samplecodebase.core.localization.SharedPreferencesLanguageStore
import com.littlebridge.samplecodebase.core.localization.di.localizationModule
import com.littlebridge.samplecodebase.core.navigation.di.navigationModule
import com.littlebridge.samplecodebase.core.network.AndroidHttpClientProvider
import com.littlebridge.samplecodebase.core.network.HttpClientProvider
import com.littlebridge.samplecodebase.core.network.di.networkModule
import com.littlebridge.samplecodebase.core.notification.AndroidNotificationService
import com.littlebridge.samplecodebase.core.notification.NotificationService
import com.littlebridge.samplecodebase.deeplink.DeepLinkController
import com.littlebridge.samplecodebase.feature.auth.di.authFeatureModule
import com.littlebridge.samplecodebase.feature.home.di.homeModule
import com.littlebridge.samplecodebase.feature.settings.di.settingsModule
import com.littlebridge.samplecodebase.telemetry.GatedAnalyticsService
import com.littlebridge.samplecodebase.telemetry.GatedCrashReporter
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android platform bindings. Every abstraction is an interface defined in a
 * common module; the concrete implementation is chosen here. The iOS shell
 * provides the iOS equivalents (IosAppDispatchers, IosHttpClientProvider, ...).
 */
private val platformModule: Module = module {
    single { AppEnvironment(BuildConfig.DEBUG) }
    single { NetworkConfig(AppConfig.apiBaseUrl) }
    single<AppDispatchers> { AndroidAppDispatchers() }
    single<HttpClientProvider> { AndroidHttpClientProvider() }
    single<DatabaseDriverFactory> { AndroidDatabaseDriverFactory(androidContext()) }
    single<NotificationService> {
        val context = androidContext()
        AndroidNotificationService(
            context = context,
            channelName = context.getString(R.string.notification_channel_general),
            channelDescription = context.getString(R.string.notification_channel_general_description),
        )
    }

    // --- Feature flags ---------------------------------------------------------
    // Provider seam: swap InMemoryFeatureFlagProvider for Firebase Remote Config,
    // LaunchDarkly, Unleash or an HTTP provider. Rules are cached locally.
    single<FeatureFlagProvider> { InMemoryFeatureFlagProvider() }
    single<FeatureFlagLocalStore> { SharedPreferencesFeatureFlagStore(androidContext()) }
    // --------------------------------------------------------------------------

    // --- Localization ----------------------------------------------------------
    single<LanguageStore> { SharedPreferencesLanguageStore(androidContext()) }
    single<LocaleProvider> { AndroidLocaleProvider() }
    // --------------------------------------------------------------------------

    // --- Theme -----------------------------------------------------------------
    single<ThemeStore> { SharedPreferencesThemeStore(androidContext()) }
    // --------------------------------------------------------------------------

    // --- Config readout for the Settings showcase ------------------------------
    single { AppConfig.telemetryMode }
    // --------------------------------------------------------------------------

    // --- Telemetry (build-time mode + runtime Feature.TELEMETRY kill-switch) ---
    single<AnalyticsService> {
        val delegate: AnalyticsService = when (AppConfig.telemetryMode) {
            TelemetryMode.NONE -> NoOpAnalyticsService
            TelemetryMode.FIREBASE -> FirebaseAnalyticsService(androidContext())
        }
        GatedAnalyticsService(delegate, get())
    }
    single<CrashReporter> {
        val delegate: CrashReporter = when (AppConfig.telemetryMode) {
            TelemetryMode.NONE -> NoOpCrashReporter
            TelemetryMode.FIREBASE -> FirebaseCrashReporter()
        }
        GatedCrashReporter(delegate, get())
    }
    // --------------------------------------------------------------------------

    // --- Auth (selected by the `samplecodebase.authMode` flag) -----------------
    single { AppConfig.authMode }
    single<SessionStore> { SharedPreferencesSessionStore(androidContext()) }
    single<LocalCredentialsStore> { SharedPreferencesLocalCredentialsStore(androidContext()) }

    single<AuthProvider> {
        when (AppConfig.authMode) {
            // On-device (offline) auth.
            AuthMode.ON_DEVICE -> LocalAuthProvider(get())
            // Remote provider — swap StubAuthProvider for your adapter.
            AuthMode.PROVIDER -> StubAuthProvider()
            // Not used in OPEN mode; harmless fallback.
            AuthMode.OPEN -> StubAuthProvider()
        }
    }
    // --------------------------------------------------------------------------

    single { DeepLinkController(get(), get()) }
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
    homeModule,
    settingsModule,
)
