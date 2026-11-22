# TREE_LAYERING_CONTRACT

## Frame and anchor

- Authored frame: **1024×1024** per stage; all layers share it.
- Ground/root anchor: **x=0.5, y=0.92** (same as the prototype contract).
- Ground contact shadow is centered on the anchor; the trunk base must not move.
- Wind pivots are expressed in the same frame. Lower trunk/root stays pinned.
- Selection bounds are polygons in frame coordinates; transparent padding is allowed but must be
  declared.

## Layer IDs

| Layer ID | Required stages | Purpose |
| --- | --- | --- |
| `composite` | 0–5 | Approved full illustration/reference |
| `trunk_root` | 0–5 | Trunk, branches and roots; root pinned |
| `canopy_primary` | 0–5 | Main movable canopy |
| `canopy_secondary` | 2–5 | Secondary canopy masses |
| `branch_a` | 2–5 | Independently pivoted primary branch |
| `branch_b` | 2–5 | Independently pivoted secondary branch |
| `shadow` | 0–5 | Soft root contact shadow |
| `wind_mask` | 0–5 | Grayscale deformation/weight mask |
| `selection_bounds` | 0–5 | JSON selection polygon/bounds |
| `rig` | 0–5 | JSON branch/pivot/wind contract |

Stages 0–1 (Seed/Sprout) use the simplified set: composite, trunk_root, canopy_primary, shadow,
wind_mask, selection_bounds, rig. Stages 2–5 require the full set. If a branch layer is omitted, the
rig must explicitly mark the layer as absent and the renderer must not request it.

## Registration

- Every image layer is the same 1024 square and aligns pixel-for-pixel; no per-layer trimming.
- Layer export must not bake in the ground shadow or another layer.
- The composite is an approved reference, not a runtime substitute for the layers.
- Runtime variants (512/256/LOD) are generated from the **composite/layer masters**, not from the
  prototype.

## Naming

```text
production/trees/oak/stage_4/composite.png
production/trees/oak/stage_4/trunk_root.png
production/trees/oak/stage_4/canopy_primary.png
production/trees/oak/stage_4/canopy_secondary.png
production/trees/oak/stage_4/branch_a.png
production/trees/oak/stage_4/branch_b.png
production/trees/oak/stage_4/shadow.png
production/trees/oak/stage_4/wind_mask.png
production/trees/oak/stage_4/selection_bounds.json
production/trees/oak/stage_4/rig.json
```

## Acceptance

- A1/A2/A3/A4/A5 in `MISSING_ART_ASSETS.md` pass.
- Root remains fixed across stages, wind frames and camera transforms.
- No transparent matte, halo, checkerboard, text or background.
- Renderer can replace the prototype by manifest ID without a code change.
- Device screenshots at 1×/2×/tablet match the approved composite.
