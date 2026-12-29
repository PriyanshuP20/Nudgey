# Tiered instrumented UI tests

Nudgey has 140 `@Test` methods across 58 instrumented test classes. Running all
of them on every change is slow, needs a physical device for some cases, and
mutates global device state. This suite groups them by priority so a change
runs only the tiers that can plausibly be affected.

The tier map has one source of truth:
[`scripts/ci/ui_test_tiers.py`](../scripts/ci/ui_test_tiers.py). The wrapper
[`scripts/ci/run_ui_test_tier.sh`](../scripts/ci/run_ui_test_tier.sh) reads it.
Contract tests in `scripts/ci/tests/test_ui_test_tiers.py` fail when a new test
class is left unassigned or a tier lists a class that no longer exists.

## Tiers

| Tier | Size | What it covers | When to run |
|---|---|---|---|
| `p0` | 7 methods | App launch, onboarding entry, focus start/pause/resume/cancel, duplicate-start guard, one deep link, one activity quick-start | **Every PR that touches app/feature/core code**, and before merge |
| `p1` | 12 classes | Critical flows: sessions across recreation/backgrounding, activity pause/resume/cancel, focus completion, app-gate overlay, notification undo, Google link collision, deep links, navigation motion, backup data integrity | Any change to navigation, session lifecycle, auth, notifications, app gate, or data import |
| `p2` | 24 classes | Preferences, localization, offline banner, App Limits discovery, progress scroll, tide garden/reset/widget, empty states, app-gate repository, Emberlands/Fire identity and discovery, Home weekly header | Changes to a specific feature or preference screen |
| `p3-core` | 18 classes | Touch target sizes, TalkBack semantics, keyboard focus, RTL, undo snackbar, haptics, layout-overlap regressions, launcher icon artwork, ambient theme art, Emberlands gallery/embers, fold posture composables, Ocean onboarding art | UI/layout/theming changes; nightly |
| `p3-device` | 3 classes | Reduced motion (global animator scale), soundscape media playback (`dumpsys audio`), device identity | Nightly on a dedicated physical device |
| `p3-adaptive` | 1 class | Window-size and posture layouts; requires `-e adaptive true` and mutates `wm size`/rotation | Nightly on SM-X115; opt-in only |
| `all` | everything | Full suite, including `AdaptiveLayoutTest` (the adaptive flag is set automatically) | Release candidate only, on a dedicated device: `AdaptiveLayoutTest` mutates `wm size` and rotation |

P0 is a method-level view over classes that also live in P1; it is not a
separate set of tests. Each test class belongs to exactly one of the primary
tiers (P1, P2, P3-core, P3-device, P3-adaptive).

### Class membership

- **P0** — `AppLaunchTest`, `CriticalFlowTest`, `ActivityFlowTest`,
  `StartFocusShortcutTest` (specific methods only).
- **P1** — `AppLaunchTest`, `CriticalFlowTest`, `ActivityFlowTest`,
  `FocusCompletionTest`, `AppGateOverlayTest`, `NotificationFeedbackTest`,
  `MindfulNotificationCenterTest`, `GoogleLinkDialogTest`,
  `ProgressDeepLinkTest`, `StartFocusShortcutTest`,
  `NavigationMotionTest`, `CsvBackupTest`.
- **P2** — `ThemeAndIconPreferenceTest`, `FocusSoundSettingsTest`,
  `AccessibilityPreferencesTest`, `LocalizationTest`, `StatusBannerTest`,
  `HomeAppLimitsDiscoveryTest`, `HomeTodayRitualTest`, `ProgressScrollTest`, `TideGardenTest`,
  `TideResetTest`, `TideWidgetTest`, `AppGateRepositoryTest`,
  `EmptyStateTest`, `ActivityLandingTest`, `GardenGroveTest`,
  `MissionsQuestTrailTest`, `SettingsWorkshopTest`, `EmberlandsHomeFocusTest`,
  `FireIdentityTest`, `FireProgressIdentityTest`, `FireEmberlandsDiscoveryTest`,
  `FireNotificationThemeTest`, `HomeWeeklyHeaderTest`, `FocusPostcardTest`.
- **P3-core** — `AccessibilityTargetTest`, `TalkBackSemanticsTest`,
  `PullToRefreshAccessibilityTest`, `KeyboardFocusTest`, `RtlLayoutTest`,
  `UndoSnackbarTest`, `HapticFeedbackTest`, `LayoutRegressionTest`,
  `LauncherIconResourcesTest`, `ForestGroveTest`, `OceanAquariumTest`,
  `ThemeAmbientBubblesTest`, `ThemeAmbientFirefliesTest`, `FoldPostureTest`,
  `OceanOnboardingTest`, `BottomNavLabelCollapseTest`,
  `EmberlandsGalleryCaptureTest`, `FireAmbientEmbersTest`.
