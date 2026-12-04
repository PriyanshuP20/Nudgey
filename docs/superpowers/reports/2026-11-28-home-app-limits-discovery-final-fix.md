# Final fix report — Home App Limits discovery (final fix wave)

Date: 2026-11-28
Branch: `feature/ui-ux-improvements`
Spec: `docs/superpowers/specs/2026-11-28-home-app-limits-discovery-design.md`
Plan: `docs/superpowers/plans/2026-11-28-home-app-limits-discovery.md`
Ledger: `.superpowers/sdd/2026-11-28-home-app-limits-discovery/progress.md`
Diff under review: `3e05f69..8fca71b` plus this fix wave.

## 1. Important finding #1 — missing zero-rule regression test: FIXED

Applied in full at
`app/src/androidTest/kotlin/com/littlebridge/nudgey/HomeAppLimitsDiscoveryTest.kt`.

Four instrumented tests added (the three original tests are unchanged):

| Test | Assertion |
|---|---|
| `usage_stats_are_hidden_at_zero_rules_in_narrow_layout` | `appLimitsEnabled = true, appLimitsCount = 0`: card exists; `app_limits_limit_reached` copy and rule-count copy do **not** exist. |
| `usage_stats_are_shown_with_rules_in_narrow_layout` | `appLimitsCount = 2`: both copies **do** exist (guards against a vacuous negative assertion). |
| `usage_stats_are_hidden_at_zero_rules_in_wide_layout` | Same zero-rule assertions in the wide two-column branch. |
| `usage_stats_are_shown_with_rules_in_wide_layout` | Same positive assertions in the wide branch. |

Test-design notes:
- `HomeScreen` has **two** `HomeAppLimitsCard` call sites (`HomeScreen.kt:264-275` narrow,
  `HomeScreen.kt:317-329` wide), each with its own `showUsageStats = appLimitsCount > 0`.
  Both are pinned. A `Box(Modifier.requiredSize(...))` deterministically selects the branch
  (400×800 dp narrow, 900×500 dp wide), and each test asserts the presence/absence of
  `home_wide` so a silent layout-branch drift fails rather than skipping the intended call site.
- Copy is resolved at runtime via `getString(Res.string.app_limits_limit_reached)` and
  `getString(Res.string.app_limits_rules_count, count)` (Compose Multiplatform resources),
  so assertions do not hardcode English text or depend on device locale.
- `appLimitsRemainingMinutes = 0, appLimitsTotalMinutes = 120` forces `limitReached = true`,
  making the regression copy present whenever the usage row renders.
- `useUnmergedTree = true` targets the individual `Text` nodes instead of a merged
  clickable-card semantics node.
- No production code was changed. `HomeScreen.kt` is byte-for-byte identical to commit
  `8fca71b` (`git diff --exit-code` clean after verification).

### Mutation check (proves the tests catch the original defect)

Temporarily deleted both `showUsageStats = appLimitsCount > 0` arguments from `HomeScreen.kt`
and re-ran the focused test: `tests=7 failures=2`, with exactly
`usage_stats_are_hidden_at_zero_rules_in_narrow_layout` and
`usage_stats_are_hidden_at_zero_rules_in_wide_layout` failing. Production file was immediately
restored from a byte-for-byte backup; the final run below is from the restored tree.

## 2. Important finding #2 — unverified/noisy verification: FIXED

### Focused on-device test run (final, restored production code)

Device: `192.168.1.18:5555` (SM-X115, discovered at runtime; `adb get-state` → `device`).

Exact command (the connected task rejects `--tests`; the instrumentation-runner argument is the
filter convention already used in `task-2-report.md`):

```bash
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

BUILD SUCCESSFUL in 47s
505 actionable tasks: 25 executed, 4 from cache, 476 up-to-date
Configuration cache entry reused.
```

Result XML (`app/build/outputs/androidTest-results/connected/debug/TEST-SM-X115 - 16.xml`):

```
tests=7 failures=0 errors=0 skipped=0   (suite com.littlebridge.nudgey.HomeAppLimitsDiscoveryTest, time 14.486s)
PASS app_limits_card_is_below_focus_and_stats 4.567s
PASS usage_stats_are_shown_with_rules_in_narrow_layout 2.217s
PASS usage_stats_are_hidden_at_zero_rules_in_narrow_layout 2.127s
PASS app_limits_card_is_hidden_when_flag_is_off 1.945s
PASS app_limits_card_is_visible_with_zero_rules_when_enabled 1.623s
PASS usage_stats_are_shown_with_rules_in_wide_layout 1.814s
PASS usage_stats_are_hidden_at_zero_rules_in_wide_layout 1.756s
```

Full logs: `/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/home-app-limits-focused-test-final.log`.

### Diff-scoped lint

Command:

```bash
./gradlew :app:lintDebug --console=plain
```

Result: the task fails on **8 pre-existing errors, 121 warnings** in untouched files —
`app/src/main/res/values/themes.xml` (six `NewApi`) and `app/src/main/res/values/strings.xml`
(two `MissingTranslation`) — exactly the noise already ledged at `progress.md:26`.
This is unchanged by this diff. Scoping `app/build/reports/lint-results-debug.xml` to every
file in `git diff --name-only 3e05f69..HEAD` plus the working-tree test file:

```
LINT TOTAL issues=129 errors=8 warnings=121
ISSUES IN DIFF FILES: 0
ERROR FILES (all pre-existing):
  NewApi | app/src/main/res/values/themes.xml (x6)
  MissingTranslation | app/src/main/res/values/strings.xml (x2)
```

No new lint findings are attributable to the diff. Full log:
`/private/var/folders/s9/x5blhl417f52phpggsvl3k2w0000gn/T/opencode/home-app-limits-lint.log`.

## 3. Files changed (this fix wave)

- `app/src/androidTest/kotlin/com/littlebridge/nudgey/HomeAppLimitsDiscoveryTest.kt` — four new regression tests + fixture helpers (90 insertions, no deletions).
- `.superpowers/sdd/2026-11-28-home-app-limits-discovery/final-fix-report.md` — this report.

No production files changed. Deferred Minor findings (stale KDoc, default `showUsageStats`,
non-compact Manage pill, width pin on the older ordering test, duplicated `setContent`) were
left untouched as instructed.

## 4. Commit

Fix commit SHA: `b8c625a6af020173d59d7225796511874bb54fda`
(`test(home): pin zero-rule usage stats absence in both layouts`).
This report is committed separately on `feature/ui-ux-improvements`.

## 5. Remaining concerns / limitations

- The full `:app:connectedDebugAndroidTest` suite was **not** re-run in this wave; the 23
  unrelated failures ledged at `progress.md:26` remain pre-existing noise outside this diff.
  The focused class is green (7/7) and is the merge-relevant signal.
- `:app:lintDebug` remains red solely because of the 8 pre-existing errors in untouched
  resource files; diff-scoped findings are zero. A clean full lint requires a separate,
  out-of-scope fix.
- A previously observed harness flake (`ActivityScenarioRule` "Activity has been destroyed
  already") did not recur in the final run; no sleeps or retries were added.
