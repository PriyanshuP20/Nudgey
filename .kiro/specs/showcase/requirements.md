# Requirements — In-app showcase (configurable features)

## Summary

Make every configurable capability discoverable by simply building and running the app. Settings
offers real choices (theme, language, notifications, deep link, feature flags) and Home shows a
showcase card that exercises the data pipeline, notifications, analytics, and navigation.

## Goals

- Theme picker with real options: **System / Forest / Ocean / White / Dark**, persisted across launches.
- Settings becomes the demo hub: appearance, language, notifications, deep link, about, debug tools.
- Home exercises the stack: API → SQLDelight → UI, plus notification, analytics, and Settings actions.
- Everything that is configurable has at least a working demo (2–3 options where applicable).
- All text is localized in every supported catalog; errors are mapped from typed errors at the UI edge.

## Non-goals

- Full design-system customization (dynamic color, custom palettes).
- Remote config UI; flags stay local/overridable.
- A separate onboarding flow.

## User stories

- As a new developer, I want to open Settings and try theme/language/notifications/deep links so that
  I understand what the codebase offers.
- As a new developer, I want Home to prove the pipeline works (network → DB → UI) and to trigger
  notification/analytics demos without reading docs.
- As a user, I want my theme and language choices to persist across restarts.

## Acceptance criteria (EARS)

- **WHEN** the user selects a theme in Settings **THE SYSTEM SHALL** apply it immediately and persist it
  via `ThemeStore`; **WHEN** the app restarts **THE SYSTEM SHALL** restore the selection.
- **WHEN** the theme mode is `SYSTEM` **THE SYSTEM SHALL** follow the device dark-mode setting.
- **WHEN** the user selects a language **THE SYSTEM SHALL** apply it instantly without resetting navigation.
- **WHEN** the user taps **Send notification** **THE SYSTEM SHALL** post a notification whose channel
  name/description and content are localized; tapping it routes through the gated deep-link flow.
- **WHEN** the user taps **Simulate deep link** **THE SYSTEM SHALL** route `nudgey://home` through
  `DeepLinkResolver` (never directly to `NavController`).
- **WHEN** the user taps **Log event** **THE SYSTEM SHALL** emit a non-PII demo analytics event.
- **WHEN** the user taps **Refresh** **THE SYSTEM SHALL** refresh the API → DB pipeline.
- **WHEN** a request fails **THE SYSTEM SHALL** show a localized message derived from `AppError`.
- **WHEN** bootstrapping **THE SYSTEM SHALL** verify the Koin graph (including `ThemeController`).

## Impacted modules

| Module | Change |
|---|---|
| `:core:designsystem` | `ThemeController`, `ThemeStore`, `ThemeMode`, platform stores, `themeModule`, test |
| `:app` | inject `ThemeController`; compute dark theme; bind store + `TelemetryMode` |
| `:feature:home` | showcase card (refresh, notify, log event, open Settings); localized errors |
| `:feature:settings` | Appearance, Language, Notifications, Deep-link demo, About, Debug sections |
| `:feature:auth` | localized `AuthError` validation/auth failures |
| `:core:auth` | `AuthError.Validation` marker |
| `:core:localization` | showcase/theme/about/error keys in `values`, `values-hi`, `values-es` |
| `:core:notification` | channel name/description supplied by the app (localized) |

## Flags & permissions

- Theme/language are always available (user preferences, not feature flags).
- Notifications demo requires `Feature.NOTIFICATIONS` and `POST_NOTIFICATIONS`.
- Deep-link demo requires `Feature.DEEP_LINKS`.
- Analytics demo is a no-op unless `nudgey.telemetry=firebase` and `Feature.TELEMETRY`.
- Settings itself requires `Feature.SETTINGS`.

## Telemetry (no PII)

| Event | Params (non-PII) |
|---|---|
| `demo_event_logged` | `source` = `home_showcase` |
| `theme_changed` | `mode` = `system` / `light` / `dark` |

## Open questions

- Should theme follow dynamic color on Android 12+? (Deferred; keep the explicit palette.)
