# Tasks — In-app showcase (configurable features)

- [x] Add `ThemeMode`, `ThemeStore`, `ThemeController`, `DefaultThemeController` + `themeModule`.
- [x] Add `SharedPreferencesThemeStore` (Android) / `UserDefaultsThemeStore` (iOS).
- [x] Add `DefaultThemeControllerTest`.
- [x] Inject `ThemeController` in `MainActivity`; apply dark theme.
- [x] Bind `ThemeStore`, `ThemeController`, `TelemetryMode` in the app graph.
- [x] Add Settings Appearance section (System / Light / Dark).
- [x] Add Settings Deep-link demo + About (auth/telemetry/API URL) + show existing language and
      notification sections.
- [x] Add Home showcase card (pipeline, pluralized count, Refresh / Notify / Log event / Open Settings).
- [x] Add `sendSampleNotification()` and `logDemoEvent()` to `HomeViewModel`.
- [x] Localize notification channel name/description and demo content.
- [x] Add `AuthError.Validation`; localize `AuthError`/`AppError` at the auth UI edge.
- [x] Localize `AppError` in Home; never render raw `error.message`.
- [x] Add all new keys to `values`, `values-hi`, `values-es` (strings + plural).
- [x] Add `:core:designsystem:testAndroidHostTest` to CI.
- [x] Verify: `:app:assembleDebug` + full host test suite.
- [x] Add the showcase spec to README/START_HERE (this file set).
- [x] Re-run key-parity + hardcoded-text checks and iOS klib compiles after final edits.
