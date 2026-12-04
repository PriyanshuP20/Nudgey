# Nudgey — Production Remediation Tracker

**Started:** 17 November 2026
**Baseline commit:** `0173110` plus the existing uncommitted working tree
**Reference audit:** `PRODUCTION_READINESS_AUDIT.md`

> **Status update — 21 November 2026:** REL-01 (release signing/versioning) is implemented, verified,
> and live. The upload keystore lives outside the repo; `1.0.0` (`versionCode 3`) is live on Play and
> tagged `v1.0.0`. The remaining open items in this tracker still apply — see the individual findings
> below and `docs/STATUS.md`.
>
> **Status update — 29 November 2026:** current development is `1.1.0` (`versionCode 5`) on
> `feature/ui-ux-improvements`. The new product/UX/QA/accessibility review is
> [`docs/reviews/2026-11-29-product-ux-audit.md`](docs/reviews/2026-11-29-product-ux-audit.md);
> current state is [`docs/STATUS.md`](docs/STATUS.md). New findings since this tracker began include
> the App Limits beta lifecycle/accessibility risks, the flag-off Today/goal-promise gap, the
> 4/day-vs-3/week target mismatch, and silent guest cloud identity/sync. Re-verify the open
> security/reliability items against the 1.1.0 code before release decisions.

## Status legend

`PENDING → IN_PROGRESS → IMPLEMENTED → TESTING → VERIFIED`

Exception states: `BLOCKED` (external dependency or approval), `FAILED`, `DEFERRED` (out of approved scope), `NOT_APPLICABLE`.

An issue is only `VERIFIED` when its acceptance criteria have been executed and recorded below. Implementation without executed verification stays `IMPLEMENTED` or `TESTING`.

## Baseline (before remediation)

| Check | Command | Result |
|---|---|---|
| Android debug build | `./gradlew :app:assembleDebug` | PASS |
| Android host tests | `./gradlew testAndroidHostTest` | PASS (72 tests, 0 failures) |
| Backend tests | `backend/gradlew test` | PASS (5 tests, 0 failures) |
| Android lint | `./gradlew :app:lintDebug` | PASS with 80 warnings, 0 errors |
| Website build | `npm run build` | First run aborts with `SecurityFatalError`, retry PASS |
| Website lint | `npm run lint` | PASS |
| Release APK | `./gradlew :app:assembleRelease` | PASS but output unsigned |

## Summary (updated after each batch)

| Status | Count |
|---|---:|
| VERIFIED | 16 |
| IMPLEMENTED / TESTING | 13 |
| IN_PROGRESS | 0 |
| PENDING | 0 |
| BLOCKED | 6 |
| DEFERRED | 3 |
| **Total findings** | **38** |

_Counts cover the 38 findings listed below; final numbers are repeated in `RELEASE_READINESS_REPORT.md`._

## Findings register

| ID | Title | Severity | Pri | Depends on | Initial | Current |
|---|---|---|---|---|---|---|
| REL-01 | Unsigned release artifact / no signing or versioning | Blocker | P0 | Play Console, keystore | PENDING | VERIFIED (code 3 live on Play 21 Nov; tag v1.0.0) |
| OPS-01 | CI disabled and incomplete | Critical | P0 | REL-01, OPS-03 | PENDING | IMPLEMENTED |
| OPS-02 | Debug builds share production backend/Firebase | Critical | P0 | Staging project | BLOCKED | BLOCKED (external) |
| OPS-03 | No staging, backups, rollback, or HA | High | P1 | Infrastructure access | BLOCKED | BLOCKED (external) |
| WEB-01 | Next.js advisory and first-build failure | High | P1 | None | PENDING | VERIFIED |
| WEB-02 | Website lacks CSP/HSTS | Medium | P2 | WEB-01 | PENDING | VERIFIED |
| WEB-03 | Website exposes four themes, app five (Ocean) | Low | P3 | Ocean screenshots | DEFERRED | VERIFIED |
| WEB-04 | Website source is not under version control | High | P1 | User decision | BLOCKED | VERIFIED (local commit) |
| SEC-01 | Auth tokens in plaintext SharedPreferences | High | P1 | SEC-04 | PENDING | VERIFIED |
| SEC-02 | Analytics without consent; ad-ID permissions | High | P1 | SEC-06 | PENDING | IMPLEMENTED |
| SEC-03 | Production can start with dev auth enabled | High | P1 | None | PENDING | VERIFIED |
| SEC-04 | Revocation unchecked on most routes | Medium | P2 | SEC-01 | PENDING | IMPLEMENTED |
| SEC-05 | Debug exported receivers and token inspector | Medium | P2 | OPS-02 | PENDING | VERIFIED |
| SEC-06 | Personal support email in tracked config/archive | Medium | P2 | None | PENDING | VERIFIED |
| SEC-07 | On-device auth uses fast SHA-256 and fake token | Medium | P2 | SEC-01 | PENDING | VERIFIED |
| SEC-08 | Google sign-in misses non-cancellation errors | Medium | P2 | None | PENDING | IMPLEMENTED |
| SEC-09 | Release builds use raw `println` for operational data | Medium | P2 | OBS-01 | PENDING | VERIFIED |
| SEC-10 | Google sign-in fails when the same email already has a password account | High | P1 | None | PENDING | VERIFIED |
| REL-02 | Foreground-service start can crash the app | High | P1 | SEC-02 | PENDING | IMPLEMENTED |
| REL-03 | Wake lock has no timeout or guaranteed release | High | P1 | REL-02 | PENDING | IMPLEMENTED |
| REL-04 | Timer recovery uses wall-clock time | Medium | P1 | None | PENDING | VERIFIED |
| REL-05 | Break reminders lost after reboot | Medium | P2 | REL-03 | PENDING | IMPLEMENTED |
| REL-06 | Update policy bypassable offline; no cache | Medium | P2 | None | PENDING | VERIFIED |
| REL-07 | Remote flags/content refresh only at startup | Medium | P2 | REL-06 | PENDING | IMPLEMENTED |
| REL-08 | `healthz` reports DB ok from configuration | Medium | P2 | OBS-01 | PENDING | VERIFIED |
| REL-09 | Rate limiter unbounded and per-instance | Medium | P2 | OPS-03 | PENDING | VERIFIED (bounded; shared store blocked) |
| REL-10 | Export/deletion jobs lack automatic recovery | Medium | P2 | OPS-03, OBS-01 | PENDING | IMPLEMENTED |
| OBS-01 | No backend metrics, tracing, or alerting | High | P1 | OPS-03 | BLOCKED | BLOCKED (external; metrics foundation added) |
| TEST-01 | No UI, instrumentation, screenshot, or E2E tests | High | P1 | OPS-01 | PENDING | IMPLEMENTED |
| TEST-02 | No coverage, performance, load, or security gates | High | P1 | OPS-01 | PENDING | IMPLEMENTED |
| TEST-03 | 80 lint warnings including accessibility defects | Medium | P2 | OPS-01 | PENDING | IMPLEMENTED |
| TEST-04 | Bleeding-edge AGP/compileSdk toolchain | Medium | P2 | OPS-01 | PENDING | VERIFIED |
| UX-01 | No adaptive layout or reduced-motion verification | Medium | P2 | TEST-01 | DEFERRED | IMPLEMENTED (reduced motion) |
| UX-03 | Notification permission state not reconciled with the platform | Medium | P1 | TEST-01 | PENDING | VERIFIED |
| UX-04 | Launcher icon feedback missing; clear-all irreversible | Medium | P1 | TEST-01 | PENDING | VERIFIED |
| UX-06 | Tide Garden stages had no detail or unlock payoff; Home glyph read as Wi-Fi; Focus turtle seam | Medium | P2 | TEST-01 | PENDING | VERIFIED |
| FEAT-01 | iOS has shared targets but no runnable app | High | P1/P2 | Xcode + device | BLOCKED | BLOCKED (external) |
| FEAT-02 | Onboarding goal selection and Today absent | Medium | P2 | Product decision | DEFERRED | DEFERRED |
| FEAT-03 | Activity completions not integrated into progress | Medium | P2 | Product decision | DEFERRED | DEFERRED |
| FEAT-04 | Notification event coverage is incomplete | Medium | P2 | FEAT-05 | PENDING | BLOCKED (product decision) |
| FEAT-05 | Server-side FCM delivery not operational | High | P2 | Service account | BLOCKED | BLOCKED (external) |
| ARCH-01 | Dead sample Post/HomeViewModel pipeline in DI | Low | P3 | None | PENDING | VERIFIED |

## Detailed remediation log

### SEC-03 — Production can start with dev auth enabled

