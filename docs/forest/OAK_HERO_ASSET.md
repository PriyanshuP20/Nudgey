# Ancient Oak Ultra — Filament asset pack integration

Date: 24 November 2026. Runtime role: one completed oak hero. Production review pending.

## Source pack

`~/Downloads/Copse_Ancient_Oak_Filament_Ultra/`

Generated with ChatGPT from Copse's ancient English oak brief. The manifest describes it as original
procedural geometry and textures, Y-up, metres. The README explicitly says it is a close-up showcase
asset, not a grove-density asset.

| Property | Value |
| --- | ---: |
| Triangles | 436,232 |
| Meshes / renderables | 806 |
| Size | 14.4 MB |
| 3D leaves | 12,736 |
| 3D acorns | 249 |
| Boughs | 22 |
| Animated leaf clusters | 88 |
| Butterflies / birds | 8 / 4 |
| Falling leaves | 180 |
| Animation | 12 s, 711 channels |

Pinned provenance:

- `docs/forest/oak-pack/README.md`
- `docs/forest/oak-pack/manifest.json`
- `docs/screenshots/filament-phase2/05_oak_pack_preview.png`

## Runtime integration

- Shipped asset: `app/src/main/assets/forest3d/models/copse_ancient_oak_ultra.glb`.
- One completed oak (index 0 in the current QA seed, chosen nearest the initial camera front) is
  rendered as the ultra hero. That row is removed from the procedural oak instanced group.
- The embedded `Copse_LivingSakura_Wind_Petals_Wildlife_12s`-style 12-second animation is applied
  through gltfio's `Animator` every frame (bough wind, foliage rustle, wildlife, falling leaves).
- The oak's 264 foliage primitives are replaced with the existing unlit textured leaf material
  (`scripts/forest_leaf.mat`) using the pack's `oak_leaf_veins_1024.png`. This brightens the canopy
  and avoids washing it out under PBR/fog.
- The oak is scaled 0.55 to match the procedural mature oak silhouette.
- Bark, acorns, butterflies and birds stay as provided by the pack.
- The ultra oak is only one tree. Other completed oaks remain procedural LODs.

## Device result

Samsung SM-X115, 26 trees:

- Cherry mobile hero only: ~38 fps, 279 renderables.
- Cherry mobile hero + ancient oak ultra: **~33.5 fps**, **1,083 renderables**, dynamic resolution
  0.45. GPU frame ≈27.5 ms.
- The low-tier 30 fps target is still met, but with little headroom.
- The 60 fps high-tier target remains unverified.

## Why not use it for every oak

- 436k triangles and 806 meshes per tree; five oak heroes would be ~2.2M triangles and 4,000
  primitives.
- The source README explicitly scopes it to close-up showcase use and recommends LOD/merged
  materials for runtime.

## Remaining production work

- Move the ultra oak behind an explicit quality/cinematic tier; low-tier devices should load the
  procedural LOD instead.
- Merge the 264 foliage renderables and 22 boughs into a small number of batched meshes while
  preserving animation or replacing it with GPU wind.
- Compress bark/leaf textures, add a mobile LOD chain, and batch the 180 falling leaves.
- Art-direction review: high-density procedural geometry, not scanned or hand-sculpted production
  art.
- Package licence is asserted as original generated procedural content for use and modification;
  formal production sign-off is still outstanding.
