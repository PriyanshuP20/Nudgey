> **Completed spec (updated 2026-11-17).** The theme model below uses the original `ThemeMode`
> (`SYSTEM`/`LIGHT`/`DARK`) and is retained as history. The current app uses `ThemeChoice`/`ThemeId`
> with **System, Forest, Ocean, White, Dark** (Forest default). See `docs/THEMING.md` and
> `docs/STATUS.md`.

# Design — In-app showcase (configurable features)

> Steering: `ui.md`, `di-and-platform.md`, `localization.md`, `testing.md`, `feature-flags.md`.

## Context

The codebase already ships flags, auth modes, telemetry, deep links, notifications and localization,
but a new developer could not *see* them. The showcase makes each capability reachable from the app:

```
Settings ── Appearance (System / Light / Dark)
         ├─ Language (English / हिन्दी / Español)
         ├─ Notifications (Send test notification)
         ├─ Deep links (Simulate nudgey://home)
         ├─ About (auth mode, telemetry mode, API base URL)
         ├─ Debug (feature flags, analytics/crash test)
         └─ Sign out

Home ── Showcase card: pipeline text, cached count, Refresh / Notify / Log event / Open Settings
     └─ API → SQLDelight → list (error → localized message)
```

## Theme (`:core:designsystem`)

```kotlin
enum class ThemeMode { SYSTEM, LIGHT, DARK }

interface ThemeStore {
    fun read(): ThemeMode
    fun write(mode: ThemeMode)
}

interface ThemeController {
    val mode: StateFlow<ThemeMode>
    fun setMode(mode: ThemeMode)
}

class DefaultThemeController(private val store: ThemeStore) : ThemeController {
    private val _mode = MutableStateFlow(store.read())
    override val mode = _mode.asStateFlow()
    override fun setMode(mode: ThemeMode) {
        store.write(mode)
        _mode.value = mode
    }
}
```

- `SharedPreferencesThemeStore` (Android) / `UserDefaultsThemeStore` (iOS) — same interface + DI
  pattern as language/flags (no expect/actual).
- `themeModule` binds `ThemeStore` (app platform module) and `ThemeController`.
- `MainActivity` collects `ThemeController.mode`; `SYSTEM` → `isSystemInDarkTheme()`; passes
  `darkTheme` to `AppTheme`.
- `DefaultThemeControllerTest` covers persistence + emission.

## Settings (`:feature:settings`)

`SettingsViewModel` injects `ThemeController`, `LocaleController`, `NotificationService`,
`FeatureFlags`, `TelemetryMode`, `NetworkConfig`, `AuthRepository`.

```kotlin
data class SettingsUiState(
    val language: AppLanguage,
    val themeMode: ThemeMode,
    val authModeName: String,
    val telemetryModeName: String,
    val apiBaseUrl: String,
    val flags: Map<Feature, Boolean>,
    val notificationStatus: String?,
    val isSignedIn: Boolean,
    // …
)
```

- Appearance section: three radio options; calls `setThemeMode`.
- Language: existing picker.
- Notifications: gated by `Feature.NOTIFICATIONS`; localized channel name/description.
- Deep-link demo: gated by `Feature.DEEP_LINKS`; `onSimulateDeepLink("nudgey://home")`.
- About: read-only mode/URL info surfaced from injection (no hardcoded config).
- Debug (CONFIGURED flags only): flag switches + analytics/crash + `BuildConfig.DEBUG` tools.

## Home (`:feature:home`)

- `HomeViewModel` keeps the existing `ApiState<List<Post>>` pipeline and adds
  `sendSampleNotification()` (repo-independent) and `logDemoEvent()`.
- `ShowcaseCard` shows the pipeline description and a pluralized cached count, plus four actions:
  Refresh, Notify, Log event, Open Settings (`onOpenSettings` callback → `NudgeyApp` navigation).
- Errors: `AppError` → `Res.string.error_*` at the composable edge (`localizedMessage()`), never raw
  `.message` in UI.

## Auth errors (`:feature:auth`, `:core:auth`)

- Add `AuthError.Validation` (data object) for blank email/password; keep `.message` as a fallback.
- `LoginUiState.error` becomes `AppError?`; `LoginScreen` maps `AuthError`/`AppError` to localized
  strings via `authErrorText(error)`.

## DI (`:app`)

```kotlin
val themeModule = module {
    singleOf(::DefaultThemeController).bind<ThemeController>()
}

// platform module
single<ThemeStore> { SharedPreferencesThemeStore(androidContext()) }

// appModules
single { AppConfig.telemetryMode }
includes(themeModule)
```

## Localization

- New keys in `values`, `values-hi`, `values-es`: showcase title/pipeline/actions, settings section
  headings, theme/language/about/deep-link labels, and typed error messages.
- No hardcoded UI text; CI parity + hardcoded-text checks stay green.
- Notification channel name/description and demo body use `getString(Res.string.…)`.

## Testing

- `:core:designsystem:testAndroidHostTest` — theme persistence/state.
- Existing host suites remain green (auth Koin verify covers `ThemeController` + `ThemeStore`).
- Manual: toggle theme (light/dark/system), switch language, post notification, simulate deep link,
  run Refresh/Log event on Home.

## Risks / rollout

- Theme store is additive; no migration.
- Deep-link demo reuses the gated resolver, so no new external entry point.
- If a flag is off, its demo section disappears (defense in depth) rather than failing.
