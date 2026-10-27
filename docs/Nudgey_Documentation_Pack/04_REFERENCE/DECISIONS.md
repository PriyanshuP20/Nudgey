# Decisions

Architecture and product decision log. New decisions append; do not rewrite history.

## ADR-001: Nudgey is the only product name

Status: Accepted

`Unscroll` is retired. The canonical product name is Nudgey for the app label, documentation, store
listing, package identifier, deep-link scheme, assets, and code. Package: `com.littlebridge.nudgey`.
Legacy `Unscroll` references must be migrated, not preserved as alternate branding.

## ADR-002: Kotlin Multiplatform with Compose Multiplatform

Status: Accepted

Shared business logic and UI live in `commonMain`; Android is the runnable target. iOS targets compile
as shared code but have no runnable app shell yet.

Rationale: one codebase for Android and iOS, strong module boundaries, and shared design system.

## ADR-003: Koin for dependency injection

Status: Accepted

Koin is used consistently across modules. Platform implementations are bound in the app's Koin graph.
Hilt is not used.

Rationale: simple KMP-compatible DI without code generation.

## ADR-004: SQLDelight and platform preference stores

Status: Accepted

SQLDelight is the structured local database. Simple preferences use SharedPreferences on Android and
UserDefaults on iOS. Room and DataStore are not used.

Rationale: KMP support, reactive queries, and a small dependency surface.

## ADR-005: Android SDK range

Status: Accepted

`minSdk = 29`, `compileSdk = 37`, `targetSdk = 37`.

Rationale: modern platform APIs and current tooling. Revisit target SDK at every release to match Play
requirements.

## ADR-006: Light theme is the default

Status: Accepted

The default appearance is Light. System and Dark remain selectable and persisted.

Rationale: the visual identity calls for a warm everyday interface, with dark reserved for focus mode
and user preference.

## ADR-007: Exact artwork launcher icons

Status: Accepted

The approved Mindful Pause artwork is shipped as density-specific PNG launcher icons. Adaptive icon
XML was removed because system masking changes the approved silhouette.

Trade-off: no adaptive/monochrome launcher behavior until a separately approved adaptive composition
is produced.

## ADR-008: Telemetry is optional and off by default

Status: Accepted

`nudgey.telemetry=none` is the default. Firebase Analytics/Crashlytics is an opt-in build mode that
requires a local `google-services.json`.

Analytics must use opaque identifiers and must never include app inventory, raw usage data, or
reflection text.

## ADR-009: Auth modes are configurable

Status: Accepted

Supported modes: `open` (no login), `on_device` (local account), and `provider` (remote provider
seam). The default is `open`.

Rationale: the core product must work without an account; remote authentication remains addable.

## ADR-010: Documentation status must match code

Status: Accepted

Product requirements and release documents must label capabilities as Implemented, Partial, or
Planned. Unbuilt features must not be described as shipped. The code and CI are the source of truth
for current behavior.
