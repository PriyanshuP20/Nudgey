# Start Here — Build Your New App On This Codebase

Updated 21 November 2026.

This document is for teams/developers who want to **start a brand-new Android + iOS app** from
`Nudgey`. It highlights what you get out of the box, why the architecture is shaped this way,
and a step-by-step path to make it *yours*.

> Deep-dive on module layout and internal flows lives in [`../README.md`](../README.md).
> Product, design, testing, and release documentation lives in
> [`Nudgey_Documentation_Pack/`](Nudgey_Documentation_Pack/README.md).
> This file is the **adoption pitch + checklist**.

---

## What this gives you

A production-shaped, **Kotlin Multiplatform** starter: one shared codebase for Android and iOS,
modular by design, with Clean Architecture + MVVM already wired.

| Capability | Status | Where |
|---|---|---|
| Android + iOS shared modules (KMP) | ✅ Ready | `core/*`, `feature/*` |
| Shared UI with Compose Multiplatform (Material 3) | ✅ Ready | `:core:designsystem` |
| Clean Architecture layers (domain / data / infrastructure) | ✅ Ready | `:core:domain`, `:core:data`, `:core:network`, `:core:database` |
| MVVM with unidirectional `StateFlow` | ✅ Ready | `:feature:*` |
| DI with Koin + per-module modules | ✅ Ready | `*/di/*Module.kt` |
| Networking (Ktor: OkHttp / Darwin) | ✅ Ready | `:core:network` |
| Local persistence (SQLDelight, reactive Flow) | ✅ Ready | `:core:database`, `:core:data` |
| Typed results & error model | ✅ Ready | `:core:common` (`ApiState`, `AppError`) |
| Interface + DI platform services (no expect/actual) | ✅ Ready | see [Platform services](#platform-services-no-expectactual) |
| Navigation (tabs, state preservation) | ✅ Ready | `:core:navigation`, `app/NudgeyApp.kt` |
| **Gated deep links** (whitelist + gate) | ✅ Ready | `:core:navigation`, `app/deeplink` |
| **Notifications** (channel, permission, tap→deep link) | ✅ Ready | `:core:notification` |
| Version catalog / centralized deps | ✅ Ready | `gradle/libs.versions.toml` |
| **Authentication** (modes: `open` / `on_device` / `provider`) | ✅ Ready | `:core:auth`, `:feature:auth` ([docs/AUTH.md](AUTH.md)) |
| **Feature flags** (runtime, typed values, rollout, overrides, kill-switch) | ✅ Ready | `:core:featureflags` ([steering](../.kiro/steering/feature-flags.md)) |
| **Localization + in-app language picker** (English/हिन्दी/Español, persisted, instant switch) | ✅ Ready | `:core:localization` ([steering](../.kiro/steering/localization.md)) |
| **Theme picker** (System / Forest / Ocean / Ocean Light / Simple Light / Charcoal / Plain Dark, Forest default, persisted) | ✅ Ready | `:core:designsystem` ([docs/THEMING.md](THEMING.md)) |
| **Nudgey Home + value propositions** | ✅ Ready | `:feature:home`, `NudgeyApp` |
| **Focus timer + breaks + completion** | ✅ Ready | `:feature:focus`, Android foreground reminder + Do Not Disturb integration |
| **Activities, Missions, Progress, Profile** | ✅ Ready | `:feature:activities`, `:feature:missions`, `:feature:progress`, `:feature:settings` |
| **Remote content + feature flags** | ✅ Ready | `:core:network`, `:core:data`, `:core:featureflags`; live `/v1/content/*` + `/v1/content/config` |
| **Backend + optional sync** | ✅ Ready | `backend/`, `:core:data` `SyncCoordinator`, WorkManager |
| **Analytics + Crashlytics** (Firebase behind a flag; current build uses Firebase) | ✅ Ready | `:core:analytics`, `:core:analytics-firebase` ([docs/TELEMETRY.md](TELEMETRY.md)) |
| **Signed release + Play launch** (upload key outside repo, `1.0.0` code 3 live, tag `v1.0.0`) | ✅ Ready | `gradle.properties`, `NUDGEY_RELEASE_*` env vars |
| iOS Xcode app shell (runnable iOS app) | ⚠️ Shared code only | add your `iosApp` target |
| Screenshot tests / Compose UI tests | ⚠️ Add-on | recommended next steps |

---

## Why it is built this way

- **Modular = scalable.** Each `core:*` has one job; each `feature:*` is a self-contained slice.
  Teams can own features independently, and build times stay reasonable.
- **Dependency direction is enforced.** Domain knows nothing about network/DB/platform; features
  depend on *contracts*, not implementations. You can replace infra without touching features.
- **Replaceable edges.** Network engine, database driver, notifications, dispatchers are
  **interfaces** selected in DI. Swap OkHttp→another engine, SQLDelight→Room KMP, etc., in one file.
- **Multiplatform without `expect`/`actual`.** Every platform-specific capability is an
  **interface + implementation bound via DI** — explicit, testable, and easy to reason about.
- **Single source of truth UI.** Screens expose one `StateFlow`; the UI only renders. Easy to test,
  easy to reason about.
- **Safe entry points.** All external navigation (intents, notification taps) is **gated and
  validated** before routing.
- **Plug-and-play features.** A feature is added/removed with a handful of mechanical edits — no
  leftover references.

---

## 5-minute tour

```
app/                 # Android shell: Koin graph, NavHost, deep-link + permission entry points
build-logic/         # Gradle convention plugin (nudgey.kmp.library)
core/                # shared building blocks
  common/            #   ApiState, AppError, TokenProvider, AppDispatchers, configs
  domain/            #   entities, repository contracts, use cases
  network/           #   Ktor client (auth + retry) + DTOs
  database/          #   SQLDelight schema + DatabaseDriverFactory
  data/              #   repository implementations, mappers, data sources
  designsystem/      #   Material 3 theme + theme controller + shared UI components
  navigation/        #   routes + gated deep-link resolver
  notification/      #   NotificationService (interface) + impls
  auth/              #   AuthProvider seam + AuthRepository (TokenProvider)
  analytics/         #   AnalyticsService + CrashReporter (NoOp/Firebase)
  featureflags/      #   typed runtime flags + evaluator/overrides
  localization/      #   Compose Resources catalogs + runtime locale controller
feature/             # app-specific screens (auth, home, settings as examples)
gradle/libs.versions.toml   # single place to bump dependencies
```

Request path (example):

```
Screen ─► ViewModel (StateFlow) ─► UseCase ─► Repository(contract)
                                               └─► RemoteDataSource (Ktor)
                                               └─► LocalDataSource  (SQLDelight, reactive)
```

**Try the app:** complete the first-run value-proposition carousel, then explore Home, Focus,
Activities, Missions, Progress, the profile, notifications, and the Settings demos (Appearance,
Language, Notifications, Deep links, About, Debug). The core loop is implemented; see
[STATUS.md](STATUS.md) for current gaps such as onboarding goal selection and iOS.

---

## Make it yours — adoption checklist

### 1. Rebrand (≈10 min)

1. **Application ID + namespace**
   - `app/build.gradle.kts` → `namespace` / `applicationId`.
   - Rename Kotlin packages from `com.littlebridge.nudgey` to yours
     (IDE: *Refactor → Rename* on the package).
2. **App name** — `app/src/main/res/values/strings.xml` → `app_name`.
3. **Theme/branding** — `core/designsystem/.../theme/Color.kt` and `Theme.kt`.
4. **Auth mode** — `gradle.properties` → `nudgey.authMode=open|on_device|provider`.
5. **Telemetry** — `gradle.properties` → `nudgey.telemetry=none|firebase` (drop `app/google-services.json` for Firebase).
6. **Root project name** — `settings.gradle.kts` → `rootProject.name`.

### 2. Point networking at your backend

- `core/network/.../api/PostApi.kt` → base URL + endpoints.
- Replace `PostDto` with your DTOs; add mappers in `core/data/.../mapper/`.

### 3. Replace the sample domain with yours

- `core/domain/.../model`, `repository`, `usecase` → your entities/contracts.
- `core/data` → your repository implementations + data sources.
- Delete/replace the sample `feature:home` and `feature:settings`.

### 4. Adjust the database

- Edit `core/database/src/commonMain/sqldelight/.../Post.sq` (or add new `.sq` files).
- Add **migrations** (`*.sqm`) before changing released schemas.

### 4b. Follow the steering + specs

- Read [`../.kiro/steering/`](../.kiro/steering/) before writing code: `ui.md` (design system, theme),
  `networking.md` (API/`ApiState`), `persistence.md` (SQLDelight), `di-and-platform.md`,
  `navigation.md`, `localization.md` (strings/language), `testing.md`.
- Start each feature from [`../.kiro/specs/_template/`](../.kiro/specs/_template/) and use the
  [notes example](../.kiro/specs/notes-feature/) as a reference.

### 5. Define your navigation + deep links

- `core/navigation/.../AppRoute.kt` → your destinations.
- `core/navigation/.../DefaultDeepLinkResolver.kt` → your deep-link hosts.
- `app/NudgeyApp.kt` → your `composable(...)` entries and bottom bar.

### 6. Run it

```bash
./gradlew :app:assembleDebug      # Android
./gradlew :app:installDebug
```

---

## Add your first feature (plug-and-play)

1. **Create the module** — copy `feature/settings` → `feature/orders`.
   Update `namespace` in its `build.gradle.kts`.
2. **Include it** — `settings.gradle.kts`: `include(":feature:orders")`.
3. **Add its Koin module** — `feature/orders/.../di/OrdersModule.kt`:
   ```kotlin
   val ordersModule: Module = module {
       factoryOf(::ObserveOrdersUseCase)
       viewModelOf(::OrdersViewModel)
   }
   ```
4. **Register it** — add `ordersModule` to `app/.../di/AppModules.kt`.
5. **Expose the route** — add to `AppRoute`, plus a `composable(...)` in `NudgeyApp.kt`
   (and optionally a mapping in `DefaultDeepLinkResolver`).
6. **Add the dependency** — `implementation(project(":feature:orders"))` in `app/build.gradle.kts`.

Keep the feature’s screen a plain composable and its ViewModel constructor-injected — that’s the
whole pattern.

---

## Platform services (no expect/actual)

Need a new platform capability (camera, files, clipboard, biometrics…)? Do **not** use
`expect`/`actual`. Follow the established pattern:

1. Define an **interface** in a `commonMain` source set.
2. Provide an **implementation** in `androidMain` and `iosMain`.
3. Bind the interface to the platform implementation in the app’s DI graph.

| Interface | Android | iOS |
|---|---|---|
| `AppDispatchers` | `AndroidAppDispatchers` | `IosAppDispatchers` |
| `HttpClientProvider` | OkHttp | Darwin |
| `DatabaseDriverFactory` | `AndroidSqliteDriver` | `NativeSqliteDriver` |
| `NotificationService` | `AndroidNotificationService` | `IosNotificationService` (stub) |
| `LanguageStore` | `SharedPreferencesLanguageStore` | `UserDefaultsLanguageStore` |
| `ThemeStore` | `SharedPreferencesThemeStore` | `UserDefaultsThemeStore` |

```kotlin
// commonMain
interface BiometricsService { suspend fun authenticate(): Boolean }

// app/.../di/AppModules.kt (Android)
single<BiometricsService> { AndroidBiometricsService(androidContext()) }
```

Shared code depends on `BiometricsService` only — never on the platform class.

---

## Deep links & notifications (already gated)

**Deep links** — external URIs are validated before navigation:

```
Intent / notification tap → DeepLinkController → DeepLinkResolver (whitelist + gate)
   ├─ Unknown/Blocked → ignored
   └─ Allowed → navController.navigate(route)
```

- Add a host mapping in `DefaultDeepLinkResolver`.
- Enforce login/onboarding by plugging a `DeepLinkGate` (or a custom `DeepLinkResolver`) in
  `navigationModule` — no other code changes.

**Notifications** — `NotificationService.notify(id, title, body, deepLink)` posts a permission-aware
notification; tapping it re-enters the app and routes the `deepLink` through the same gated flow.
`POST_NOTIFICATIONS` is declared and requested at runtime on Android 13+.

Test:
```bash
adb shell am start -a android.intent.action.VIEW -d "nudgey://settings"
```

---

## What to keep vs. replace

| Keep (architecture) | Replace (your product) |
|---|---|
| Module boundaries & dependency rules | Domain models, use cases, repository contracts |
| Interface + DI pattern for platform services | Concrete API endpoints / DTOs / DB schema |
| MVVM `StateFlow` screens | Screens/composables |
| `ApiState`/`AppError` error model | Error mapping to your backend |
| Gated deep-link pipeline | Route table + gate policy |
| Notification abstraction | Copy/targets/channel names |
| Version catalog & gradle setup | Versions as needed |

---

## Recommended next steps (not included)

- **iOS app shell**: add an `iosApp` (Xcode) target that binds the iOS impls in Koin and implements
  the `UNUserNotificationCenter` bridge.
- **Firebase Auth console**: verify Email/Password and Anonymous providers; set
  `nudgey.authMode=provider` for the Firebase adapter. See [AUTH.md](AUTH.md).
- **Post-launch hardening**: staging environment, CI release gate, backup/restore rehearsal,
  observability/alerting, and FCM delivery validation.
- **Testing harness**: expand Compose UI/screenshot, migration, and sync tests.
- **CI**: restore the workflow as a release gate with Gradle cache, backend tests, and lint.
- **Server push**: configure `FIREBASE_SERVICE_ACCOUNT_JSON` on Render or scope notifications to
  local-only.
- **Product decisions**: onboarding goal/Today and whether activities feed focus metrics.

---

## Conventions cheat-sheet

- Keep dependencies pointing **inward**; domain never imports infra.
- Validate/convert at boundaries: DTO/Entity → domain **mappers live in `:core:data`**.
- Never throw across layers: return `ApiState<T>` with a typed `AppError`.
- One `StateFlow<XxxUiState>` per screen, collected with `collectAsStateWithLifecycle`.
- Use `AppDispatchers`, not `Dispatchers.IO`, in common code.
- All external navigation goes through the gated `DeepLinkResolver`.
- Feature = self-contained module with its own Koin module.

---

*Toolchain: Gradle 9.6 · AGP 9.6 · Kotlin 2.4.21 · Compose Multiplatform 1.12.2 · Koin 4.2 ·
Ktor 3.6 · SQLDelight 2.4 · Navigation 2.10. See [`../README.md`](../README.md) for the full
structure and build commands.*
