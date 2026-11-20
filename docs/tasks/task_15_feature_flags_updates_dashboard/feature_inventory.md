# Feature Inventory & Coverage Baseline (Phase 0 working document)

Companion to [instruction.md](instruction.md) and [implementation_plan.md](implementation_plan.md).
Status: **draft — every row must be verified against current code in Phase 0.**

## Purpose

Classify every user-facing capability before adding flags. The target is 100% coverage of
**eligible** features, not a flag per widget. Each row needs an owner, a type, a safe default, and a
test that proves remote control changes behavior.

## Rules

1. **Eligible:** runtime behavior that can safely vary by user/build, has a safe default, and is not a
   security/privacy/legal/data-integrity control.
2. **Never remote-gated:** authentication/authorization, account deletion/export, privacy consent,
   legal/age gates, data integrity, accessibility user preferences, safety.
3. **Group** related controls (e.g. one focus-timer group, not one flag per spinner).
4. **Typed:** every parameter declares `BOOL | INT | LONG | DOUBLE | STRING | ENUM | STRING_LIST | JSON`.
5. **Lifecycle:** owner, introduced/removed version, review date, and a kill switch for network-backed
   features.

## Coverage baseline (verified 20 Nov 2026)

| Metric | Today |
|---|---|
| Registered flags | 13 booleans (`Feature.kt`), all default `true` |
| Typed parameters | 0 |
| Kill switches wired to behavior | 0 (`killSwitches` payload is ignored) |
| Remote rules delivered | Boolean-only (`ApiFeatureFlagProvider` drops rollout/allowlist/prereqs) |
| Update policy | `versionName` min/soft/latest + store URL; no force toggle, copy, channels, reminders |
| Maintenance mode | None |
| Admin dashboard | None (`website/src/app` has no `/admin`) |
| Admin roles | None (`AuthPrincipal` has no roles) |
| Config ETag | Server emits; client never sends `If-None-Match` |
| FCM config refresh | None (data-only messages are dropped) |
| Eligible coverage | **TBD in Phase 0** — current estimate 13/30–40 candidates, 0 typed / 0 kill-switch / 0 update-operation / 0 maintenance |

## Candidate inventory

Status legend: **EXISTING** flag in code · **NEW** to add · **VERIFY** eligibility/need in Phase 0 · **NEVER** not remotely gated.

