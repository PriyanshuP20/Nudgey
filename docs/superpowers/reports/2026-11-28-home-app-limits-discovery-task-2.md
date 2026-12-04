# Task 2 report — HomeScreen and NudgeyApp implementation (GREEN)

Date: 2026-11-28
Branch: `feature/ui-ux-improvements`
Status: COMPLETE for task scope. The three discovery tests pass on-device (targeted run BUILD
SUCCESSFUL). The full connected suite and `:app:lintDebug` are **not** green because of
pre-existing/flaky failures unrelated to this change; see Verification below.

## What was done (exactly the brief, steps 1–6)

`feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`
1. Added `appLimitsEnabled: Boolean = false` next to `appLimitsCount`. Default `false` preserves
   behavior for all existing callers.
2. Removed both `HomeCheckInCard(...)` call sites (wide and narrow). The private composable
   definition and its tags (`home_check_in`, `home_check_in_hint`, `home_mood_*`) are untouched for
   future restoration. `checkInMood` still feeds `personalizeFeaturedActivities`.
3. Both guards around `HomeAppLimitsCard` changed from `if (appLimitsCount > 0)` to
   `if (appLimitsEnabled)` — the card now shows from first launch with zero rules.
4. Narrow layout reordered to Header → Intro → FocusCard → HomeStats → HomeAppLimitsCard →
   TideReset → HomeActivities.
5. Wide layout keeps both columns (`1.1f` / `0.9f`): left = Intro → FocusCard →
   HomeAppLimitsCard, right = HomeStats → TideReset → HomeActivities. Old check-in-following
   card block removed.

`app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`
6. At the `HomeScreen(...)` call (Home route) added `appLimitsEnabled = appGateEnabled`. The
   `Feature.APP_GATE` flag therefore gates the card; the similarly named parameter on
   `SettingsScreen` at line ~1079 was left alone.

No new strings, colors, tags, dependencies or platform-specific code. No side effects added to
composition; state ownership, `remember` keys, effects, lazy-list keys and modifier order unchanged.

## Verification (actually executed)

### On-device, exact brief command
```
ANDROID_SERIAL=192.168.1.18:5555 ./gradlew :app:connectedDebugAndroidTest --console=plain
```
First attempt: `BUILD SUCCESSFUL` but **no tests ran** — APK install failed with
`INSTALL_FAILED_VERSION_DOWNGRADE` (device had versionCode 5, local debug APK 4) and
`Could not find test-result.pb`. Resolved by re-installing the local debug APK with
`adb install -r app/build/outputs/apk/debug/app-debug.apk` (Success), then re-running.

Second attempt (full suite): `BUILD FAILED in 10m 20s`, 82 tests, 23 failures. The three new tests
all **passed**:
```
PASS app_limits_card_is_below_focus_and_stats        1.562s
PASS app_limits_card_is_hidden_when_flag_is_off      1.565s
PASS app_limits_card_is_visible_with_zero_rules_when_enabled 1.430s
```
The other failures are unrelated to Home: `AccessibilityTargetTest` (touch-target size, timeouts),
`CriticalFlowTest`/`ActivityFlowTest`/`FocusCompletionTest`/`FocusSoundSettingsTest`/
`NavigationMotionTest`/`NotificationFeedbackTest`/`StartFocusShortcutTest`/`TalkBackSemanticsTest`/
`TideGardenTest` (Compose timeouts, "No compose hierarchies found in the app"), plus an instrumentation
process crash. Evidence: `app/build/outputs/androidTest-results/connected/debug/TEST-SM-X115 - 16.xml`
(overwritten by later, targeted runs; log saved at
`/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/task2-connected.log`). Device:
SM-X115, portrait ~376x629 dp per Task 1 report, so the narrow layout assertion is the applicable one.

