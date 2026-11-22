# FEAT-32 — Mindful App Gate (doomscroll limits)

> Canonical documentation: [`docs/features/app-limits/`](../features/app-limits/README.md) —
> product spec, technical design, and privacy & policy. This file remains the working plan and
> permission inventory for the task.

## Status (22 Nov 2026)

**v1 implemented** on `feature/app-limits` and device-verified on SM-X115:

- Policy engine, SQLDelight rules/usage/events + migration, repository and Koin wiring.
- App Limits screen, app picker, rule editor, Home card, Settings row/search and deep link.
- Usage Access reader, special-use foreground monitor, boot restore, overlay activity, local
  reminders and data-deletion cleanup.
- Policy unit tests, repository/overlay instrumentation tests, manual open-pause/nudge/hard-gate
  and Continue/Snooze flows.

**Deliberately deferred:** AccessibilityService fast-detect (Play policy risk), setup wizard,
weekly insight, grouped/per-weekday limits, hold-to-confirm Continue, and the full TalkBack,
200% text, RTL and screenshot passes. See the README for the release-safe v1 scope.


## Goal

Let users pick distracting apps, set daily time limits, and have Nudgey intervene — a themed nudge or
a hard gate — before or after the limit. This upgrades the backlog's FEAT-32 "App interruption
experiment" into a real product surface.

## Modes

| Mode | Behaviour |
| --- | --- |
| **Nudge** (soft) | After the daily limit, opening the app shows a themed overlay: time used today, a 10-second breathing pause, jump into a Nudgey focus session, Snooze 5 minutes, or Continue anyway. |
| **Prevent** (hard) | After the daily limit, the app is gated. The overlay offers breathing/focus only; Continue is removed or requires hold-to-confirm. |
| **Open pause** | Before the limit, opening a selected app shows a short 3–5 second pause ("Is this what you want right now?"). Instantly dismissible. |
| **Focus shield** | While a Nudgey focus session runs, selected apps are hard-gated automatically; this plugs into the existing Social-Free mission and DND. |

## Platform approach (Android)

There is no API that truly prevents another app from opening (device-owner/kiosk is inappropriate).
The realistic, Play-safe design:

- **Usage Access (`PACKAGE_USAGE_STATS`)** — the sanctioned way to read per-app screen time; powers
  daily counters and limit enforcement.
- **AccessibilityService** (optional, opt-in) — detects app switches instantly so the pause/gate
  appears the moment the target app opens instead of on the next poll.
- **Full-screen overlay (`SYSTEM_ALERT_WINDOW`)** — the intervention screen drawn over the target app;
  this is the "block".
- **Fallback without Accessibility** — a foreground-service monitor polling `UsageStatsManager`
  (~5 s while the screen is on) for users who decline Accessibility.

Flow: window change (or poll) → identify foreground package → match against limits → evaluate policy →
show overlay or stay silent.

## Policy engine (pure, testable)

```text
policy = per-app { dailyLimit, mode, openPause, startHour, endHour }
allowed = allowlisted package (dialer, emergency, settings, launcher)
          OR limit not exceeded OR snoozed
intervene when: hard gate reached, OR openPause enabled (unless snoozed)
```

- Daily window resets at local midnight.
- Quiet hours plus a per-app cooldown between interventions.
- Allowlist (calls, emergency, settings) always bypassable.
- Kill switch: `Feature.APP_GATE` disables everything instantly, including the overlay service.

## UX

- **Setup wizard**: pick apps from the installed list → Nudge or Prevent → daily minutes (5 m–4 h) →
  optional open pause → explain Usage Access, overlay and Accessibility with one-tap links to each
  system settings screen.
- **Home/Settings card "App limits"**: today's usage per app, remaining time, edit/delete, global off.
- **Overlay screen**: fully themed (Forest/Ocean), app icon and time used, breathing halo, actions
  (Pause & focus, Snooze, Continue), selection haptic, TalkBack-safe, respects reduced motion and
  system bars.
- **Notifications**: optional "10 minutes left" reminders; never spammed.
- **Progress/missions**: gate events count toward the Social-Free mission; streaks show "gates
  resisted".

## Data model & architecture

- New feature module `feature/appgate` (mirrors `feature/notifications`).
- `core/domain/appgate`: `AppLimitPolicy`, `AppLimitRepository`, `UsageSnapshot`, pure
  `AppGatePolicyEngine`.
