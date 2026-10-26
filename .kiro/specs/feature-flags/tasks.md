# Tasks — Feature Flags

## 1. Core

- [x] `Feature` enum (typed keys + defaults).
- [x] `FeatureFlagRule` (enabled, rollout, allowlist, prerequisites).
- [x] `FeatureFlagProvider` seam + `NoOp` + `InMemory`.
- [x] `FeatureFlagLocalStore` + platform stores.
- [x] `DefaultFeatureFlags` evaluator + reactive snapshot.
- [x] `featureFlagsModule`.
- [x] `DefaultFeatureFlagsTest` (precedence, rollout, prerequisites, cache, cycles).

## 2. App wiring

- [x] Bind provider + store in `platformModule`.
- [x] `FeatureFlags.refresh()` on app start.
- [x] Gate Home/Settings nav items, routes and redirects.
- [x] Gate deep links (`Feature.DEEP_LINKS`).
- [x] Gate notification permission + section (`Feature.NOTIFICATIONS`).
- [x] Gate telemetry with decorators (`Feature.TELEMETRY`).
- [x] `FeatureGate` composable helper.
- [x] Recoverable "all features disabled" screen.

## 3. Settings (debug)

- [x] `FeatureFlagRow` state from snapshot.
- [x] Per-flag switches + "overridden" label.
- [x] Reset overrides.
- [x] Hide notification/telemetry sections when their flags are off.

## 4. Verification

- [x] `./gradlew :core:featureflags:testAndroidHostTest`
- [x] `./gradlew :app:assembleDebug`
- [x] iOS compile of `:core:featureflags` (`compileKotlinIosSimulatorArm64`)
- [ ] Add a real remote provider (Firebase Remote Config / HTTP) when backend is available
- [ ] Add refresh-on-resume policy
- [ ] Add experiment/variant support (roadmap)
