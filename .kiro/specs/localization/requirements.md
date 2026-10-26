# Requirements — Localization & In-App Language Picker

## Summary

Users must be able to choose the app language from Settings. The choice applies immediately (no
restart), persists across launches, and falls back to the system locale by default.

## Goals

- Runtime language switching for shared Compose UI on Android and iOS.
- Persisted preference (System / English / हिन्दी / Español).
- All user-facing strings come from Compose Multiplatform Resources.
- Safe fallback for missing translations and unknown stored tags.

## Non-goals

- Translating debug-only content (feature flag keys/descriptions may stay English).
- RTL-specific layout work beyond Compose defaults (roadmap: verify RTL).
- Server-driven translations.

## User stories

- As a user, I can pick my language in Settings and the UI updates immediately.
- As a user, my language choice is remembered after restarting the app.
- As a user, "System default" follows my device language.

## Acceptance criteria (EARS)

- **WHEN** the user selects a language **THE SYSTEM SHALL** update all localized strings immediately.
- **WHEN** the app restarts **THE SYSTEM SHALL** restore the saved language.
- **WHEN** the stored tag is not supported **THE SYSTEM SHALL** fall back to the system locale.
- **WHEN** the user selects "System default" **THE SYSTEM SHALL** clear the override and use the device locale.
- **WHEN** a translation key is missing **THE SYSTEM SHALL** fall back to the default values catalog.
- **WHEN** the language changes **THE SYSTEM SHALL** preserve the current navigation state on Android.
- **WHEN** a new user-facing string is introduced **THE SYSTEM SHALL** add it to every supported
  locale and access it through `Res` (no literals).

## String policy (mandatory)

- Every new string key is added to `values/strings.xml` **and** all `values-*` catalogs.
- UI/ViewModel/platform code accesses strings only via `Res` (`stringResource` / `getString`).
- Includes labels, buttons, validation/error messages, empty/error states, notification copy,
  permission rationale, and `contentDescription`/accessibility labels.
- CI enforces key parity and blocks literal `Text("…")`, `contentDescription = "…"`, `EmptyState("…")`.

## Impacted modules

| Module | Change |
|---|---|
| `:core:localization` | strings catalogs, `AppLanguage`, `LocaleController`, `LocaleProvider`, stores, DI |
| `:core:designsystem` | localized shared components (Retry) |
| `:feature:auth` / `:feature:home` / `:feature:settings` | replace hardcoded strings; language picker in Settings |
| `:app` | provide the locale environment, bind store/provider, localized nav |

## Flags & permissions

- No auth/permission impact.
- No Gradle flag.

## Telemetry (no PII)

- Optional: `language_changed` with `language` (public tag: `en`/`hi`/`es`/`system`). No user id.

## Open questions

- Which additional locales are required for launch?
