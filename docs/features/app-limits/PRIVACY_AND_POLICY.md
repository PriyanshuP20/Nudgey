# App Limits — Privacy & Policy

## Data handling

- All usage data (minutes per app per day) and gate events stay on the device.
- No package names or usage figures are sent to analytics, sync or the backend — aggregate counts
  only (rules created, gates shown, outcomes).
- Usage history is deleted by Settings → Data & privacy → Delete data and expires after 60 days.
- Limited-app labels are stored locally for display only.

## Permissions

| Permission | Level | Purpose | Granting |
| --- | --- | --- | --- |
| `PACKAGE_USAGE_STATS` | Special app access | Read per-app daily screen time | Settings → Usage access |
| `SYSTEM_ALERT_WINDOW` | Special app access | Draw the intervention overlay | Settings → Display over other apps |
| `POST_NOTIFICATIONS` | Runtime dangerous | Reminders + monitor foreground notification | Runtime dialog |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | Normal + Play declaration | Background polling monitor | Automatic + Play Console form |
| Accessibility service (`BIND_ACCESSIBILITY_SERVICE`) | User opt-in | Instant app-switch detection | Settings → Accessibility |
| `RECEIVE_BOOT_COMPLETED` | Normal | Re-arm after reboot | Automatic |
| `QUERY_ALL_PACKAGES` | Restricted | Full installed-app list | Play declaration — avoided: use launcher-category queries + package visibility |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Special app access | Keep the monitor alive | User dialog — deferred |
| `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` | Special app access | Exact snooze/rollover | Alarms & reminders — deferred; use inexact alarms/WorkManager |

## Consent & degraded modes

- Every permission is explained before being requested, with a one-tap settings link.
- Declining degrades gracefully:
  - Usage Access off → timers unavailable; open-pause only (Accessibility) or feature off.
  - Overlay off → notification nudge instead of a gate.
  - Accessibility off → slower foreground-service polling.
  - Notifications off → overlay still works; reminders lost.

## Kill switch

- `Feature.APP_GATE = false` (local or remote) stops the monitor, dismisses any overlay and clears
  queued interventions immediately.
- PREVENT rules can be disabled individually, and the master off switch pauses all rules without
  deleting them.

## Play policy

- Usage Access, overlay and accessibility are each treated as sensitive by Google Play and require
  an in-app justification, one-tap settings links and Play Console declarations.
- Accessibility is **not part of v1**: Android 17.2 and Play policy restrict non-assistive
  accessibility use. It is deferred until a wellbeing exemption exists, gated by
  `Feature.APP_GATE_ACCESSIBILITY`. The Usage Access + overlay path works without it.
- No permission is used to read or collect the content of other apps — only package identity and
  aggregate screen time.
