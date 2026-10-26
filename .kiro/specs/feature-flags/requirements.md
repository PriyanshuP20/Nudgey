# Requirements — Feature Flags

## Summary

Add a production-grade, provider-agnostic feature-flag system so every user-facing capability can be
enabled/disabled at runtime without shipping a new build. Flags must work offline, support staged
rollout and local development overrides, and be the single mechanism for gating features.

## Goals

- Typed flags with compile-time defaults (`Feature` enum).
- Runtime evaluation with a reactive snapshot.
- Remote provider seam (Firebase Remote Config / LaunchDarkly / Unleash / custom HTTP).
- Local cache (offline) + debug overrides.
- Deterministic rollout, allowlists, prerequisites, and a global telemetry kill-switch.
- Gate navigation, deep links, notifications, telemetry, and use cases.

## Non-goals

- A/B experiment analytics (variant assignment metrics) — roadmap.
- Server-side flag management UI.
- Per-tenant/segment targeting beyond allowlist + rollout (roadmap: segments).

## User stories

- As a product owner, I can disable a feature remotely without a release.
- As a developer, I can force a flag on/off locally to test both paths.
- As a release engineer, I can roll a feature out to a percentage of users deterministically.
- As a privacy owner, I can kill analytics/crash reporting instantly at runtime.

## Acceptance criteria (EARS)

- **WHEN** no remote rule exists **THE SYSTEM SHALL** evaluate the compile-time default.
- **WHEN** a remote rule disables a flag **THE SYSTEM SHALL** disable it after refresh.
- **WHEN** the provider is unreachable **THE SYSTEM SHALL** use the last cached rules.
- **WHEN** a local override exists **THE SYSTEM SHALL** prefer it over the remote rule.
- **WHEN** a user is in the allowlist **THE SYSTEM SHALL** enable the flag regardless of rollout.
- **WHEN** a prerequisite is disabled **THE SYSTEM SHALL** disable the dependent flag.
- **WHEN** rollout is 0% / 100% **THE SYSTEM SHALL** deterministically disable / enable for all users.
- **WHEN** `Feature.HOME` / `Feature.SETTINGS` is disabled **THE SYSTEM SHALL** remove the nav entry
  and redirect away from that destination.
- **WHEN** `Feature.DEEP_LINKS` is disabled **THE SYSTEM SHALL** ignore incoming deep links.
- **WHEN** `Feature.NOTIFICATIONS` is disabled **THE SYSTEM SHALL** not request permission or show the
  notification section.
- **WHEN** `Feature.TELEMETRY` is disabled **THE SYSTEM SHALL** stop sending analytics/crash data.

## Impacted modules

| Module | Change |
|---|---|
| `:core:featureflags` | `Feature`, `FeatureFlagRule`, provider seam, local store, evaluator, Koin module |
| `:core:common` | (none — flags are standalone) |
| `:app` | bindings, nav gating, deep-link/notification/telemetry gating, refresh |
| `:feature:settings` | debug override UI + section gating |

## Telemetry (no PII)

- Flag evaluation itself does not log user data.
- `anonymousId` is random and used only for rollout bucketing.

## Open questions

- Do we need segments (country/app version)? Deferred; allowlist covers v1.
