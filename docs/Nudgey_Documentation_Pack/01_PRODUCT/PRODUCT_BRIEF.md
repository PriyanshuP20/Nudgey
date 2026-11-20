# Product Brief

## Nudgey

**A little nudge toward a better day.**

Nudgey is an Android-first digital-wellbeing companion that helps people interrupt unwanted scrolling
and replace it with a small, intentional pause. It is supportive, not restrictive: the product should
make taking a break feel rewarding rather than shameful.

## Problem

People often open social apps automatically and stay longer than intended. Screen-time dashboards show
the problem but rarely help someone choose what to do instead. Nudgey focuses on the moment after
awareness: pause, choose a replacement, and make progress visible without guilt.

## Audience

Primary:

- Students and exam-preparation learners protecting study blocks.
- Early-career professionals reclaiming evenings and work breaks.

Secondary:

- Privacy-conscious users who want local-first wellbeing tools without an account.
- People who prefer a calm companion over a punitive blocker.

Not the target:

- Clinical treatment, parental surveillance, employer monitoring, or enterprise device management.
- VPN-based blocking or device-admin enforcement.

## Value proposition

- One small daily action instead of a wall of analytics.
- A concrete replacement activity instead of a blank “blocked” screen.
- Progress based on transparent measurements, never inflated “time saved” claims.
- A calm, premium visual system built around the Mindful Pause mark.
- Local-first defaults; optional account/sync, usage access, and telemetry.
- Seven themes (System, Forest, Ocean, Ocean Light, Simple Light, Charcoal, Plain Dark) and server-driven content.

## Brand personality

- **Supportive** — encourages, never shames.
- **Playful** — small wins feel satisfying.
- **Trustworthy** — privacy-conscious and transparent.
- **Growth-oriented** — progress over perfection.

## Product principles

1. Calm, not guilt-inducing.
2. One primary action per screen.
3. Explain permissions at the moment of need.
4. Celebrate attempts and progress, not perfection.
5. Avoid addictive mechanics, public leaderboards, and punitive streak loss.
6. Respect Android navigation, accessibility, and reduced-motion settings.

## Success metrics

North star: weekly users completing at least three intentional focus sessions.

Supporting metrics:

- Activation: first session completed within 24 hours of onboarding.
- Retention: D1, D7, D30 cohorts.
- Behavior: sessions started/completed, voluntary early exits, replacement-activity selection.
- Trust: permission opt-in/revocation, deletion requests, crash-free users.
- Business: trial start, conversion, refund rate once monetization exists.

Suggested beta targets are hypotheses, not guarantees: onboarding completion >= 70%, first-session
completion >= 60% of installs, D1 >= 35%, D7 >= 15%, D30 >= 8%.

## Current state

The Android app implements the core loop: value-proposition onboarding, Home, Focus with breaks and
completion, Activities, Missions, Progress, Profile, Notifications, Settings, themes, localization,
auth, optional sync, remote content, and local export/delete. The backend is live and `1.0.0`
(`versionCode 3`) is live on Play, tagged `v1.0.0`. The main remaining gaps are the iOS app shell,
staging separation, server-side FCM delivery, onboarding goal selection/Today, Usage Access,
backup/restore, observability, and CI as the release gate. See [`../../STATUS.md`](../../STATUS.md)
for the authoritative status.

## Risks

| Risk | Impact | Mitigation |
|---|---|---|
| Users churn after novelty | High | Interview churned users; vary missions; keep the daily loop useful |
| OEM background restrictions | Medium | Persist elapsed time; test OEMs; avoid unnecessary background work |
| Usage Access distrust | High | Optional, explained, processed locally, useful without it |
| Blocking unreliable/policy risk | High | Keep interruption experimental; manual focus works without it |
| Overstated progress claims | High | Distinguish measured focus time from estimated reclaimed time |
| Visual identity drift | Medium | Treat the brand system and design tokens as versioned contracts |