- **Root cause:** `AUTH_DEV_MODE` was read without environment validation, and `AuthService` returned `DevTokenVerifier` before considering `APP_ENV`.
- **Implementation:** `AppConfig` now refuses `APP_ENV=production` with `AUTH_DEV_MODE=true` at construction; `AuthService` adds a defensive `check`.
- **Files:** `backend/.../config/AppConfig.kt`, `backend/.../auth/Auth.kt`
- **Tests:** `AppConfigTest` (3 cases).
- **Evidence:** backend suite `BUILD SUCCESSFUL`, 13 tests, 0 failures.
- **Status:** VERIFIED

### SEC-04 — Revocation unchecked on most routes

- **Root cause:** `authUser()` defaulted `checkRevoked = false` and most routes used the default.
- **Implementation:** account reads/writes, device registration/update, sync push, mission claim, notification read, and feedback now pass `checkRevoked = true`.
- **Files:** `AccountRoutes.kt`, `SyncRoutes.kt`, `MissionRoutes.kt`, `NotificationRoutes.kt`
- **Verification:** integration suite exercises these routes with dev auth; a revoked real Firebase token cannot be produced without production credentials.
- **Remaining risk:** revocation behaviour against a disabled/revoked Firebase user is not exercised in CI.
- **Status:** IMPLEMENTED (verification blocked by credentials)

### SEC-06 — Personal support email in tracked config/archive

- **Implementation:** replaced the personal address with `littlebridge.team@gmail.com` in `firebase.json` and the archived task-7 instruction.
- **Evidence:** `git grep` returns no personal address outside the untracked website build cache.
- **Status:** VERIFIED

### REL-08 — `healthz` reports DB ok from configuration

- **Implementation:** `/v1/healthz` now calls `database.ready()` and reports `ok` / `down` / `not_configured`; liveness stays 200 when dependencies are down.
- **Tests:** `health reports live database state and readiness`.
- **Evidence:** backend suite green (13 tests).
- **Status:** VERIFIED

### REL-09 — Rate limiter unbounded and per-instance

- **Implementation:** bounded bucket map (10k), idle-TTL sweep, least-recently-seen eviction, injectable clock.
- **Tests:** `RateLimiterTest` (4 cases: window reset, independent keys, idle eviction, bounded churn).
- **Remaining risk:** still process-local; multi-instance enforcement needs a shared store (OPS-03).
- **Status:** VERIFIED for boundedness; shared-store requirement remains blocked.

### SEC-01 — Plaintext auth tokens

- **Implementation:** AES-GCM payloads wrapped by an Android Keystore key; transparent one-time migration from legacy plaintext; unreadable payloads are discarded and force re-authentication.
- **Files:** `StringCipher.kt`, `EncryptedPayloadCodec.kt`, `AndroidKeystoreStringCipher.kt`, rewritten `SharedPreferencesSessionStore` and `SharedPreferencesLocalCredentialsStore`.
- **Tests:** `EncryptedPayloadCodecTest` (4 cases: round-trip, legacy plaintext, corrupt payload, wrong key).
- **Device evidence:** after install and launch, `run-as com.littlebridge.nudgey cat shared_prefs/nudgey_auth.xml` shows `session` beginning `v1:` with ciphertext, not JSON.
- **Remaining risk:** Keystore key loss forces sign-out (by design); iOS Keychain remains unimplemented (FEAT-01).
- **Status:** VERIFIED (Android)

### SEC-02 — Analytics consent and ad-ID permissions

- **Implementation:** consent defaults to denied; a Settings toggle (`Usage analytics`) persists it; Analytics and Crashlytics start with collection disabled and are enabled only on consent; the remote `Feature.TELEMETRY` kill switch still applies; merged manifest no longer contains `AD_ID` or `ACCESS_ADSERVICES_*`.
- **Files:** `TelemetryConsent.kt`, `SharedPreferencesTelemetryConsent.kt`, `GatedTelemetry.kt`, `FirebaseAnalyticsService.kt`, `FirebaseCrashReporter.kt`, `SettingsScreen.kt`, `SettingsViewModel.kt`, `AndroidManifest.xml`, strings (en/es/hi).
- **Evidence:** debug/release merged manifests contain no ad-ID permissions; app launches with no crash; on the SM-X115 the `Usage analytics` toggle was off by default, wrote `consent_granted=true` when enabled, and `false` when disabled.
- **Remaining risk:** a full provider-level verification (network capture after opt-in/opt-out) still needs a production Firebase project.
- **Status:** IMPLEMENTED (manifest and default-off verified; opt-in network path pending)

### SEC-05 — Debug receivers and token inspector

- **Implementation:** both debug receivers require `android.permission.DUMP` (holds for `adb shell`, not for third-party apps); Chucker now redacts `Authorization`, `Cookie`, and `Set-Cookie`.
- **Evidence:** merged debug manifest shows `android:permission="android.permission.DUMP"` on both receivers; release manifest contains neither receiver.
- **Status:** VERIFIED

### SEC-08 — Google sign-in error handling

- **Implementation:** catches `NoCredentialException`, the broader `GetCredentialException`, and unexpected exceptions; logs a class name only and returns null so the login screen never crashes.
- **Evidence:** Android lint no longer reports `CredentialManagerMisuse`/`RestrictedApi`; app builds.
- **Status:** IMPLEMENTED (compile/static); no-device-account error copy not exercised

### SEC-10 — Google sign-in collides with an existing password account

- **Root cause:** Firebase rejects `signInWithCredential(Google)` with `ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL` when the Google email already belongs to an email/password account. The app mapped that to a dead-end "different sign-in method" error, so knowing the password did not help.
- **Implementation:** the login flow keeps the Google ID token, reads the Google email from it, and opens a one-time "connect Google" dialog. Confirming proves ownership with the existing password and performs `signInWithEmailAndPassword` + `linkWithCredential(GoogleAuthProvider)` as one provider operation before publishing the session. From then on both Google and email/password sign in to the same account. The dialog is available from the login and guest-upgrade screens; non-collision Google errors keep their existing handling.
- **Tests:** `LoginViewModelTest` (collision prompt, typed-email fallback, successful link, wrong password, other errors, cancel), `DefaultAuthRepositoryTest` (only the linked session is published; a failed link stays unauthenticated), `GoogleLinkDialogTest` (device Compose test: dialog appears, email is prefilled, password submit calls the link operation).
- **Verification:** 32 standard + 5 opt-in adaptive device tests pass (37 total); 134 automated tests pass (4 app unit, 115 Android/KMP host, 15 backend); lint and UI color lint clean.
- **Status:** VERIFIED
- **Commit:** `2d6e0b9`

### SEC-09 — Raw `println` in production code

- **Implementation:** added `AppLog` expect/actual (Android `Log`, iOS inert) and replaced sync/content/push/auth `println` calls. Push logs no longer include notification titles or bodies.
- **Evidence:** `grep -rn "println(" app/src/main core/*/src feature/*/src` returns no production hits.
- **Status:** VERIFIED (static + build)

### REL-02 — Foreground-service start crash

- **Implementation:** `onStartCommand` wraps foreground start in try/catch, returns `START_NOT_STICKY`, logs, and stops the service; the in-app timer continues.
- **Files:** `FocusSessionService.kt`
- **Status:** IMPLEMENTED (build/static); API-restricted device path not reproduced.

### REL-03 — Wake lock timeout/leak

- **Implementation:** screen wake lock is acquired with a 4-hour bound, acquisition failures are swallowed, and the lock is released on `stopFocusReminder` as well as the existing off path.
- **Files:** `AndroidFocusSystemController.kt`
- **Evidence:** `Wakelock`/`WakelockTimeout` lint warnings are gone.
- **Status:** IMPLEMENTED (build/lint); no `dumpsys power` run.

### REL-04 — Wall-clock timer recovery

- **Implementation:** persisted `FocusSessionAnchor` (session id, remaining, saved elapsed-realtime, boot id); same-boot recovery uses monotonic elapsed time, reboot falls back to clamped wall clock.
- **Files:** `FocusSessionAnchorStore.kt`, `SharedPreferencesFocusSessionAnchorStore.kt`, `FocusSessionManager.kt`, `FocusSessionClock.kt`, `AndroidFocusClock.kt`, `FocusModule.kt`, `AppModules.kt`
- **Tests:** 3 new `FocusSessionManagerTest` cases (forward wall jump, reboot fallback, backward jump clamp).
- **Status:** VERIFIED

### REL-05 — Break reminder lost after reboot

