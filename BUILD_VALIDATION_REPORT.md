# Nudgey — Build Validation Report

**Date:** 17 November 2026
**Baseline:** commit `0173110` + existing uncommitted working tree
**Host:** macOS 27.0.1 (arm64)

> **Status update — 21 November 2026:** release signing is now configured through
> `NUDGEY_RELEASE_STORE_FILE` / `_PASSWORD` / `_KEY_ALIAS` / `_KEY_PASSWORD` with the upload keystore
> at `~/keystores/nudgey-upload.jks`. `1.0.0` (`versionCode 3`) release APK and AAB were built,
> signature-verified, and the AAB uploaded to Play Console. The unsigned-artifact notes below describe
> the 17 Nov baseline and are kept for history.

## 1. Toolchain

| Component | Version |
|---|---|
| Gradle wrapper | 9.6.0 |
| Gradle launcher JVM | 26.0.2.1 |
| Project Kotlin | 2.4.21 |
| Android Gradle Plugin | **9.5.1** (stable; upgraded from 9.6.0-alpha01) |
| compileSdk / targetSdk | 37 |
| minSdk | 29 |
| Backend JDK toolchain | 21 |
| Ktor | 3.6.0 |
| Node / npm | 26.8.1 / 11.19.0 |
| Next.js | **16.4.6** (upgraded from 16.4.3) |
| Device | Samsung SM-X115, Android 16 / API 36, 800×1340 |

## 2. Baseline vs final

| Check | Baseline | Final |
|---|---|---|
| `:app:assembleDebug` | PASS | **PASS** |
| Android host tests | 72 pass | **83 pass** |
| `:app:testDebugUnitTest` | 1 pass | **4 pass** |
| Backend tests | 5 pass | **15 pass** |
| Android instrumentation | none | **1 pass on SM-X115** |
| Android lint | 80 warnings, 0 errors | **67 warnings, 0 errors** |
| `:app:assembleRelease` | PASS, unsigned | **PASS, unsigned** (no signing secrets) |
| Website `npm run build` | first run aborts, retry passes | **two consecutive passes** |
| Website lint / audit | PASS / 1 moderate | **PASS / 0 vulnerabilities (`--omit=dev`)** |

## 3. Android commands and results

```bash
./gradlew :app:assembleDebug testAndroidHostTest :app:testDebugUnitTest
# BUILD SUCCESSFUL — 83 host + 4 app unit tests

./gradlew :app:connectedDebugAndroidTest
# BUILD SUCCESSFUL — AppLaunchTest on SM-X115 (Android 16)

./gradlew :app:lintDebug
# 67 warnings, 0 errors

./gradlew :app:assembleRelease
# BUILD SUCCESSFUL; app-release-unsigned.apk (63 MB)
# apksigner verify -> DOES NOT VERIFY: Missing META-INF/MANIFEST.MF (no signing secrets)
```

**Remediation included:** Keystore-encrypted session storage, consent-gated telemetry, ad-ID permission removal, bounded wake lock, guarded foreground-service start, monotonic timer recovery, reboot-safe break reminders, update-policy cache, resume-time refresh, debug receiver permissions, logging facade, dead Post pipeline removal, PBKDF2 on-device credentials, bounded job retries, backend metrics, reduced-motion handling, and signing/versioning configuration hooks.

**Lint warning categories remaining:** `UseKtx` (21), `NewerVersionAvailable` (13), `GradleDependency` (10), `IconLauncherShape` (10), `IconDuplicates` (5), `IntentFilterUniqueDataAttributes` (3), `UseCompoundDrawables` (2), `UnusedAttribute` (1), `AndroidGradlePluginVersion` (1), `UnusedResources` (1). High-signal defects fixed: `Wakelock`, `WakelockTimeout`, `CredentialManagerMisuse`, `RestrictedApi`, `SmallSp`, `RtlSymmetry`, `MissingQuantity`, `ObsoleteSdkInt`, `UseTomlInstead`.

**Release signing:** the build reads `NUDGEY_RELEASE_STORE_FILE`, `NUDGEY_RELEASE_STORE_PASSWORD`, `NUDGEY_RELEASE_KEY_ALIAS`, and `NUDGEY_RELEASE_KEY_PASSWORD`; without them the artifact stays unsigned. The signing path was exercised with a throwaway `/tmp` keystore: `assembleRelease` produced `app-release.apk`, and `apksigner verify --print-certs` reported a valid V2 signer (`CN=Nudgey Test`). The throwaway key and test-signed APK were deleted; the remaining artifact is the unsigned build. A production upload key remains externally blocked.

**Reproducible release builds:** Crashlytics mapping upload is now opt-in (`-Pnudgey.uploadCrashlyticsMapping=true`). An offline/local release build no longer fails on `firebasecrashlyticsymbols.googleapis.com`.

## 4. Backend commands and results

```bash
cd backend && ./gradlew test jacocoTestCoverageVerification --rerun-tasks
# BUILD SUCCESSFUL — 15 tests, 0 failures
# JaCoCo: 48.7% instruction / 64.5% line / 26.7% branch; 45% instruction gate passes
```

Covered: migrations/seed content, sync push/pull, mission claim, preferences CAS, account deletion, content revisions, notifications/internal jobs, production dev-auth refusal, rate-limiter bounds, health/readiness.

## 5. Website commands and results

```bash
cd website
npm ci                     # clean install
npm run build              # exit 0
npm run build              # exit 0 (no SecurityFatalError on either run)
npm run lint               # exit 0
npm audit --omit=dev       # 0 vulnerabilities
```

**Header verification:** Firebase Hosting emulator served the built export on `127.0.0.1:5002`; responses included:

```
Strict-Transport-Security: max-age=31536000; includeSubDomains
Content-Security-Policy: default-src 'self'; script-src 'self' 'unsafe-inline'; ...; frame-ancestors 'none'; object-src 'none'
```

**Runtime smoke:** headless Chrome loaded the site with the CSP active, switched White → Dark → Forest, persisted the theme across reload, and produced **zero console errors, zero page errors, and zero HTTP 4xx/5xx responses**.

## 6. Device validation

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk   # Success
adb shell am start -n com.littlebridge.nudgey/.MainActivity
adb shell pidof com.littlebridge.nudgey                    # running
adb logcat -d -s AndroidRuntime:E                          # no output
```

`shared_prefs/nudgey_auth.xml` contained a `v1:` ciphertext session, confirming Keystore encryption on-device. No telemetry consent preference was present (default denied).

With `animator_duration_scale=0` and `transition_animation_scale=0`, the latest debug build launched successfully (PID present, no `AndroidRuntime` errors), confirming reduced-motion handling does not break startup. Scales were restored to `1/1`.

## 7. Warnings and environment limitations

- Kotlin deprecation warnings remain for `navigationBarColor`, `Icons.Outlined.Login/Logout`, and `FirebaseMessagingService.onNewToken` (platform deprecations, no build failure).
- 68 Android lint warnings remain (dependency upgrades, icon assets, KTX suggestions); they are tracked under TEST-03.
- No release keystore/Play Console access: a signed AAB and `apksigner verify` could not be produced.
- GitHub Actions could not be executed from this machine; the workflow YAML parses and every command passes locally.
- No Xcode/iOS build was possible.
- No backend load/soak test or production FCM delivery test was possible.
- One physical device was used; API 29/30, low-memory, and OEM battery-kill behaviour were not exercised.
- The connected device went offline before a final instrumentation rerun; `AppLaunchTest` had already passed on the same device and test source.
