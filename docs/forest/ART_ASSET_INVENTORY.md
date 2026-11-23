# ART_ASSET_INVENTORY

Audit date: 24 November 2026. This is the actual repository inventory, not a wish list.
No current forest asset is approved for production. The runtime assets are prototypes used for development and visual verification only.

## Classification summary

| Classification | Count | Meaning |
| --- | ---: | --- |
| APPROVED_PRODUCTION | 0 | No source, layer, rig, animation or audio asset is approved |
| PROTOTYPE_RUNTIME | 110 | 52 legacy atlas assets + 54 starter-pack sprites + 4 generated composites |
| STARTUP_SOURCE | 1 pack | `docs/LivingForest_2_5D_Starter_Assets/` (sprites, source sheets, target mockups) |
| MISSING | 447 | Contracted production assets with no file (see MISSING_ART_ASSETS.md) |
| REQUIRES_LICENSE_REVIEW | 110 | All current generated/procedural runtime art |
| REQUIRES_AUTHORING | 447 | Production masters, layers, rigs, wildlife frames, environment, audio |
| REQUIRES_ANIMATION | 17 | Wildlife state atlases in the production contract |
| REQUIRES_CLEANUP | 3 | Source concept boards/atlas are not runtime-clean |

## Runtime assets

**110 packaged assets** (55.41 MiB decoded) in three groups:

| Group | Count | Decoded | Notes |
| --- | ---: | ---: | --- |
| Legacy 384px atlas | 52 | 22.48 MiB | 30 stages, 5 LODs, 17 environment; only ground/shadow/vignette are still referenced by the renderer |
| Starter-pack sprites | 54 | 23.94 MiB | Oak five-stage sequence, five mature species, props, wildlife, effects, atmosphere |
| Generated composites | 4 | 8.99 MiB | `forest_backdrop_day`, feathered oak/willow/cherry canopies; derived from starter sprites by `scripts/generate_forest_backdrop.py` |
| **Total** | **110** | **55.41 MiB** | 0 approved, all licence status `UNREVIEWED` |

The starter pack is classified prototype source material. The immersive world now uses its oak
growth sequence, mature species, props, wildlife, fireflies, selection ring and atmospheric plates.
Other species still use generic sapling sprites for early stages because the pack only ships an
authored oak growth sequence.

The legacy table below remains the checked-in audit record for the original 384px atlas. Its tree
and environment entries are retained but no longer used by the immersive renderer.