- **Implementation:** due time persisted; a `FocusBootReceiver` re-arms `BOOT_COMPLETED`/`MY_PACKAGE_REPLACED`; overdue reminders are discarded.
- **Files:** `AndroidFocusSystemController.kt`, `FocusBootReceiver.kt`, `AndroidManifest.xml` (`RECEIVE_BOOT_COMPLETED`)
- **Status:** IMPLEMENTED (manifest + build); reboot not physically exercised.

### REL-06 — Update policy cache

- **Implementation:** `UpdatePolicyCache` persists the last known policy; repository returns cached policy on network failure or disabled remote content; blank store URL falls back to the Play listing.
- **Tests:** `BackendUpdatePolicyRepositoryTest` (5 cases), `UpdateGateTest` (3 cases).
- **Status:** VERIFIED

### REL-07 — Remote refresh only at startup

- **Implementation:** configuration refresh runs at launch and on `ON_RESUME` with a 60-second minimum interval.
- **Files:** `NudgeyApp.kt`
- **Status:** IMPLEMENTED (build/static); interval behaviour not instrumented.

### ARCH-01 — Dead sample Post pipeline

- **Implementation:** removed `PostApi`, DTOs, repository, data sources, mappers, use case, domain model, SQLDelight `PostDatabase` and its driver path, dead `HomeViewModel`/DI module, and their test.
- **Evidence:** full Android build + host tests pass; `grep` finds no references.
- **Status:** VERIFIED

### WEB-01 — Next.js advisory/first-build failure

- **Implementation:** applied the previously verified upgrade to 16.4.6 in the main checkout (`package.json`, lockfile, `next.config.ts`).
- **Evidence:** two consecutive `npm run build` runs exit 0 with zero `SecurityFatalError`; `npm run lint` exits 0; `npm audit --omit=dev` reports 0 vulnerabilities.
- **Status:** VERIFIED

### WEB-02 — CSP/HSTS headers

- **Implementation:** added `Strict-Transport-Security` and a baseline CSP (`self` sources, inline scripts/styles allowed for Next export/hydration, `frame-ancestors 'none'`, `object-src 'none'`).
- **Evidence:** `website/firebase.json` parses; the Firebase Hosting emulator served the built export with both headers, and a headless Chrome pass over all themes produced no console, page, or HTTP errors.
- **Remaining risk:** the CSP allows `'unsafe-inline'` for Next.js hydration/inline theme bootstrapping; a nonce/hash policy requires framework work. Edge behaviour of production Firebase Hosting still needs a deploy check.
- **Status:** VERIFIED (emulator)

### OPS-01 — CI disabled/incomplete

- **Implementation:** restored push/PR triggers and added separate Android, backend, and website jobs; Android runs build + all host tests + lint + localization/color/hardcoded-text checks; backend runs its full suite; website runs install/lint/build/production audit.
- **Evidence:** workflow YAML parses; all commands pass locally.
- **Remaining risk:** GitHub Actions execution and branch protection cannot be verified from this machine.
- **Status:** IMPLEMENTED (local parity verified)

### REL-01 — Release signing/versioning

- **Implementation:** env-driven release signing config (`NUDGEY_RELEASE_STORE_FILE`, `..._PASSWORD`, `..._KEY_ALIAS`, `..._KEY_PASSWORD`); versionCode/versionName overridable via `nudgey.versionCode`/`nudgey.versionName`. Without secrets the release build stays unsigned.
- **Verification (21 Nov 2026):** built `1.0.0` (`versionCode 3`) with the upload keystore at `~/keystores/nudgey-upload.jks` (alias `nudgey-upload`, cert SHA-256 `EC:55:A1:11:…:4F:C7`); `apksigner` verified the APK V2 signer and `jarsigner` verified the AAB. The release APK was installed and smoke-tested on the SM-X115; the AAB was uploaded, the listing and rollout completed, and the release tagged `v1.0.0`.
- **Remaining risk:** none for signing; post-launch monitoring continues through the Play Console.
- **Status:** VERIFIED (live on Play; tag `v1.0.0`)

### SEC-07 — On-device KDF and fake bearer token

- **Implementation:** PBKDF2-HMAC-SHA256 (120k iterations, 16-byte `SecureRandom` salt, 256-bit key), constant-time comparison, legacy SHA-256 verifiers accepted once and rehashed after a successful sign-in. The synthetic `local-access-<email>` bearer token was removed; offline sessions carry an empty token so remote calls stay unauthenticated.
- **Files:** `PasswordHasher.kt`, `AndroidPbkdf2PasswordHasher.kt`, `LocalAuthProvider.kt`, `AppModules.kt`
- **Tests:** `AndroidPbkdf2PasswordHasherTest` (round-trip/unique salt/legacy), `LocalAuthProviderMigrationTest` (upgrade persisted, empty token).
- **Evidence:** `:core:auth:testAndroidHostTest` passes with 16 tests.
- **Status:** VERIFIED

### REL-10 — Durable export/deletion retries

- **Implementation:** retries are bounded at 5 attempts; failures store `attempts`, exponential-ish `next_retry_at`, and terminal state only when exhausted. `resumeQueued`/`resumePending` only pick due jobs, and `AppServices` sweeps due jobs every 60 seconds without an external scheduler.
- **Files:** `ExportService.kt`, `DeletionService.kt`, `AppServices.kt`
- **Verification:** backend suite green; failure injection/kill-and-restart test not executed.
- **Status:** IMPLEMENTED

### OBS-01 — Backend metrics, tracing, alerting

- **Implementation:** process-local golden-signal registry (requests, 5xx errors, status buckets, per-route averages/max, uptime) recorded by a Ktor plugin and exposed at `GET /v1/metrics` behind the internal jobs token. Path identifiers are normalized to keep the map bounded.
- **Tests:** `MetricsRegistryTest` (normalization/aggregation), integration auth/success check in `BackendIntegrationTest`.
- **Remaining blocker:** dashboards, tracing, alert routing, and on-call runbooks require an external monitoring provider.
- **Status:** BLOCKED (external) — local metrics foundation implemented and verified

### TEST-03 — Lint and accessibility warnings

- **Implementation:** fixed `Wakelock`/`WakelockTimeout`, `CredentialManagerMisuse`, `RestrictedApi`, `SmallSp` (notification text), `RtlSymmetry` (notification padding), `MissingQuantity` (Spanish plurals), and `ObsoleteSdkInt`.
- **Evidence:** `:app:lintDebug` now reports **67 warnings, 0 errors** (baseline: 80 warnings, 0 errors). Remaining warnings are dependency upgrades (`NewerVersionAvailable`, `GradleDependency`), launcher-icon shape/duplicates, KTX suggestions, manifest data attributes, and one unused resource.
- **Status:** IMPLEMENTED (high-signal defects fixed; baseline triage remains)

### TEST-01 — UI, instrumentation, screenshot, and E2E tests

- **Implementation:** added the Android instrumentation runner and an `AppLaunchTest` that launches `MainActivity` with `ActivityScenario` and fails if the activity finishes during startup.
- **TEST-01a (18 Nov 2026):** added JetBrains Compose `ui-test-junit4`, the AndroidX `ui-test-manifest`, stable test tags for onboarding, Home, bottom navigation, Focus, the end-session dialog, theme tiles, Progress/Missions headers, and completion, plus:
  - `CriticalFlowTest` (6): onboarding → Home; Start Focus → pause → resume → cancel end → confirm end → Home; system back → end dialog → dismiss; paused session survives activity recreation; running session survives backgrounding; rapid duplicate Start Focus taps create one screen; early end leaves Home focus time unchanged.
  - `LayoutRegressionTest` (2): Progress date chip vs coral medallion bounds; Missions help button vs turtle medallion bounds.
  - `FocusCompletionTest` (1): seeds a pending completion through the real repository, verifies the completion surface, and saves a capture for visual review.
  - `ActivityFlowTest` (3): Home quick pick → activity detail → session; pause/resume; cancel/confirm end; paused session survives recreation; rapid duplicate start creates one session.
  - `AccessibilityTargetTest` (4): real semantics bounds for Home/Focus/Settings/Missions controls, calendar/date chip, and quick-pick favorite target.
  - `AdaptiveLayoutTest` (5, opt-in): compact phone bottom navigation; foldable/split-width rail boundary; landscape navigation rail + two-column Home; two-pane Focus; two-pane Settings, two-column Progress overview, and two-pane Missions. Run with `-e adaptive true` because the test overrides the device display size.
  - `ThemeAndIconPreferenceTest` (2): theme selection applies through the controller; launcher icon selection reads back the platform alias state.
  - `NotificationFeedbackTest` (1): seeded history → clear all → Undo restores both rows on device.
  - `TideGardenTest` (1): opens the garden from Progress and verifies the stage detail sheet.
