# Requirements — Notes (offline)

## Summary

Let users capture short, offline notes on the device: list them, create one, delete one. No account
or backend is required; data is local (SQLDelight) and survives app restarts.

## Goals

- Fast, offline-first note list backed by the local database.
- Create and delete notes with immediate UI feedback.
- Reachable from the bottom navigation and via a gated deep link (`sample://notes`).

## Non-goals

- Cloud sync / multi-device.
- Rich text, attachments, sharing.
- Note editing (create + delete only for v1).

## User stories

- As a user, I want to see my notes so that I can find what I wrote.
- As a user, I want to add a note so that I can capture something quickly.
- As a user, I want to delete a note so that I can remove clutter.

## Acceptance criteria (EARS)

- **WHEN** the Notes screen opens **THE SYSTEM SHALL** show the local notes (or an empty state).
- **WHEN** the user saves a note with a non-blank title or body **THE SYSTEM SHALL** persist it and
  show it in the list without a manual refresh.
- **WHEN** the user saves a fully blank note **THE SYSTEM SHALL** reject it and show validation feedback.
- **WHEN** the user deletes a note **THE SYSTEM SHALL** remove it from the database and the list.
- **WHEN** a local read/write fails **THE SYSTEM SHALL** surface a typed `AppError.Storage` via
  `ApiState.Error`.
- **WHEN** the user opens `sample://notes` **THE SYSTEM SHALL** route to Notes through the gated
  deep-link resolver (or to login first when unauthenticated).

## Impacted modules

| Module | Change |
|---|---|
| `:core:domain` | `Note`, `NoteRepository`, `ObserveNotesUseCase`, `AddNoteUseCase`, `DeleteNoteUseCase` |
| `:core:database` | `Note.sq` (new table + queries) |
| `:core:data` | `NoteLocalDataSource`, `NoteMappers`, `NoteRepositoryImpl`, `notesDataModule` |
| `:core:designsystem` | none (reuse `LoadingState` / `EmptyState` / `ErrorState`) |
| `:core:navigation` | `AppRoute.Notes` + deep-link host `notes` |
| `:feature:notes` | `NotesViewModel`, `NotesScreen`, `notesFeatureModule` |
| `:app` | register feature module + `composable(...)` + manifest `<data>` |

## Flags & permissions

- Works in every auth mode (`open` / `on_device` / `provider`). Notes are local to the device.
- Runtime flag: `Feature.NOTES` (default **off** during development; enable for rollout).
- Localization: every Notes string (title, empty state, add/delete, dialog labels, content
  descriptions) must exist in all supported locales.
- No new permissions. No new Gradle flags.

## Telemetry (no PII)

| Event | Params (non-PII) |
|---|---|
| `note_created` | `length_bucket` = `short` / `medium` / `long` |
| `note_deleted` | none |

> Never send note title/body or user identifiers.

## Open questions

- Should notes be scoped per signed-in user in `provider` mode? (v1: no, device-local.)
