---
inclusion: always
---
# Product Steering

`SampleCodebase` is a reusable, modular Kotlin Multiplatform base for Android + iOS. New work must
reuse the existing infrastructure rather than inventing parallel patterns.

## Principles (non-negotiable)

1. **Separation of concerns.** Domain knows nothing about UI/network/DB. Features depend on domain
   contracts, never on repository implementations.
2. **Provider-agnostic edges.** Auth, analytics, crash reporting, HTTP engine, DB driver and
   notifications are `interface` + DI implementations. **No `expect`/`actual`.**
3. **Typed failures.** Data layer returns `ApiState<T>`; errors are `AppError` subtypes. Never throw
   across layer boundaries.
4. **Single source of UI truth.** A screen exposes one `StateFlow` (usually `ApiState<…>`); the
   composable only renders.
5. **Safe entry points.** Intents and notification taps go through the gated `DeepLinkResolver`.
6. **Privacy by default.** No PII (emails, tokens, user content) in analytics, crash logs, or URLs.
7. **Small, composable modules.** One reason to change per module; keep the dependency graph inward.
8. **Spec-driven changes.** Every non-trivial feature starts as a spec in `.kiro/specs/`.

## Definition of done (for a feature)

- [ ] Spec exists (`requirements.md` → `design.md` → `tasks.md`) and is updated as work progresses.
- [ ] Domain contract + use case in `:core:domain` (if business logic is involved).
- [ ] Data implementation in `:core:data` returning `ApiState<T>`; mappers live in `:core:data`.
- [ ] UI follows `:core:designsystem` (see `ui.md`) and renders `ApiState`.
- [ ] DI wiring in the owning module's Koin module; platform bindings in the app shell.
- [ ] Navigation route + (optional) gated deep link declared centrally.
- [ ] User-facing capability is gated by a typed `Feature` flag (see `feature-flags.md`).
- [ ] **Every new user-facing string** is in `:core:localization`, present in all `values-*`
      catalogs, and accessed via `Res` (no literals; see `localization.md`).
- [ ] Analytics/crash events use the abstractions and contain **no PII**.
- [ ] Host tests added (repository/ViewModel/rule logic) and `testAndroidHostTest` passes.
- [ ] `./gradlew :app:assembleDebug` is green.
- [ ] Steering docs updated if a new cross-cutting rule is introduced.