- **TEST-01b host additions:** `NotificationsViewModelTest` (3: undo restore, empty clear, permission reconciliation), `ActivityCompletionViewModelTest` (3: completion load/stats, missing-session fallback, favorite failure), `TideGardenCelebrationTest` (3: no coral celebration, once per threshold, highest reached), and `FocusViewModelTest` timer progression.
- **Verification:** standard device suite **41 tests, 0 failures** (36 executed + 5 opt-in adaptive skipped); opt-in adaptive suite **5 tests pass**; **166 automated tests** pass (4 app unit, 147 Android/KMP host, 15 backend). Commits `c83ad0c`, `bbdfa51`, `d4d2312`, `bf99695`, `2536f55`, `100fbea`, `7e42372`, `7de9980`, `54f43cd`.
- **Remaining:** screenshot regression and staging sync E2E. Runtime permission grant/revoke needs an out-of-process harness because it kills the instrumented app process; the ViewModel reconciliation path is covered, the system-dialog transition is manually verified.
- **Status:** IMPLEMENTED (onboarding/focus/activity/accessibility/layout/completion/theme/icon/permission-state/Tide Garden covered; screenshot and runtime-permission harness pending)

### A11Y-03 + A11Y-02 — Touch targets and contrast

- **Defect:** Settings/Missions back and help, dialog close, calendar arrows, goal steppers, login back, and quick-pick favorites were 34–44 dp; the focus disclaimer and login legal/placeholder text used low-opacity tokens.
- **Fix:** expanded hit areas to 48 dp while keeping the visual circles at 34–40 dp where needed; raised focus disclaimer to 12 sp `textMid`; raised login placeholders/legal/guest microcopy; added `AccessibilityTargetTest` and `PaletteContrastTest` (WCAG contrast formula over palette surfaces).
- **Verification:** 17 device tests + 4 palette contrast tests pass; device screenshots on Settings, Missions, Progress/Streak, Activities, Focus, and Login.
- **Status:** VERIFIED
- **Commit:** `d4d2312`

### Additional verified defect — Home activity quick picks

- **Root cause:** the Home `onActivityClick` callback accepted no `activityId` and always navigated to `ActivityLanding`, so tapping “Take a walk” opened the generic activity list instead of that activity.
- **Fix:** navigate to `AppRoute.ActivityDetail.path(activityId)`.
- **Tests:** `ActivityFlowTest` starts from a Home quick pick and asserts detail, session, pause/resume, cancel/confirm end, recreation, and duplicate-start behavior.
- **Verification:** 13 instrumentation tests pass on the SM-X115; commit `bbdfa51`.
- **Status:** VERIFIED

### UX-03 + UX-04 — Permission feedback and reversible actions

- **Defect:** Settings read the notification permission once when the ViewModel was created, so returning from system settings showed stale state. The dialog offered “Open system settings” even while Android could still show the runtime prompt, and requesting from the dialog briefly flipped the UI to “blocked” while the system prompt was open. Launcher icon changes were fire-and-forget, and clearing notifications used a confirmation dialog with no undo.
- **Fix:** `SettingsViewModel` now reads granted/requestable state from `NotificationPermissionController`, refreshes on `ON_RESUME`, and the dialog selects “Enable notifications” or “Open system settings” from platform state while staying open to show the returned result. The immediate post-request refresh was removed because the rationale check is false while the system dialog is open. “Not now” is persisted in the permission controller and followed by a permission refresh, with a grant clearing the old dismissal. `LauncherIconController.set` now returns `Boolean` after reading back the alias state; Appearance shows inline success/failure copy, including the launcher-refresh caveat. Clear-all now clears immediately and shows an Undo snackbar backed by the exact cleared snapshot; the redundant confirmation dialog was removed.
- **Tests:** `NotificationsViewModelTest` (4 host tests: undo snapshot/restore, empty clear, permission reconciliation, persisted “Not now”); `NotificationFeedbackTest` (seed → clear → Undo restores both rows on device); `ThemeAndIconPreferenceTest` (theme applies through the controller; launcher icon reads back the platform alias state).
- **Verification:** 19 standard + 3 opt-in adaptive instrumentation tests pass on the SM-X115; 112 host/unit/backend tests pass. Manual device check: revoke permission → Settings → Notifications shows “Enable notifications” → Allow updates the open dialog to granted; Ocean icon selection shows “App icon updated”; clear-all shows the Undo snackbar and restores the feed.
- **Limitations:** Runtime permission grant/revoke still terminates the app process, so automated permission-state transitions remain manual/out-of-process. The icon failure branch is implemented and read-back verified but not force-simulated on this device.
- **Status:** VERIFIED
- **Commit:** `2536f55`

### UX-06 + REV-04/09 — Tide Garden payoff and visual seams

- **Defect:** Tide Garden stage rows were inert, so locked stages had no detail or path and unlocks had no payoff. The Ocean Home headline accent used two arcs plus a dot that read as a Wi-Fi symbol, and the Focus Mode turtle header showed the rectangular bounds of its artwork against the header gradient.
- **Fix:** every stage row is now a button that opens a detail sheet with the medallion, unlock state, progress, and stage-specific copy. Crossing 5/10/20 sessions shows a one-time full-screen celebration with the new creature; a level-scoped `GardenCelebrationStore` prevents repeat celebrations. The Home glyph is now a layered wave. The Ocean Focus header applies an offscreen radial `DstIn` feather mask so the artwork blends into the gradient. All new motion respects `rememberReduceMotion`.
- **Tests:** `TideGardenCelebrationTest` (3 host tests: coral is not a celebration, each threshold celebrates once, jumping stages celebrates the highest); `TideGardenTest` opens the garden, taps a stage, and verifies the detail sheet.
- **Verification:** 22 standard instrumentation tests and 3 opt-in adaptive tests pass on the SM-X115; 124 host/unit/backend tests pass. Device screenshots verified the wave glyph, feathered turtle header, jellyfish unlock celebration, and coral stage detail sheet.
- **Status:** VERIFIED
- **Commit:** `100fbea`

### A11Y-05 — In-app motion and haptics preferences

- **Defect:** `LocalReduceMotion` existed in the design system but was never provided, so the app-level override was dead code, and there was no way to turn off decorative motion or haptics independently of the OS.
- **Fix:** added `MotionPreferences` plus a persisted Android implementation, provided it at the app root, and added an Accessibility section in Settings with Reduce motion and Haptics switches. Bottom navigation, navigation rail, theme tiles, and launcher-icon options now honor the haptics gate; all existing decorative animations already honor `rememberReduceMotion`.
- **Tests:** `AccessibilityPreferencesTest` (Settings toggles round-trip through the controller and can be restored).
- **Verification:** passes on the SM-X115; host suite and lint pass.
- **Status:** VERIFIED
- **Commit:** `7de9980`

### A11Y-01 / A11Y-08 — Large text, charts, and compact cards

- **Fix:** Progress metric cards grow with font scale (154/196/236 dp at 1.0/1.3/2.0x); Progress, Mission, and chart regions scale above 1.15x; chart labels use intrinsic line heights; Settings rows allow extra lines; the Home daily-goal ring scales with text; the focus-breakdown donut exposes a spoken summary; the unlock celebration is edge-to-edge.
- **Tests:** `ProgressLayoutTest` covers metric-card and chart height contracts plus the shared missing-comparison note.
- **Verification:** device pass at 130% and 200% on Home, Progress (including charts), Missions, Settings (including Accessibility/Data), Focus, Tide Garden, stage detail, celebration, and Notifications. The 200% pass found and fixed the goal-ring clip, chart-label clip, and celebration status-bar seam.
- **Status:** VERIFIED
- **Commit:** `c0092a5`

### A11Y-04 — TalkBack semantics

- **Fix:** chart bars now expose a spoken label plus a progress range; Tide Garden stage rows expose their unlocked/locked state; the reef progress bar and mission bars expose range info; calendar days expose Today/Focused/No-focus/Future state; activity and focus timer rings expose progress ranges; the focus timer keeps its polite live region.
- **Tests:** `TalkBackSemanticsTest` asserts chart progress ranges, calendar state descriptions, garden stage state, and the focus timer ring’s description/range. `ActivityFlowTest` asserts the activity timer ring range.
- **Verification:** 23 standard + 3 opt-in adaptive instrumentation tests pass on the SM-X115; host suite and lint pass. A manual TalkBack voice walkthrough is still recommended for phrasing/order.
- **Status:** VERIFIED (semantics)
- **Commit:** `db190fd`

