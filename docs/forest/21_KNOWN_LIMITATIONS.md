# 21 — Known Limitations

## Delivered honestly

- Growth uses completed sessions only; abandoned-session time is not credited because Nudgey has no
  canonical abandoned record.
- Species sequence is deterministic; the specified unlock thresholds and next-tree selection are not
  implemented in the engine/UI.
- The immersive world uses 384 px composite sprites; there are no 1024 px masters, separate
  trunk/canopy layers, rigged branches or physical growth interpolation.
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
- Source art is generated; provenance/licensing approval is outstanding.
