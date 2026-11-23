# 23 — Implementation Report

## Delivered

- Shared engine/models/rules/layout: `core/domain/.../forest/`.
- SQLDelight schema + migration 9: `Forest.sq`, `9.sqm`.
- Projector, repository, row mapper: `core/data/.../forest/`.
- Feature module: `feature/forest` with summary card, Growing Tree, My Forest Canvas, collection,
  tree detail, 110 runtime assets (54 starter sprites, 4 generated composites, 52 legacy atlas).
- Home/Progress slots, routes, flags, DI, export/delete and localized labels.
- 13 engine tests + 4 renderer tests; app/debug/AndroidTest and iOS feature builds pass.
- Device verification: Home card, 25-tree world across all five species, pond/waterfall, birds,
  butterflies, squirrel, deer, lighting, zoom/pan/recenter, tree detail and collection; QA seed
  removed. A clean install proved the empty Oak · Seed state. Five UI instrumentation tests pass
  while unlocked; the runner uninstalls the app afterward, so local device data must be backed up.
- Rendering audit: ~60 fps sustained on SM-X115 with a single 54.5 fps gesture dip; 110 runtime
  assets decode to 55.41 MiB.

## Not delivered

Species selection/unlocks, celebrations, timeline, settings screen, backend sync/admin, iOS shell,
native high-resolution/layered art, frame-rigged wildlife, audio, 1k/10k performance certification,
complete accessibility/visual regression and release signing.

## Art gate

- Runtime art: 110 assets, all `PROTOTYPE`; decoded 55.41 MiB for the full set
  (54 starter sprites, 4 generated composites, 52 legacy atlas entries).
- Production contract: 447 missing (210 tree layers, 154 environment, 30 rigs, 30 selection
  metadata, 17 wildlife animations, 6 audio).
- Licences: 0/110 approved.
- `./gradlew forestAssetReleaseGate` **fails by design**.
- Art docs: [`ART_ASSET_INVENTORY.md`](ART_ASSET_INVENTORY.md),
  [`MISSING_ART_ASSETS.md`](MISSING_ART_ASSETS.md),
  [`ASSET_VALIDATION_REPORT.md`](ASSET_VALIDATION_REPORT.md).

## Architecture decisions

- Reused focus completed-session rows and SQLDelight migrations; rejected the kit's AtomicFile demo
  ledger.
- Pure engine + projector + local ledger; local-only V1 to avoid unvalidated server ordering.
- Canvas scene receives immutable state; renderer cannot mutate rewards.
- Static Home/Progress; frame clock only on My Forest.
- Culling/LOD/shared textures to keep the scene scalable in structure, though large-scale
  measurements are pending.

## Readiness assessment

See [`READINESS_ASSESSMENT.md`](READINESS_ASSESSMENT.md): engineering PARTIAL, artwork BLOCKED,
animation PROTOTYPE ONLY, performance UNVERIFIED, licensing BLOCKED, release NO-GO.

## Assessment

The feature is a real integrated visual/growth slice, not a mockup. It is **not complete against the
full specification**; the remaining work is concentrated in species choice, celebrations, backend/
admin, high-end art, iOS and production performance/accessibility certification. The local
experience is usable and compiles, but should remain behind the default-off flag until those gates
and the release checklist are closed.
