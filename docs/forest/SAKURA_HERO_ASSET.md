# Sakura hero asset conversion

Date: 24 November 2026. Staged hero asset, not yet production-approved art.

## Source

`~/Downloads/copse_sakura_living_ultra.glb`

- 14.6 MB GLB, generated with trimesh.
- 337,580 triangles, 481,542 vertices, 324 meshes, 15 materials.
- 7 embedded PNG textures (bark base/normal at 1024², blossom/petal atlases at 768²).
- One 12-second animation: `Copse_LivingSakura_Wind_Petals_Wildlife_12s` (598 channels).
- Contents: mature sakura tree (trunk, 12 boughs, dense blossoms, young foliage, pollen),
  two butterflies, one songbird and falling petal/leaf particles.
- Bounds: ~8.3 m wide, 6.85 m tall.

This is a hero-scene asset, not a mobile grove asset. Shipping it unchanged would add 337k
triangles and 15 materials for one tree; five complete cherry trees would be ~1.7M triangles.

## Conversion

Tool: `scripts/optimize_sakura_asset.py` (uses `fast-simplification`).

Kept:

- Full bark geometry (28,688 tris) with its baked base-colour and normal textures, downscaled to
  512².
- Full young-foliage geometry (4,722 tris), flat green PBR material.
- All three blossom colour groups, simplified from 270,000 to 48,581 triangles (18% ratio).
- Blossom atlases replaced with flat PBR colours so UV support is not required after
  simplification.

Dropped:

- Pollen (27,000 tris).
- Butterflies and songbird (~6,400 tris).
- Falling petal/leaf meshes and their animation.
- Source animation channels (598) because the exported groups no longer share the source node
  hierarchy.

Output:

- `app/src/main/assets/forest3d/models/sakura_hero.glb`
- **4.56 MB**, **81,991 triangles**, **5 meshes / 5 draw calls**.
- Scale 0.78 in Filament to match the procedural mature cherry silhouette.

## Integration

- One completed cherry (the first cherry row in the ledger; index 3 in the current QA seed) is
  rendered as the hero tree.
- Remaining completed cherries continue to use the procedural cherry LOD.
- Hero blossom materials are replaced at runtime by an unlit flat-colour Filament material
  (`forest_petal_solid.mat`) so fog and PBR shading do not wash the blossoms to white.
- The hero does not cast real-time shadows; contact shadow and fog still apply.
- All hero resources are destroyed on screen exit. The release path destroys assets before
  material instances to satisfy Filament's native precondition checks.

## Device result

Samsung SM-X115, 26 trees, 103–106 renderables:

- ~37.2 fps at 0.45 dynamic resolution with the hero present.
- Without the hero: ~39.7 fps.
- Low-tier 30 fps target still met; 60 fps high-tier unverified.

## Status and blockers

- The source asset's licence, authorship and production approval are **unreviewed**. Treat the
  hero as internal prototype content until that is resolved.
- Blossom simplification drops UVs. Flat colours are an intentional staging compromise.
- The source animation/wildlife is not used. The forest still relies on its own CPU wind and
  falling-petal system.
- A true production pass needs: authored LOD/HLOD meshes, preserved UVs, 1–3 draw calls via
  atlas/material merging, compressed textures, and a licence review.

## Reproduce

```bash
python3 -m venv --system-site-packages /tmp/forest-venv
/tmp/forest-venv/bin/pip install fast-simplification
/tmp/forest-venv/bin/python scripts/optimize_sakura_asset.py \
  --blossom-ratio 0.18
matc -a opengl -a vulkan -p mobile \
  -o app/src/main/assets/forest3d/materials/forest_petal_solid.filamat \
  scripts/forest_petal_solid.mat
```
