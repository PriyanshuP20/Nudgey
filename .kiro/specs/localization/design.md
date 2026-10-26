# Design — Localization & In-App Language Picker

> Steering: `localization.md`, `ui.md`, `di-and-platform.md`, `testing.md`.

## Module (`:core:localization`, KMP + Compose)

- **Strings**: `src/commonMain/composeResources/values/strings.xml` (English) +
  `values-hi/strings.xml`, `values-es/strings.xml`. Generated `Res` in
  `com.littlebridge.samplecodebase.localization`.
- `compose.resources { publicResClass = true; packageOfResClass = "...localization" }`.
- `AppLanguage(tag: String?, displayName)` + `supportedLanguages` (null = system).
- `LanguageStore` — persist the selected tag (Android SharedPreferences / iOS NSUserDefaults).
- `LocaleController` — `StateFlow<AppLanguage>` + `setLanguage()`; default implementation reads/writes
  the store and falls back to system for unknown tags.
- `LocaleProvider` — `@Composable Provide(tag) { content }`; platform impls:
  - **Android**: updates `LocalConfiguration` locale + resources (Compose Resources read
    `LocalConfiguration`, so strings re-resolve without resetting navigation).
  - **iOS**: updates `AppleLanguages` and forces recomposition with `key(tag)`.
- `localizationModule` — binds `LocaleController`; the app binds `LanguageStore`/`LocaleProvider`.

## App wiring (`:app`)

```kotlin
val language by localeController.current.collectAsStateWithLifecycle()
localeProvider.Provide(language.tag) {
    AppTheme { SampleApp() }
}
```

Bindings in `platformModule`:
```kotlin
single<LanguageStore> { SharedPreferencesLanguageStore(androidContext()) }
single<LocaleProvider> { AndroidLocaleProvider() }
```

## Settings UI

- Language section lists `supportedLanguages` with `RadioButton`s; "System default" uses a localized
  label (`Res.string.language_system`), other languages show native names.
- Selecting calls `LocaleController.setLanguage` → persisted + `StateFlow` update → app recomposes.

## Strings policy

- All visible text uses `stringResource(Res.string.key)`; shared components (e.g.,
  `ErrorState`'s Retry) use the same catalog.
- Non-composable code (notification content) uses `getString(Res.string.key)` inside a coroutine.
- Debug-only feature-flag descriptions remain English.

## New-string workflow & enforcement

1. Add the key to `values/strings.xml`.
2. Add the same key to every `values-*` catalog (English placeholder allowed until translated).
3. Use `stringResource(Res.string.key)` in composables or `getString(...)` in suspend code.
4. Keep CI green: key parity + hardcoded-UI-text check + `:core:localization:testAndroidHostTest`.
5. Reviewer confirms the key exists everywhere and no literal UI text was introduced.

Hardcoded UI text (`Text("…")`, `contentDescription = "…"`, `EmptyState("…")`) is a blocking finding.
New error UI maps typed `AppError`/`AuthError` to `Res` strings instead of showing `.message` raw.

## Testing

- `DefaultLocaleControllerTest`: default system, stored preference restore, unknown tag fallback,
  set/clear persistence.
- CI: key-parity check across `values-*` files (recommended).
- Manual: switch to हिन्दी/Español, verify Home/Settings/Auth + notification text, kill/relaunch.

## Risks / rollout

- iOS language switching relies on `AppleLanguages`; verify on a device and consider a restart prompt
  if the system does not apply it immediately.
- Adding many locales increases bundle size; Android app-bundle language splits may need
  `bundle.language.enableSplit = false` if runtime switching must keep all locales (document when
  shipping an app bundle).
- Note: minSdk 29, so `Locale.forLanguageTag` and `configuration.locale` are available.
