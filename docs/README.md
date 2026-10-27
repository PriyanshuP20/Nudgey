# Nudgey Documentation

Nudgey is a digital-wellbeing companion. This directory is the canonical documentation set for the
project. `Unscroll` is retired and must not be used as a product name, package name, store title, or
asset label.

## Start here

| Document | Purpose |
|---|---|
| [START_HERE.md](START_HERE.md) | Five-minute tour of the codebase and adoption checklist |
| [Nudgey_Documentation_Pack/README.md](Nudgey_Documentation_Pack/README.md) | Product, design, engineering, and release documentation |
| [AUTH.md](AUTH.md) | Authentication modes, providers, and session handling |
| [TELEMETRY.md](TELEMETRY.md) | Analytics and crash-reporting configuration |
| [screenshots/README.md](screenshots/README.md) | Latest verified screenshots and update policy |
| [PRODUCTION_AUDIT.md](PRODUCTION_AUDIT.md) | Historical engineering audit snapshot |

## Canonical facts

- Product name: **Nudgey**
- Android application ID: `com.littlebridge.nudgey`
- Tagline: **A little nudge toward a better day.**
- Splash tagline: **A little more you**
- Primary promise: **Less mindless scrolling. More life outside your screen.**
- Platform: Kotlin Multiplatform with Compose Multiplatform
- Targets: Android and iOS (`iosArm64`, `iosSimulatorArm64`)
- Default theme: light, with System and Dark options
- Minimum Android SDK: 29

## Documentation status

The repository contains a production-shaped KMP foundation. The Nudgey wellbeing loop is specified
in the product pack but is **not yet implemented**. Every product requirement in the pack carries an
explicit status so planning documents are not mistaken for shipped behavior.

Status labels used throughout:

- **Implemented** — present in the repository and buildable.
- **Partial** — foundation exists, user-facing flow is incomplete.
- **Planned** — specified but not implemented.

## Naming rule

If any file, string, asset, or document still says `Unscroll`, it is legacy and should be renamed to
`Nudgey`. Package identifiers must use `com.littlebridge.nudgey`.