- **P3-device** — `ReducedMotionTest`, `SoundscapePlaybackTest`,
  `DeviceIdentityTest`.
- **P3-adaptive** — `AdaptiveLayoutTest`.

## Running a tier

Discover and pin the device first:

```bash
adb devices -l
export NUDGEY_DEVICE_SERIAL=<serial-from-adb-devices>
```

Then:

```bash
scripts/ci/run_ui_test_tier.sh --tier p0
scripts/ci/run_ui_test_tier.sh --tier p1 --hermetic
scripts/ci/run_ui_test_tier.sh --tier p2 --serial <serial>
scripts/ci/run_ui_test_tier.sh --tier p3-core --serial <serial>
scripts/ci/run_ui_test_tier.sh --tier p3-device --serial <serial>
scripts/ci/run_ui_test_tier.sh --tier p3-adaptive --serial <serial>
scripts/ci/run_ui_test_tier.sh --tier all --serial <serial>
```

Useful flags:

- `--serial SERIAL` — explicit device (required when more than one is attached;
  also read from `NUDGEY_DEVICE_SERIAL`).
- `--no-clear` — skip `pm clear com.littlebridge.nudgey` before the run. The
  default clears app data for a deterministic baseline. Clearing is best-effort:
  on devices where Nudgey lives in a secondary profile (e.g. Samsung Secure
  Folder, user 150) the shell cannot clear that user's data, so the wrapper
  warns and continues with the existing state.
- `--hermetic` — adds `-Pnudgey.authMode=open -Pnudgey.telemetry=none` so PR
  runs do not touch the live backend or Firebase. Nightly/release runs should
  omit it to exercise production-shaped config.
- `--dry-run` — print the exact `adb`/Gradle commands without executing them;
  works even when no device is attached (uses a placeholder serial).
- `--no-rerun` — drop Gradle's `--rerun`.

Validate the map (also runs in the contract tests):

```bash
python3 scripts/ci/ui_test_tiers.py --validate
python3 -m unittest scripts.ci.tests.test_ui_test_tiers -v
```

### Why not Gradle `--tests`

`connectedDebugAndroidTest` in this project is an
`DeviceProviderInstrumentTestTask` and rejects `--tests` with "Unknown
command-line option '--tests'". Filters are passed to the runner with
`-Pandroid.testInstrumentationRunnerArguments.class=<comma separated list>`.
P0 uses `Class#method` entries; the other tiers use whole classes. `all` passes
no filter. `p3-adaptive` additionally passes
`-Pandroid.testInstrumentationRunnerArguments.adaptive=true` because
`AdaptiveLayoutTest` self-skips with `assumeTrue` without it.

The wrapper scopes the device with the adb-standard `ANDROID_SERIAL` environment
variable, **not** Gradle's `--serial`: with AGP 9.5.1 the latter throws
`UnsupportedOperationException` in
`DeviceProviderInstrumentTestTask.getFilteredDevices()` on this project. The
explicit `--serial` is still used for the `adb shell pm clear` call.

The equivalent direct runner command (test APK package is `applicationId +
".test"`) is:

```bash
adb -s <serial> shell am instrument -w \
  -e class com.littlebridge.nudgey.AppLaunchTest#appLaunchesWithoutFinishing \
  com.littlebridge.nudgey.test/androidx.test.runner.AndroidJUnitRunner
```

Useful runner options if a wrapper is not available: `notClass` to quarantine a
flaky class, `log=true` to validate a filter without executing tests, and
`testFile` for a long line-separated filter list.

## CI matrix

This is the recommended matrix. **Only the `ci-scripts` contract tests are
automated today** (they run on every PR via `python3 -m unittest discover -s
scripts/ci/tests`). No workflow currently launches an emulator or a device, so
the device tiers below are local/manual until a device runner is configured.

| Trigger | Tiers | Status / notes |
|---|---|---|
| Every PR | existing `ci.yml` host checks + contract tests + **P0** | Contract tests are automated. P0 needs an emulator/device runner; until one exists it is a local pre-merge gate. Use `--hermetic`. |
| PR touching `app/src/main/kotlin/**`, `feature/*/src/commonMain/**`, `core/**`, or `app/src/androidTest/**` | **P0 + P1** | Manual/local. Path-filtered; avoids device cost for docs/website-only diffs. |
| Nightly | `pm clear` → P1 → P2 → P3-core, then P3-device and P3-adaptive | **Planned, not scheduled.** Production-shaped config; collect XML/HTML from `app/build/reports/androidTests/connected/`. |
| Release candidate | full `all` on a release candidate build | **Planned, manual.** Add the manual sign-offs in `TEST_COVERAGE_REPORT.md` (real account, sync, export, delete). |