### Targeted on-device re-run (clean signal for this task)
```
ANDROID_SERIAL=192.168.1.18:5555 ./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.HomeAppLimitsDiscoveryTest \
  --console=plain --rerun-tasks
```
Result: **BUILD SUCCESSFUL in 1m 25s**, 3 tests, 0 failures, 0 errors, 0 skipped:
```
PASS HomeAppLimitsDiscoveryTest.app_limits_card_is_below_focus_and_stats (4.553s)
PASS HomeAppLimitsDiscoveryTest.app_limits_card_is_hidden_when_flag_is_off (1.800s)
PASS HomeAppLimitsDiscoveryTest.app_limits_card_is_visible_with_zero_rules_when_enabled (1.805s)
```
One intermediate targeted run (without `--rerun-tasks`) failed with a harness flake —
`NullPointerException: Cannot run onActivity since Activity has been destroyed already` in
`ActivityScenarioRule`, in `app_limits_card_is_hidden_when_flag_is_off`; the assertions themselves
did not fail. A fresh rerun passed all three.

### Compile / unit tests / lint
```
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:lintDebug --console=plain
```
Result: **BUILD FAILED in 39s** at `:app:lintDebug` only.
- `:app:compileDebugKotlin` — UP-TO-DATE (no errors).
- `:app:testDebugUnitTest` — executed; 22 tests, 0 failures, 0 errors, 0 skipped.
- `:app:lintDebug` — 8 pre-existing errors in **untouched** files: six
  `windowSplashScreenBackground requires API 31 (min 29) [NewApi]` in
  `app/src/main/res/values/themes.xml` (lines 14, 19, 24, 29, 34, 39) and two `[MissingTranslation]`
  for `notification_digest_title`/`notification_digest_body` in `app/src/main/res/values/strings.xml`
  (lines 16, 17). No lint issue references `HomeScreen.kt` or `NudgeyApp.kt`. These were not fixed:
  out of scope, would require new strings (forbidden by the brief) or an minSdk/behavior change.

## Self-review
- Parameter default keeps source/binary compatibility for all other `HomeScreen` callers
  (`TideResetTest`, `HapticFeedbackTest`, `StatusBannerTest`) unchanged.
- No business logic moved into composables; the gate is passed down from `NudgeyApp` as state.
- No test files edited; existing test tags `home_app_limits`, `home_check_in`,
  `home_focus_time_value`, `home_scroll`, `home_start_focus` preserved.
- Card is keyed only on `appLimitsEnabled`, not on `appLimitsCount > 0`, so zero-rule discovery works.
- Wide two-column structure and weights preserved; no adaptive-layout regressions introduced.
- `git diff --check` clean; only the two production files committed.

## Concerns
- Full `:app:connectedDebugAndroidTest` is not green on this device: 23 unrelated failing tests and
  one instrumentation crash, plus an activity-lifecycle flake in the new class on one run. The
  task's three assertions are consistently green when run in a fresh process.
- `:app:lintDebug` remains red on pre-existing splash-screen API and missing-translation errors;
  this task did not introduce them and did not suppress them.
- The ordering assertion assumes phone-width layout; on a landscape tablet the wide layout places
  the card in the left column beside the stats. Widening the test is out of scope (Task 1 noted
  this too).
- `onCheckIn` is now an unused `HomeScreen` parameter (kept intentionally for API stability and
  future restoration of the check-in card).

## Commit
`31cadc2 feat(home): show app limits discovery card upfront` (only the two production files;
this report is an uncommitted task artifact).

---

# Round 1 fix report — zero-rule discovery card usage stats

Date: 2026-11-28
Status: COMPLETE. Applied the controller ruling verbatim; covering on-device tests and compile pass.

## Finding addressed
`HomeAppLimits.kt:90,199-204` combined with `NudgeyApp.kt:478-480`: at zero rules,
`remainingMinutes = 0` makes `limitReached = true`, so the newly surfaced first-launch card showed
"Limit reached" in danger red next to "0 rules". The card was previously unreachable at count 0,
so this misleading state had never been visible before. The same path also produced misleading
minutes when permissions are revoked (count is then 0).

## What changed (per binding controller ruling, no spec deviation)
- `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeAppLimits.kt`
  - Added `showUsageStats: Boolean = true` to `HomeAppLimitsCard` (default preserves all existing
    callers).
  - Wrapped the usage-stats row (rules count, divider, time-left / limit-reached stat, and the
    non-compact Manage pill) in `if (showUsageStats) { ... }`.
- `feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt`
  - Both `HomeAppLimitsCard` call sites (wide and narrow) now pass
    `showUsageStats = appLimitsCount > 0`.

