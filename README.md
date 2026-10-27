# Nudgey

A reusable **Kotlin Multiplatform** codebase demonstrating **modular Clean Architecture + MVVM**
with **Compose Multiplatform**, built on the latest Android/Kotlin tooling.

Targets: **Android** + **iOS** (`iosArm64`, `iosSimulatorArm64`). Shared UI and business logic live
in `commonMain`; only the platform entry points are platform-specific.

> **No `expect`/`actual`.** Every platform-specific capability is expressed as a **common `interface`**
> with **per-platform implementations** that are wired through **DI (Koin)**. See
> [Platform services](#platform-services-interface--di).

> **Documentation:** start at [docs/README.md](docs/README.md). The product and design pack is in
> [docs/Nudgey_Documentation_Pack/](docs/Nudgey_Documentation_Pack/).

---

## Try it: in-app showcase

Build and run the app to explore every configurable feature without reading the docs:

- **Settings → Appearance** — switch **System / Light / Dark** (persisted).
- **Settings → Language** — **English / हिन्दी / Español** (persisted, instant, no nav reset).
- **Settings → Notifications** — post a localized test notification (tap routes via gated deep link).
- **Settings → Deep links** — simulate `nudgey://home` through `DeepLinkResolver`.
- **Settings → About** — see the active auth mode, telemetry mode, and API base URL.
- **Settings → Debug** — feature-flag switches, analytics/crash test, sign-out.
- **First launch** — swipe or tap the sides of the three value-proposition pages, then continue to Home.
- **Home** — Nudgey home with hero focus card, focus-time/streak stats, and activity shortcuts.
  Start Focus opens the focus timer; activity actions still show a “coming soon” message.

The Settings demos are documented in [`.kiro/specs/showcase/`](.kiro/specs/showcase/).

---

## Tech Stack

| Concern | Technology | Version |
|---|---|---|
| Build | Gradle + AGP (built-in Kotlin) | Gradle 9.6 / AGP 9.6.0-alpha01 |
| Language | Kotlin Multiplatform | 2.4.21 |
| UI | Compose Multiplatform (Material 3) | 1.12.2 |
| DI | Koin | 4.2.2 |
| Async | Kotlin Coroutines / Flow | 1.11.0 |
| Networking | Ktor Client (OkHttp / Darwin) | 3.6.0 |
| Serialization | kotlinx.serialization | 1.12.0 |
| Local DB | SQLDelight | 2.4.1 |
| Navigation | Jetpack Navigation (multiplatform) | 2.10.0 |
| Lifecycle/ViewModel | JetBrains AndroidX Lifecycle | 2.11.0 |
| Notifications | AndroidX Core (`NotificationCompat`) | via `androidx.core:core-ktx` |

---

## Architecture

Clean Architecture layered top-down. Dependencies point **inward** (toward the domain). The domain
layer knows nothing about Android, iOS, network, or database.

```
┌───────────────────────────────────────────────────────────────┐
│                             :app                              │
│   Android shell · Koin graph · NavHost · Theme · DeepLinkCtrl │
└──────────┬───────────────────────────────────────┬────────────┘
           │                                       │
   ┌───────▼────────┐                     ┌─────────▼─────────┐
   │  :feature:home │                     │ :feature:settings │   presentation (MVVM)
   │ Screen+VM+DI   │                     │ Screen+VM+DI      │
   └───────┬────────┘                     └─────────┬─────────┘
           │                                       │
   ┌───────▼─────────┐   ┌──────────────┐   ┌──────▼────────────┐   UI foundations
   │:core:designsys. │   │:core:navig.  │   │:core:notification │
   │ theme+components│   │routes+deeplink│  │ NotifService (if) │
   └─────────────────┘   └──────────────┘   └───────────────────┘
           │
   ┌───────▼─────────┐                                      domain / data
   │    :core:data   │  repository implementations
   └───┬─────────┬───┘
       │         │
┌──────▼─────┐ ┌─▼─────────────┐                              infrastructure
│:core:net   │ │:core:database │
└────┬───────┘ └──────┬────────┘
     └───────┬────────┘
     ┌───────▼───────┐
     │ :core:domain  │  entities · repository contracts · use cases
     └───────┬───────┘
     ┌───────▼───────┐
     │ :core:common  │  ApiState · AppError · AppDispatchers · TokenProvider
     └───────────────┘
```

### Module dependency rules

```
:app              → every :core:* and :feature:*
:feature:auth     → :core:auth, :core:common, :core:designsystem, :core:localization
:feature:home     → :core:common, :core:domain, :core:designsystem, :core:navigation, :core:notification, :core:analytics, :core:localization
:feature:settings → :core:common, :core:designsystem, :core:navigation, :core:notification, :core:auth, :core:analytics, :core:featureflags, :core:localization
:feature:focus    → :core:common, :core:domain, :core:designsystem, :core:localization, :core:analytics
:core:auth        → :core:common (provider-agnostic auth seam + repository + session store)
:core:analytics   → (analytics/crash contracts + NoOp)
:core:analytics-firebase → :core:analytics (Firebase SDKs; Android impls)
:core:featureflags → :core:common (typed flags + evaluator; provider/store via DI)
:core:localization → (Compose Resources + locale controller/provider)
:core:designsystem → :core:localization (Compose theme/components + strings)
:core:data        → :core:common, :core:domain, :core:network, :core:database
:core:network     → :core:common
:core:database    → (SQLDelight only)
:core:notification→ (AndroidX Core on androidMain)
:core:navigation  → (Navigation + Koin)
:core:domain      → :core:common
:core:common      → (leaf — no project dependencies)
:core:designsystem→ (Compose only)
```

Key rules enforced by the graph:
- `:core:domain` **never** depends on `:core:data`, network, or database.
- Features depend on **domain contracts**, never on repository implementations.
- `:core:common` is the shared leaf with zero project dependencies.

---

## Platform services (interface + DI)

No expect/actual. Each capability is a **common interface**; concrete classes live in each module's
`androidMain` / `iosMain`, and the platform app picks the implementation in the Koin graph.

| Interface (commonMain) | Android impl (`androidMain`) | iOS impl (`iosMain`) | Bound by |
|---|---|---|---|
| `AppDispatchers` | `AndroidAppDispatchers` | `IosAppDispatchers` | app `platformModule` |
| `HttpClientProvider` | `AndroidHttpClientProvider` (OkHttp) | `IosHttpClientProvider` (Darwin) | app `platformModule` |
| `DatabaseDriverFactory` | `AndroidDatabaseDriverFactory(Context)` | `IosDatabaseDriverFactory` | app `platformModule` |
| `NotificationService` | `AndroidNotificationService(Context)` | `IosNotificationService` | app `platformModule` |
| `FeatureFlagLocalStore` | `SharedPreferencesFeatureFlagStore(Context)` | `UserDefaultsFeatureFlagStore` | app `platformModule` |
| `LanguageStore` | `SharedPreferencesLanguageStore(Context)` | `UserDefaultsLanguageStore` | app `platformModule` |
| `ThemeStore` | `SharedPreferencesThemeStore(Context)` | `UserDefaultsThemeStore` | app `platformModule` |

Authentication uses the same idea with a **provider seam**: `:core:auth` owns the provider-agnostic
`AuthProvider`/`AuthRepository`, and the concrete provider (Firebase / Cognito / Supabase / custom
API / bundled stub) is selected in DI. The whole auth behavior is switchable with one flag —
`nudgey.authMode=open | on_device | provider` (`OPEN` = no login, `ON_DEVICE` = fully local
account). Full guide: [`docs/AUTH.md`](docs/AUTH.md).

Telemetry (analytics + crash reporting) is similarly abstracted (`AnalyticsService`, `CrashReporter`)
and toggled with `nudgey.telemetry=none | firebase`. The Firebase implementation is ready —
you only add `app/google-services.json`. See [`docs/TELEMETRY.md`](docs/TELEMETRY.md).

Networking is resilient by default: the Ktor client attaches the `TokenProvider`'s Bearer token,
refreshes once on `401` and **auto-logs-out** if refresh fails, and retries transient/server failures
with exponential backoff (`HttpRequestRetry`).

Every user-facing capability is gated by a typed runtime flag in `:core:featureflags` (`FeatureFlags`,
`Feature.*`). Flags support a remote provider seam, offline cache, deterministic rollout, allowlists,
prerequisites, and debug overrides. Home/Settings navigation, deep links, notifications and telemetry
are all gated. Guide: [`.kiro/steering/feature-flags.md`](.kiro/steering/feature-flags.md).

Example wiring — [`AppModules.kt`](app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt):

```kotlin
private val platformModule: Module = module {
    single<AppDispatchers> { AndroidAppDispatchers() }
    single<HttpClientProvider> { AndroidHttpClientProvider() }
    single<DatabaseDriverFactory> { AndroidDatabaseDriverFactory(androidContext()) }
    single<NotificationService> { AndroidNotificationService(androidContext()) }
    single { DeepLinkController(get()) }
}
```

Common modules stay platform-agnostic and only `get<Interface>()` from the graph, e.g. the network
module binds `single<HttpClient> { get<HttpClientProvider>().create(enableLogging, tokenProvider) }`.

---

## Project Structure

```
Nudgey/
├── settings.gradle.kts              # Module includes + includeBuild("build-logic")
├── build.gradle.kts                 # Root plugin declarations (apply false)
├── gradle/libs.versions.toml        # Centralized version catalog
├── gradle.properties
│
├── build-logic/                     # Gradle convention plugins (included build)
│   └── convention/
│       └── src/main/kotlin/nudgey.kmp.library.gradle.kts
│
├── .github/workflows/ci.yml         # CI: assemble + host tests
│
├── .kiro/
│   ├── steering/                    # always-on standards (UI, networking, persistence, DI, testing, …)
│   └── specs/                       # spec-driven workflow: _template + notes/feature-flags/localization/showcase
│
├── app/                             # Android application shell (com.android.application)
│   └── src/main/
│       ├── AndroidManifest.xml          # POST_NOTIFICATIONS perm + deep-link intent-filters
│       ├── kotlin/com/littlebridge/nudgey/
│       │   ├── NudgeyApplication.kt     # startKoin { ... }
│       │   ├── MainActivity.kt          # deep-link + notification-permission entry point
│       │   ├── NudgeyApp.kt             # Scaffold + floating nav + NavHost + deep-link effect
│       │   ├── deeplink/
│       │   │   └── DeepLinkController.kt   # Intent URI → gated resolver → Navigation
│       │   └── di/AppModules.kt         # Aggregates all Koin modules + platform bindings
│       └── res/                          # Manifest-level resources only
│
├── core/
│   ├── common/                      # KMP — shared primitives (leaf)
│   │   └── src/
│   │       ├── commonMain/…             # AppDispatchers (interface), ApiState, AppError, TokenProvider, AppEnvironment
│   │       ├── androidMain/…            # AndroidAppDispatchers
│   │       └── iosMain/…                # IosAppDispatchers
│   │
│   ├── domain/                      # KMP — pure domain layer
│   │   └── src/commonMain/…
│   │       ├── model/Post.kt
│   │       ├── repository/PostRepository.kt   # contract (Flow<ApiState<…>>)
│   │       └── usecase/ObservePostsUseCase.kt
│   │
│   ├── network/                     # KMP — Ktor HTTP client + DTOs
│   │   └── src/
│   │       ├── commonMain/…             # HttpClientProvider (iface), createHttpClient, PostApi, PostDto
│   │       ├── androidMain/…            # AndroidHttpClientProvider (OkHttp)
│   │       └── iosMain/…                # IosHttpClientProvider (Darwin)
│   │
│   ├── database/                    # KMP — SQLDelight
│   │   └── src/
│   │       ├── commonMain/sqldelight/…  # Post.sq (schema + queries)
│   │       ├── commonMain/…             # DatabaseDriverFactory (iface)
│   │       ├── androidMain/…            # AndroidDatabaseDriverFactory (AndroidSqliteDriver)
│   │       └── iosMain/…                # IosDatabaseDriverFactory (NativeSqliteDriver)
│   │
│   ├── data/                        # KMP — repository implementations
│   │   └── src/commonMain/…
│   │       ├── mapper/PostMappers.kt    # DTO/Entity → domain
│   │       ├── source/PostLocalDataSource.kt
│   │       ├── source/PostRemoteDataSource.kt
│   │       └── repository/PostRepositoryImpl.kt
│   │
│   ├── designsystem/                # KMP — Compose theme + shared components
│   │   └── src/
│   │       ├── commonMain/…             # ThemeController (System/Light/Dark) + AppTheme
│   │       ├── androidMain/…            # SharedPreferencesThemeStore
│   │       └── iosMain/…                # UserDefaultsThemeStore
│   │
│   ├── navigation/                  # KMP — routes + gated deep-link resolution
│   │   └── src/commonMain/…
│   │       ├── AppRoute.kt              # Sealed route hierarchy
│   │       ├── DeepLink.kt              # DeepLinkTarget / Resolution / Gate / Resolver
│   │       ├── DefaultDeepLinkResolver.kt
│   │       └── di/NavigationModule.kt   # binds DeepLinkResolver
│   │
│   └── notification/                # KMP — notification abstraction
│       └── src/
│           ├── commonMain/…             # NotificationService (interface)
│           ├── androidMain/…            # AndroidNotificationService (channels + tap deeplink)
│           └── iosMain/…                # IosNotificationService
│
│   └── auth/                        # KMP — provider-agnostic authentication
│       └── src/
│           ├── commonMain/…             # AuthProvider (seam), AuthRepository, AuthState, SessionStore
│           ├── androidMain/…            # SharedPreferencesSessionStore
│           └── iosMain/…                # UserDefaultsSessionStore
│
│   ├── analytics/                  # KMP — analytics + crash reporting contracts
│       └── src/commonMain/…             # AnalyticsService, CrashReporter, TelemetryMode, NoOp impls
│
│   ├── analytics-firebase/         # Android — Firebase Analytics + Crashlytics impls
│       └── src/main/kotlin/…            # FirebaseAnalyticsService, FirebaseCrashReporter
│
│   └── featureflags/               # KMP — typed runtime feature flags
│       └── src/
│           ├── commonMain/…             # Feature, FeatureFlags, evaluator, provider seam
│           ├── androidMain/…            # SharedPreferencesFeatureFlagStore
│           └── iosMain/…                # UserDefaultsFeatureFlagStore
│
│   └── localization/               # KMP — strings + runtime language
│       └── src/
│           ├── commonMain/composeResources/values*/strings.xml
│           ├── commonMain/…             # LocaleController, LocaleProvider, AppLanguage
│           ├── androidMain/…            # store + AndroidLocaleProvider
│           └── iosMain/…                # store + IosLocaleProvider
│
└── feature/
    ├── auth/                        # KMP — login / sign-up screen (pluggable provider)
    │   └── src/commonMain/…
    │       ├── LoginViewModel.kt
    │       ├── LoginScreen.kt
    │       └── di/AuthFeatureModule.kt
    │
    ├── home/                        # KMP — example data-backed feature
    │   └── src/commonMain/…
    │       ├── HomeViewModel.kt
    │       ├── HomeScreen.kt
    │       └── di/HomeModule.kt
    │
    └── settings/                    # KMP — demo hub: theme, language, notifications, deep links, flags
        └── src/commonMain/…
            ├── SettingsViewModel.kt     # theme/locale/notification/flags/about state
            ├── SettingsScreen.kt        # Appearance, Language, Notifications, deep link, About, Debug
            └── di/SettingsModule.kt
```

### Source-set layout (per KMP module)

```
src/
├── commonMain/   # Shared code for Android + iOS (most code lives here)
├── androidMain/  # Android implementations (bound via DI)
├── iosMain/      # iOS implementations (bound via DI)
└── commonTest/   # Multiplatform unit tests
```

---

## How a request flows (`Home`)

```
HomeScreen ──collect ──► HomeViewModel.uiState
                              │ calls
                              ▼
                     ObservePostsUseCase
                              │
                              ▼
                     PostRepository (contract in :core:domain)
                              │ implemented by
                              ▼
                     PostRepositoryImpl (:core:data)
                       │                    │
                       ▼                    ▼
              PostRemoteDataSource   PostLocalDataSource
                 (Ktor / PostApi)      (SQLDelight)
```

The ViewModel triggers `refresh()` (network → persists to SQLDelight), then observes the reactive
local query. UI states are derived from a single `StateFlow`.

---

## Deep links (gated navigator)

Deep links are resolved and **gated before navigation** — the app never blindly routes an arbitrary
URI. The pure-common resolver lives in `:core:navigation`; the Android intent plumbing lives in `:app`.

```
Intent / notification tap
   │  uri (e.g. nudgey://settings)
   ▼
DeepLinkController.handle(uri)        (:app)
   ▼
DeepLinkResolver.resolve(uri)         (:core:navigation, pure common)
   ├─ Unknown  → ignored (scheme/host not whitelisted)
   ├─ Blocked  → ignored (DeepLinkGate denied: auth / onboarding / flags)
   └─ Allowed(DeepLinkTarget) → pending
   ▼
NudgeyApp LaunchedEffect → navController.navigate(target.route)
```

- **Whitelist:** [DefaultDeepLinkResolver.kt](core/navigation/src/commonMain/kotlin/com/littlebridge/nudgey/core/navigation/DefaultDeepLinkResolver.kt)
  maps only `nudgey://home` and `nudgey://settings`.
- **Gating:** implement [`DeepLinkGate`](core/navigation/src/commonMain/kotlin/com/littlebridge/nudgey/core/navigation/DeepLink.kt)
  to deny targets (e.g. require login). Default is `AllowAll`; swap it by binding a custom
  `DeepLinkResolver` in `navigationModule`.
- **Manifest:** the `VIEW`/`BROWSABLE` intent-filter and `launchMode="singleTop"` are declared in
  [AndroidManifest.xml](app/src/main/AndroidManifest.xml).
- **Incoming URIs:** `MainActivity` forwards `intent.data` on `onCreate` **and** `onNewIntent`.

Test it:
```bash
adb shell am start -a android.intent.action.VIEW -d "nudgey://settings"
adb shell am start -a android.intent.action.VIEW -d "nudgey://unknown"   # ignored (not whitelisted)
```

---

## Notifications

Defined as an interface + platform implementations (no expect/actual).

- **Interface** — [`NotificationService`](core/notification/src/commonMain/kotlin/com/littlebridge/nudgey/core/notification/NotificationService.kt):
  `ensureChannel()`, `notify(id, title, body, deepLink)`, `areNotificationsEnabled()`.
- **Android impl** — [`AndroidNotificationService`](core/notification/src/androidMain/kotlin/com/littlebridge/nudgey/core/notification/AndroidNotificationService.kt):
  creates a channel, respects the permission/enabled state, posts via `NotificationCompat`, and sets a
  `PendingIntent` that deep-links on tap (routed through the gated navigator above).
- **iOS impl** — `IosNotificationService` (stub; the UNUserNotificationCenter bridge belongs in the iOS shell).
- **Permission** — `POST_NOTIFICATIONS` is declared in the manifest and requested at runtime by
  [MainActivity.kt](app/src/main/kotlin/com/littlebridge/nudgey/MainActivity.kt) on Android 13+.
- **Trigger** — Settings → **Send test notification** calls the service; tapping it opens
  `nudgey://settings` via the gated deep-link flow.

```
Settings button → SettingsViewModel.sendTestNotification()
   → NotificationService.notify(..., deepLink = "nudgey://settings")
   → AndroidNotificationService posts notification (PendingIntent carries the URI)
   → user taps → MainActivity(intent) → DeepLinkController → resolver → navigate
```

---

## Plug-and-play feature modules

Each feature is fully self-contained: **UI + ViewModel + its own Koin module**. To add one:

1. Create `feature:<name>/` with a KMP `build.gradle.kts` (copy `feature:settings` as a template).
2. Add the include in `settings.gradle.kts`: `include(":feature:name")`.
3. Expose a Koin module: `val nameModule: Module = module { viewModelOf(::NameViewModel) }`.
4. Register it in [`app/.../di/AppModules.kt`](app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt).
5. Add the route in [`core:navigation/AppRoute.kt`](core/navigation/src/commonMain/kotlin/com/littlebridge/nudgey/core/navigation/AppRoute.kt),
   a `composable(...)` entry in [`NudgeyApp.kt`](app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt), and
   (optional) a mapping in `DefaultDeepLinkResolver`.
6. Add the dependency to `app/build.gradle.kts`.

To **remove** a feature, reverse those steps — nothing else references it.

---

## Conventions

- **Infra standards live in [`.kiro/steering/`](.kiro/steering/)**: read `ui.md` before building UI,
  `networking.md`/`persistence.md` before data, `di-and-platform.md` for wiring, `testing.md` for tests.
- **Features start as a spec**: copy [`.kiro/specs/_template/`](.kiro/specs/_template/) (see the
  [notes example](.kiro/specs/notes-feature/)).
- **Gate every capability with a typed flag**: add it to `Feature` in `:core:featureflags` and gate the
  nav/route/use case/telemetry (see [`.kiro/steering/feature-flags.md`](.kiro/steering/feature-flags.md)).
- **No hardcoded user-facing strings**: use `stringResource(Res.string.key)` from
  `:core:localization`, add the key to **every** `values-*` catalog, and keep CI key-parity green
  (see [`.kiro/steering/localization.md`](.kiro/steering/localization.md)).
- **No `expect`/`actual`.** Platform capabilities are `interface` + implementation, chosen in DI.
- **Unified state**: a single `ApiState<T>` (`Idle` / `Loading` / `Success` / `Error`) flows from the
  data layer through the domain to the UI; errors are typed (`AppError`) and never thrown across layers.
- **UI state**: each screen exposes one `StateFlow` (`ApiState<…>` or a feature state) collected with
  `collectAsStateWithLifecycle`.
- **Dispatcher injection**: use `AppDispatchers` instead of `Dispatchers.IO` so common code stays
  platform-agnostic and testable.
- **Mappers**: DTO/Entity → domain conversion lives in `:core:data`.
- **Resilience**: tokens are injected via `TokenProvider`; Ktor refreshes on `401`, auto-logs-out on
  refresh failure, and retries transient failures.
- **Environment**: API base URL comes from `BuildConfig.API_BASE_URL` (per build type /
  `-Pnudgey.apiBaseUrl=...`) → `NetworkConfig`; it is never hardcoded in shared modules.
- **Build conventions**: KMP modules apply `id("nudgey.kmp.library")` (from `build-logic`);
  they only declare `namespace` + dependencies.
- **Gated navigation**: all external entry points (intents, notification taps) go through
  `DeepLinkResolver` before `NavController.navigate`.

---

## Build & Run

```bash
# Android debug APK
./gradlew :app:assembleDebug

# Unit tests
./gradlew :app:testDebugUnitTest
./gradlew :core:auth:testAndroidHostTest :core:data:testAndroidHostTest \
          :core:navigation:testAndroidHostTest :core:featureflags:testAndroidHostTest \
          :core:localization:testAndroidHostTest :core:designsystem:testAndroidHostTest \
          :feature:focus:testAndroidHostTest

# Compile shared + iOS implementations (klib; full app requires Xcode)
./gradlew :core:localization:compileKotlinIosSimulatorArm64
```

> **iOS note:** Targets are `iosArm64` + `iosSimulatorArm64`. Building the runnable iOS app/framework
> requires Xcode and an `iosApp` entry point (not included here). The iOS `*impl` classes already
> compile as klibs; bind them in the iOS shell's Koin graph.

### Troubleshooting: missing Compose resources

Compose Multiplatform resources are packaged as **Android assets**. For modules using
`com.android.kotlin.multiplatform.library`, resource/asset processing is **off by default**, so the
convention plugin sets `androidResources.enable = true`. Without it the app compiles but crashes at
runtime with:

```
MissingResourceException: Missing resource with path: …/values/strings.commonMain.cvr
```

If you add a new KMP module outside the convention plugin, set `androidResources.enable = true` in
its `android { }` block.

### Known non-blocking warnings
- iOS metadata compilation may print KLIB duplicate-symbol warnings for JetBrains/AndroidX
  lifecycle, savedstate, collection, and navigation artifacts. Android assembly and host tests
  remain green; resolve by aligning those multiplatform dependency versions when upgrading.

---

## Package Namespace

| Module | Package |
|---|---|
| `:app` | `com.littlebridge.nudgey` (+ `.di`, `.deeplink`) |
| `:core:common` | `…core.common` |
| `:core:domain` | `…core.domain` |
| `:core:network` | `…core.network` |
| `:core:database` | `…core.database` |
| `:core:data` | `…core.data` |
| `:core:designsystem` | `…core.designsystem` |
| `:core:navigation` | `…core.navigation` |
| `:core:notification` | `…core.notification` |
| `:core:auth` | `…core.auth` |
| `:core:analytics` | `…core.analytics` |
| `:core:analytics-firebase` | `…core.analytics.firebase` |
| `:core:featureflags` | `…core.featureflags` |
| `:core:localization` | `…core.localization` |
| `:feature:auth` | `…feature.auth` |
| `:feature:home` | `…feature.home` |
| `:feature:settings` | `…feature.settings` |
