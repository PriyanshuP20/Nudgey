# Tasks — Localization & In-App Language Picker

## 1. Core

- [x] Create `:core:localization` (Compose Resources + generated `Res`).
- [x] Add English/Hindi/Spanish string catalogs.
- [x] `AppLanguage` + `supportedLanguages`.
- [x] `LanguageStore` + Android/iOS implementations.
- [x] `LocaleController` + `DefaultLocaleController`.
- [x] `LocaleProvider` + Android/iOS implementations.
- [x] `localizationModule`.
- [x] `DefaultLocaleControllerTest`.

## 2. UI migration

- [x] Localize design-system `ErrorState` (Retry).
- [x] Localize Home screen.
- [x] Localize Login screen.
- [x] Localize Settings screen.
- [x] Localize app navigation labels + no-features screen.
- [x] Localize notification title/body via `getString`.

## 3. Language picker

- [x] Add language section to Settings with radio buttons.
- [x] Persist selection; apply immediately via `LocaleProvider`.
- [x] "System default" clears the override.

## 4. Verification

- [x] `./gradlew :core:localization:testAndroidHostTest`
- [x] `./gradlew :app:assembleDebug`
- [x] `./gradlew :core:localization:compileKotlinIosSimulatorArm64`
- [x] Localized validation message (no literal in `LoginViewModel`).
- [x] Steering, spec templates, and CI enforce localization for every new string.
- [x] CI key-parity + hardcoded-UI-text checks.
- [ ] Verify Android locale switch on a device (including nav state preservation)
- [ ] Verify iOS `AppleLanguages` switching on a device
- [ ] Add RTL layout verification for `ar`/`he` (roadmap)
