---
inclusion: always
---
# Feature Flags Steering

**Everything user-facing is gated by a typed feature flag.** Flags are runtime, provider-agnostic,
cached for offline, and overridable locally for development.

## Model

- Flags are declared once in [`Feature`](../../core/featureflags/src/commonMain/kotlin/com/littlebridge/samplecodebase/core/featureflags/Feature.kt)
  (`key`, `defaultValue`, `description`). Never gate with an ad-hoc string.
- Read via `FeatureFlags` (`isEnabled(Feature.X)`), never from a vendor SDK.
- Evaluation precedence: **local override → remote rule → compile-time default**.
- The snapshot is reactive (`StateFlow<FeatureFlagSnapshot>`); UI/navigation update immediately.

## Adding a flag

```kotlin
enum class Feature(val key: String, val defaultValue: Boolean, val description: String) {
    // …
    ORDERS("feature.orders", defaultValue = false, "Orders feature"),
}
```

Then gate every entry point:

| Entry point | How |
|---|---|
| Navigation | filter the `NavigationBarItem` + redirect away if the current route is disabled |
| Screen section (app composition) | `FeatureGate(Feature.ORDERS) { OrdersSection() }` (helper in `:app`; feature modules can inject `FeatureFlags` instead) |
| Use case / repository | `if (featureFlags.isEnabled(Feature.ORDERS)) … else ApiState.Idle` |
| Deep link | `DeepLinkController` already checks `Feature.DEEP_LINKS`; also check the target route's flag |
| Notifications | `MainActivity` permission request + `Settings` section check `Feature.NOTIFICATIONS` |
| Telemetry | `GatedAnalyticsService` / `GatedCrashReporter` check `Feature.TELEMETRY` |

New features **must** ship with a flag (default on for shipping features, off for experiments).

## Remote rules (provider seam)

```kotlin
interface FeatureFlagProvider {
    val id: String
    suspend fun fetchRules(anonymousId: String): List<FeatureFlagRule>
}
```

`FeatureFlagRule(key, enabled, rolloutPercentage, allowlist, prerequisites)`.

- **allowlist** — opaque anonymous ids (never emails) that always get the flag.
- **prerequisites** — other feature keys that must be enabled first (cycles disable the flag).
- **rolloutPercentage** — deterministic per `anonymousId + key`, so users don't flap.

Bind the provider in the app `platformModule`:

```kotlin
single<FeatureFlagProvider> { InMemoryFeatureFlagProvider() }
// or Firebase Remote Config / LaunchDarkly / Unleash / a custom HTTP provider
single<FeatureFlagLocalStore> { SharedPreferencesFeatureFlagStore(androidContext()) }
```

Adapters implement `FeatureFlagProvider`, map vendor payloads to `FeatureFlagRule`, and are bound in
`:app` — no feature imports a vendor type.

## Offline, overrides, identity

- Remote rules are cached locally (`FeatureFlagLocalStore`) and used when the provider is unreachable.
- Debug overrides are persisted locally and win over remote rules; `Settings` (debug build) exposes a
  toggle per flag and a **Reset feature overrides** action.
- `anonymousId` is a random, stable, **non-PII** id used only for rollout bucketing.
- Refresh at app start (`SampleApp`) and after login/on resume if you need fresher flags.

## Testing

- Add cases to `DefaultFeatureFlagsTest` for any new evaluation rule.
- Use `InMemoryFeatureFlagProvider` + a fake `FeatureFlagLocalStore`.
- Keep a Koin `verify()` test if flags introduce new mode-dependent bindings.

## Do / Don't

- ✅ `if (featureFlags.isEnabled(Feature.ORDERS))`
- ❌ `if (BuildConfig.ORDERS_ENABLED)` for a runtime capability
- ✅ default **off** for unfinished/experimental features
- ❌ shipping an unfinished feature with a default-on flag
- ✅ override per flag for local development
- ❌ reading flags directly from Firebase/LaunchDarkly in a feature
- ✅ gate nav + deep link + use case (defense in depth)
- ❌ gating only the button while the route remains reachable
