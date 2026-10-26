# Design — Feature Flags

> Steering: `feature-flags.md`, `structure.md`, `di-and-platform.md`, `testing.md`.

## Module (`:core:featureflags`, KMP)

- `Feature` — typed booleans with defaults.
- `FeatureFlagRule` — `enabled`, `rolloutPercentage`, `allowlist`, `prerequisites`.
- `FeatureFlagProvider` — remote seam (`NoOpFeatureFlagProvider`, `InMemoryFeatureFlagProvider`).
- `FeatureFlagLocalStore` — cached rules, overrides, anonymous id (Android/iOS impls).
- `DefaultFeatureFlags` — evaluator + reactive `FeatureFlagSnapshot`.
- `featureFlagsModule` — `single<FeatureFlags>`.

## Evaluation

```
override[key] ?: resolve(key)

resolve(key):
  rule = cachedRules[key] ?: return Feature.defaultValue
  if (!rule.enabled) false
  if (anonymousId in rule.allowlist) true
  if (!all prerequisites resolve) false
  if (rollout <= 0) false
  if (rollout >= 100) true
  else bucket(anonymousId, key) < rollout
```

- `bucket` = stable hash of `anonymousId + key` (no PII).
- Prerequisite cycles resolve to `false`.
- Snapshot is recomputed on `refresh()`, `setOverride`, `clearOverride`, `clearOverrides`.

## Persistence (platform)

- Android: `SharedPreferencesFeatureFlagStore`.
- iOS: `UserDefaultsFeatureFlagStore`.
- Keys: cached rules (JSON), overrides (JSON map), anonymous id (random hex).
- Not a security boundary — no PII stored.

## App wiring (`:app`)

- Bind `FeatureFlagProvider` (default `InMemoryFeatureFlagProvider(emptyList())`; swap for Firebase
  Remote Config/HTTP) and `FeatureFlagLocalStore`.
- `FeatureFlags.refresh()` on app start.
- Telemetry decorators (`GatedAnalyticsService`, `GatedCrashReporter`) enforce `Feature.TELEMETRY`.
- `DeepLinkController` checks `Feature.DEEP_LINKS`; `MainActivity` checks `Feature.NOTIFICATIONS`.
- `MainScaffold` filters nav items, redirects off disabled routes, and blocks deep links to disabled
  routes. If all routes are disabled, show a recoverable "reset overrides" screen.
- `FeatureGate(feature) { … }` helper for section-level progressive disclosure.

## Settings (debug)

- `SettingsViewModel` collects `FeatureFlags.snapshot` into `FeatureFlagRow`s.
- Debug build shows a switch per flag, an "overridden" label, and **Reset feature overrides**.
- The notification section is hidden when `Feature.NOTIFICATIONS` is disabled; telemetry debug buttons
  are hidden when `Feature.TELEMETRY` is disabled.

## Testing

- `DefaultFeatureFlagsTest`: defaults, remote disable, override precedence, allowlist, rollout extremes,
  prerequisite failure, cycle, cached rules offline.
- Koin `verify()` remains green for auth modes; feature flags are mode-independent.

## Risks / rollout

- A bad remote rule can disable everything → provide a kill-switch reset (local override) and keep
  shipping-critical flags default-on.
- Rollout bucketing uses `String.hashCode`, which is deterministic but not cryptographic; acceptable
  for bucketing (not security).
- Add a refresh-on-resume/lifecycle policy when a real provider is wired.
