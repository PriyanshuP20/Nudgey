# Nudgey Documentation

Updated 21 November 2026.

Nudgey is an Android-first digital-wellbeing companion built with Kotlin Multiplatform and Compose
Multiplatform. This directory is the canonical documentation set for the project. `Unscroll` is
retired and must not be used as a product name, package name, store title, or asset label.

## Start here

| Document | Purpose |
|---|---|
| [STATUS.md](STATUS.md) | **Current** implementation, backend, test, and release status |
| [BRANCHING_STRATEGY.md](BRANCHING_STRATEGY.md) | Branch model, versioning, release PR checklist, and post-release merges |
| [reviews/PR_REVIEW_STANDARD.md](reviews/PR_REVIEW_STANDARD.md) | Senior Android PR review standard: principles, severity levels, finding format, and required output |
| [FLAGS.md](FLAGS.md) | Feature flags, typed parameters, precedence, targeting, and add-a-flag workflow |
| [UI_INVENTORY.md](UI_INVENTORY.md) | Screens, state holders, bottom sheets, and dialogs |
| [START_HERE.md](START_HERE.md) | Codebase tour and adoption checklist |
| [ANDROID_DISTRIBUTION.md](ANDROID_DISTRIBUTION.md) | Tag-based Android builds, signing, verification and Google Play Closed Testing distribution |
| [AUTH.md](AUTH.md) | Authentication modes, Firebase provider, and session handling |
| [TELEMETRY.md](TELEMETRY.md) | Analytics and crash-reporting configuration |
| [THEMING.md](THEMING.md) | Theme bundles, Ocean art slots, and adding a theme |
| [features/app-limits/README.md](features/app-limits/README.md) | Mindful App Gate feature: product, technical, and privacy docs |
| [MOTION.md](MOTION.md) | Motion tokens, reduced-motion rules, and animation guidance |
| [api/CURRENT_API_STATUS.md](api/CURRENT_API_STATUS.md) | Live backend status and route inventory |

## Canonical facts

- Product name: **Nudgey**
- Android application ID: `com.littlebridge.nudgey`
- Tagline: **A little nudge toward a better day.**
- Splash tagline: **A little more you**
- Primary promise: **Less mindless scrolling. More life outside your screen.**
- Platform: Kotlin Multiplatform with Compose Multiplatform
- Targets: Android (runnable) and iOS shared code (`iosArm64`, `iosSimulatorArm64`; no runnable shell)
- Themes: **System, Forest, Ocean, Ocean Light, Simple Light, Charcoal, Plain Dark**; default **Forest**
- Languages: English, Hindi, Spanish
- Minimum Android SDK: 29
- Backend: Ktor on Render, Supabase PostgreSQL, Firebase Auth; `https://nudgey.onrender.com`
- Website: `https://nudgey-littlebridge.web.app`

## Documentation status

The core Nudgey loop is implemented: Home, Focus, Activities, Missions, Progress, Profile,
Notifications, Settings, local export/delete, remote content, optional account sync, server-driven
flags and update gates, and the theme system. The backend is live, the admin dashboard is live, and
`1.0.0` (`versionCode 3`) is live on Play (tag `v1.0.0`). The main remaining gaps are the iOS
app shell, staging separation, backup/restore, observability, server-side FCM delivery, onboarding
goal/Today, and CI as the release gate.

Use these status labels:

- **Implemented** — present in the current repository and buildable.
- **Partial** — foundation exists, but a user-facing outcome or release step is incomplete.
- **Planned** — specified but not implemented.
- **Archived** — historical record only; never a current source of truth.

[STATUS.md](STATUS.md) is the authoritative summary. Product requirements and release documents must
not describe Planned work as shipped; update the status when behavior changes.

## Naming rule

If any file, string, asset, or document still says `Unscroll`, it is legacy and should be renamed to
`Nudgey`. Package identifiers must use `com.littlebridge.nudgey`.
