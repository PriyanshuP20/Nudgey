# Copse Cinematic Cherry — Filament asset pack integration

Date: 24 November 2026. Runtime role: one cherry hero. Production review pending.

## Source pack

`~/Downloads/Copse_Cinematic_Cherry_Filament/`

The pack was generated with ChatGPT from Copse's sakura brief. It contains original procedural
geometry and textures, three animated GLBs, a preview, the Python authoring source and a Filament
Android preview example. The bundled manifest states: “Original generated procedural assets for
use and modification.”

Pinned source copy for provenance:

- `docs/forest/sakura-pack/README.md`
- `docs/forest/sakura-pack/manifest.json`
- `docs/screenshots/filament-phase2/03_sakura_pack_preview.png`

| Variant | Triangles | Size | Blossoms | Animals | Petals/leaves | Animation |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| mobile (shipped) | 38,186 | 3.64 MB | 704 | 4 butterflies, 3 birds | 60 / 12 | 12 s, 258 channels |
| hero (available) | 127,646 | 6.76 MB | 3,060 | 6 butterflies, 3 birds | 105 / 22 | 12 s, 437 channels |
| ultra (available) | 337,580 | 14.63 MB | 9,000 | 6 butterflies, 3 birds | 150 / 30 | 12 s, 598 channels |

## Runtime integration

- Shipped asset: `app/src/main/assets/forest3d/models/copse_sakura_living_mobile.glb`.
- One completed cherry row (the first cherry in the ledger; index 3 in the current QA seed) is
  rendered as the hero tree. Other cherries keep the procedural LOD.
- The embedded 12-second `Copse_LivingSakura_Wind_Petals_Wildlife_12s` clip is played through
  gltfio's `Animator.applyAnimation(0, time % 12f)` every frame. This animates boughs, butterflies,
  the songbird, falling petals and falling leaves.
- Blossom materials are replaced at runtime with an unlit flat-colour Filament material
  (`forest_petal_solid.mat`) so PBR highlights and fog do not wash the flowers toward white.
- The hero is scaled 0.78 to match the procedural mature cherry silhouette.
- Bark, foliage, butterflies, birds and texture atlases stay from the pack; the custom material
  override only touches blossom materials.
- Hero resources are released before material instances and textures on screen exit.

## Device result

Samsung SM-X115, 26 trees, **279 renderables**, 800×1340:

- **~~38 fps** sustained at 0.45 dynamic resolution with the mobile hero.
- **~39.7 fps** without the hero.
- Low-tier 30 fps target is met with the hero present.
- The hero variant raises the scene to 360 renderables and ~34.5 fps; the ultra variant is not
  shipped because 337k triangles/324 meshes are inappropriate for this device.

## Why the 14 MB ultra file is not shipped directly

- It is a 337k-triangle, 324-primitive hero scene, not a complete grove asset.
- Five completed cherries at that density would be ~1.7M triangles and thousands of draw calls.
- The mobile variant is explicitly authored for this use and retains the 12-second living
  animation at 11% of the triangle count.

## Remaining production work

- The pack is high-density procedural geometry, not photogrammetry or hand-sculpted production
  art. It is an improvement over the procedural grove trees but still needs art-direction review.
- The animation is baked 12-second looping transform animation, not reactive wind physics.
- The mobile hero still has 178 meshes; draw-call batching, texture compression and a true
  multi-LOD chain are still required before broad release.
- The hero currently replaces only one cherry; using it for the active cherry or all completed
  cherries needs a LOD/HLOD strategy.