- `core/data`: SQLDelight tables `app_gate_rule`, `app_gate_event`; usage read through an Android
  `UsageAccessDataSource` behind an expect/actual seam.
- Android: `AppGateAccessibilityService`, `AppGateOverlayService`, `AppGateMonitor`
  (foreground-service polling fallback), `AndroidUsageAccessController`.
- Routes: `AppRoute.AppLimits`; Settings search entry; `Feature.APP_GATE` default off.

## Permissions & policy

- Usage Access, Display-over-other-apps, Accessibility (optional), Notification.
- Everything opt-in with in-app explanations and one-tap settings links; usage data never leaves the
  device; no analytics on which apps are limited by name.
- Play policy: Accessibility usage for wellbeing app-limiting needs the accessibility-purpose
  justification in Play Console and strict review. Ship the Usage-Access + overlay path first (no
  Accessibility); add Accessibility later only if approved — this also keeps a compliant fallback.

## Edge cases

- Mid-call → allowlist bypass.
- App updated/reinstalled → rule persists by package; re-add by name.
- Reboot → rules reload; monitor restarts via boot receiver.
- Nudgey focus session running → Focus shield active; ends with the session.
- Snooze expiry, midnight rollover, timezone change.
- Overlay spam protection: minimum cooldown between interventions per app.

## Testing & rollout

- Unit: policy-engine matrix (limits, hours, snooze, allowlist, midnight).
- Instrumentation: wizard, overlay, block/nudge flows, kill switch, TalkBack.
- Device: SM-X115 and LM-F100, including 200% text and reduced motion.
- Rollout: flag off → internal → beta → per-user enable.

## Build order

1. Policy engine + usage-access data source + Settings UI (no overlay).
2. Overlay nudge/prevent + foreground-service monitor (no Accessibility).
3. Open pause + notifications + missions/streak tie-in.
4. Optional Accessibility fast-detect + Play policy review.

## Permission inventory

### By use case

