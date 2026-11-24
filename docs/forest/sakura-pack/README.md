# Copse — Cinematic Living Sakura / Filament GLB Asset Pack

**Deliverable:** Three self-contained, animated `.glb` 3D models, original procedural authoring source, embedded PBR textures, preview and a Filament Android viewer example.

These are **actual reusable 3D meshes**, not illustrations or image files disguised as assets. Each GLB is glTF 2.0, Y-up, meter-scale, embedded textures and one loopable 12-second animation clip.

## Included meshes

| GLB | 3D blossoms | Triangles | Butterflies | Birds | Falling petals | Falling leaves | Size |
|---|---:|---:|---:|---:|---:|---:|---:|
| `copse_sakura_living_ultra.glb` | 9,000 | 337,580 | 6 | 3 | 150 | 30 | 14.6 MB |
| `copse_sakura_living_hero.glb` | 3,060 | 127,646 | 6 | 3 | 105 | 22 | 6.8 MB |
| `copse_sakura_living_mobile.glb` | 704 | 38,186 | 4 | 3 | 60 | 12 | 3.6 MB |

The tree includes organic root flare, twisted bark-textured trunk, 3D layered branches and flowers with **individual sculpted petals**. There are **not** pre-rendered flat sprite flowers. Included PBR materials: bark albedo/normal, blush/rose/ivory petal variants, foliage, butterfly wings, birds and falling debris. Ambient creature components are purpose-built 3D geometry, not downloaded copyrighted models.

## Animation

All three GLBs contain a **single embedded 12-second glTF animation** named `Copse_LivingSakura_Wind_Petals_Wildlife_12s`. It animates:

- Independent major cherry-tree boughs, pivoting about their attached branch origins in a gentle sway.
- Six or four butterfly flights, wing hinges flapping independently (forewings and hindwings).
- Three little birds: two perch with subtle motion; one flies through the canopy with flapping wings.
- Falling blossom petals and small leaves, with drifting/fluttering motion and looping respawn.

Animations are authored in glTF node transform channels and are supported by Filament's `gltfio.Animator`; the Android helper `ModelViewer.autoPlayAnimations=true` can play the clip. No Rive runtime is needed. The clip is not a real-time fluid/rigid-body physics simulation; to get genuine reactive wind/rain/collision you must drive transforms/material shaders from the app's simulator.

## Preview

`cherry_tree_asset_preview.png` is an image generated from the **actual ultra-quality GLB meshes and textures** using a simple custom software rasterizer; it is **not an Android / Filament screenshot**, so shadows and lighting are approximate. Open the GLB in the official Filament glTF viewer or Blender for material and animation inspection.

## Android steps

1. Add the three Filament Android dependencies shown in `android/gradle_snippet.kts` (verify versions in your own project's dependency catalog).
2. Copy **one** of `assets/copse_sakura_living_{mobile|hero|ultra}.glb` to `app/src/main/assets/forest/`.
3. Place `android/SakuraPreviewActivity.kt` in your Android source with the package adjusted to the actual project. Register the Activity in the manifest if using as a standalone preview.
4. The preview uses `ModelViewer.loadModelGlb()`, `transformToUnitCube()`, the `Choreographer` render loop and Filament's built-in animator autoplayer.
5. For natural rendering, add a high-quality HDR image-based light and skybox, adjust tone mapping, and test sun intensity / shadow settings on device.
6. For Copse's production Compose architecture, host the Filament surface via `AndroidView` with lifecycle-aware ownership and ensure GPU resources are released on detach.

Official Filament references:
- https://github.com/google/filament
- https://github.com/google/filament/blob/main/android/filament-utils-android/src/main/java/com/google/android/filament/utils/ModelViewer.kt
- https://github.com/google/filament/tree/main/android/samples/sample-gltf-viewer

## Customization / rebuilding

Run in this package root:

```bash
python source/build_cherry.py
python source/validate_glbs.py
python source/render_preview.py
```

Python authoring dependencies: `numpy`, `Pillow`, `scipy`, `trimesh`; preview additionally requires `numba`.

To change number of blossoms, find `quality=='ultra'`, `twig_num`, `flower_count` in `source/build_cherry.py`. Adjust other flight, sway and fall counts in `make_sc`. To make a dynamic interactive tree, replace or supplement the baked animation with Filament custom vertex materials and application-controlled transforms.

## Important production limitations

- **Not photogrammetry / film-quality asset art.** The models are richly detailed procedural geometry, rather than professional photogrammetric PBR scans or a hand-sculpted realistic bird/butterfly rig. They can look premium from mid-distance but need additional art work for extreme close-ups.
- **Animations are keyframed**, not real physics. Wind, birds, butterflies and falling petals follow reusable precomputed loops and do not yet collide with trees or interact with touch.
- **Not benchmarked on hardware.** The ultra mesh has >337k triangles and 324 primitives, and could perform poorly on mobile. Test on target Android devices before shipping. Use the mobile version first; separate static tree, creature and particle systems for better runtime scalability.
- **Resource management:** glTF animation has hundreds of node channels and may use CPU. For final production, foliage vertex shader deformation, GPU-instanced petals, fewer meshes/draw calls, more efficient scene graph and glTF mesh compression are recommended.
- **No dedicated ambient audio, ground terrain, wind physics engine, collision system or multi-LOD transitions** are bundled.
- The included example activity is reference source and **has not been compiled or run in this environment**. The exported GLBs were structurally tested with `trimesh` and direct glTF JSON and binary checks, not live GPU-rendered in Filament.

## Ownership

Procedurally generated from this request with original code and textures. You may use, modify and integrate the generated output into your project. No third-party tree / bird / butterfly geometry is embedded.
