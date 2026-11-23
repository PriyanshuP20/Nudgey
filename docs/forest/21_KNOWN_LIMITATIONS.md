# 21 — Known Limitations

## Delivered honestly

- Growth uses completed sessions only; abandoned-session time is not credited because Nudgey has no
  canonical abandoned record.
- Species sequence is deterministic; the specified unlock thresholds and next-tree selection are not
  implemented in the engine/UI.
- The immersive world uses 384 px composite sprites; there are no 1024 px masters, separate
  trunk/canopy layers, rigged branches or physical growth interpolation.
- Several generated prototype sprites contain baked low-alpha rectangular glow/box fringing. On
  SM-X115 this is visible as hard-edged translucent panels around the active Oak stage and some
  environment props (for example the fallen log and rock cluster). This is a source-art defect,
  not a renderer defect; production layer masters must be clean, and the existing release gate
  blocks shipping the prototypes.
- Wind is root-pinned whole-sprite rotation; it is not mesh deformation.
- Wildlife are single-frame cutouts with procedural movement; no frame sheets/rigs.
- Terrain is a ground texture/gradient; no chunked authored terrain, streams, waterfalls, bridges or
  collision.
- No growth-stage/tree-completion celebration card, species-unlock dialog, timeline or forest
  settings screen.
- No backend forest ledger/sync/admin controls; V1 is local-only and not multi-device.
- Tree world coordinates/slots are derived from `ForestLayout`, not persisted; changing the layout
  algorithm shifts existing trees. Persist coordinates + layout version before any further layout
  change.
- No iOS app shell/renderer.
- No measured 1k/10k performance, memory/thermal certification or complete accessibility audit.
- No forest audio.
- Source art is generated; provenance/licensing approval is outstanding. All 52 runtime assets are
  classified `PROTOTYPE`; 0 are `APPROVED_PRODUCTION`. The production contract has 447 missing
  assets and the release gate intentionally fails. See
  [`ART_ASSET_INVENTORY.md`](ART_ASSET_INVENTORY.md),
  [`MISSING_ART_ASSETS.md`](MISSING_ART_ASSETS.md) and
  [`ASSET_VALIDATION_REPORT.md`](ASSET_VALIDATION_REPORT.md).
