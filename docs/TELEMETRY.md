# Telemetry — Firebase Analytics + Crashlytics (one flag)

> **Current build:** `nudgey.telemetry=firebase`; `app/google-services.json` is present. The runtime
> kill switch is `feature.telemetry`. Current status: [`STATUS.md`](STATUS.md).

Analytics and crash reporting are behind **provider-agnostic interfaces** and a **single flag**, so
callers never import a vendor SDK and you can switch telemetry off entirely.

```
Feature / App ─► AnalyticsService / CrashReporter   (interfaces in :core:analytics)
                          │
                          ├─ NoOp…            (telemetry = none)
                          └─ Firebase…        (telemetry = firebase, in :core:analytics-firebase)
```

- [`AnalyticsService`](../core/analytics/src/commonMain/kotlin/com/littlebridge/nudgey/core/analytics/AnalyticsService.kt)
  — `logEvent`, `setUserId`, `setUserProperty`
- [`CrashReporter`](../core/analytics/src/commonMain/kotlin/com/littlebridge/nudgey/core/analytics/CrashReporter.kt)
  — `log`, `recordException`, `setUserId`
- `NoOpAnalyticsService` / `NoOpCrashReporter` — used when disabled
- `FirebaseAnalyticsService` / `FirebaseCrashReporter` — Android impls in `:core:analytics-firebase`

---

## The only flag

```properties
# gradle.properties
nudgey.telemetry=none        # none | firebase
```

```bash
./gradlew :app:assembleDebug -Pnudgey.telemetry=firebase
```

`AppConfig.telemetryMode` (from `BuildConfig.TELEMETRY`) selects the binding in
[`AppModules.kt`](../app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt):

```kotlin
single<AnalyticsService> {
    when (AppConfig.telemetryMode) {
        TelemetryMode.NONE -> NoOpAnalyticsService
        TelemetryMode.FIREBASE -> FirebaseAnalyticsService(androidContext())
    }
}
```

---

## Enable Firebase in a new build

Everything is already wired: BOM + `firebase-analytics` + `firebase-crashlytics` dependencies, the
Google Services plugin, the Crashlytics Gradle plugin (mapping upload), and the client code. The
current workspace already has the service file and Firebase enabled.

1. In the [Firebase console](https://console.firebase.google.com/), create a project and add an
   **Android app** with package name `com.littlebridge.nudgey` (or your renamed id).
2. Download **`google-services.json`** and place it at:
   ```
   app/google-services.json
   ```
3. Set the flag:
   ```properties
   nudgey.telemetry=firebase
   ```
4. Build & run. Events appear in Firebase Analytics; crashes in Crashlytics.

> With `telemetry=firebase` but no `google-services.json`, the build stops with
> **"File google-services.json is missing … searched app/google-services.json"**. That is the only
> remaining step. With `telemetry=none` the build is green with no Firebase config.

**Plugins are applied conditionally** (see [`app/build.gradle.kts`](../app/build.gradle.kts)):
`com.google.gms.google-services` and `com.google.firebase.crashlytics` are declared `apply false` and
only applied when `telemetry=firebase`, so non-Firebase builds never require the JSON.

---

## Using it

The app already:
- logs `app_open` on start,
- sets the Analytics/Crashlytics user id when the user authenticates (an **opaque** id via
  `AuthIds.opaque(email)` — never the raw email/PII)
  (see [`NudgeyApp.kt`](../app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt)).

Settings has **Log analytics event** and **Record non-fatal error** buttons for quick verification.

From any ViewModel/use case, inject the interface:

```kotlin
class CheckoutViewModel(
    private val analytics: AnalyticsService,
    private val crashReporter: CrashReporter,
) : ViewModel() {
    fun onPurchased(id: String) = analytics.logEvent("purchase", mapOf("item_id" to id))
    fun onFailure(t: Throwable) = crashReporter.recordException(t, mapOf("screen" to "checkout"))
}
```

Crashlytics **fatal** crashes are captured automatically once the Firebase impl is bound (Firebase
installs the uncaught-exception handler). Use `recordException` for non-fatals.

---

## Add another backend (Sentry, Amplitude, Mixpanel, …)

1. Create a module (e.g. `:core:analytics-sentry`) depending on `:core:analytics`.
2. Implement `AnalyticsService` / `CrashReporter` (guard initialisation, degrade to no-op if unconfigured).
3. Bind it in the `when (AppConfig.telemetryMode)` branch (add a new `TelemetryMode` value).
4. Callers are unchanged.

---

## Notes

- **No-op when disabled.** `telemetry=none` binds no-ops; the Firebase SDKs remain on the classpath but
  are inert without `google-services.json`. The current workspace uses `telemetry=firebase` and the
  live `feature.telemetry` flag is enabled.
- **iOS.** The interfaces are KMP (usable on iOS). Add an iOS implementation module if you need
  Firebase on iOS; bind the platform-appropriate one in the iOS shell.
- **Release.** The Crashlytics Gradle plugin uploads the R8 mapping automatically for deobfuscated
  stack traces when `telemetry=firebase`.
- **Debug vs release.** Crashlytics collection can be toggled at runtime via
  `FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(...)` inside the impl if you
  want to disable it for debug builds.
