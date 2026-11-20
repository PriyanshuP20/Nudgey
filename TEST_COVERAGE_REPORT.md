# Nudgey — Test Coverage Report

**Date:** 21 November 2026
**Scope:** Android/KMP host and JVM tests, backend tests, website verification, and device smoke testing executed during remediation and the 1.0.0 release build.

## 1. Summary

| Surface | Automated tests | Result |
|---|---:|---|
| Android app unit tests (`:app:testDebugUnitTest`) | **19** | PASS |
| Android/KMP host tests (all modules) | **178** | PASS |
| Backend (JVM, embedded PostgreSQL) | **30** | PASS |
| **Total automated tests executed** | **227** | **0 failures, 0 errors** |
| Android instrumentation (`:app:connectedDebugAndroidTest`) | 45 baseline (18 Nov) | PASS on SM-X115 |
| Launcher icon + device identity suites | 6 | PASS on SM-X115 (21 Nov) |
| Release build smoke | 1 build | PASS: signed APK installed; Home/Settings/Progress; no FATAL/ANR |
| Play release E2E (sign-in, sync, export, delete account) | 1 sign-off | PASS (21 Nov) |
| Website build/lint/audit | 3 checks | PASS |
| Website Ocean build, CSP/runtime QA (headless Chrome) | 1 scenario + full QA | PASS: 0 console/page/request errors |

A full instrumentation re-run was attempted on 21 Nov but the tablet was dozing on the lock screen:
36 Compose tests reported `No compose hierarchies found`, 5 opt-in tests were skipped, and 11 passed.
That is an environment failure, not a code failure — re-run on an unlocked device before relying on it.

No Android coverage percentage is reported because the project has no Kover/JaCoCo instrumentation.

**Backend coverage (JaCoCo, measured 21 Nov):** 49.5% instruction, 71.2% line, 27.3% branch. CI enforces a **45% instruction** floor via `jacocoTestCoverageVerification`.

## 2. Test inventory by module

From the latest `**/build/test-results/**/TEST-*.xml`:

| Module / suite | Tests |
|---|---:|
| `:app` (`testDebugUnitTest`) | 19 |
| `backend` (`BackendIntegrationTest`, `AppConfigTest`, `RateLimiterTest`, `MetricsRegistryTest`) | 30 |
| `:core:auth` | 18 |
| `:core:data` | 12 |
| `:core:designsystem` | 26 |
| `:core:domain` | 2 |
| `:core:featureflags` | 17 |
| `:core:localization` | 5 |
| `:core:navigation` | 6 |
| `:feature:activities` | 18 |
| `:feature:auth` | 6 |
| `:feature:focus` | 35 |
| `:feature:home` | 9 |
| `:feature:notifications` | 7 |
| `:feature:progress` | 17 |
| **Total** | **227** |

## 3. Coverage added during remediation

