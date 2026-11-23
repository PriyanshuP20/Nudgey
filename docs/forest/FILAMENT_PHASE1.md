# Filament Living Forest — Phase 1

Date: 24 November 2026. Prototype implementation, not production artwork.

## Delivered

- Google Filament 1.81.0 (`filament-android`, `gltfio-android`, `filament-utils-android`).
- Native `SurfaceView` renderer with explicit Filament Engine/Scene/View/Renderer/SwapChain lifecycle.
- UiHelper surface management, Choreographer render loop, foreground/background surface cleanup.
- PBR terrain GLB with grass/albedo + normal map, mossy rocks and a sunken pond basin.
- Six oak growth-stage GLBs with real tapered branch tubes, root flares and alpha-cutout leaf cards.
- Active stage chosen from persisted `ForestState.active.stage`.
- Completed grove rendered from a single instanced mature-oak asset (up to 12 instances in the current performance profile).
- IBL from Filament KTX, directional sun with 1024 px shadows, ACES tone mapping, forest-colour skybox.
- ResourceLoader upload path and material variant compilation (required by gltfio; missing this made all textured renderables invisible).
- Compose overlay for title, tree count, focus time and controls.
- Camera orbit, pinch zoom, recenter, zoom buttons and day/evening/night/morning light presets.
- Reproducible asset generator: `scripts/generate_filament_forest_assets.py`.

## Files

- `app/src/main/kotlin/com/littlebridge/nudgey/filament/FilamentForestView.kt`
- `app/src/main/kotlin/com/littlebridge/nudgey/ForestFilamentScreen.kt`
- `app/src/main/assets/forest3d/models/*.glb`
- `app/src/main/assets/forest3d/env/default_env_ibl.ktx`
- `scripts/generate_filament_forest_assets.py`

## Device verification

Samsung SM-X115, Android 16, Mali-G57 MC2, OpenGL ES 3.2.

- App compiles and installs.
- Filament scene loads without a fatal exception.
- ~36 renderables in the 26-tree state (terrain, active oak, 12 mature oak instances).
- Image-based lighting and directional shadows visible.
- Camera/zoom/light controls exercised.
- Phase 1 screenshot: `docs/screenshots/filament-phase1/01_filament_forest_phase1.png`.

## Performance

Measured ~21 fps in the Phase 1 scene on SM-X115 after capping the visible grove to 12 mature instances and reducing the shadow map to 1024 px. The Phase 1 target is 60 fps mid/high and 30 fps low tier; **not met yet**. Likely costs: multiple 6k-triangle alpha-tested trees, 1024 shadow map, and 800x1340 fill. Next work is LOD/impostors, reduced shadow casters, GPU instancing for leaf cards, and quality tiers.

## Known gaps

- Only oak is authored; pine/birch/maple/cherry are not in the Filament scene yet.
- Current leaves are flat alpha cards; visual authenticity is prototype quality.
- No wind deformation, falling leaves, wildlife, weather, seasons or ambient particles.
- No picking/selection, no tree detail overlay from the Filament surface, no growth animation between stages.
- Completed species/positions are not reconstructed from the ledger yet; the demo uses mature oak instances.
- No production art/licence approval. `forestAssetReleaseGate` remains closed.
- No iOS rendering backend.
- No performance tiering or 1k/10k certification.

## Next

1. Phase 2: five species with distinct silhouettes, bark/foliage materials, LODs and stronger ground/undergrowth.
2. Phase 3: GPU wind, leaf particles and hierarchical branch sway.
3. Wire all completed tree rows (species/stage/position) into the Filament scene and add picking.
4. Add wildlife + animation state machines.
5. Profile and introduce quality tiers before expanding density.
