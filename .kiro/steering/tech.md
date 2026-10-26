---
inclusion: always
---
# Tech Steering

## Stack

- Kotlin Multiplatform 2.4.x, Gradle 9.6, AGP 9.6 (bleeding edge — pin deliberately for release).
- Compose Multiplatform + Material 3, Koin 4, Ktor 3, kotlinx.serialization, SQLDelight,
  AndroidX Navigation (multiplatform), Kermit-ready.
- Android + iOS targets (`iosArm64`, `iosSimulatorArm64`).

## Build conventions (use these, don't copy config)

- Every KMP library module applies **one line**: `id("samplecodebase.kmp.library")`
  (defined in `build-logic/convention`). It provides the Android target, iOS targets, `compileSdk`,
  `minSdk`, JVM target, and host tests.
- Modules only declare `namespace` and their source-set dependencies.
- `:core:analytics-firebase` is the only plain `com.android.library` module.
- The app is the only `com.android.application` module.

## Commands

```bash
./gradlew :app:assembleDebug                 # Android build
./gradlew :app:testDebugUnitTest             # app unit tests
./gradlew :core:auth:testAndroidHostTest     # host tests per module
./gradlew :core:network:compileKotlinIosSimulatorArm64
```

CI runs assemble + host tests (`.github/workflows/ci.yml`).

## Configuration flags (single source: `gradle.properties` / `-P`)

| Property | Values | Effect |
|---|---|---|
| `samplecodebase.authMode` | `open` \| `on_device` \| `provider` | no-login / local account / remote provider |
| `samplecodebase.telemetry` | `none` \| `firebase` | no-op telemetry / Firebase (needs `app/google-services.json`) |
| `samplecodebase.apiBaseUrl` | URL | debug API base URL |
| `samplecodebase.apiBaseUrlRelease` | URL | release API base URL |

Flags flow to `BuildConfig` → `AppConfig` → Koin bindings. **Never** read `BuildConfig` outside `:app`.

## Runtime feature flags

Build-time flags choose providers/environment; **runtime capabilities are gated by typed flags** in
`:core:featureflags` (`Feature` enum, `FeatureFlags`). Add/gate features per
[`feature-flags.md`](feature-flags.md) — do not invent ad-hoc booleans.

## Localization

All user-facing strings live in `:core:localization` (`composeResources/values*/strings.xml`) and are
accessed via `Res`. Runtime language switching uses `LocaleController`/`LocaleProvider` (see
[`localization.md`](localization.md)).

## Rules

- Use the version catalog (`gradle/libs.versions.toml`) for every dependency/plugin.
- Do not add a new HTTP engine, JSON library, DI framework, or DB library.
- Keep `gradle.properties` flags documented when adding a new one.
- Prefer stable library versions; document any alpha/preview dependency in the PR.