| Finding | New or updated tests | Cases |
|---|---|---|
| SEC-03 | `AppConfigTest` | production+dev refused, production allowed, dev+dev allowed |
| REL-04 | `FocusSessionManagerTest` | forward wall-clock jump, reboot fallback, backward jump clamp |
| REL-06 | `BackendUpdatePolicyRepositoryTest`, `UpdateGateTest` | cache on success, offline fallback, flag-disabled fallback, empty config, no cache; dotted-version comparison |
| REL-08 | `BackendIntegrationTest` | `/healthz` reports live DB state; `/readyz` reports DB + auth |
| VIS-02 | `RadiusTest` | 12/16/20/24/28 tokens and named shape corners |
| VIS-06 | `ArtSizeTest` | 132/190/210/220 art sizes and ordered ring weights |
| VIS-01 | `SpacingTest` | 4/8/12/16/20/24 spacing scale |
| VIS-05 | `GlassLevelTest` | glass depth ordering and pill tightness |
| PLAT-04 | `LauncherIconResourcesTest`, `DeviceIdentityTest` | Classic/Ocean adaptive and round icons render; forest artwork inset to the visible viewport; monochrome inside the safe zone; Android ID → UUIDv5 is stable and well-formed |
| Sync IDs | `BackendIntegrationTest` | legacy focus/activity IDs are mapped to stable UUIDs, pulled back verbatim, and tombstoned; rejected ops retry without 500 |
| REL-09 | `RateLimiterTest` | limit/window reset, independent buckets, idle eviction, bounded churn |
| SEC-01 | `EncryptedPayloadCodecTest` | encrypted round-trip, legacy plaintext migration, corrupt payload fails closed, wrong key fails closed |
| SEC-07 | `AndroidPbkdf2PasswordHasherTest`, `LocalAuthProviderMigrationTest` | PBKDF2 round-trip, unique salts, legacy SHA verifier, upgrade-on-sign-in, no fake token |
| OBS-01 | `MetricsRegistryTest` | route normalization, request/error/status aggregation |
| TEST-01 | `AppLaunchTest`, `CriticalFlowTest`, `ActivityFlowTest`, `AccessibilityTargetTest`, `LayoutRegressionTest`, `FocusCompletionTest`, `ThemeAndIconPreferenceTest`, `NotificationFeedbackTest`, `TideGardenTest` | launch; onboarding; focus start/pause/resume/cancel end/confirm end; back; recreation; backgrounding; duplicate start; activity detail/session/end/recreation/duration override; 48 dp target bounds; completion; layout regressions; theme/icon preferences; notification undo; Tide Garden detail |
| ADAPT-01 | `AdaptiveLayoutTest` (opt-in) | compact phone, foldable/split-width rail boundary, landscape navigation rail, two-column Home, two-pane Focus/Settings/Progress/Missions; requires `-e adaptive true` because it overrides display size |
| UX-03 | `NotificationsViewModelTest`, `ThemeAndIconPreferenceTest` | permission refresh reconciliation; theme selection applies; launcher icon read-back |
| UX-04 | `NotificationFeedbackTest`, `NotificationsViewModelTest` | clear-all undo restores the snapshot on device; empty clear is a no-op |
| UX-06 | `TideGardenCelebrationTest`, `TideGardenTest` | celebration thresholds trigger once; stage detail sheet opens on device |
| TEST-01b | `NotificationsViewModelTest`, `ActivityCompletionViewModelTest`, `FocusViewModelTest` | permission reconciliation and persisted “Not now”; completion load/stats/favorite failure; timer progression without early completion |
| A11Y-05 | `AccessibilityPreferencesTest` | reduce-motion and haptics toggles round-trip on SM-X115 |
| A11Y-01 / A11Y-08 | `ProgressLayoutTest` | metric cards and charts scale to 130–200% text; repeated no-prior notes collapse |
| A11Y-04 | `TalkBackSemanticsTest`, `ActivityFlowTest` | chart/calendar/garden/timer state and progress semantics |
| A11Y-07 | `LocalizationTest` | EN→ES runtime switch and language restoration |
| VIS-09 | `ThemeAmbientBubblesTest` | Ocean ambient bubble overlay follows the theme |
| PLAT-01 | `StartFocusShortcutTest`, `ProgressDeepLinkTest` | focus, garden, and streak shortcut intents open the right surface |
| ADAPT-03 | `ProgressScrollTest` | per-tab scroll offsets are independent and restored |
| VIS-10 | `HomeAquariumTest`, `OceanAquariumTest` | fish count growth/cap and Ocean-only school |
| VIS-11 | `OceanAquariumTest` | living-water layer follows the Ocean theme |
| VIS-12 | `FocusFishSchoolTest` | fish school grows, trails the lead, fades in, and clamps progress |
| VIS-16 | `TideGardenFishTest` | Tide Garden school directions, lanes, off-card wrap |
| UX-02 | `BreathingGuideTest` | 4/4/6 breathing phases, ring scale bounds, wrap and clamping |
| UX-01 | `FocusViewModelTest` | pre-focus intention/energy saved; completion loads and saves reflection |
| UX-08 | `HomeCheckInTest` | mood ordering, load/save, day rollover |
| UX-12 | `ProgressEmptyStateTest` | first-week banner trigger and shared empty-note threshold |
| UX-07 | `ProgressWeeklyReportTest` | top activity by week, out-of-week exclusion, empty week |
| UX-11 | `FocusStatsCalculatorTest`, `TideResetTest` | broken-streak condition, card action, dismiss, no-streak case |
| UX-10 | `CompanionReactionTest` | streak-scaled lift cap and thriving threshold |
| PLAT-02 | `TideWidgetTest` | widget ring at 50/100%, sessions/streak, rendered preview |
| UX-05 | `TideGardenTest` | stage row art → in-window detail medallion; close returns to the garden |
| ADAPT-02 | `NavigationMotionTest` | activity card → detail → two back pops return to landing and Home |
| UX-09 | `SoundscapePlaybackTest` | Ocean loop reaches a started MediaPlayer and stops cleanly |
| UX-09 | `FocusSoundSettingsTest` | sound choice and volume persist, then restore |
| A11Y-02 | `PaletteContrastTest` | WCAG AA ratios for primary/secondary/tertiary text, nav labels/icons, focus disclaimer |