| Use case | Permission(s) | Android level | How the user grants it | Required? |
| --- | --- | --- | --- | --- |
| Read per-app screen time and enforce daily limits | `PACKAGE_USAGE_STATS` | Special app access (appop) | Settings → Usage access | Yes, core |
| Draw the intervention screen over the target app | `SYSTEM_ALERT_WINDOW` | Special app access | Settings → Display over other apps | Yes for Nudge/Prevent/Open pause |
| Detect app switches instantly | AccessibilityService (`android.permission.BIND_ACCESSIBILITY_SERVICE`) | Service permission, user opt-in | Settings → Accessibility | No — fast-detect only |
| Run the background monitor without Accessibility | `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` (API 34+) | Normal declaration + Play Console form | Automatic; Play declaration | Yes for the polling fallback |
| Show the monitor's foreground notification | `POST_NOTIFICATIONS` | **Runtime dangerous** | Runtime dialog | Yes (API 33+) |
| “10 minutes left” and limit-reached reminders | `POST_NOTIFICATIONS` | **Runtime dangerous** | Runtime dialog | Yes |
| Re-arm the monitor after reboot | `RECEIVE_BOOT_COMPLETED` | Normal | Automatic | Yes |
| List installed apps for the picker | `QUERY_ALL_PACKAGES` | Restricted (Play review) | Play declaration | No — prefer launcher-category query + package visibility |
| Keep the monitor alive through battery optimisation | `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Special app access | User dialog | No — avoid in v1 |
| Exact snooze / midnight reset timing | `SCHEDULE_EXACT_ALARM` or `USE_EXACT_ALARM` | Special app access | Settings → Alarms & reminders | No — use inexact alarms/WorkManager |

### Dangerous permissions

Only one runtime-dangerous permission is needed:

- **`POST_NOTIFICATIONS`** — reminders and the foreground-service notification. Standard runtime
  prompt with a rationale screen on denial (reuse the existing notification-permission flow).

Everything else is **normal**, a **special app access** (Usage Access, Display over other apps,
Alarms & reminders, Battery optimisation) or an **Accessibility opt-in** — no other
runtime-dangerous permissions are required. Play treats Usage Access, overlay and Accessibility as
sensitive, so each needs its own in-app explanation, one-tap settings link, and a Play Console
declaration.

### Degraded paths when permissions are declined

| Declined | Degradation |
| --- | --- |
| Usage Access | Timers unavailable; Nudge/Prevent degrade to open-pause only (if Accessibility is on), or the feature is off |
| Display over other apps | No overlay; degrade to notification nudge after the limit |
| Accessibility | Slower detection via the foreground-service poll (~15–30 s) |
| Notifications | Overlay still works; reminders are lost (notify once and continue) |
| Battery optimisation | Monitor may be killed in the background; Accessibility path is unaffected |

### Minimal v1 permission set

`PACKAGE_USAGE_STATS` + `SYSTEM_ALERT_WINDOW` + `POST_NOTIFICATIONS` +
`FOREGROUND_SERVICE_SPECIAL_USE` + `RECEIVE_BOOT_COMPLETED`. Accessibility, `QUERY_ALL_PACKAGES`,
battery optimisation and exact alarms are deliberately deferred.

---

# Full product & engineering plan

## 1. Discovery

How a user first meets App Limits:

1. **Settings search** — “app limits”, “block instagram”, “screen time” synonyms resolve to the
   App Limits destination.
2. **Home card** — a “Take back your time” card appears when the check-in mood is LOW or when the
   user has exceeded the daily goal of sessions (reuses Home recommendation slots).
3. **Post-focus completion** — “Apps that break your focus: set a limit” row on the completion
   screen after the first few sessions.
4. **Proactive usage insight** — a one-time weekly notification: “You averaged 2 h 10 m on Shorts
   this week. Want a limit?” (frequency-capped, consent-aware, never during focus).
5. **Onboarding (future)** — optional goal-linked step; not in v1.

Every entry point is gated by `Feature.APP_GATE` (default off) and links into the same setup wizard.

## 2. Tracking

**Sources**
- `UsageStatsManager` daily aggregates per package — source of truth for limit minutes.
- Optional Accessibility window events — instant foreground-app detection and the open-pause trigger.
- Foreground-service polling fallback (5 s while the screen is on) when Accessibility is off.

**What is stored (on-device only)**
- Per-day minutes per limited package (`app_gate_usage`).
- Event log (`app_gate_event`): `LIMIT_REACHED`, `PAUSE_SHOWN`, `PAUSE_COMPLETED`,
  `CONTINUED_ANYWAY`, `SNOOZED`, `GATE_SKIPPED`, `FOCUS_STARTED`.

**Privacy rules**
- No package usage data leaves the device.
- Analytics receives aggregate counts only (rules created, gates shown, outcomes) — never app names.
- Usage history is deleted with “Delete data” and expires after 60 days.

## 3. Limits

- Per-app rule: `dailyLimitMinutes` (5–240), `mode` (NUDGE/PREVENT), `openPauseSeconds` (0–30),
  optional active window (`startHour`–`endHour`), cooldown between interventions, snooze duration.
- Daily rollover at local midnight; timezone changes re-anchor to the new local day.
- Remaining time is shown on the Home card, Settings rows and the limit-reached notification.
- Future: shared group limits (e.g. “Social 60 min across Instagram/TikTok”), per-weekday windows
  (ties into FEAT-09/FEAT-35).

## 4. Nudges (intervention ladder)

| Step | Trigger | Behaviour |
| --- | --- | --- |
| Reminder notification | 10 minutes left | Passive, one per day per app |
| Open pause | App opens and `openPauseSeconds > 0` | 3–5 s themed pause; dismiss or “Pause & breathe” |
| Limit nudge | NUDGE mode and limit reached | Overlay: time used, 10 s breathing, Start focus, Snooze 5 m, Continue anyway |
| Hard gate | PREVENT mode and limit reached | Overlay with breathing/focus only; Continue removed or hold-to-confirm |
| Focus shield | Nudgey focus session running | Selected apps hard-gated until the session ends |

Escalation within a day: after N “Continue anyway”, the overlay copy gets firmer and the breathing
step becomes required once.

## 5. Blocking & allowlist

- The overlay is a themed full-screen window (`SYSTEM_ALERT_WINDOW`), single instance, with
  per-app cooldown to avoid spam.
- Always-allowlisted: dialer, emergency dialer, system settings, launcher, and Nudgey itself.
- User allowlist: any chosen app can be exempted per rule or globally.
- Kill switch: `Feature.APP_GATE=false` (or remote flag) stops the monitor, dismisses the overlay
  immediately, and clears any queued interventions.

## 6. Focus shield

- While a focus session is RUNNING/PAUSED, PREVENT rules for all selected apps are enforced.
- Reuses the existing Social-Free mission event and DND state; shield ends with the session.
- A pinned notification states “Focus shield is on — 3 apps gated”.

## 7. Notifications & snooze

- Notification types: 10-minutes-left, limit reached, daily digest line, weekly insight (capped).
- All respect the notification permission, digest category toggles and quiet hours.
- Snooze: 5 minutes by default, max N per app per day; persists across reboot; a “Snoozed until
  14:05” chip is shown inside Settings.

## 8. Permission wizard

1. Explain the feature (one screen, three bullets).
2. Usage Access → settings intent → detect grant on return.
3. Display over other apps → settings intent → detect grant on return.
4. Optional Accessibility (skippable, benefits explained).
5. Notification permission if not granted.
6. Pick apps → choose mode → set minutes → done; degraded paths if steps are skipped.

## 9. Data model (SQLDelight)

```sql
CREATE TABLE app_gate_rule (
  id TEXT PRIMARY KEY,
  package_name TEXT NOT NULL UNIQUE,
  app_label TEXT NOT NULL,
  mode TEXT NOT NULL,               -- NUDGE | PREVENT
  daily_limit_minutes INTEGER NOT NULL,
  open_pause_seconds INTEGER NOT NULL DEFAULT 0,
  window_start INTEGER,             -- 0-23 or NULL
  window_end INTEGER,
  cooldown_minutes INTEGER NOT NULL DEFAULT 15,
  enabled INTEGER NOT NULL DEFAULT 1,
  sort_order INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE app_gate_usage (
  day INTEGER NOT NULL,             -- local epoch day
  package_name TEXT NOT NULL,
  minutes INTEGER NOT NULL,
  PRIMARY KEY (day, package_name)
);

CREATE TABLE app_gate_event (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  ts INTEGER NOT NULL,
  day INTEGER NOT NULL,
  package_name TEXT NOT NULL,
  type TEXT NOT NULL,
  outcome TEXT NOT NULL
);
```

Snooze state and wizard step live in preferences.

## 10. Architecture

```text
feature/appgate
  AppLimitsScreen / AppLimitsWizard / AppGateOverlayScreen / AppLimitsViewModel
  AppGatePolicyEngine (pure)
core/domain/appgate
  AppLimitRule, AppGateEvent, AppLimitRepository, UsageSnapshot
core/data/appgate
  SqlDelightAppLimitRepository, UsageAccessDataSource (expect/actual)
app/android
  AppGateMonitor (foreground service, polling fallback)
  AppGateAccessibilityService (optional fast path)
  AppGateOverlayService (SYSTEM_ALERT_WINDOW)
  AppGateBootReceiver
```

Flow: monitor → `AppGatePolicyEngine.evaluate(rule, usage, foregroundPackage, now, focusActive)` →
overlay/notification/nothing.

## 11. Policy engine priority

1. Kill switch off → allow.
2. Package allowlisted → allow.
3. Focus shield active + PREVENT rule → gate.
4. Open pause due and not snoozed → pause.
5. Limit reached + mode → nudge or gate.
6. Otherwise → silent.

## 12. Metrics (on-device, aggregate-only)

- Rules created, per-mode counts.
- Interventions shown / paused / continued / snoozed / focus-started.
- Median daily minutes on limited apps before vs after the rule (rolling window).
- Kill-switch activations (health signal).

## 13. Testing

- Unit: policy-engine matrix — limits, windows, rollover, snooze, allowlist, focus shield,
  kill switch, escalation.
- Instrumentation: wizard happy/declined paths, overlay nudge/prevent, hold-to-confirm, snooze,
  kill switch, TalkBack, 200% text, RTL, reduced motion.
- Device: SM-X115 + LM-F100; battery check for the monitor service; reboot persistence.

## 14. Rollout

- **P0** — policy engine, usage access, rules UI, notifications, no overlay.
- **P1** — overlay nudge/prevent + foreground-service monitor + kill switch.
- **P2** — open pause, focus shield, missions/streak tie-in, snooze hardening.
- **P3** — Accessibility fast path + Play policy review + weekly insights.

## 15. Open questions

- Hold-to-confirm vs fully removing “Continue anyway” on PREVENT.
- Default suggested limits per app category (e.g. social 30 m).
- Max snoozes per day (proposed: 3).
- Group limits and per-weekday windows (defer to FEAT-09/FEAT-35).
- Whether PREVENT can be remotely disabled per app by support (kill-switch per rule).
