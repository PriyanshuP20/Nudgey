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
- Feature flag: `Feature.APP_GATE` (planned, default off)
- Current phase: **design complete — implementation not started**

## One-paragraph summary

Nudgey lets users choose distracting apps, set daily time limits, and intervene when they are
reached — a themed nudge overlay or a hard gate. It reads per-app usage through Android's Usage
Access, optionally detects app switches instantly with an Accessibility service, and draws the
intervention screen with Display-over-other-apps. Everything is opt-in, device-local, and guarded by
a kill switch.
