# 06 — Rendering Engine

Implemented in `feature/forest/ForestWorldScreen.kt`, `ForestRenderModels.kt`,
`ForestSceneAssets.kt`.

## Scene layers (current)

1. Forest gradient + ground texture.
2. Glade radial light.
3. Distant tinted tree silhouettes (parallax-free, depth only).
4. Pond + procedural ripples when ≥5 completed trees.
5. Deterministic ground props (rocks, ferns, flowers, mushrooms, log, grass).
6. Root shadows, selection ring, active/completed tree sprites.
7. Butterflies, birds, squirrel/deer cutouts, fireflies, falling leaves/petals.
8. Lighting tint + sunlight/vignette.
9. Native Compose overlays: title, stats, back, recenter, zoom, collection, lighting.

## Depth and culling

- Trees and props use root-Y ordering; depth is based on the ground anchor, not the image center.
- `ForestLayout` gives stable square-spiral slots; `SpatialIndex` culls by visible world bounds.
- Completed trees render the mature stage; at small screen size the 192 LOD is used.
- The camera and frame clock are isolated from progression; the renderer receives immutable state.

## Current limitations

- Whole-sprite root-pinned rotation for wind, not mesh-deformed canopies.
- Single-frame wildlife cutouts with procedural bob/flap, not skeletal/frame animation.
- Terrain is a repeating ground image + gradient, not chunked authored terrain.
- No streams/waterfalls/bridges yet; pond only.
- No 1k/10k device benchmark.
