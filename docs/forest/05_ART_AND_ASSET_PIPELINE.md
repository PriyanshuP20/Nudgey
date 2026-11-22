# 05 — Art and Asset Pipeline

Source kit: [`docs/Nudgey_Forest_Kit`](../Nudgey_Forest_Kit/README.md).

## Flow

```text
kit art/source → art/png masters → runtime PNG (current) / lossless WebP (future renderer)
        → feature composeResources/drawable → Compose painter/imageBitmap
```

- 30 tree stages, 5 LODs, ground/shadow/sunlight/vignette and 13 environment props are packaged.
- Names are normalized to `forest_{species}_{stage}.png`, `forest_{species}_lod.png`,
  `forest_env_{name}.png`.
- Source/concept boards/previews remain in docs and are not in the APK.
- Runtime transparency is preserved; stage root anchors are documented in the kit manifest.

## Production contracts

- [ART_ASSET_INVENTORY.md](ART_ASSET_INVENTORY.md), [MISSING_ART_ASSETS.md](MISSING_ART_ASSETS.md)
- [ART_PRODUCTION_SPECIFICATION.md](ART_PRODUCTION_SPECIFICATION.md), [TREE_LAYERING_CONTRACT.md](TREE_LAYERING_CONTRACT.md), [TREE_RIG_SPECIFICATION.md](TREE_RIG_SPECIFICATION.md)
- [WILDLIFE_ANIMATION_CONTRACT.md](WILDLIFE_ANIMATION_CONTRACT.md), [ASSET_MANIFEST_SCHEMA.md](ASSET_MANIFEST_SCHEMA.md)
- [ASSET_VALIDATION_REPORT.md](ASSET_VALIDATION_REPORT.md), [VISUAL_ACCEPTANCE_CRITERIA.md](VISUAL_ACCEPTANCE_CRITERIA.md)

## Validation

- Asset dimensions, alpha, root anchors and species/stage completeness are checked by the kit's
  scripts; the aapt2/Compose resource build verifies packaging.
- `ForestSceneAssets` loads a shared bitmap set once per species/stage, not per tree.
- No network asset download or remote manifest verification is implemented.

## Gaps

- No 1024px detailed art; no separate layers/rigs for trunk, canopy or branches.
- No multi-frame wildlife sheets; no licensed forest audio.
- No automated visual-regression harness yet.
- Provenance/rights review remains a release gate.
