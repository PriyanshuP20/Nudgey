# Requirements — {{Feature Name}}

## Summary

<!-- One paragraph: what problem does this solve and for whom? -->

## Goals

- {{goal}}

## Non-goals

- {{explicitly out of scope}}

## User stories

- As a {{role}}, I want {{capability}} so that {{benefit}}.

## Acceptance criteria (EARS)

- **WHEN** {{trigger}} **THE SYSTEM SHALL** {{observable behaviour}}.
- **WHEN** {{error condition}} **THE SYSTEM SHALL** {{surface typed error / retry / logout}}.
- **WHEN** {{offline}} **THE SYSTEM SHALL** {{use cached data / show empty state}}.

## Impacted modules

| Module | Change |
|---|---|
| `:core:domain` | {{entities / contracts / use cases}} |
| `:core:network` | {{endpoints / DTOs}} |
| `:core:database` | {{tables / queries / migrations}} |
| `:core:data` | {{data sources / mappers / repository}} |
| `:core:designsystem` | {{new shared components (if any)}} |
| `:core:navigation` | {{routes / deep links}} |
| `:feature:<name>` | {{screen + ViewModel + DI}} |
| `:app` | {{DI binding / route wiring / flags}} |

## Flags & permissions

- Auth mode expected: `open` | `on_device` | `provider`
- Runtime flag: `Feature.{{NAME}}` (default **off** until rollout; see `feature-flags.md`)
- New permissions: {{none / …}}
- New Gradle flag: {{none / …}}

## Localization (mandatory)

- New user-facing strings: {{list keys or "none"}}
- Every key must exist in **all** supported locales (`values`, `values-hi`, `values-es`, …).
- Includes labels, buttons, errors, empty states, notifications, permission copy, content descriptions.

## Telemetry (no PII)

| Event | Params (non-PII) |
|---|---|
| `{{event_name}}` | `{{key}}` |

## Open questions

- {{question}}
