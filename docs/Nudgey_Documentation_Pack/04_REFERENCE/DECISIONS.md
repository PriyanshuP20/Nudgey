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

## ADR-006: Forest is the default theme

Status: Accepted (supersedes the original Light default)

Forest is the default appearance. System, Ocean, White, and Dark remain selectable and persisted.
System resolves to White on a light OS and Dark on a dark OS, matching the app's `ThemeChoice.resolve`.

Rationale: Forest is the shipped Nudgey identity; neutral themes remain available for preference and
system-following behavior.

## ADR-007: Exact artwork launcher icons

Status: Accepted

The approved Mindful Pause artwork is shipped as density-specific PNG launcher icons. Adaptive icon
XML was removed because system masking changes the approved silhouette.

Trade-off: no adaptive/monochrome launcher behavior until a separately approved adaptive composition
is produced.

## ADR-008: Telemetry is optional

Status: Accepted

The safe default is `nudgey.telemetry=none`; the current checked-in workspace uses
`nudgey.telemetry=firebase` with a local `google-services.json`. Firebase Analytics/Crashlytics is an
opt-in build mode and is runtime-gated by `feature.telemetry`.

Analytics must use opaque identifiers and must never include app inventory, raw usage data, or
reflection text.

## ADR-009: Auth modes are configurable

Status: Accepted

Supported modes: `open` (no login), `on_device` (local account), and `provider` (remote provider
seam). The current workspace uses `provider` with Firebase; `open` remains the no-account fallback.

Rationale: the core product must work without an account, while optional remote auth enables sync
and account lifecycle features.

## ADR-010: Documentation status must match code

Status: Accepted

Product requirements and release documents must label capabilities as Implemented, Partial, or
Planned. Unbuilt features must not be described as shipped. The code and live checks are the source
of truth for current behavior; CI, when restored, is the automated gate.

## ADR-011: Backend-driven content with bundled fallback

Status: Accepted

Activities, missions, quotes, reminder templates, config, update policy, and feature flags are served
by the Ktor backend and cached locally. Bundled content remains the offline fallback. The core focus
loop never requires the network.

Rationale: lets content and kill switches change without an app release without compromising offline
use.

## ADR-012: Ocean is a first-class theme

Status: Accepted

Ocean is a fifth theme alongside System, Forest, White, and Dark. It uses a deep-water backdrop,
generated Ocean artwork, Tide Garden copy, and teal accents. **Update 2026-11-17:** the marketing
website now exposes Ocean with supplied app screens, an Ocean art pack, and theme-aware phone chrome.

Rationale: themes are a primary product differentiator and Ocean exercises the theme-bundle and asset
slot architecture with a distinct identity.