| ID | Type | Size | Source | Alpha bbox | Bytes | Classification | Licence | Provenance |
| --- | --- | --- | --- | --- | ---: | --- | --- | --- |
| `tree.oak.stage_0.composite` | tree_stage | 384×384 | 77×78 | (159, 287, 224, 353) | 9,132 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.oak.stage_1.composite` | tree_stage | 384×384 | 128×101 | (114, 231, 269, 353) | 20,481 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.oak.stage_2.composite` | tree_stage | 384×384 | 144×144 | (100, 170, 283, 353) | 47,405 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.oak.stage_3.composite` | tree_stage | 384×384 | 170×175 | (76, 114, 308, 353) | 88,492 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.oak.stage_4.composite` | tree_stage | 384×384 | 224×191 | (20, 60, 364, 353) | 152,197 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.oak.stage_5.composite` | tree_stage | 384×384 | 286×204 | (9, 92, 375, 353) | 156,230 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.oak.lod` | tree_lod | 192×192 | — | (5, 45, 189, 177) | 47,062 | PROTOTYPE | UNREVIEWED | downsampled from mature stage |
| `tree.pine.stage_0.composite` | tree_stage | 384×384 | 96×90 | (157, 287, 227, 353) | 12,735 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.pine.stage_1.composite` | tree_stage | 384×384 | 102×120 | (140, 231, 244, 353) | 22,600 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.pine.stage_2.composite` | tree_stage | 384×384 | 150×170 | (111, 170, 272, 353) | 56,241 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.pine.stage_3.composite` | tree_stage | 384×384 | 157×186 | (91, 114, 293, 353) | 83,242 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.pine.stage_4.composite` | tree_stage | 384×384 | 199×204 | (49, 60, 335, 353) | 136,052 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.pine.stage_5.composite` | tree_stage | 384×384 | 254×226 | (9, 27, 375, 353) | 186,446 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.pine.lod` | tree_lod | 192×192 | — | (5, 13, 190, 179) | 56,465 | PROTOTYPE | UNREVIEWED | downsampled from mature stage |
| `tree.maple.stage_0.composite` | tree_stage | 384×384 | 122×87 | (145, 287, 238, 353) | 9,678 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.maple.stage_1.composite` | tree_stage | 384×384 | 136×94 | (103, 231, 280, 353) | 20,543 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.maple.stage_2.composite` | tree_stage | 384×384 | 151×150 | (100, 170, 284, 353) | 52,636 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.maple.stage_3.composite` | tree_stage | 384×384 | 187×181 | (68, 114, 315, 353) | 97,199 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.maple.stage_4.composite` | tree_stage | 384×384 | 236×190 | (10, 60, 374, 353) | 168,586 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.maple.stage_5.composite` | tree_stage | 384×384 | 290×209 | (9, 89, 375, 353) | 162,206 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.maple.lod` | tree_lod | 192×192 | — | (4, 44, 189, 179) | 48,256 | PROTOTYPE | UNREVIEWED | downsampled from mature stage |
| `tree.cherry.stage_0.composite` | tree_stage | 384×384 | 68×47 | (144, 287, 239, 353) | 14,394 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.cherry.stage_1.composite` | tree_stage | 384×384 | 128×95 | (110, 231, 274, 353) | 24,889 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.cherry.stage_2.composite` | tree_stage | 384×384 | 164×146 | (89, 170, 295, 353) | 53,212 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.cherry.stage_3.composite` | tree_stage | 384×384 | 174×171 | (70, 114, 313, 353) | 83,330 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.cherry.stage_4.composite` | tree_stage | 384×384 | 243×188 | (9, 70, 375, 353) | 160,829 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.cherry.stage_5.composite` | tree_stage | 384×384 | 297×204 | (9, 101, 375, 353) | 160,577 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.cherry.lod` | tree_lod | 192×192 | — | (2, 50, 187, 177) | 47,981 | PROTOTYPE | UNREVIEWED | downsampled from mature stage |
| `tree.willow.stage_0.composite` | tree_stage | 384×384 | 80×80 | (159, 287, 225, 353) | 10,209 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.willow.stage_1.composite` | tree_stage | 384×384 | 143×130 | (125, 231, 259, 353) | 18,554 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.willow.stage_2.composite` | tree_stage | 384×384 | 172×161 | (94, 170, 290, 353) | 63,608 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.willow.stage_3.composite` | tree_stage | 384×384 | 190×183 | (68, 114, 316, 353) | 110,257 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.willow.stage_4.composite` | tree_stage | 384×384 | 240×208 | (23, 60, 361, 353) | 177,497 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.willow.stage_5.composite` | tree_stage | 384×384 | 295×229 | (9, 69, 375, 353) | 209,026 | PROTOTYPE | UNREVIEWED | generated atlas crop, resampled |
| `tree.willow.lod` | tree_lod | 192×192 | — | (4, 34, 187, 178) | 60,352 | PROTOTYPE | UNREVIEWED | downsampled from mature stage |
| `environment.bird` | environment | 192×192 | 47×39 | (11, 36, 181, 177) | 43,528 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.butterfly` | environment | 192×192 | 61×39 | (11, 68, 181, 177) | 26,182 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.daisies` | environment | 192×192 | — | (45, 105, 157, 179) | 9,007 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.deer` | environment | 192×192 | 49×39 | (11, 42, 181, 177) | 45,418 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.fallen_log` | environment | 192×192 | 57×55 | (11, 13, 181, 177) | 57,409 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.fern` | environment | 192×192 | — | (42, 88, 158, 181) | 17,487 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.flower_bush` | environment | 192×192 | 56×55 | (12, 13, 179, 177) | 62,688 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.grass` | environment | 192×192 | — | (46, 125, 154, 178) | 10,630 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.ground` | environment | 512×512 | — | (0, 0, 512, 512) | 357,117 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.lantern` | environment | 192×192 | 44×55 | (30, 13, 161, 177) | 42,607 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.leaf` | environment | 192×192 | — | (37, 80, 170, 128) | 3,275 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.mushrooms` | environment | 192×192 | — | (36, 124, 150, 178) | 6,300 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.rock_cluster` | environment | 192×192 | 49×56 | (24, 13, 168, 177) | 47,708 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.shadow` | environment | 192×96 | — | (0, 7, 192, 90) | 3,623 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.squirrel` | environment | 192×192 | 56×39 | (11, 59, 181, 177) | 40,299 | PROTOTYPE | UNREVIEWED | generated concept-board crop; low-resolution prototype prop |
| `environment.sunlight` | environment | 512×512 | — | (154, 0, 512, 512) | 12,585 | PROTOTYPE | UNREVIEWED | procedural |
| `environment.vignette` | environment | 512×512 | — | (0, 0, 512, 512) | 21,257 | PROTOTYPE | UNREVIEWED | procedural |

## Source and preview assets (not runtime)

| File | Size | Mode | Bytes | Classification | Notes |
| --- | --- | --- | ---: | --- | --- |
| `docs/Nudgey_Forest_Kit/art/source/alternate_concept.png` | 1536×1024 | RGBA | 2,900,157 | PROTOTYPE / REQUIRES_CLEANUP | Generated concept/atlas; not a production master |
| `docs/Nudgey_Forest_Kit/art/source/forest_concept.png` | 1536×1024 | RGBA | 2,755,760 | PROTOTYPE / REQUIRES_CLEANUP | Generated concept/atlas; not a production master |
| `docs/Nudgey_Forest_Kit/art/source/tree_growth_atlas.png` | 1374×1145 | RGBA | 3,440,342 | PROTOTYPE / REQUIRES_CLEANUP | Generated concept/atlas; not a production master |
| `docs/Nudgey_Forest_Kit/previews/forest_scene.jpg` | 850×1080 | RGB | 344,975 | PROTOTYPE | Composed preview, not a device screenshot |
| `docs/Nudgey_Forest_Kit/previews/oak_wind_preview.gif` | 400×400 | P | 425,980 | PROTOTYPE | Composed preview, not a device screenshot |
| `docs/Nudgey_Forest_Kit/previews/tree_catalog.jpg` | 1510×1220 | RGB | 279,530 | PROTOTYPE | Composed preview, not a device screenshot |

## Contract gaps

- No 1024×1024 native masters or 512/256 production variants.
- No separate trunk/root, canopy, branch, wind-mask or selection-bounds assets.
- No branch rig JSON, pivots or hierarchical animation metadata.
- No genuine multi-frame wildlife or articulated wildlife rigs; rabbit and dragonfly are entirely missing.
- No production terrain variants, streams/waterfalls, bridges, lighting overlays, backgrounds or audio.
- No licence approval/provenance sign-off for the generated kit art.

**Inventory result: 0 approved production assets.** Release remains gated.

See [`MISSING_ART_ASSETS.md`](MISSING_ART_ASSETS.md), [`ASSET_VALIDATION_REPORT.md`](ASSET_VALIDATION_REPORT.md),
[`READINESS_ASSESSMENT.md`](READINESS_ASSESSMENT.md) and the production contracts in [`art/`](art/).
The executable gate is `./gradlew forestAssetReleaseGate`.
