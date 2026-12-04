# SDD ledger — plan: docs/superpowers/plans/2026-11-28-home-app-limits-discovery.md

Workspace ruling: current checkout is the isolated feature branch `feature/ui-ux-improvements` (created from `development`); no parallel implementers and no main-branch work, so no separate git worktree is needed. Cost if wrong: a concurrent writer could collide, but none is scheduled.

## Pre-flight scan

| Tasks | Shared file / interface | Finding | Ruling |
|---|---|---|---|
| Task 1 ↔ Task 2 | `HomeScreen` signature / `appLimitsEnabled` | Task 1 tests consume a parameter Task 2 adds; this is the intended RED→GREEN sequence, not a conflict. | Proceed; Task 1 must stay failing until Task 2. |
| Task 1 own | Test code vs code under test | Tests reference `appLimitsEnabled` before it exists. | Intentional RED; no change. |
| Task 2 own | `HomeScreen.kt` visibility, ordering, check-in removal | Single task owns all `HomeScreen` edits; no intra-task conflict. | Proceed. |
| Task 2 ↔ Global Constraints | commonMain, no new strings, test tags preserved | Plan adds only a boolean parameter and moves existing composables. | Proceed. |

No tasks contradict each other or the spec.

Ruling: Task 1 implementer hit the `opencode-go/deepseek-v4.1-flash` monthly usage limit before making any commit (git status clean, HEAD unchanged at `26b58e7`). Switch all SDD agents for this plan to `opencode-go/hy4-flash-free` to stay on the user's preferred provider without paid usage. Cost: less capable model; mitigated by precise task briefs and task-scoped reviews. Re-dispatch Task 1.

Task 1: complete (commits 26b58e7..4ff615a, review clean)
Task 1: minor (deferred): `HomeAppLimitsDiscoveryTest.kt:72-74` ordering assertion has no composition-width pin; flaky on landscape/wide layout.
Task 1: minor (deferred): `HomeAppLimitsDiscoveryTest.kt:44-53,61-70,79-88` duplicated `setContent` setup across three tests.
Task 1: ⚠️ GREEN unverified by design; Task 2 owns runtime verification of these tests.
Task 2: complete review found one Important issue; entering fix round 1.
Task 2: Ruling: Important "zero-rule card renders Limit reached" — the spec's discovery intent binds over the brief's file list; allow an internal `showUsageStats`/`isDiscovery` boolean on `HomeAppLimitsCard` and pass `count > 0` from `HomeScreen`, hiding the usage stats row when there are no rules. No new strings, no copy changes, no test edits. Cost: one extra production file (`HomeAppLimits.kt`) touched; if wrong, the first-launch card shows fewer stats than intended.
Task 2: minor (deferred): unreachable `HomeCheckInCard` / unused `onCheckIn` retained by brief mandate; track as follow-up.
Task 2: minor (deferred): wide two-column placement unverified on device; visual check pending final review.
Task 2: ⚠️ Full connected suite has 23 unrelated failures and lint has 8 pre-existing errors in untouched files; diff introduces none.
Task 2: fix round 1/5 (1 addressed, 0 open — zero-rule "Limit reached" hidden; commits 31cadc2..8fca71b)
Task 2: complete (commits 26b58e7..8fca71b, review clean)
Task 2: minor (deferred): `HomeAppLimits.kt:81` default `showUsageStats = true` keeps the bug for a future caller that omits the arg with count 0; both current callers pass explicitly.
Task 2: minor (deferred): `HomeAppLimits.kt:211-214` non-compact ManagePill hidden at zero rules; root remains clickable.
Task 2: minor (deferred): `HomeAppLimits.kt:67-70` KDoc still says the card only appears once a rule exists (stale since Task 2).
Final review: With fixes — two Important findings (missing zero-rule regression test; verification evidence/noisy suite). Dispatch one final fix wave, then one scoped re-review.
Final fix wave: both Important findings addressed (commit 8fca71b..b8c625a, 7/7 focused on-device tests pass, diff-scoped lint 0 findings); scoped re-review clean, no new Critical/Important breakage.
Final review: clean. Plan complete.