| ID | Feature / surface | Code path | Remote need | Proposed params (type, default) | Status |
|---|---|---|---|---|---|
| FLAG-HOME | Home screen | `feature/home` | availability | existing bool `true` | EXISTING |
| FLAG-FOCUS | Focus mode | `feature/focus` | availability | existing bool `true` | EXISTING |
| FLAG-SETTINGS | Settings | `feature/settings` | availability | existing bool `true` | EXISTING |
| FLAG-MISSIONS | Missions | `feature/missions` | availability | existing bool `true` | EXISTING |
| FLAG-PROGRESS | Progress | `feature/progress` | availability | existing bool `true` | EXISTING |
| FLAG-ACTIVITIES | Activities library | `feature/activities` | availability | existing bool `true` | EXISTING |
| FLAG-NOTIF | Local notifications | `core/notification`, `core/data` | operational kill switch | existing bool `true` + kill switch | EXISTING |
| FLAG-DEEPLINK | Deep links | `app/.../deeplink` | operational | existing bool `true` | EXISTING |
| FLAG-TELEMETRY | Analytics/crash | `core/analytics*` | operational kill switch only; never force-enable | existing bool `true`, consent still wins | EXISTING |
| FLAG-BACKEND | Backend/account sync | `core/data/sync` | operational kill switch | existing bool `true` | EXISTING |
| FLAG-SYNC | Background sync | `core/data/sync` | operational kill switch | existing bool `true` | EXISTING |
| FLAG-THEMES | Theme selection | `core/designsystem` | availability | existing bool `true` | EXISTING |
| FLAG-CONTENT | Server content | `core/data/content` | operational | existing bool `true` | EXISTING |
| HOME-CHECKIN | "How are you arriving?" options | `feature/home/HomeCheckIn*` | copy/options | `low|steady|high` list; default all | VERIFY |
| HOME-GOAL | Daily focus goal | Home UI | value | `INT 4` sessions/day | NEW |
| HOME-QUOTE | Daily quote refresh | content pipeline | interval/copy | `INT 24` hours; `BOOL true` | VERIFY |
| HOME-FEATURED | Featured activities row | `HomeFeaturedActivities` | count/selection | `INT 4`, category list | VERIFY |
| FOCUS-DURATION | Default session length | `FocusViewModel`, `FocusPreferencesRepository` | value | `INT 25` minutes | NEW |
| FOCUS-SHORTBREAK | Short break length | focus prefs | value | `INT 5` minutes | NEW |
| FOCUS-LONGBREAK | Long break interval | focus prefs | value | `INT 2` sessions | NEW |
| FOCUS-AUTOBREAK | Auto-start breaks | focus prefs | default | `BOOL true` | NEW |
| FOCUS-SOUND | Focus soundscape | `SoundscapePlayer`, prefs | default/enum | `ENUM forest` (`forest|ocean|none`) | NEW |
| FOCUS-VOLUME | Soundscape volume | focus prefs | default | `INT 55` (%) | NEW |
| FOCUS-DND | Do Not Disturb option | focus system controller | availability/default | `BOOL true` | VERIFY |
| FOCUS-KEEPAWAKE | Keep screen awake | focus prefs | availability/default | `BOOL false` | VERIFY |
| FOCUS-ANIM | Ambient animation | focus/home UI | availability | `BOOL true` (reduced-motion still wins) | VERIFY |
| FOCUS-COMPLETE | Completion celebration | focus completion | threshold/copy | `INT 1` session; celebration `BOOL true` | VERIFY |
| ACTIVITY-FAVORITES | Favorites | activities | availability | `BOOL true` | VERIFY |
| ACTIVITY-FILTERS | Search/filter/sort | activities | availability | `BOOL true` | VERIFY |
| MISSION-XP | XP values / level thresholds | `MissionCenter` | values | `INT` list; default current table | NEW |
| MISSION-DAILY | Daily mission count | mission center | value | `INT 3` | NEW |
| PROGRESS-GARDEN | Tide Garden growth thresholds | progress | values | `INT` stage thresholds | NEW |
| PROGRESS-REPORT | Weekly tide report | progress | availability | `BOOL true` | VERIFY |
| PROGRESS-SHARE | Share report | progress | availability | `BOOL true` | VERIFY |
| NOTIF-CADENCE | Reminder cadence | notification scheduling | value | `INT 60` minutes | NEW |
| NOTIF-UNDO | Undo window | notification actions | value | `INT 10` seconds | VERIFY |
| NOTIF-COPY | Permission/reminder copy | `core/localization` | localized overrides | `STRING` map (en/es/hi) | VERIFY |
| THEME-DEFAULT | Default theme | design system | enum | `ENUM forest` | VERIFY |
| THEME-ENABLED | Enabled theme list | design system | list | `STRING_LIST system,forest,ocean,white,dark` | VERIFY |
| THEME-ICONS | Launcher icon variants | activity aliases | list | `STRING_LIST classic,ocean` | VERIFY |
| THEME-PACKS | Dynamic theme packs (task_14) | planned | availability + manifest URL | `BOOL false`; see task_14 | NEW |
| WIDGET | Tide widget | `TideWidgetProvider` | availability/refresh | `BOOL true`, `INT 30` min | VERIFY |
| LANG-AVAILABLE | Available languages | `core/localization` | list (never remove user's current language abruptly) | `STRING_LIST en,es,hi` | VERIFY |
| ONBOARD-COPY | Onboarding value props | auth/onboarding | copy/variant | `ENUM default` + per-locale copy | VERIFY |
| GUEST-MODE | Guest prompts | auth | availability/copy | `BOOL true` (auth itself never gated) | VERIFY |
| UPDATE-POLICY | Force/soft update policy | new | operational | see instruction §4.5 | NEW |
| MAINTENANCE | Maintenance mode | new | operational | see instruction §4.6 | NEW |
| KILL-SWITCH | Global safety switches | new | operational | `BOOL` per feature + global **safe mode** | NEW |

## Never remotely gated

| Surface | Reason |
|---|---|
| Sign-in/sign-up, Google auth, session handling | Security/authorization |
| Account deletion and data export | Legal/GDPR/Play policy |
| Telemetry consent, privacy choices | Legal/consent |
| Age gate/legal links | Legal |
| Data-integrity rules (sync reconciliation, deletion jobs) | Correctness |
| Notification/other permission flows | Platform policy; copy may vary, flow cannot be bypassed |
| Reduce motion, haptics, text size, language choice | Accessibility/user preference |
| Update/maintenance **enforcement** itself | Only the policy can be changed; the enforcement cannot be disabled by debug overrides |

## Phase 0 tasks

1. Verify every row against current code; delete rows that do not affect behavior.
2. For each eligible row: owner, type, default, constraints, version introduced, review date.
3. Decide grouping (one flag/param per capability) and write the evaluation-test name.
4. Mark rows that need a server-side kill switch (all network-backed features).
5. Fill the coverage denominator: `eligible = confirmed eligible rows`; baseline `integrated/tested`.
6. Freeze the wire/schema (implementation plan P0.3) only after this table is complete.

## Coverage report template (fill at C0 and again at C6)

| Metric | Target | Actual |
|---|---|---|
| Eligible features | 100% inventoried | TBD |
| Eligible features remotely integrated | 100% | TBD |
| Typed parameters integrated | 100% of registered params | TBD |
| Kill switches wired | 100% of network features | TBD |
| Features with automated evaluation tests | 100% | TBD |
| Update policy fields implemented | 100% of §4.5 | TBD |
| Maintenance fields implemented | 100% of §4.6 | TBD |
| Dashboard actions with real backend data | 100% | TBD |
| E2E scenarios evidenced | 100% of plan | TBD |
