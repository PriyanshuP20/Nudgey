# ART_PRODUCTION_SPECIFICATION

Date: 22 November 2026. This specification defines the artwork required to replace the classified
prototype set. It does not describe existing production art; **0 production assets are approved**.
The current runtime art is a development prototype and must remain labelled as such.

## 1. Art direction

- Premium stylized-realistic forest sanctuary, not cartoon or flat vector.
- Deep emerald forest, natural moss/soil, warm golden light, soft atmospheric depth.
- Species identity must read at a glance: Oak broad/rounded; Pine tall/tiered; Maple red-orange
  spreading; Cherry pink floral; Willow drooping.
- Consistent camera angle, scale, perspective and light direction across all tree stages and
  environment props. Golden light from the upper right; ambient shadow cool and deep.
- No neon outlines, emoji, baked UI text, checkerboards, concept-sheet borders or background
  fragments.

## 2. Master and runtime deliverables

| Deliverable | Requirement |
| --- | --- |
| Tree composite masters | 1024×1024 or higher, lossless transparent source, 5 species × 6 stages |
| Tree layers | 1024×1024 registered layers: trunk/root, primary canopy, secondary canopy (stages 2–5), branch A/B (stages 2–5), shadow, wind mask |
| Rig metadata | JSON per stage/species with branch hierarchy, pivots, wind response |
| Selection metadata | Polygon/bounds per stage in authored frame coordinates |
| Runtime variants | 512 and 256 px lossless WebP/PNG generated from approved masters; LOD 192 |
| Environment | Terrain, rocks, vegetation, props, water, lighting, backgrounds as contracted |
| Wildlife | Genuine multi-frame or articulated rigs; no translated static cutouts |
| Audio | Optional licensed seamless loops with provenance |

## 3. Source, colour and transparency

- Keep layered source files (PSD/Krita/Procreate/Blend or equivalent) and exported PNG masters.
- sRGB colour; no colour profiles that shift on Android decode.
- Straight alpha; no premultiplied-edge fringes; no matte/white/black halos.
- Runtime transparent WebP/PNG; no JPG for alpha assets.
- Preserve a 32 px clearance around the authored silhouette unless the layer contract says otherwise.
- Do not upscale prototype crops and label them native high-resolution.

## 4. Naming and versioning

- `production/trees/{species}/stage_{0..5}/{layer}.png` (or the manifest path).
- `production/trees/{species}/stage_{n}/rig.json`, `selection_bounds.json`.
- `production/environment/{group}/{name}_v{n}.png`.
- `production/wildlife/{species}/{state}.png`.
- Asset IDs are stable; visual revisions use `assetVersion`, never rename an approved ID silently.
- A layout/rig/manifest version is pinned to the forest/release; existing trees keep their asset
  version.

## 5. Review and approval

1. Art direction review against the reference boards and this spec.
2. Technical QA: dimensions, alpha, layer registration, anchor, wind mask, selection bounds.
3. Rig QA: hierarchy, pivots, wind limits, no root sliding.
4. Device review: phone/tablet, Forest theme, 1×/2×, light/dark, reduced motion.
5. Licence/provenance approval.
6. Manifest approval; only then classification `APPROVED_PRODUCTION`.
7. Release gate `scripts/forest_asset_audit.py --release` must pass.

## 6. Current status

- Prototype composites: 30, 384×384, generated/resampled, no layers/rigs.
- Production composites/layers/rigs: **missing**.
- Environment: 17 low-resolution prototype props; production set missing.
- Wildlife: four single-frame cutouts; rabbit/dragonfly and all frame animations missing.
- Audio: none.
- Licence: all 52 runtime assets `UNREVIEWED`.
