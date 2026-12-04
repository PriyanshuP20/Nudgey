# Product & UX Audit — Nudgey 1.1.0

**Date:** 2026-11-29<br>
**Branch:** `feature/ui-ux-improvements`<br>
**Reviewed commit:** `644670e` (Ocean onboarding + themed goal step)<br>
**Working-tree caveat:** an uncommitted goal-step variant exists in `ValuePropositionScreen.kt` and
`OceanOnboardingTest.kt` (full-bleed theme backdrop, per-goal motifs, pill CTA, screenshot test). It
compiles, but the new test has not been run and the variant is not installed. It is not the reviewed
commit and is not counted as shipped behavior.

**Status:** Advisory, read-only audit. No product code was changed for this report.

---

## 1. Executive verdict

Nudgey's core loop and visual identity are strong. The live product is **over-built in breadth and
under-finished at the moments that matter**:

- The onboarding asks for a goal and promises a daily plan, but **Today is not enabled in the live
  config**, the goal cannot be edited, and Home does not use the goal-based recommendation.
- **App Limits is live** (`feature.app_gate=true`) and prominent on Home, but it is not yet
  trustworthy: boot/foreground-service, DND restore, unknown-usage, permission-revocation, hard-gate
  bypass, overlay accessibility and permission sequencing all need work.
- The app carries **19 routes, up to 5 bottom tabs, 34 dialogs, 7 themes, four mission tabs, four
  progress tabs, and a second restrictive product** (App Limits). That is more surface than a calm
  “one small daily action” companion needs.

**Recommendation:** the next release should **consolidate and harden**, not add new destinations.
The smallest coherent release is “First Three”: make the goal/plan real on Home, frame progress
weekly, make the guest truly local, add one opt-in daily reminder, and put App Limits into beta with
a soft default.

---

## 2. Live state (evidence)

| Fact | Evidence |
|---|---|
| Current app version | `1.1.0` / `versionCode 5` (`gradle.properties`, `app/build.gradle.kts`) |
| Live content config | Revision 9, fetched 2026-11-29 from `/v1/content/config` |
| App Limits live | `feature.app_gate=true` in the live config |
| Today live | `feature.today` is **absent** from the live flags; `Feature.TODAY` defaults to `false` |
| Home navigation | Live Home screenshot shows 4 tabs: Home, Missions, Progress, Settings |
| Default daily goal | `DEFAULT_DAILY_GOAL_SESSIONS = 4` (`FocusModels.kt`) |
| North star | 3 intentional focus sessions per **week** (`PRODUCT_BRIEF.md`) |
| First session | Always `FIRST_SESSION_MINUTES = 10` (`TodayPlan.kt`) |
| Daily mission | “Focus for 25 minutes” / “Complete a 25-minute focus session today” (server seed) |
| Goal editor | `OnboardingPreferences.setGoal` is called only from onboarding; no Settings path |
| Guest auth | First launch calls `provider.signInAnonymously()`; sync starts for any authenticated state |
| App Limits monitor | Foreground service, 5 s loop; up to ~12 s enforcement bound; ongoing notification |
| Unused/dead | `HomeCheckInCard` has no call site; `TideGardenScreen` has no call site |
| Screenshots | Live Home: `docs/screenshots/product-review-2026-11-29-home.png`; committed goal step: `docs/screenshots/product-review-2026-11-29-goal-{forest,ocean,ocean-light}.png`; App Limits: `docs/screenshots/app-limits/` |

---

## 3. Findings

### P0 — The personalization promise is broken

- The goal step says “We will shape your daily plan around it. You can change it later.”
  (`onboarding_goal_subtitle`), but:
  - `Feature.TODAY` is off in the live config, so the goal-based `TodayPlan` is never shown.
  - Home uses the configured/default focus duration, not `recommendToday`.
  - The goal has no Settings editor.
  - Skipping the goal produces no goal, no first-session card, and no personalized plan.
- The first session is always 10 minutes, while the daily mission asks for 25 minutes. A new user can
  reasonably feel they “failed” their first mission.
- **Fix:** ship the goal-based plan on Home; add a goal editor; make first-session minutes goal-aware
  (10/15/25); store a default when skipped; or remove the goal step until it is used.

### P0 — Guest installs contradict local-first

- `DefaultAuthRepository` silently signs in anonymously; `NudgeyApp` starts sync for any
  authenticated state.
- This conflicts with the “guest local-only” status and the privacy-conscious persona; an offline
  first launch can fall through to Login.
- **Fix:** default to a truly local guest; create an anonymous/cloud identity only on explicit
  “Back up anonymously” opt-in; do not start sync before that.

### P0/P1 — App Limits reliability and trust

Independent QA found, among others:

