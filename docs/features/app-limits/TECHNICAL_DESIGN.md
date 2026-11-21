# App Limits — Technical Design

## Module layout

```text
feature/appgate
  AppLimitsScreen.kt          # rules list, usage, edit/delete, global switch
  AppLimitsWizard.kt          # permission + rule setup
  AppGateOverlayScreen.kt     # intervention UI (nudge / gate / pause)
  AppLimitsViewModel.kt
  AppGatePolicyEngine.kt      # pure decision function

core/domain/appgate
  AppLimitRule.kt             # model
  AppGateEvent.kt             # event types + outcomes
  AppLimitRepository.kt       # rules/usage/events store interface
  UsageSnapshot.kt

core/data/appgate
  SqlDelightAppLimitRepository.kt
  UsageAccessDataSource.kt    # expect
  UsageAccessDataSource.android.kt  # UsageStatsManager actual

app/android
  AppGateMonitor.kt           # foreground service, polling fallback
  AppGateAccessibilityService.kt    # optional fast detection
  AppGateOverlayService.kt    # SYSTEM_ALERT_WINDOW window
  AppGateBootReceiver.kt      # re-arm after reboot
```

## Data model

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

Snooze state and the wizard step live in preferences.

## Policy engine (pure)

```text
evaluate(rule, minutesUsed, foregroundPackage, now, focusActive, snoozedUntil):
  1. Feature.APP_GATE off            -> ALLOW
  2. allowlisted package             -> ALLOW
  3. focusActive && mode == PREVENT  -> GATE
  4. openPause due && !snoozed       -> PAUSE
  5. minutesUsed >= limit && mode    -> NUDGE or GATE
  6. otherwise                       -> SILENT
```

- Allowlist: dialer, emergency dialer, system settings, launcher, Nudgey.
- Daily rollover at local midnight; timezone changes re-anchor to the new local day.
- Cooldown between interventions per app; escalation counter per day.

## Services

### AppGateMonitor (foreground service)

- `FOREGROUND_SERVICE_SPECIAL_USE` (Play-declared with a demo video), shows a pinned "App limits"
  notification.
- Polls Usage Access every 5 s while the screen is on (every 30 s while it is off).
- Emits foreground-package + usage to the engine; overlays are opened by `AppGateOverlayService`.
- Android 15 order of operations: a background FGS start while holding `SYSTEM_ALERT_WINDOW`
  requires a visible overlay window first — show the overlay before starting/refreshing the
  service.

### AppGateAccessibilityService (deferred, not in v1)

- Research (`RESEARCH.md`) shows Android 17.2 + Play policy block non-assistive accessibility use.
  The service is removed from the v1 build plan and only re-added if Play grants a wellbeing
  exemption; it stays behind `Feature.APP_GATE_ACCESSIBILITY`.

### Usage Access data source

- `PACKAGE_USAGE_STATS`; day windows computed in UTC from the device timezone.
- Empty results while the device is locked mean "unknown", never zero.
- Persist daily totals locally instead of relying on the short-lived event log.

### AppGateOverlayService

- Full-screen themed window over the target app; single instance.
- Per-app cooldown; dismissed by timeout, action or the kill switch.

## Permissions

See [PRIVACY_AND_POLICY.md](PRIVACY_AND_POLICY.md). Minimal v1 set:

`PACKAGE_USAGE_STATS` + `SYSTEM_ALERT_WINDOW` + `POST_NOTIFICATIONS` +
`FOREGROUND_SERVICE_SPECIAL_USE` + `RECEIVE_BOOT_COMPLETED`.

## Testing

- **Unit** — policy-engine matrix: limits, windows, rollover, snooze, allowlist, focus shield,
  kill switch, escalation, cooldown.
- **Instrumentation** — wizard happy/declined paths, overlay nudge/prevent, hold-to-confirm,
  snooze, kill switch, TalkBack, 200% text, RTL, reduced motion.
- **Device** — SM-X115 and LM-F100; battery measurement for the monitor service; reboot
  persistence; permission denial on both Android versions.

## Feature flags

- `Feature.APP_GATE` — master switch (kill switch).
- `Feature.APP_GATE_HARD` — enables PREVENT mode independently.
- `Feature.APP_GATE_ACCESSIBILITY` — gates the optional accessibility service.

All three are remote-configurable; turning the master flag off stops the monitor and dismisses any
open overlay immediately.
