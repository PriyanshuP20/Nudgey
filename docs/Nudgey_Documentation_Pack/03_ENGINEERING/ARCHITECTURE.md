# Architecture

Version 3.0 | Updated 17 November 2026

## 1. Overview

Nudgey is a Kotlin Multiplatform application with shared business logic and Compose UI. Android is
the current runnable target. iOS targets (`iosArm64`, `iosSimulatorArm64`) compile shared code, but a
runnable `iosApp` shell is not included.

The architecture is Clean Architecture with MVVM and unidirectional state:

```
Compose screen -> ViewModel -> use case/repository contract -> data source
```

Dependencies point inward toward `:core:domain` and `:core:common`. Domain has no Android, network, or
database dependency.

## 2. Modules

| Module | Responsibility |
|---|---|
| `:app` | Android entry point, Koin graph, nav host, deep links, theme application |
| `:core:common` | `ApiState`, `AppError`, dispatchers, token provider, environment |
| `:core:domain` | Domain models, repository contracts, use cases |
| `:core:network` | Ktor client, DTOs, API adapters, auth and retry |
| `:core:database` | SQLDelight database and driver factory |
| `:core:data` | Repository implementations, mappers, data sources |
| `:core:designsystem` | Theme, typography, shapes, shared state views |
| `:core:navigation` | Routes and gated deep-link resolver |
| `:core:notification` | Notification service contract and platform implementations |
| `:core:auth` | Auth provider seam, session store, repository |
| `:core:analytics` | Analytics and crash reporter contracts plus NoOp |
| `:core:analytics-firebase` | Optional Firebase implementations |
| `:core:featureflags` | Typed flags, evaluation, overrides, provider seam |
| `:core:localization` | Compose resource catalogs and locale controller |
| `:feature:auth` | Login UI and view model |
| `:feature:home` | Nudgey Home UI, hero, stats, activity discovery |
| `:feature:focus` | Focus timer, breaks, completion, settings |
| `:feature:activities` | Activity discovery, detail, session, completion |
| `:feature:missions` | Missions, XP, rewards, detail |
| `:feature:progress` | Progress tabs, charts, streak, goals |
| `:feature:notifications` | In-app notification center |
| `:feature:settings` | Settings, profile, focus preferences |
| `backend/` | Standalone Ktor API (not part of the app Gradle build) |

Feature modules are plug-and-play: remove the `include(...)`, the app dependency, and the DI module
to drop a feature.

## 3. Stack

| Concern | Technology |
|---|---|
| Build | Gradle 9.6, AGP 9.6.0-alpha01, included `build-logic` |
| Language | Kotlin 2.4.21 |
| UI | Compose Multiplatform 1.12.2, Material 3 |
| DI | Koin 4.2.2 |
| Async | Kotlin Coroutines/Flow 1.11.0 |
| Networking | Ktor 3.6.0 (OkHttp on Android, Darwin on iOS) |
| Serialization | kotlinx.serialization 1.12.0 |
| Persistence | SQLDelight 2.4.1, SharedPreferences/UserDefaults for simple preferences |
| Navigation | Jetpack Navigation Multiplatform 2.10.0 |
| Lifecycle | JetBrains AndroidX Lifecycle 2.11.0 |
| Telemetry | Firebase BOM 35.1.0, optional |

## 4. Platform services

There is no `expect`/`actual` for platform capabilities. Each capability is a common interface with
platform implementations bound in the Koin graph.

| Interface | Android | iOS |
|---|---|---|
| `AppDispatchers` | `AndroidAppDispatchers` | `IosAppDispatchers` |
| `HttpClientProvider` | OkHttp provider | Darwin provider |
| `DatabaseDriverFactory` | Android driver | Native driver |
| `NotificationService` | Android notification service | iOS notification service |
| `FeatureFlagLocalStore` | SharedPreferences | UserDefaults |
| `LanguageStore` | SharedPreferences | UserDefaults |
| `ThemeStore` | SharedPreferences | UserDefaults |

## 5. State and error handling

- Screens expose immutable `StateFlow` UI state.
- Data and domain use `ApiState<T>`: `Idle`, `Loading`, `Success`, `Error`.
- `AppError` is an open interface so features can add domain errors.
- One-off effects must be consumed, not stored as sticky state.
- Repository idempotency is required for product operations such as session completion.

## 6. Navigation and deep links

- Routes are registered in `:core:navigation` (`AppRoute`).
- Top-level destinations are Home, Missions, Progress, and Settings; Focus and Notifications are full-screen routes.
- Incoming URIs are parsed by `DeepLinkResolver`; unknown or disabled routes are rejected.
- Custom scheme: `nudgey://home`, `nudgey://settings`, `nudgey://focus`.
- The allowlist is intentionally limited; HTTPS App Links are future work.

## 7. Feature flags

- Typed flags live in `Feature`.
- Defaults are safe when offline or when a provider fails.
- Supports offline cache, deterministic rollout, allowlists, prerequisites, and debug overrides.
- All user-facing capabilities are typed `Feature` flags. Rules come from the backend `/v1/content/config` provider with a local cache and safe defaults.

## 8. Authentication

Three modes are selected by `nudgey.authMode`:

- `open` — no login.
- `on_device` — local account, offline.
- `provider` — remote provider implementation (current build uses Firebase).

`:core:auth` owns the provider-agnostic contracts. Concrete providers are selected in DI. Sessions
are persisted through `SessionStore`; backup and data-extraction rules exclude auth preferences.

## 9. Telemetry

- Contracts live in `:core:analytics`; NoOp implementations are used when telemetry is disabled.
- Firebase implementations are isolated in `:core:analytics-firebase`; the current build uses
  `nudgey.telemetry=firebase` with `app/google-services.json`.
- Analytics identifiers are opaque; never send email addresses or product-sensitive data.
- Telemetry is gated by the `TELEMETRY` feature flag.

## 10. Localization and theme

- All user-visible strings come from `:core:localization` Compose resources.
- When CI is enabled, it checks missing language keys and hardcoded UI text.
- Supported languages: English, Hindi, Spanish.
- The theme is defined in `:core:designsystem` with bundled Manrope and Inter fonts.
- Shipped appearances: System, Forest, Ocean, White, and Dark. Forest is the default; System follows
  the OS (light → White, dark → Dark). Choice is persisted in `ThemeStore`.

## 11. Build and test

- One convention plugin: `nudgey.kmp.library`.
- Version catalog: `gradle/libs.versions.toml`.
- Android host tests currently cover auth, data, navigation, feature flags, localization, theme,
  focus, activities, and notifications (72 tests at the current baseline).
- The backend has a separate 5-test integration suite with embedded PostgreSQL; see
  [`../../api/CURRENT_API_STATUS.md`](../../api/CURRENT_API_STATUS.md).
- The CI workflow exists but is not currently the release gate; run the commands locally until it is
  restored.

See [TEST_PLAN.md](TEST_PLAN.md) for commands and coverage.

## 12. Known limitations

- No runnable iOS app shell; `IosNotificationService` is a no-op.
- Server-side FCM delivery requires a Firebase service account; the test route is dev-only.
- Onboarding goal selection/Today and Usage Access are not implemented.
- Activity completions are tracked separately from focus stats/missions/progress.
- Release signing uses the external upload key; `1.0.0` (`versionCode 3`) is live on Play and tagged
  `v1.0.0`. Staging, CI, backup/restore, and observability remain post-launch work.
- CI is not currently the release gate.
- The forest default icon uses the provided PNG artwork inset into an adaptive icon; the hand-drawn
  foreground was removed. The themed (monochrome) silhouette remains a derived vector.
