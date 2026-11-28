# App Limits — Product Spec

## Problem

Users install Nudgey to spend less time in "doomscroll" apps, but nothing in the product closes the
loop between intention and action. They set a goal, then open the same apps out of habit.

## Goal

Give users a private, respectful way to reclaim attention:

- pick the apps that drain them,
- set a daily time budget per app,
- get a nudge before or when they hit the budget,
- optionally block the app after the budget,
- always keep an escape hatch (calls, emergencies, settings).

## Non-goals (v1)

- Remote monitoring, parental controls or workplace enforcement.
- Cross-device sync of limits (device-local by design).
- True app uninstall/prevention — Android does not allow third-party apps to stop another app from
  launching; the gate is a full-screen intervention drawn over the target app.

## Personas

- **Evening scroller** — wants one soft nudge after 30 minutes of social apps.
- **Focus protector** — wants hard gates during Nudgey focus sessions only.
- **Habit builder** — wants the 3-second open pause to interrupt the autopilot.

## Modes

| Mode | Trigger | Behaviour |
| --- | --- | --- |
| Reminder notification | 10 minutes left | Passive, once per app per day |
| Open pause | App opens, `openPauseSeconds > 0` | 3–5 s themed pause; dismiss or breathe |
| Limit nudge (NUDGE) | Daily limit reached | Overlay: time used, 10 s breathing, Start focus, Snooze 5 m, Continue anyway |
| Hard gate (PREVENT) | Daily limit reached | Overlay with breathing/focus only; Continue removed or hold-to-confirm |
| Focus shield | Nudgey focus session running | Selected PREVENT apps are hard-gated until the session ends |

Escalation: after repeated "Continue anyway" in one day, copy becomes firmer and the breathing step
is required once.

## Discovery

1. Settings search — "app limits", "block instagram", "screen time".
2. Home card — "Take back your time" when the check-in mood is LOW or the daily goal is met.
3. Post-focus completion — "Apps that break your focus: set a limit".
4. Weekly usage insight notification (frequency-capped, never during focus).

Every entry point is gated by `Feature.APP_GATE` and lands in the same setup wizard.

## UX flows

### Setup wizard

Explain (3 bullets) → Usage Access → Display over other apps → optional Accessibility →
Notification permission → pick apps → choose mode → set minutes → done.
Each permission screen has a one-tap settings link and a Skip with a documented degraded mode.

### Settings & Home

- App Limits destination lists rules with today's usage, remaining time, mode and edit/delete.
- Home card shows total remaining minutes across limited apps.
- Global off switch pauses all rules without deleting them.

### Intervention overlay

Themed (Forest/Ocean), shows the target app icon and time used, a breathing halo, and themed
actions with a selection haptic. TalkBack-safe, reduced-motion aware, respects system bars.

## Notifications

- 10-minutes-left, limit reached, digest line, weekly insight.
- Respect the notification permission, digest category toggles and quiet hours.
- Snooze: 5 minutes, max 3 per app per day, persists across reboot.

## Metrics (on-device, aggregate only)

- Rules created and mode distribution.
- Interventions shown / paused / continued / snoozed / focus-started.
- Median daily minutes per limited app before vs after the rule.
- Kill-switch activations.

Success outcome: after 14 days of a rule, median daily minutes on that app drop by ≥ 20% or the
user reports the intervention as helpful.

## Rollout

- **P0** — policy engine, Usage Access, rules UI, notifications (no overlay).
- **P1** — overlay nudge/prevent + foreground-service monitor + kill switch.
- **P2** — open pause, focus shield, missions/streak tie-in, snooze hardening.
- **P3** — weekly usage insights + Play policy review of the FGS declaration.

## Open questions

- Hold-to-confirm vs removing Continue entirely on PREVENT.
- Suggested default limits per category (e.g. social 30 m).
- Max snoozes per day (proposed 3).
- Group limits and per-weekday windows (defer to FEAT-09/FEAT-35).
