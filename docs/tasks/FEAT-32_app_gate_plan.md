# FEAT-32 — Mindful App Gate (doomscroll limits)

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
  (~15–30 s) for users who decline Accessibility.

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