Removed tests: the dead sample `PostRepositoryImplTest` (3 cases) was deleted with its production pipeline (ARCH-01).

## 4. Workflow coverage

| Workflow | Coverage | Evidence |
|---|---|---|
| Focus start/pause/resume/complete | Host tests (`FocusSessionManagerTest`, `FocusViewModelTest`) + `CriticalFlowTest` on SM-X115 | Host + 6 device flows pass |
| Activity discovery/session/end | `ActivityFlowTest` on SM-X115 | Home quick pick → detail → session → pause/resume → cancel/confirm end; recreation; duplicate start |
| Focus process-death recovery | Host tests with monotonic anchor + boot id | 3 new cases pass |
| Focus foreground service | Static build + manifest inspection | Service start guarded; lint clean |
| Break reminder after reboot | Manifest + code inspection | `FocusBootReceiver` + `BOOT_COMPLETED` present |
| Update policy / forced update | Repository + version-comparison tests | 8 cases pass |
| Auth payload at rest | Unit tests + device prefs inspection | Device file shows `v1:` ciphertext |
| Google/password account linking | `LoginViewModelTest`, `DefaultAuthRepositoryTest`, `GoogleLinkDialogTest` | Collision opens a password link prompt; success links Google; wrong password stays on the prompt |
| Analytics consent | Manifest + UI code + device default | No ad-ID permissions; consent unset by default |
| Rate limiting | Unit tests | Window, eviction, bound |
| Backend health semantics | Integration test | `/healthz` DB state `ok` against embedded PostgreSQL |
| Backend auth/sync/content/deletion | Integration tests | 30 backend integration cases pass; idempotency retry, claim-conflict, weak ETag, admin roles/registry/drafts/publish/rollback, force-update/maintenance, and device token rebinding included |
| App launch/render smoke | Instrumentation on SM-X115 | 45-test baseline passed 18 Nov; 21 Nov full re-run blocked by the tablet sleeping on the lock screen; 6 targeted icon/device tests pass |
| Production account E2E | Release sign-off against production | Sign-in, sync, export, and delete-account passed with a real Firebase user (21 Nov) |
| Adaptive landscape | Opt-in instrumentation on SM-X115 | 5 tests pass; display override resets to physical 800×1340 |
| Accessibility targets | Instrumentation on SM-X115 | 48 dp bounds for Home/Focus/Settings/Missions/dialog/calendar/favorite controls |
| Accessibility contrast | Host test | 4 palette contrast tests pass |
| Backend metrics endpoint | Unit + integration | 2 metrics tests + authorized/denied route checks |
| Reduced motion | Build + static; device animator-scale check | Infinite decorative animations snap when motion is disabled |
| Website upgrade | Two clean builds, lint, audit | 0 advisories in production deps |
| Website headers/CSP | Firebase Hosting emulator + headless Chrome | Headers present; theme switching and reload pass; no console errors |

## 5. What is still not covered

- Screenshot regression, split-screen/foldable matrix, and automated runtime-permission grant/revoke (requires an out-of-process harness because it kills the app process).
- A clean full instrumentation re-run on an unlocked SM-X115; the 21 Nov attempt was blocked by the lock screen.
- Large-font layout and form-validation UI tests.
- Instrumentation tests for theme switching, notification permission, foreground-service restrictions, Doze, DND, and boot behaviour.
- Screenshot regression across Forest/Ocean/White/Dark and font scales.
- End-to-end sync between the app and a staging backend with a real Firebase user.
- Revoked-token behaviour on each protected route (requires a real Firebase account/token).
- Backend load, soak, concurrency, and security testing.
- iOS build or device tests (no Xcode/iOS shell).
- Database migration tests against a previously released schema (no prior release exists).
- Website automated test script in `package.json`; current verification is manual/scripted outside CI.

## 6. Commands executed

```bash
./gradlew :app:assembleDebug testAndroidHostTest :app:testDebugUnitTest
./gradlew :app:lintDebug :app:assembleRelease
./gradlew :app:connectedDebugAndroidTest
cd backend && ./gradlew test --rerun-tasks
cd website && npm ci && npm run build && npm run build && npm run lint && npm audit --omit=dev
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.littlebridge.nudgey/.MainActivity
adb shell run-as com.littlebridge.nudgey cat shared_prefs/nudgey_auth.xml
```

## 7. Residual quality risk

The automated suite is strong on domain logic and backend integration but still thin on UI/platform behaviour. `1.0.0` (`versionCode 3`) is live on Play (tag `v1.0.0`); keep the remaining UI/platform gaps in the post-launch hardening plan until a clean device re-run and a staging E2E path exist.