- Foreground-service start after reboot can fail silently (`AppGateBootReceiver` swallows it); no
  limits until the user opens Nudgey.
- DND can stay on after a crash/reboot/force-stop; boot restores break alarms only.
- A reboot during a session can shift the completion day/streak.
- Unknown UsageStats is treated as zero, producing false interventions and “limit reached”
  notifications while under the limit.
- PREVENT can be dismissed with one tap and then re-gates every ~45 s; there is no hold-to-confirm.
- Denying overlay permission disables enforcement entirely, while the privacy document promises a
  notification-only degraded mode.
- Revoking permissions leaves a foreground service/notification running.
- Sign-out/401 can leave the previous account's local history visible until the next sign-in.
- No global off switch; a zero-rule Home card hides the Manage action and shows an empty bar.
- App Limits error copy says “Check your connection” for a local DB failure.
- The overlay/editor are non-scrollable, miss navigation-bar insets, read Close first in TalkBack,
  and have deferred 200%/RTL/tablet passes.
- **Fix before promoting:** default NUDGE; make PREVENT opt-in/honest with hold/grace; fix
  boot/DND/unknown-usage/permission-revocation; add global off; sequence permissions; make the
  overlay/editor scrollable and modal; or keep hard mode behind a flag and Play-policy review.

### P1 — Daily 4-session goal contradicts the weekly north star

- Home opens with a 0/4 daily ring; the product north star is 3 sessions per week.
- This frames a 3×/week user as 90% behind and encourages overuse.
- **Fix:** make weekly 3 sessions the primary frame; keep a daily target optional and default it to
  1–2.

### P1 — First-run completion and return loop

- The goal step has no visible Back and a disabled Continue that is not explained.
- “Get started” opens the goal step; the label is misleading.
- The completion screen stacks 3 stats, 5 mood chips, and 4 tags; the Continue CTA is below the fold
  at 100% (UX audit).
- There is no daily reminder step; the schedule is off and notification permission is only requested
  from Settings/Notifications.
- **Fix:** rename the final CTA; make the goal step backtrackable; sticky completion CTA; one
  optional reflection; offer a daily reminder after the first completed session with permission at
  that moment.

### P1 — Surface, navigation and dialog sprawl

- 19 route objects; up to 5 bottom tabs; the Today tab can disappear for the day.
- Bottom nav is hidden on 9 routes, including Notifications, while `UX_UI_SPEC.md` says it stays.
- 34 dialog surfaces, 16 in Settings, zero real `ModalBottomSheet`s.
- The in-screen App Limits editor has no `BackHandler`; Back exits the screen and loses edits.
- **Fix:** merge Today into Home; four fixed tabs; adopt a sheet/page/dialog taxonomy; ~14 dialogs;
  make Back dismiss the topmost surface; keep tab visibility consistent.

### P1 — Theme copy and identity leaks

- “Your tide turned” / “start a new tide today” appear on Forest Home (`tide_reset_*`).
- “Low tide today” and reef copy appear in Progress for non-Ocean themes.
- `NudgeyThemeCopy` covers only 7 strings; most feature copy is not theme-aware.
- 7 themes / 6 identities, with two near-duplicate neutral pairs.
- **Fix:** centralize or neutralize copy; keep Forest/Ocean/System primary and put the rest under
  “More themes”; freeze theme expansion.

### P1 — Missions credibility

- The manual “social-free” mission awards XP for self-report, requires a completed focus session,
  and its copy says “Connect with someone.”
- `SOCIAL_FREE` and “stay off social apps” are not verifiable.
- **Fix:** remove XP for self-reported actions or make it reflection-only; one daily/weekly set.

### P1 — Localization and server content

- Server seeds only `en`; mission copy falls back to `copy["en"]`.
- The onboarding art bakes English headline/benefit text; hi/es users see English art with localized
  chrome.
- **Fix:** localized fallback or hi/es server payloads; move onboarding text to Compose over
  text-free art (also fixes 200% scaling and RTL/cropping).

### P1 — Measurement

- No onboarding or activity analytics events; telemetry consent defaults off.
- The activation/retention hypotheses cannot be evaluated.
- **Fix:** consent-gated events for `onboarding_started/completed`, `first_session_started/completed`,
  `session_ended_early`, `activity_started`, `reminder_enabled`, `app_limits_opted_in`; no raw usage
  or reflection text.

---

## 4. Add / modify / remove

### Add (user value)

1. A goal-based **Today plan on Home** (focus minutes + activity + mission + mood).
2. **One daily nudge** at a chosen time with a one-tap Start Focus.
3. **Focus shield** during sessions; a positive replacement at the app-limits gate.
4. **Activities count in the daily loop** (FEAT-03), not only a separate streak.
5. One-tap **post-session reflection** and a Journal link.
6. A **gentle restart** after a missed day (Tide Reset as a notification/Home state).
7. A **“Make it yours”** theme/language moment after the first session (also makes Ocean art
   reachable on a clean install).
