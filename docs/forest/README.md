# Living Forest — Production Documentation

Canonical implementation documentation for the Living Forest feature. Product and design detail lives
in [`docs/features/living-forest-progress/`](../features/living-forest-progress/README.md); this
directory records the engineering audit, architecture, delivery status, testing and release gates.

| # | Document | Scope |
| --- | --- | --- |
| 00 | [Project audit](00_PROJECT_AUDIT.md) | Existing repo, reusable parts, conflicts, gaps, risks |
| 01 | [Product requirements](01_PRODUCT_REQUIREMENTS.md) | Growth, credits, species, UI and acceptance |
| 02 | [System architecture](02_SYSTEM_ARCHITECTURE.md) | Modules, data flow, state and renderer boundary |
| 03 | [Growth engine](03_GROWTH_ENGINE.md) | Rules, credit allocation, idempotency |
| 04 | [Tree species and stages](04_TREE_SPECIES_AND_STAGES.md) | Five species, six stages, asset status |
| 05 | [Art and asset pipeline](05_ART_AND_ASSET_PIPELINE.md) | Kit assets, packaging, resolution and gaps |
| 06 | [Rendering engine](06_RENDERING_ENGINE.md) | Compose Canvas scene, layers, culling and LOD |
| 07 | [Animation system](07_ANIMATION_SYSTEM.md) | Wind, particles, lighting, motion limits |
| 08 | [Wildlife system](08_WILDLIFE_SYSTEM.md) | Butterflies, birds, fireflies, deer, squirrel |
| 09 | [World generation](09_WORLD_GENERATION.md) | Stable slots, layout, depth and expansion |
| 10 | [Camera and interaction](10_CAMERA_AND_INTERACTION.md) | Pan, zoom, clamp, hit testing, controls |
| 11 | [Database and migration](11_DATABASE_AND_MIGRATION.md) | Ledger schema, projector, backfill, export |
| 12 | [Backend and sync](12_BACKEND_AND_SYNC.md) | Existing focus sync and the forest gap |
| 13 | [Remote configuration](13_REMOTE_CONFIGURATION.md) | Flags, rules, safe rollout |
| 14 | [Admin dashboard](14_ADMIN_DASHBOARD.md) | Current admin platform and required forest controls |
| 15 | [Android integration](15_ANDROID_INTEGRATION.md) | Routes, Home/Progress, DI and assets |
| 16 | [iOS stub](16_IOS_STUB.md) | Shared compile status and required shell |
| 17 | [Performance](17_PERFORMANCE_OPTIMIZATION.md) | Frame loop, memory, culling, benchmarks |
| 18 | [Testing strategy](18_TESTING_STRATEGY.md) | Implemented tests and remaining matrix |
| 19 | [Accessibility and privacy](19_ACCESSIBILITY_AND_PRIVACY.md) | Accessible paths, motion, permissions |
| 20 | [Release checklist](20_RELEASE_CHECKLIST.md) | Gates before Play rollout |
| 21 | [Known limitations](21_KNOWN_LIMITATIONS.md) | Honest delivered-vs-pending ledger |
| 22 | [Future expansion](22_FUTURE_EXPANSION.md) | Species choice, sync, richer world |
| 23 | [Implementation report](23_IMPLEMENTATION_REPORT.md) | Files, tests, builds and assessment |
| — | [Readiness assessment](READINESS_ASSESSMENT.md) | Independent engineering/art/animation/perf/licensing gates |


## Art production gate

The current 384 px assets are **prototype only**; 0 production assets are approved and the release
gate intentionally fails.

- [ART_ASSET_INVENTORY.md](ART_ASSET_INVENTORY.md) — actual inventory (52 runtime assets; 0 approved)
- [MISSING_ART_ASSETS.md](MISSING_ART_ASSETS.md) — 447 contracted production assets
- [ART_PRODUCTION_SPECIFICATION.md](ART_PRODUCTION_SPECIFICATION.md)
- [TREE_LAYERING_CONTRACT.md](TREE_LAYERING_CONTRACT.md)
- [TREE_RIG_SPECIFICATION.md](TREE_RIG_SPECIFICATION.md)
- [WILDLIFE_ANIMATION_CONTRACT.md](WILDLIFE_ANIMATION_CONTRACT.md)
- [ASSET_MANIFEST_SCHEMA.md](ASSET_MANIFEST_SCHEMA.md)
- [ASSET_VALIDATION_REPORT.md](ASSET_VALIDATION_REPORT.md)
- [VISUAL_ACCEPTANCE_CRITERIA.md](VISUAL_ACCEPTANCE_CRITERIA.md)

Commands: `./gradlew forestAssetAudit` (development report) and
`./gradlew forestAssetReleaseGate` (fails until production art/licences are complete).

## Status legend

- **Implemented** — in source and compiling.
- **Verified** — built and exercised (host tests or a device).
- **Partial** — foundation exists, experience incomplete.
- **Planned** — specified, not built.
- **Blocked** — needs an external asset, backend contract or device.

## Current snapshot (22 Nov 2026)

Implemented and compiling: shared growth engine, SQLDelight ledger and backfill, feature flags,
Home/Progress cards, Growing Tree, My Forest Canvas renderer, collection grid, tree details, lighting
toggle, species/stage artwork and four renderer tests.

Not yet complete: species selection/unlock screen, growth/completion celebrations, timeline and
settings screens, server-authoritative sync, admin controls, iOS renderer, high-resolution layered
art, frame-animated wildlife, full accessibility/performance certification and release signing.