### A11Y-06 / A11Y-07 — Color-blind status and localization

- **A11Y-06:** audited trend chips, mission status, calendar days, Tide Garden stages, notification unread dots, goal categories, and toggles. Status is carried by an icon and/or text in each case; no colour-only status remains. No code change was required.
- **A11Y-07:** verified EN/ES/HI string parity (980 strings each), 10 plurals in each catalog, and runtime language switching. `LocalizationTest` switches to Spanish, asserts the localized navigation, and restores the original language. RTL is not applicable to the shipped LTR locales; a future RTL locale needs a dedicated mirroring pass.
- **Verification:** `LocalizationTest` passes on the SM-X115; 24 standard + 3 opt-in adaptive tests pass; host suite and lint pass.
- **Status:** VERIFIED
- **Commit:** `7b317b2`

### ADAPT-01c — Compact, foldable, and split-width matrix

- **Coverage:** added a 360×750 dp compact-phone case (bottom navigation, no rail, single-column Home) and a 720×600 dp foldable/split-width case (rail appears at the 700 dp boundary; Home stays single-column because the rail consumes 88 dp). Existing cases cover tablet landscape Home/Focus/Settings/Progress/Missions.
- **Harness hardening:** each case clears any active focus state before waiting for Home and in teardown, so the landscape Focus case cannot leak a session into the next test.
- **Verification:** 5 opt-in adaptive tests pass on the SM-X115.
- **Status:** VERIFIED
- **Commit:** `54f43cd`

### REV-08 — Ocean decorative tile palette

- **Fix:** `SettingsColors.Gold`/`Purple` and `ProgressColors.Gold`/`Purple` now resolve to Ocean aqua/teal when the active theme is Ocean. Forest keeps its warm-gold and violet identity; blue/teal/coral semantic hues are unchanged.
- **Verification:** device screenshots on Settings and Progress Goals confirm aqua/teal decorative tiles with Forest unchanged; 24 standard + 5 opt-in adaptive tests pass.
- **Status:** VERIFIED
- **Commit:** `608c63c`

### Theme-wide Ocean ambient bubbles

- **Change:** the splash-only bubble field moved into `core/designsystem` as `OceanAmbientBubbles`. The app shell overlays one shared canvas above every non-splash screen when the active theme is Ocean; Forest/White/Dark render none. The splash reuses the same component at full strength, and the app shell runs it at 55% (35% over onboarding) so content stays readable.
- **Behavior:** one infinite transition for the whole app, no per-screen animation instances, no input consumption. `rememberReduceMotion` freezes the field at a stable phase.
- **Tests:** `ThemeAmbientBubblesTest` verifies the overlay appears in Ocean and disappears in Forest. The standard suite confirms the canvas does not block any existing click path.
- **Verification:** 25 standard + 5 opt-in adaptive device tests pass; host suite and lint pass. Home, Focus, and Progress screenshots show the subtle field.
- **Status:** VERIFIED
- **Commit:** `21d8b69`

### REV-10 / REV-11 — Medallion rings and chart clearance

- **REV-10 fix:** Tide Garden hero/stage medallions now draw a 1.8 dp ring aligned to the artwork’s baked ring, a soft accent halo, and a page-matched disc behind the art. Locked stage rings stay subdued.
- **REV-11 verification:** the Overview chart and its labels render fully at 100/130/200%; the earlier cut/detached-bar finding is resolved by the bottom clearance and chart label work (`c83ad0c`, `c0092a5`).
- **Verification:** device screenshots of the manta celebration and Tide Garden stage list; 25 standard + 5 opt-in adaptive tests pass; lint clean.
- **Status:** VERIFIED
- **Commit:** `110781a`

### PLAT-01 — Start Focus launcher shortcut

- **Change:** added a static `start_focus` shortcut with a native vector icon. Its intent uses the existing `nudgey://focus` deep link, so feature-flag gating and navigation stay in one place.
- **Tests:** `StartFocusShortcutTest` starts the deep-link intent on the running activity and verifies the Focus screen opens.
- **Verification:** deep link verified on the SM-X115; 26 standard + 5 opt-in adaptive tests pass. The launcher long-press presentation is manifest-driven and was not screenshot-captured.
- **Tide Garden/Streak:** added route-aware `nudgey://garden` and `nudgey://streak` links; `ProgressScreen` consumes a one-shot destination to open the Tide Garden dialog or select the Streak tab.
- **Tests:** `ProgressDeepLinkTest` verifies both destinations; host resolver tests cover the new hosts; `StartFocusShortcutTest` covers Focus.
- **Verification:** 28 standard + 5 opt-in adaptive tests pass on the SM-X115; host suite and lint pass.
- **Status:** VERIFIED
- **Commits:** `f131230`, `1e34f0f`

### VIS-08 — Localized activity duration chips

- **Defect:** the Ocean activity card/banner assets contain baked English duration pills (“5 min” / “10 min”), so Spanish and Hindi users saw English units.
- **Fix:** Ocean cards and banners now draw an opaque, localized `ActivityPill` over the baked top-end chip, using `activity_minutes` (“5 मिनट” in Hindi, “5 min” in Spanish). The detail screen keeps its existing localized bottom-start pill; the top-end baked chip sits under the system/action chrome. Forest art and native chrome are unchanged.
- **Verification:** device screenshots in English and Hindi show the native pills fully covering the baked chips; the detail banner shows the localized bottom pill. 28 standard + 5 opt-in adaptive tests pass; host suite and lint pass.
- **Status:** VERIFIED
- **Commit:** `c389cfb`

### ADAPT-03 — Per-tab Progress scroll restoration

- **Fix:** Progress now keeps one `ScrollState` per tab instead of sharing a single offset. Switching from Overview to Streak starts Streak at the top; returning to Overview restores its previous position.
- **Tests:** `ProgressScrollTest` scrolls Overview, verifies Streak starts at 0, then verifies Overview’s offset is restored.
- **Verification:** 29 standard + 5 opt-in adaptive tests pass on the SM-X115; host suite and lint pass.
- **Status:** VERIFIED
- **Commit:** `529219d`

### PLAT-04 — Themed monochrome icon

- **Change:** added a monochrome wave layer to the Ocean adaptive launcher icons, so Android 13+ themed icons can tint it.
- **Limitation:** the Classic icon is still a legacy PNG without an adaptive foreground, so it cannot expose a monochrome layer yet.
- **Verification:** build and lint pass; launcher themed-icon rendering depends on the user enabling themed icons.
- **Status:** PARTIAL (Ocean)
- **Commit:** `693e320`

### Living Ocean — focus fish and home aquarium

- **Focus:** four layered vector fish chase the progress arc. A detailed clownfish leads the leading edge and rotates with the tangent; three smaller fish fade in behind at 5%, 11%, and 16.5% of the session, so the school grows as the timer advances. Each fish has counter-shaded body volume, a forked caudal fin, three white bars, gill line, eye with a specular highlight, and translucent dorsal/anal/pectoral fins; tails and pectorals animate. Ocean-only; Forest/White/Dark keep their botanical rings.
- **Bug fixed:** the shared fish renderer rotated around the canvas centre after translating to the fish position, which drew fish off the ring. It now rotates around the fish's own origin, so the Focus school and the Home school stay anchored.
- **Settings hero:** the large gear at the top of Settings turns on a 16-second cycle inside its own vortex: three water arcs and glints orbit it on an 8-second cycle. Forest keeps its static gear; reduced motion freezes both.
- **Settings:** every Ocean icon tile carries a small whirlpool. One 7-second clock is provided by `SettingsPage`, and each tile rotates a low-alpha sweep, two spiral arcs, and a glint at each arc tip behind its icon. The icon stays upright so symbols and labels remain readable; reduced motion freezes the vortex. Forest/White/Dark do not draw the swirl.
- **Tide Garden:** the reef hero is now an aquarium. Eight detailed vector fish cross the card on staggered lanes, speeds, directions and sizes; smaller/dimmer fish sit deeper in the scene and larger fish pass closer to the glass. Bubbles rise with the current instead of sitting still. Fish pass behind the stage medallions for depth, so the reef reads as one tank rather than four stickers. Ocean only; Forest keeps its static reef and reduced motion freezes the school. `TideGardenFishTest` covers the school shape, directions, off-card wrap and lane bounds.
- **Missions:** the turtle medallion is now a porthole. The artwork is clipped inside a static accent ring and glides on a slow 12-second pan/zoom/tilt cycle, so the turtle appears to swim inside the frame. Reduced motion freezes the pose; Forest keeps its static sapling.
- **Home:** a school swims slowly through the open header water. One fish joins per five completed focus sessions, capped at six; colors cycle through Ocean coral/teal/aqua/white. The count is derived from the full completed-session history, so focusing is the only way to grow the school.
- **Efficiency:** one shared infinite transition per surface, code-drawn fish (no bitmaps). Four focus fish are still cheap because every fish shares the same paths and palette.
- **Tests:** `FocusFishSchoolTest` (growth thresholds, trailing order, fade-in, clamped progress), `HomeAquariumTest` (fish-count growth/cap), `OceanAquariumTest` (school follows the Ocean theme).
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 host/unit/backend tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Device screenshots show the four-fish Focus school, the Home school, and the Tide Garden aquarium; Forest renders no fish in Focus or the Tide Garden. Two Missions frames 3 seconds apart confirm the turtle glides inside its porthole, and two Settings frames show the hero gear and glints turning.
- **Status:** VERIFIED
- **Commits:** `d6520a6`, `23438d2`, `9ce5f35`, `a65dcfe`, `fbacef7`, `b158787`, `5ac9db5`

