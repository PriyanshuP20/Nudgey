# 18 — Testing Strategy

## Implemented and passing

| Layer | Tests |
| --- | --- |
| Engine | 13 host tests: stages, dual gates, short/long sessions, carryover, five-tree rotation, sixth Oak, duplicates, invalid rules, summary, 10k layout |
| Renderer | 4 host tests: camera round-trip, clamp, foreground hit test, completed+active tree mapping |
| Builds | `:app:assembleDebug`, `:app:assembleDebugAndroidTest`, `:feature:forest:compileKotlinIosSimulatorArm64`, `motionAudit` |
| Device | SM-X115 visual/functional pass on Home card, backfill, starter-kit 25-tree world, pond/waterfall, wildlife, lighting, zoom/pan/recenter, details and collection; ~60 fps sustained while animating; UI instrumentation 5/5 while unlocked |
| Device caveat | `:app:connectedDebugAndroidTest` uninstalls the debug app after the run and deletes its local database. Back up local data or use a disposable QA profile; the fresh-install forest was re-verified after this occurred. |

## Not yet covered

- Projector/database integration and real migration rollback.
- Duplicate/conflict and process-death at tree completion.
- Species unlock/selection, growth/completion celebrations, timeline, settings.
- TalkBack, 200% text, RTL, reduced motion on the new surfaces, visual regression.
- 1/10/100/1k/10k tree frame time, memory, battery/thermal.
- Backend sync/idempotency (no forest backend).
- iOS shell/UI.

## Art validation

- `./gradlew forestAssetAudit` — structural report; currently passes with 447 production gaps.
- `./gradlew forestAssetReleaseGate` — must fail until production art/licences are approved.
- Unit tests do not replace visual/art approval; the gates are independent.

## Required before release

Add isolated-DB projector tests, backfill idempotency, transaction rollback, export/delete,
accessibility/visual tests and a physical performance report. The current 17 host tests are a
foundation, not a release certification.
