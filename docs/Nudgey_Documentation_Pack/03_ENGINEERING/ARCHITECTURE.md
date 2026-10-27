# Architecture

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
| `:feature:home` | Nudgey Home UI (hero, stats, activities) and legacy sample view model |
| `:feature:settings` | Settings UI and view model |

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
- Only top-level gated destinations are exposed: Home and Settings today.
- Incoming URIs are parsed by `DeepLinkResolver`; unknown or disabled routes are rejected.
- Custom scheme: `nudgey://home`, `nudgey://settings`.
- For sensitive future routes, prefer verified HTTPS App Links.

## 7. Feature flags

- Typed flags live in `Feature`.
- Defaults are safe when offline or when a provider fails.
- Supports offline cache, deterministic rollout, allowlists, prerequisites, and debug overrides.
- Home, Settings, notifications, deep links, and telemetry are gated today.

## 8. Authentication

Three modes are selected by `nudgey.authMode`:

- `open` — no login.
- `on_device` — local account, offline.
- `provider` — remote provider implementation.

`:core:auth` owns the provider-agnostic contracts. Concrete providers are selected in DI. Sessions
are persisted through `SessionStore`; backup and data-extraction rules exclude auth preferences.

## 9. Telemetry

- Contracts live in `:core:analytics`; NoOp implementations are the default.
- Firebase implementations are isolated in `:core:analytics-firebase`.
- Enable with `nudgey.telemetry=firebase` and a local `app/google-services.json`.
- Analytics identifiers are opaque; never send email addresses or product-sensitive data.
- Telemetry is gated by the `TELEMETRY` feature flag.

## 10. Localization and theme

- All user-visible strings come from `:core:localization` Compose resources.
- The CI check fails on missing language keys and hardcoded UI text.
- Supported languages: English, Hindi, Spanish.
- The theme is defined in `:core:designsystem` with bundled Manrope and Inter fonts.
- Default appearance is light; System and Dark are selectable and persisted.

## 11. Build and test

- One convention plugin: `nudgey.kmp.library`.
- Version catalog: `gradle/libs.versions.toml`.
- Android host tests cover auth, data, navigation, feature flags, localization, and theme.
- CI assembles the debug app, runs host tests, checks localization parity, and checks for hardcoded UI
  text.

See [TEST_PLAN.md](TEST_PLAN.md) for commands and coverage.

## 12. Known limitations

- No runnable iOS app shell.
- No product loop: onboarding, timer, missions, progress, export/delete are not implemented.
- No release signing or Play Store configuration.
- Home focus/streak values and action buttons are placeholders until the session domain is implemented.
- Legacy exact-icon PNGs are not adaptive icons.
