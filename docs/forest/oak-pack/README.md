# Copse — Ancient English Oak Ultra (Filament GLB)

A **genuine 3D animated GLB** featuring an original high-density, procedurally modeled English oak (`Quercus robur`), with self-contained PBR textures and a looping glTF animation. It is intended as a reusable prototype in the Copse mobile living forest application.

![Software-rendered preview from actual GLB mesh](oak_ultra_asset_preview.png)

**Important quality statement:** High-detail procedural 3D artwork does **not** mean photogrammetry. This is neither a scanned tree nor a Filament screenshot. The preview is a CPU/software rasterization of actual GLB model geometry at rest. Visual quality in Google Filament depends on your HDR lighting, environment, antialiasing, exposure, and device graphics settings. Physical wind / particle simulations are not included: the GLB has authored keyframe animations.

## Quick start

1. Copy `assets/copse_ancient_oak_ultra.glb` to `app/src/main/assets/forest/`.
2. Add Google Filament + gltfio + filament-utils Android dependencies, using the same published Filament version for all three artifacts.
3. Adapt `android/OakFilamentPreviewActivity.kt` or integrate a stable `SurfaceView`/`ModelViewer` with your existing Compose screen.
4. Enable glTF `Animator` playback (`ModelViewer.autoPlayAnimations=true` in the included example) and play the one embedded 12-second looping animation.
5. Provide a realistic HDR environment / Filament IBL for correct materials and lighting.
6. Use this Ultra GLB for close-up showcase only. **806 meshes and 436,232 triangles may be too expensive for sustained 60fps on mobile**. Profile real devices; create distant LODs / merge materials / bake or convert secondary movement into GPU deformation as needed.

## Models and baked features

- Main GLB: `assets/copse_ancient_oak_ultra.glb`
- Rooted fluted trunk with original 1536px bark albedo and normal texture.
- 22 independently animated primary boughs.
- 88 independently animated canopy clusters parented to those boughs.
- 12,736 individually modeled, rounded-lobed oak leaves with 1024px vein textures.
- 249 3D acorns with separate textured-color cups.
- 8 flying butterflies with independently animated wing parts.
- 4 birds: 3 perched, 1 flying, with keyframed body and wing movement.
- 180 drifting and falling green/copper oak leaves.
- One 12-second looping glTF animation with **711 animation channels** for bough wind, foliage, wildlife, and falling leaves.
- Embedded textures and PBR metallic-roughness material definitions (no external images required at GLB runtime).
- Y-up coordinate system, dimensions in meters.

## Important behavior limitations

- Motion is **keyframed**, not responsive to runtime wind speed or collisions. Real wind gusts require GPU vertex animation, extension of the rig, or CPU-driven transforms.
- Falling leaves loop by recycling hidden particles. They do not collide with terrain; implement that in Copse separately if required.
- Birds and butterflies animate along authored loops rather than environment-aware pathfinding.
- The bark normal map is embedded in material definition, but visual fidelity depends on glTF tangent support, lighting, and Filament's material pipeline.
- There is no real translucency/subsurface scattering in the foliage; it uses double-sided PBR leaves.
- Rendering fidelity, memory use, and 60 FPS have **not** been verified on an Android GPU. The supplied Activity is an **integration example**, not a completed/tested application.

## Contents

```
assets/
  copse_ancient_oak_ultra.glb
  oak_bark_albedo_1536.png
  oak_bark_normal_1536.png
  oak_leaf_veins_1024.png
  oak_butterfly_wing_1024.png
android/
  OakFilamentPreviewActivity.kt
  dependencies.gradle.kts
source/
  build_oak.py
  render_preview.py
  validate_oak.py
manifest.json
README.md
oak_ultra_asset_preview.png
```

### Rebuilding

Install `numpy`, `scipy`, `Pillow`, and `trimesh`.

```sh
python source/build_oak.py
python source/validate_oak.py
```

Optional software preview requires `numba`:

```sh
python source/render_preview.py
```

All geometry, texture patterns, and animations are created by the supplied procedural generator, using no copied proprietary 3D scans or third-party commercial asset files. Editable source for this procedural model is the Python generator, **not a Blender `.blend` file**.

## Validation

`source/validate_oak.py` checks the GLB header and sizes, binary buffer ranges, embedded image references, PBR material declarations, animation timelines and targets, Trimesh loading, scene bounds, geometry counts, and triangle count.

This structural validation is not a substitute for testing an actual Filament renderer and device performance.
