# App Limits — Mindful App Gate

Documentation for the doomscroll-limits feature (backlog FEAT-32).

| Document | Purpose |
| --- | --- |
| [PRODUCT_SPEC.md](PRODUCT_SPEC.md) | Goals, personas, modes, discovery, UX flows, metrics and rollout |
| [TECHNICAL_DESIGN.md](TECHNICAL_DESIGN.md) | Architecture, data model, policy engine, services and testing |
| [DESIGN.md](DESIGN.md) | UX flows, visual language, accessibility and handoff checklist |
| [PRIVACY_AND_POLICY.md](PRIVACY_AND_POLICY.md) | Permissions, data handling, Play policy and kill switch |
| [RESEARCH.md](RESEARCH.md) | Platform constraints, UsageStats quirks and Play policy findings |

## Status

- Branch: `feature/app-limits`
- Backlog: `docs/APP_IMPROVEMENTS_100.md` → FEAT-32
- Original plan: `docs/tasks/FEAT-32_app_gate_plan.md`
- Feature flag: `Feature.APP_GATE` (implemented, default off); `Feature.APP_GATE_HARD` gates PREVENT mode
- Current phase: **v1 implemented and device-verified on SM-X115 (22 Nov 2026)**

### v1 implementation

- **Domain & data** — `AppLimitRule`, `AppGateEvent`, `AppGatePolicyEngine` (open pause, nudge,
  PREVENT, snooze/grace, focus shield, allowlist), SQLDelight `app_gate_rule` / `app_gate_usage` /
  `app_gate_event` tables with migration `8.sqm`, repository and Koin wiring.
- **UI** — App Limits screen (permission cards, monitoring status, rule rows, usage progress),
  app picker with search, full-height rule editor (mode, 5–240 min limit, open pause, delete),
  Home summary card, Settings row + search entry, themed nudge/gate/pause overlay with breathing
  halo and a 5-second open-pause countdown, and `nudgey://app-limits`.
- **Android platform** — Usage Access reader (system aggregate + event-stream foreground tracker),
  launchable-app provider (manifest `<queries>`, no `QUERY_ALL_PACKAGES`), special-use foreground
  monitor (5 s while the screen is on), boot/package-replaced restore, overlay activity in its own
  task, 10-minute-left and limit-reached local notifications, and delete-all cleanup.
- **Safety** — no AccessibilityService, no exact alarms, no ads/analytics on app names. All usage
  data stays on-device. Kill switch is the `Feature.APP_GATE` flag.
- **Tests** — policy-engine unit matrix, repository round-trip instrumentation test, and overlay
  instrumentation tests for nudge, PREVENT, snooze persistence and the daily snooze cap. Manual
  SM-X115 pass covered open pause, nudge, Continue-away, hard gate, Pause & focus, Home card,
  Settings entry and live usage tracking.

### Deferred

Accessibility fast-detect, the multi-step setup wizard, weekly insight, grouped/per-weekday limits,
hold-to-confirm Continue in PREVENT, and TalkBack/200% text/large-tablet screenshot passes.

### Screenshots

The refreshed Home discovery card, no-limits state, limit editor, permission cards and populated
rules list are captured in [`docs/screenshots/app-limits/`](../../screenshots/app-limits/) in Forest
and Ocean on the SM-X115, plus compact phone-width layouts. The folder also keeps the open-pause,
nudge, gate and limit-reached overlay captures. Ocean Light/White polish, 200% text, RTL and
reduced-motion passes remain pending.

## One-paragraph summary

Nudgey lets users choose distracting apps, set daily time limits, and intervene when they are
reached — a themed nudge overlay or a hard gate. It reads per-app usage through Android's Usage
Access, optionally detects app switches instantly with an Accessibility service, and draws the
intervention screen with Display-over-other-apps. Everything is opt-in, device-local, and guarded by
a kill switch.