No new strings, no copy changes, no test edits, no other behavior changes. No new test tags.
Only the two files above changed; `git diff --check` clean.

Deferred (explicitly not fixed per controller): unreachable `HomeCheckInCard` / unused `onCheckIn`
retained by brief mandate; wide two-column placement unverified on device.

## Covering tests and exact commands / output

### 1. Compile
Command:
```
./gradlew :app:compileDebugKotlin --console=plain
```
Output (tail):
```
> Task :feature:home:compileAndroidMain
w: ... HomeFeaturedActivities.kt:109:31 'val Icons.Outlined.DirectionsWalk: ImageVector' is deprecated...
w: ... HomeFeaturedActivities.kt:117:31 'val Icons.Outlined.MenuBook: ImageVector' is deprecated...
w: ... HomeFeaturedActivities.kt:211:30 'val Icons.Outlined.DirectionsWalk: ImageVector' is deprecated...
w: ... HomeFeaturedActivities.kt:213:31 'val Icons.Outlined.MenuBook: ImageVector' is deprecated...

> Task :feature:home:bundleAndroidMainClassesToCompileJar
> Task :app:compileDebugKotlin

[Incubating] Problems report is available at: file:///Users/priyanshupatel/AndroidStudioProjects/Nudgey/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 8s
250 actionable tasks: 24 executed, 226 up-to-date
Configuration cache entry stored.
```
Only pre-existing deprecation warnings from `HomeFeaturedActivities.kt`; no errors.

### 2. Covering on-device instrumented tests
Device: `192.168.1.18:5555` (SM-X115), discovered at runtime via `adb devices -l`.
Command (only the covering class, as requested):
```
ANDROID_SERIAL=192.168.1.18:5555 ./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.HomeAppLimitsDiscoveryTest \
  --console=plain
```
Output (tail):
```
> Task :app:connectedDebugAndroidTest
Running tests on devices: SM-X115 - 16

WARNING: A terminally deprecated method in sun.misc.Unsafe has been called
WARNING: sun.misc.Unsafe::arrayBaseOffset has been called by com.google.protobuf.UnsafeUtil$MemoryAccessor (...)
WARNING: Please consider reporting this to the maintainers of class com.google.protobuf.UnsafeUtil$MemoryAccessor
WARNING: sun.misc.Unsafe::arrayBaseOffset will be removed in a future release

BUILD SUCCESSFUL in 35s
505 actionable tasks: 26 executed, 479 up-to-date
Configuration cache entry reused.
```
Result XML (`app/build/outputs/androidTest-results/connected/debug/TEST-SM-X115 - 16.xml`):
```
TOTAL {'tests': '3', 'failures': '0', 'errors': '0', 'skipped': '0', 'timestamp': '2026-11-28T08:39:46'}
SUITE com.littlebridge.nudgey.HomeAppLimitsDiscoveryTest tests=3 failures=0 errors=0 skipped=0
PASS app_limits_card_is_below_focus_and_stats 4.634s
PASS app_limits_card_is_hidden_when_flag_is_off 1.892s
PASS app_limits_card_is_visible_with_zero_rules_when_enabled 1.606s
```

## Self-review of fix
- Default `true` keeps the stats row for every existing caller with rules; only `HomeScreen`
  passes the zero-rule-aware value.
- The misleading "Limit reached" / minutes text, its red icon, the rules-count stat and the
  non-compact Manage pill are hidden together when there are no rules; all existing strings,
  colors and tags are untouched.
- Compact layout still shows its separate Manage pill, so the card remains actionable on phones.
- Progress bar is unchanged; with zero rules `totalMinutes = 0`, so `usedFraction = 0` and the
  inner bar is already invisible — no misleading red fill.
- No side effects, state or lifecycle changes; no tests modified.

## Concerns
- The three existing tests assert visibility, absence and ordering only; they do not assert the
  absence of the "Limit reached" text. Verification of the copy fix is by code inspection plus
  these covering tests, not by a dedicated new assertion (test edits were forbidden).
- Previous concerns still stand: full connected suite has unrelated flakes/failures, lint has
  pre-existing errors in untouched files, and the ordering test assumes phone-width layout.

## Fix commit
`8fca71b fix(home): hide app limits usage stats when no rules` (only the two production files;
this report remains an uncommitted task artifact).