8. **Weekly 3-session progress**, with a calm goal-met state.

### Modify / revamp

1. Merge Today into Home; four fixed tabs; remove the Today tab/dismiss X.
2. Goal editor; use the goal; rename the three goal concepts (intention / daily target / Progress
   goals).
3. App Limits: benefit-first setup, sequential permissions, soft default, honest PREVENT, global
   off, degraded-mode truth, scrollable/modal overlay, lifecycle fixes.
4. Onboarding: goal-aware first session, skip stores a default, sticky completion CTA, daily
   reminder offer, text-free/localized art.
5. Home hierarchy: plan first; activities before App Limits; App Limits card only when rules exist
   or the user opens it; no lost-streak card in Forest.
6. Missions: remove XP for self-report; demote Special/levels; one daily set.
7. Progress: weekly insight default; Goals to Settings; fewer tabs/overlays.
8. Settings: four full-screen groups; Developer/Diagnostics out of production; theme picker 3 +
   More.
9. Notifications: chronometer instead of 1 s progress; undo delete; non-color unread cue; permission
   after first session.
10. Fix the late-night greeting (“Good evening” at 2:25 AM).

### Remove / defer

1. `HomeCheckInCard`, `TideGardenScreen`, hidden sound/schedule fields, unreachable premium rows.
2. The Today tab/dismiss state if not merged; a tab must not vanish.
3. XP/levels/Special missions (or demote).
4. The 7-theme primary picker (3 + More); theme expansion.
5. Developer/Diagnostics and technical About from production.
6. 5 s App Limits polling and 1 s notification updates (replace with events/chronometer).
7. Forced 1.4 s splash.
8. Duplicate journey links (Settings “Your Journey” duplicates Profile/Progress).
9. Hard gate in production until the lifecycle and Play-policy review are complete.

---

## 5. Recommended next release — “First Three”

**Goal:** make the first week finishable, the daily plan real, and the guest truly local. No new
routes, no new tabs, no new permissions.

1. Guest-local by default; explicit anonymous backup; no silent sync.
2. Goal-aware first session; goal editor; skip stores a default; Today merged into Home; first-7-days
   “First Three” state.
3. Weekly 3-session frame; daily target optional (1–2).
4. One primary Start action; App Limits card only with rules or explicit entry; hard mode off.
5. Opt-in daily reminder after the first completed session.
6. App Limits beta hardening: reboot, DND, unknown usage, permission revocation, overlay/editor,
   sequential permissions, global off.
7. Localized content fallback; theme-copy cleanup; dead-code removal; docs refresh.
8. Measurement events (consent-gated).

**Do not build:** iOS, premium, AI coach, social/leaderboards, more missions/XP, more themes, new
charts.

**Success metrics:** first session within 24 h ≥ 60% of installs; D7 ≥ 15%; 3+ sessions in the first
7 days; reminder opt-in meaningful; no increase in early exits; crash-free users.

---

## 6. Verification and known gaps

- **Ran for this audit:** live config fetch (revision 9); live Home capture; targeted host tests
  (49/49 domain+focus per independent QA); last connected XML 11/11 (CriticalFlow 7 +
  OceanOnboarding 4); tier validation (43 classes / 92 methods) and contract tests 14/14.
- **Not green:** the last full connected suite had unrelated failures/timeouts; `:app:lintDebug`
  has 8 pre-existing errors in untouched splash/translation files; full 200%/RTL/tablet/reboot/DND
  manual passes are not done.
- **Not verified:** the uncommitted goal-step variant; Ocean Light/200% screenshots for all new
  surfaces; App Limits reboot/DND/permission scenarios on device.
- **Docs caveat:** `docs/STATUS.md` and `PRODUCTION_READINESS_AUDIT.md` predate 1.1.0; this report
  is the current product/UX snapshot.

---

## 7. Independent audit trail

- Product strategy audit — session `ses_ddc14d621ffexk9CzdyIe45zmX`
- UX/UI audit — session `ses_ddc14d61fffeINcLoW85zpuhjo`
- QA/trust audit — session `ses_ddc14d61affe07Y9pZzW4IKBd9`
- Accessibility audit — session `ses_ddc14d619ffeD6UCDq5QFnuy2R`

Evidence files: live Home `docs/screenshots/product-review-2026-11-29-home.png`; committed goal step
`docs/screenshots/product-review-2026-11-29-goal-forest.png`,
`...-goal-ocean.png`, `...-goal-ocean-light.png`; App Limits captures
`docs/screenshots/app-limits/`. The uncommitted goal-step WIP has no persisted screenshot yet.