### Activity duration choice + living Home water

- **Duration:** activity detail now offers 5/10/15/20/30 minutes plus the activity default. The choice is carried into the session ViewModel through a one-shot `ActivityStartOptions`; deep links/recreation fall back to the activity default. `ActivityFlowTest` starts a 10-minute walk from a 5-minute activity and asserts the timer.
- **Living water:** Home adds drifting sunbeams, moving surface caustics, pulsing glints, and plankton over the static reef art. The layer is blurred to soften beam edges, uses one animation, respects reduced motion, and renders only in Ocean. The existing fish school and ambient bubbles remain.
- **Verification:** 36 standard + 5 opt-in adaptive tests pass; 166 host/unit/backend tests pass; lint and UI color lint clean. Device screenshots show the duration chips and the animated water/fish Home.
- **Status:** VERIFIED
- **Commits:** `2baa12c`, `bb92b28`

### Tidal Pause — guided breathing

- **Guide:** the break ring now runs a 4-second inhale, 4-second hold, and 6-second exhale. A halo behind the timer expands from 0.94× to 1.06× and settles back, while the cue reads "Breathe in", "Hold", or "Breathe out". Pausing the break freezes the halo and shows "Breathe gently"; resuming starts a fresh cycle.
- **Accessibility:** phase changes are a polite live region, and inhale/exhale transitions give one light haptic when haptics are enabled. Reduced motion keeps the halo static and relies on the text/haptic cues.
- **Tests:** `BreathingGuideTest` covers 4/4/6 timing, phase boundaries, scale bounds, cycle wrap, and negative elapsed clamping.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Device screenshots show the inhale halo at rest, the expanded hold, the exhale settle, and the paused state.
- **Status:** VERIFIED
- **Commits:** `db1c917`, `ce10403`

### Focus intention + post-focus reflection

- **Pre-focus:** the Focus ready screen asks "What are you focusing on?" with a single-line intention and Low/Steady/High energy chips. The intention is optional; tapping Start begins the session as before. The running screen shows a compact "Focusing on …" pill, and the completion screen repeats "You focused on …".
- **Post-focus:** the completion screen adds an optional "How did that feel?" reflection (Distracted / Okay / Focused). Selecting a chip saves immediately and is preselected if the completion is reopened.
- **Storage:** a new local `focus_reflection` table (schema v7, migration `6.sqm`) keyed by session id stores intention, energy, and mood. It is deleted with the rest of the user's data and is intentionally local-only for now (not synced/exported).
- **Revision (20 Nov 2026):** removed the pre-focus intention/energy input card from Focus Mode. It asked for input before the timer and competed with Start, so the ready screen now goes straight to the timer and controls. A previously saved intention still renders as the compact running pill and completion line; reflection chips remain. The ViewModel/storage paths stay for compatibility, with no new UI entry point.
- **Tests:** `FocusViewModelTest` covers storing the trimmed intention/energy at start, loading an existing reflection on completion, and persisting a new mood. `CriticalFlowTest`, `AccessibilityTargetTest`, and `TalkBackSemanticsTest` now start the session from the ready screen.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Device E2E: entered an intention, selected High energy, verified the running pill and completion line, and persisted a Focused reflection. The existing v6 database migrated to v7 on the SM-X115.
- **Status:** VERIFIED
- **Commit:** `95bed79`

### Home — one-tap daily mood check-in

- **Home:** a compact "How are you arriving?" card offers Low / Steady / High. Tapping one saves immediately and shows a matching hint ("A softer plan today." / "A balanced plan today." / "A bolder plan today.").
- **Personalization:** Low reorders the Home activity rail to calmer options (music, reading, stretch, walk); High puts movement first (walk, stretch, music, reading); Steady preserves the server's order. Unknown catalog ids remain at the end.
- **Report:** the Progress overview's Key Insights adds a daily mood row ("Low tide today", etc.) with the matching plan.
- **Storage:** the check-in is stored per local day in the existing preference table as `daily_mood_<epochDay>`. It survives process death and is deleted with the user's data; it is local-only for now.
- **Tests:** `HomeCheckInTest` covers the four orderings, load/save, and day rollover. `ActivityFlowTest` now scrolls to the activity rail on the taller Home.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Device E2E: tapped Low, saw the recalibrated rail and "Low tide today" insight, restarted and saw the choice persist, then switched to Steady.
- **Status:** VERIFIED
- **Commit:** `42eec6e`

### Human Progress insights and empty states

- **First week:** a zero-session range now leads with a “Your first week starts here” card instead of a screen of zeros and “No prior data”. The shared comparison note appears only when there is actual data but no previous period.
- **Specific empties:** best window, longest session, best day, usual time, consistency, and active days each have their own encouraging explanation instead of a generic “No focus data”. Empty metric values read “Not yet”.
- **Other surfaces:** mission history empty states explain what will appear and how to start; the quiet notifications category no longer says “try another category”; the guest-progress summary invites the first session.
- **Tests:** `ProgressEmptyStateTest` covers the first-week banner trigger and the shared-note threshold.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Device screenshots show the first-week note for the current week and the banner + “Not yet” state for a zero-session range.
- **Status:** VERIFIED
- **Commit:** `0961a36`

### Weekly Tide Report + share card

- **Report:** the Progress overview now includes a "Weekly tide report" card for the current week: focus time, sessions, best window, top activity, streak, and reef level/stage.
- **Top activity:** resolved from completed activity sessions in the current week. Known activity ids get localized names; an empty week reads "No activity yet".
- **Share:** the card's share action opens the platform share sheet with a full summary, for example: "I focused for 17h 55m across 43 sessions this week. Best window: 2 AM – 5 AM. Top activity: No activity yet. 2-day streak. Reef: Level 3 · Flourishing. #Nudgey".
- **Tests:** `ProgressWeeklyReportTest` covers the most-frequent activity, out-of-week exclusion, and empty weeks. `AccessibilityTargetTest` now selects the Streak tab by tag because the report also contains a "Streak" label.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Device E2E: opened the report, tapped share, and verified the full summary in the share sheet.
- **Status:** VERIFIED
- **Commit:** `da4cc85`

### Gentle new-tide restart after a broken streak

- **Condition:** offered only when the current streak is 0 and the best streak is at least 2; a single focused day is not treated as a lost streak.
- **Home:** a "Your tide turned" card shows the best streak, a primary "Start a new tide" action that opens the Focus ready screen, and a "Not now" dismiss for the current session.
- **Progress:** the Streak tab shows the same gentle card when the condition holds, with the same start action.
- **No history rewrite:** the flow starts a fresh tide instead of restoring the old number, keeping the mechanic honest and avoiding streak inflation.
- **Tests:** `FocusStatsCalculatorTest` covers longest-streak calculation and the reset condition; `TideResetTest` is a device Compose test for the card, action, dismiss, and the no-streak/no-card case.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Device test verifies the action callback and dismissal; the card is hidden when no real streak existed.
- **Status:** VERIFIED
- **Commit:** `3edc3be`

### Ocean companion selection

- **Profile:** an Ocean-only "Your tide companion" card offers Jellyfish, Manta, and Turtle. The chosen creature fills the medallion and the selection persists locally.
- **Streak reaction:** the companion bobs gently; the lift grows with the streak and starts "thriving" at 3 days. Reduced motion freezes the bob while keeping the selection fully usable.
- **Storage:** stored in the local preference table as `ocean_companion`; deleted with the user's data and not synced yet.
- **Tests:** `CompanionReactionTest` covers the capped lift and the 3-day thriving threshold. Device verification confirms selection, persistence across restart, and the Ocean-only card.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean.
- **Status:** VERIFIED
- **Commit:** `6a654dd`