Before each device run: unlock the device, keep it awake, and clear app data.
A locked/dozing SM-X115 previously produced 36 failures with "No compose
hierarchies found" (`TEST_COVERAGE_REPORT.md`).

`gradle.properties` sets `android.injected.androidTest.leaveApksInstalledAfterRun=true`.
AGP 8.1+ otherwise uninstalls the app under test (and the test APK) at the end of
every `connectedAndroidTest` run, which removes the app from the device. With the
flag set, the app stays installed after a tier completes.

## Adding or moving a test

1. Add the class to exactly one primary tier in
   `scripts/ci/ui_test_tiers.py`. If a method is a cheap smoke path that also
   should gate every PR, add its `Class#method` to `P0_METHODS` **and** keep the
   class in P1.
2. Run `python3 scripts/ci/ui_test_tiers.py --validate`. A new class that is not
   assigned fails the contract tests. A tier entry may forward-reference a class
   that has not landed yet; it becomes enforced as soon as the source exists.
3. Run the smallest tier that covers the change locally; run P0 before merge.

## Known coverage gaps

These flows have no instrumented UI test yet. They should be added to the tier
shown when implemented (the validator will require it):

| Area | Proposed test class | Tier |
|---|---|---|
| App Limits add/delete rule and permission callouts | `AppLimitsSettingsFlowTest` | P2 / P3-device for permission cases |
| ~~Today check-in card, dismissal, and focus hand-off~~ | Retired with the Today route; the goal plan now lives on Home | — |
| Journal list, mood filter, search, reflection detail | `JournalFlowTest` | P2 |
| Mission detail progress, mark-done idempotency | `MissionDetailFlowTest` | P2 |
| All Activities favorite filter, sort, failure rollback | `AllActivitiesFlowTest` | P2 |
| Password sign-in, guest, sign-up validation, sign-out | `LoginFlowTest`, `ProfileFlowTest` | P1 |
| Backup UI export/import/delete confirmation | `BackupUiFlowTest` | P1 |
| Notification permission rationale and settings hand-off | `NotificationPermissionFlowTest` | P3-device |
| Break session UI (skip/pause/resume) | `BreakSessionFlowTest` | P1 |
| Cold-start and unknown deep links, deep link during active session | `DeepLinkEdgeCaseTest` | P1 |
| Real rotation/configuration change | `ConfigurationChangeTest` | P3-device |
| Boot receiver, Doze, DND, usage-access triggers | `PlatformPermissionFlowTest`, `BootReminderFlowTest` | P3-device (shell-gated) |
| Deterministic timer completion (needs a test clock seam) | `FocusTimerCompletionUiTest` | P1 |
| Visual/frame/startup regressions | `ThemeVisualRegressionTest`, `StartupPerformanceTest` | P3 / P3-device nightly |

`ActivityFlowTest` currently waits up to 30 s for 2 % session progress and
`FocusCompletionTest` seeds a completion rather than advancing a clock; an
injectable clock would make these deterministic.

## Flakiness and isolation rules

1. **App state leaks** — `CsvBackupTest`, `FocusCompletionTest`,
   `AppGateOverlayTest`, and the preference/locale tests mutate persistent
   state. `AppGateOverlayTest` sets a feature-flag override that its `tearDown`
   does not clear. Wrapper clears app data by default; use unique seeded IDs and
   restore globals in `finally` when adding tests.
2. **Wall-clock timers** — avoid absolute-time assertions; prefer injected
   clocks or `waitUntil` over sleeps. Keep long waits out of P0.
3. **Global system settings** — `AdaptiveLayoutTest` changes `wm size` and
   rotation (only `wm size` is restored) and `ReducedMotionTest` resets animator
   scales to `1` rather than their original values. Run these on a dedicated
   device, never in P0.
4. **Hardware/OS dependence** — `SoundscapePlaybackTest` parses `dumpsys audio`,
   `DeviceIdentityTest` needs a readable Android ID, and foldable assertions are
   simulated by width/fake posture rather than a real hinge. Keep in P3-device
   and treat real foldable verification as manual QA.
5. **Task/back-stack contamination** — deep-link tests send intents to a live
   `ActivityScenario`. Clear data and assert the initial Home tag after launch.
6. **Build config** — real Koin graph plus `authMode=provider` and Firebase
   telemetry can touch the network; use `--hermetic` for PR runs.
7. **Screenshots are artifacts, not assertions** — PNGs written by
   `FocusCompletionTest` and `TideWidgetTest` are for review, not golden pixel
   comparisons across API levels and densities.
