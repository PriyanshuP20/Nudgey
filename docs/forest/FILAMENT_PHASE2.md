# Filament Living Forest — Phase 2

Date: 24 November 2026. Prototype implementation, not production artwork.

Phase 2 turns the single-species Filament proof into a five-species living grove with
species-aware persistence wiring, custom foliage shading, LODs, environmental dressing and
falling petals. The production art gate remains closed: every tree, texture and ground asset
in this phase is still generated prototype content.

## Delivered

### Five species, six stages

- Oak, pine, birch, maple and cherry each ship six growth-stage GLBs.
- The domain species set now matches the master art brief (`birch` replaces the earlier
  pre-release `willow` id). Existing `willow` rows are migrated to birch in `ForestRowMapper`.
- Completed trees are reconstructed from the persisted ledger by species and index. The active
  tree uses its persisted species and current growth stage instead of always loading oak.

### Scene and environment

- 100 m procedural terrain with shared analytic height sampling for tree planting.
- 5 species × 6 stage GLBs plus a mature LOD per species.
- Instanced completed grove (one draw per completed tree, one LOD geometry per species).
- Real 3D wild-tree ring built from the authored LOD silhouettes (five draws).
- Alpha-cutout undergrowth: grass tufts, ferns, flowers, reeds and midground shrubs.
- Mossy rocks, pond, lily pads, contact shadows, active-tree ground ring.
- Procedural HDR sky cubemap and prefiltered IBL generated with Filament `cmgen`.
- Distance fog, ACES tone mapping, colour grading, FXAA, directional sun + fill light.
- Camera orbit, pinch/button zoom, recenter and four lighting presets.

### Custom Filament materials

- `forest_leaf.mat` / `.filamat`: unlit alpha-tested foliage with per-instance wind parameters,
  fog uniforms and cheap fragment shading. Leaves no longer pay the full PBR/IBL cost.
- `forest_falling_leaf.mat` / `.filamat`: unlit petal material for CPU-instanced falling petals.
- Material sources and compiled assets live in `scripts/` and
  `app/src/main/assets/forest3d/materials/`.

### Hero sakura pack

- The `Copse_Cinematic_Cherry_Filament` pack generated with ChatGPT is integrated as one cherry
  hero using its **mobile** GLB: 38,186 triangles, 3.64 MB, 704 blossoms, four butterflies, three
  birds, 60 falling petals, 12 falling leaves and a 12-second, 258-channel animation.
- The embedded animation plays through gltfio's `Animator` every frame.
- Blossom materials are overridden with an unlit flat-colour Filament material so the flowers do
  not wash to white; bark/creature textures stay from the pack.
- One completed cherry uses the hero; the other cherries remain procedural LODs. The pack's hero
  (127k) and ultra (337k) variants are documented but not shipped.
- Source licence/production review is still pending. See `docs/forest/SAKURA_HERO_ASSET.md`.
- One completed oak uses the 436k-triangle, 806-mesh ancient oak ultra. Its foliage is overridden
  with the unlit oak-leaf material; the animation plays. It is a showcase asset and needs a
  quality tier before release. See `docs/forest/OAK_HERO_ASSET.md`.

### Animation

- Per-tree CPU wind: each completed and active tree sways around its base with species-specific
  amplitude and a deterministic phase. This is hierarchical only at the instance level today;
  branch-level deformation is still outstanding.
- 24 CPU-instanced falling cherry petals with gravity loop, lateral drift, rotation and
  distance-independent screen size. One small asset, transforms updated per frame.
- Lighting presets animate the sun/IBL response, not the geometry.

### Performance

Latest Samsung SM-X115 measurement (800×1340, 26 trees, 106 renderables, one sakura hero):

- Cherry mobile hero only: **~38 fps**, 279 renderables.
- Cherry mobile hero + ancient oak ultra: **~33.5 fps**, **1,083 renderables**.
- Without either hero: ~39.7 fps.
- GPU frame ≈ **27.5 ms** with both heroes; display interval 16.67 ms.
- Low-tier target of 30 fps is met on this device.
- 60 fps high-tier target is **not verified**; no high-tier device profiling yet.
- Main remaining costs: completed-tree draw calls, large 1024×1024 combined atlases, distant ring
  vertex load and full-resolution startup before dynamic resolution settles.

### Correctness and lifecycle

- Filament resources are created only after a native surface exists and are released on surface
  loss and Compose disposal.
- Textures are uploaded with explicit mip chains; custom material textures are retained and
  destroyed with the engine.
- Completed tree transforms are deterministic golden-angle placement with species offsets, so a
  newly completed tree never moves an existing one.
- UI/domain tests pass (`./gradlew test`).

## Evidence

- Screenshot: `docs/screenshots/filament-phase2/01_filament_forest_phase2.png`
- Device: Samsung SM-X115, Android 16, Mali-G57 MC2, OpenGL ES 3.2.
- Scene log: five species placed, 26 contact-shadow-capable tree slots, 279 renderables after the
  sakura pack hero loads, dynamic resolution at 0.45, ~~38 fps.

## Phase 3

Wind, moving water, ambient wildlife and the auto day/night sun cycle are documented in
`docs/forest/FILAMENT_PHASE3.md`.

## Known gaps

- Prototype art. Trees still read as procedural, canopies are clumpy, leaf cards are flat, and
  the horizon ring is sparse. This is **not** production quality and must not be presented as
  final art.
- No GPU vertex-deformation wind or skeletal branch rig. The current sway is instance-level.
- Real-time shadows for the completed grove are disabled for performance; only active-tree
  shadows plus eight contact shadows are used.
- No wildlife, seasons, weather, ambient audio or day/night cycle beyond the four light presets.
- No Filament picking, tree detail overlay or camera focus transition.
- No full growth-stage transition animation; stage changes rebuild the active asset on reload.
- No production licence review. `forestAssetReleaseGate` remains closed.
- No iOS renderer.

## Next

1. Replace procedural trees with authored production GLBs, 1024+ textures, wind masks and
   hierarchical branch rigs; get licences reviewed.
2. Build a precompiled foliage wind material with vertex deformation and per-instance phase
   (current custom material is ready for the shader stage).
3. Batch completed trees per species (runtime GLB merge or hardware-instanced renderables) to
   remove per-tree draw overhead, then raise dynamic resolution to 0.7–1.0.
4. Add picking, detail overlay and focus transition.
5. Add wildlife/weather/seasons and validate on a high-tier device.

## Reproduce

```bash
python3 scripts/generate_filament_forest_assets.py
python3 scripts/generate_forest_sky.py /path/to/filament/bin/cmgen
/path/to/filament/bin/matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_leaf.filamat scripts/forest_leaf.mat
/path/to/filament/bin/matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_falling_leaf.filamat scripts/forest_falling_leaf.mat
./gradlew :app:assembleDebug
```