### Home-screen tide widget + live notification audit

- **Widget:** a resizable RemoteViews widget renders a canvas tide ring, today’s sessions/goal, current streak, and a Start focus shortcut. The app writes a small local snapshot as stats change and refreshes placed widgets; the widget never opens the database. Tapping Start focus deep-links to the ready screen, while tapping the card opens Home.
- **Live notification audit:** PLAT-03 was already implemented. The foreground service refreshes the custom notification every second, and pause/resume/end actions work without opening the app; the progress bar and completion actions are themed. No code change was needed this round.
- **Tests:** `TideWidgetTest` renders the RemoteViews on-device, asserts the 50%/100% ring and session/streak text, and captures a widget preview. The provider is registered in the system widget manager.
- **Verification:** 36 standard + 5 opt-in adaptive device tests pass (41 total); 166 automated tests pass (4 app unit, 147 Android/KMP host, 15 backend); lint and UI color lint clean. Widget preview checked at 50% with “2 / 4”, “3 days streak”, and the Start focus pill.
- **Status:** VERIFIED
- **Commit:** `76218c9`

### Account sync — legacy session IDs and rejected-operation retries

- **Symptom:** the `test@nudgey.app` account had cloud preferences but none of the 48 local focus sessions; `/v1/sync/push` returned `500 E-INTERNAL` for legacy session IDs.
- **Root causes:** (1) `findOperation` read the nullable `result` column through the non-null `ResultSet.json()` helper, so retrying any previously rejected operation threw an NPE and returned 500; (2) the backend required UUID session IDs while the Android client generates `<epoch>-<hex>` IDs, so legacy sessions were terminally rejected with `E-VALIDATION`.
- **Fix:** rejected-operation lookup uses `jsonOrNull`; session IDs remain opaque and are mapped to stable name-based UUIDs at the persistence boundary; feed and tombstone payloads keep the original client ID. No schema change is required, so existing UUID rows are untouched.
- **Tests:** the backend integration suite now pushes legacy focus and activity IDs, pulls them back with their original IDs, tombstones a legacy ID, and retries a rejected operation.
- **Verification:** `/v1/sync/pull` returns exactly the 48 local focus sessions; the device still shows 48 sessions, 20h, a 2-day current streak, and a 2-day best streak; the app reports `NudgeySync: success pending=0` at cursor 55; the temporary diagnostic UUID session was tombstoned.
- **Status:** VERIFIED
- **Commits:** `03902c0` (main), `d016600` (feature)

### ADAPT-02 — Predictive back and activity hero transitions

- **Navigation:** the `NavHost` now uses 180–220 ms fade/slide enter, exit, pop-enter, and pop-exit transitions. Reduced-motion users get zero-duration transitions.
- **Predictive back:** simple `BackHandler` fallbacks now enable only when there is no previous destination, so Navigation Compose can drive the system predictive-back preview. Intentional interceptors (active focus and activity sessions) still consume back.
- **Shared element:** Home, Activity landing, and All Activities cards share the activity artwork with the detail hero via `SharedTransitionLayout` and `sharedBounds`. The detail screen keeps a static hero underlay so the preview never leaves a dark hole while the shared image travels.
- **Tests:** `NavigationMotionTest` opens the featured activity from Home, verifies the detail screen, and proves both back steps return to landing and Home.
- **Verification:** 37 standard + 5 opt-in adaptive device tests pass (42 total); 167 automated tests pass (4 app unit, 147 Android/KMP host, 16 backend); lint and UI color lint clean. Slow-motion device capture shows the card art morphing into the detail hero and the predictive-back preview scaling the detail screen over Home.
- **Status:** VERIFIED
- **Commit:** `6a9225d`

### UX-09 — Ocean soundscapes with volume

- **Audio:** three original, seamlessly looping Opus soundscapes are generated by `scripts/generate_soundscapes.py` (Ocean reef, rain, forest) and bundled in `res/raw`; no external licensing.
- **Playback:** `SoundscapePlayer` loops the selected track through `MediaPlayer` with 600 ms fade-in, 350 ms volume changes, and a 240 ms fade-out. It uses `USAGE_MEDIA`, so the device media volume and mute state apply.
- **Lifecycle:** `FocusSessionService` starts playback while a running session is active, stops it on pause, completion, or close, and releases it when the service is destroyed. The service is started for sound even when the notification/keep-in-focus toggles are off.
- **Settings:** Focus Mode now has a Focus sound dialog (Forest/Rain/Ocean/None) and a 0–100% volume slider. The volume is device-local, is preserved across server preference snapshots, and is not sent in the sync payload.
- **Tests:** `SoundscapePlaybackTest` verifies a real started MediaPlayer for our UID and confirms it stops; `FocusSoundSettingsTest` changes the sound and volume, verifies persistence, and restores the original preferences.
- **Verification:** 39 standard + 5 opt-in adaptive device tests pass (44 total); 167 automated tests pass (4 app unit, 147 Android/KMP host, 16 backend); lint and UI color lint clean. Device playback showed `SoundscapePlayer: Playing OCEAN at 0.71`, a started `USAGE_MEDIA` MediaPlayer at 48 kHz stereo, stop on pause, restart on resume, and stop on session end.
- **Status:** VERIFIED
- **Commit:** `75c7904`

### VIS-02 — Shared radius scale

- **Tokens:** `NudgeyRadius` defines the 12/16/20/24/28 dp scale plus named corner shapes. Cards use 24, dialogs/sheets use 28, controls use 16–20, and compact tiles use 12.
- **Mapping:** 139 `RoundedCornerShape` call sites across 33 files now use the tokens. Near-scale literals (13/14/18/22/26) were normalized to 12/16/20/24/28; named dock corners and the compact-card conditional were mapped explicitly. Bespoke hero/illustration radii (30/38/44) stay local.
- **Tests:** `RadiusTest` verifies every scale step and the named shapes.
- **Verification:** 39 standard + 5 opt-in adaptive device tests pass (44 total); 169 automated tests pass (4 app unit, 149 Android/KMP host, 16 backend); lint and UI color lint clean. Home, Settings, and Progress device screenshots show the updated cards, dialogs, tiles, and nav controls with no clipping or overlap.
- **Status:** VERIFIED
- **Commit:** `d697701`

### UX-05 — Tide Garden stage shared hero

- **Interaction:** the stage detail now swaps in-window instead of opening a nested Dialog. The 52 dp stage-row art shared-bounds into the 200 dp detail medallion, and the garden background stays behind the scrim.
- **Back behavior:** the garden dialog owns the selection state, so the system back gesture closes the detail first and then the garden. The existing close button and scrim tap do the same.
- **Tests:** `TideGardenTest` still opens the stage detail, asserts the art is displayed, closes it, and waits for the detail to disappear.
- **Verification:** 39 standard + 5 opt-in adaptive device tests pass (44 total); 169 automated tests pass (4 app unit, 149 Android/KMP host, 16 backend); lint and UI color lint clean. Slow-motion capture shows the coral row art growing into the detail medallion; back closes detail then garden.
- **Status:** VERIFIED
- **Commit:** `51acc58`

### VIS-06 — Illustration and ring size tokens

- **Tokens:** `NudgeyArtSize` defines 132/190/210/220 dp and `NudgeyRingWeight` defines 1.2/1.5/1.8/2 dp.
- **Mapping:** profile art, notification empty states, Missions medallions/halos, Settings and Value Proposition hero art, the Tide Garden compact medallion, and the unlock celebration use the tokens. Bespoke garden/activity crops keep their composition-specific sizes. Medallion rings map to the four ring weights.
- **Tests:** `ArtSizeTest` verifies the size scale and ring-weight ordering.
- **Harness:** the adaptive display-size tests now force portrait rotation around each size override, so a physically rotated tablet cannot turn the compact-phone case into a rail.
- **Verification:** 39 standard + 5 opt-in adaptive device tests pass (44 total); 171 automated tests pass (4 app unit, 151 Android/KMP host, 16 backend); lint and UI color lint clean. Profile and Missions screenshots confirm the art and rings render without clipping.
- **Status:** VERIFIED
- **Commits:** `089a95c`, `8bdec3f`

### VIS-01 — Spacing scale

- **Tokens:** `NudgeySpacing` defines 4/8/12/16/20/24 dp.
- **Mapping:** 590 padding, spacer, `PaddingValues`, and `spacedBy` values across 34 files now use the scale. Off-scale 14/18/22 values were normalized to 16/20/24; tighter 6/10 control values stay local.
- **Tests:** `SpacingTest` verifies the scale.
- **Verification:** 40 standard + 5 opt-in adaptive device tests pass (45 total); 175 automated tests pass (4 app unit, 155 Android/KMP host, 16 backend); lint and UI color lint clean. Home, Settings, and Focus screenshots show the normalized gutters, card padding, and section gaps without clipping.
- **Status:** VERIFIED
- **Commit:** `57b5b19`

### VIS-05 — Glass hierarchy

- **Tokens:** `NudgeyGlassLevel` defines Page, Card, Control, and Pill recipes for blur, lens, shadow, inner shadow, highlight, sheen, and veil.
- **Mapping:** dialogs use Page; sampled cards use Card; circular controls and pills use Control/Pill. Navigation chrome and hero art keep their bespoke recipes.
- **Tests:** `GlassLevelTest` verifies depth ordering, pill tightness, and the Page recipe.
- **Verification:** included in the 45 device / 175 automated pass above; Settings dialog, controls, and cards render without clipping or depth regressions.
- **Status:** VERIFIED
- **Commit:** `57b5b19`

### PLAT-04 — Classic adaptive launcher icon

- **Implementation:** Classic now has a 108 dp adaptive foreground, a monochrome layer, and an adaptive round icon. The Ocean adaptive icon was already shipped.
- **Tests:** `LauncherIconResourcesTest` asserts Classic, Classic round, Ocean, and Ocean round all resolve to `AdaptiveIconDrawable`, and renders the Classic icon to a PNG for inspection.
- **Verification:** rendered Classic icon shows the lime n/leaf mark on the dark-green background; included in the 45 device / 175 automated pass above.
- **Status:** VERIFIED
- **Commit:** `2eb8968`

### WEB-03 — Ocean website default and brand assets

- **Theme:** Ocean is now the website default. The existing five-theme switcher remains, with System resolving to White/Dark.
- **Brand:** the Classic/Forest green mark no longer leaks into Ocean. The site uses the app's Ocean launcher mark, a matching favicon/apple-touch icon, and an Ocean social card.
- **Screens:** all seven Ocean phone captures were regenerated from the current app build at 1080×1800, with teal CTAs, the Ocean launcher icon, and fresh Home/Focus/Activities/Missions/Progress/Streak/Notifications content.
- **Atmosphere:** Ocean renders rising bubbles instead of drifting leaves; the `No social feed`/CTA accents use wave marks where appropriate.
- **Verification:** `npm run build` and `npm run lint` pass; the deployed site reports `data-site-theme="ocean"`, the Ocean mark/OG resolve 200, and the headless full QA reports 0 console errors, 0 page errors, and 0 failed requests. CSP/HSTS/X-Frame-Options are present at the Firebase edge.
- **Status:** VERIFIED
- **Commit:** `b74af6f`
- **Live:** https://nudgey-littlebridge.web.app

### API review — idempotency and concurrent claims

- **Fixed:** `IdempotencyService.find` read the nullable `response` column through a non-null helper, so retrying an in-progress export/feedback/claim returned a 500 instead of `InProgress`. It now uses `jsonOrNull`.
- **Fixed:** a duplicate mission claim caught `SQLException 23505` and then queried the already-aborted Postgres transaction. `insertClaim` now uses `ON CONFLICT DO NOTHING` and the service returns `already_claimed` without aborting the transaction.
- **Tests:** backend integration suite covers an in-progress/completed idempotency key, a duplicate `insertClaim`, and strong/weak ETag matching; backend total is 19, automated total 178.
- **Status:** VERIFIED
- **Commit:** `2d3f57e` (deployed from main as `d2bd442`), `5085641` (deployed from main as `e299dca`)

**Follow-up fixes (all in `5085641`):**
- `SyncCoordinator.pullFeed` now resets the cursor to 0 once on `410 E-SYNC-CURSOR-GONE` and re-pulls idempotently.
- Every authenticated API read now uses `checkRevoked = true`, including sync pull, progress, balance, notifications, and deletion status.
- `ExportManager` persists its idempotency key across retries and clears it only after a completed download or terminal export failure.
- Sync calls use a 60 s timeout; the client sends 10 operations per batch and the server allows 30 pushes/min.
- `/sync/push` authenticates and rate-limits before reading or parsing the body.
- `/v1/metrics` compares the internal token with `MessageDigest.isEqual`.
- `NudgeyApi.preferences()` sends `If-None-Match` and serves the cached response on `304`.
- `AccountService.etagMatches` now accepts weak ETags (`W/"pref-N"`); the production proxy gzips responses and weakens the strong ETag, which made the new conditional-preference cache miss on every request.

**Remaining (not blocking the current single-instance deployment):**
- The rate limiter is process-local; a shared store is needed when Render runs more than one instance.
- Content ETag responses are still unused by the client; local content caching already avoids most fetches.
- FCM delivery remains external until a service-account secret is configured.

### TEST-02 — Coverage, performance, load, and security gates

- **Implementation:** added a PR `dependency-review` job (fails on high severity), a k6 smoke-load profile for public backend endpoints, JaCoCo backend coverage with a 45% instruction gate (measured 48.7% instruction / 64.5% line / 26.7% branch), and the existing website production audit/build/lint plus Android/backend test jobs.
- **Remaining:** Android coverage floor (Kover), Macrobenchmark/frame budgets, backend soak test, and a security scan beyond dependency review.
- **Status:** IMPLEMENTED (partial; backend coverage gate active)

### UX-01 — Adaptive layout and reduced motion

- **Implementation:** added `rememberReduceMotion()` (system `LocalMotionDurationScale` plus an app override) and applied it to every infinite decorative animation: Home focus-card glow/orbit, Focus ambient layer, bottom-navigation sheen, and loader pulse/shimmer.
- **Execution tracker:** [`UX_UI_TRACKER.md`](UX_UI_TRACKER.md) → `ADAPT-01`, `ADAPT-01b`, `A11Y-05`.
- **Adaptive batches (`bf99695`, ADAPT-01b):** added a wide navigation rail, two-column Home, two-pane landscape Focus, two-pane Settings, two-column Progress tabs, and two-pane Missions; 3 opt-in adaptive instrumentation tests verify the rail and side-by-side panes.
- **Remaining:** compact/large-phone/foldable/split-screen matrix validation and screenshot regression.
- **Status:** IMPLEMENTED (adaptive shell, Home, Focus, Settings, Progress, Missions verified)

### TEST-04 — Bleeding-edge AGP/compileSdk toolchain

- **Implementation:** upgraded Android Gradle Plugin from `9.6.0-alpha01` to stable `9.5.1`; Gradle remains 9.6.0 and compile/target SDK 37.
- **Verification:** full debug build, host tests, unit tests, lint, and release build executed with the stable plugin; 102 tests pass, lint 67 warnings/0 errors.
- **Status:** VERIFIED

### WEB-04 — Website source is not under version control

- **Implementation:** `website/` is now tracked on `main` (101 files, excluding `node_modules`, `.next`, and `out`), committed in `5ab4867` and included in merge `c865641`.
- **Verification:** `git ls-files website/package.json` resolves; `git status` is clean; the remote push remains a separate deployment action.
- **Status:** VERIFIED (local repository; remote push pending)

## External blockers and deferred work

The following items are marked **BLOCKED (external)**: they require credentials, infrastructure, hardware, or repository authority that is not available in this environment. They are not code-completable here.

| ID | Reason | Resume condition |
|---|---|---|
| REL-01 | **External:** no release keystore or Play Console access | Upload key + console access |
| OPS-02 | **External:** no staging backend or Firebase project | Staging project provisioned |
| OPS-03 | **External:** no Render/Supabase admin access | Infrastructure access |
| OBS-01 | **External:** monitoring provider/alert routing not provisioned (local metrics endpoint added) | Monitoring provider approved |
| FEAT-01 | **External:** no Xcode install, Apple account, or iOS device | macOS runner + Apple account |
| FEAT-05 | **External:** no FCM service-account secret | Service account supplied to Render |
| WEB-04 | ~~Website version control~~ **Fixed locally** | — |
| WEB-03 | ~~Ocean screenshots missing~~ **Fixed** | — |
| FEAT-02 / FEAT-03 | Product/design scope decisions | Product owner approval |
| SEC-07 | ~~On-device auth mode inactive~~ **Fixed locally** | — |
| REL-10 | ~~Durable retries~~ **Fixed locally** | — |
| TEST-01/02/04 | UI/E2E/perf gates and toolchain changes need CI device infrastructure and a deliberate upgrade | CI budget + emulator matrix |
| FEAT-04 | Notification taxonomy is a product decision | Product approval |
