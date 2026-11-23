> **Runtime note (24 Nov 2026):** the immersive world now uses the
> `LivingForest_2_5D_Starter_Assets` cutouts (oak growth sequence, mature species, props, wildlife,
> effects and atmosphere) plus a sprite-derived backdrop and feathered canopies. The 384×384
> atlas below remains packaged for tooling/audit history; its tree and environment sprites are no
> longer referenced by the renderer. All 110 runtime assets are still classified `PROTOTYPE` and
> the release gate remains closed.

# Living Forest — Art, Assets & Renderer Contract

The art and renderer reference live in [`docs/Nudgey_Forest_Kit`](../../Nudgey_Forest_Kit/README.md).
This document defines what Nudgey will actually ship and how it must be loaded, cached and checked.

## 1. Source kit contents

| Kit path | Contents |
| --- | --- |
| `androidApp/src/main/assets/forest/trees/{species}/{0..5}.webp` | 30 stage sprites, 384×384 |
| `.../trees/{species}/lod.webp` | 5 mature LODs, 192×192 |
| `.../environment/*.webp` | ground, shadow, props, wildlife, light, vignette |
| `.../manifest.json` | Asset IDs, paths, dimensions, anchors, origin |
| `art/png` | Editable transparent PNG / terrain equivalents |
| `art/source` | Generated atlas + concept boards (not runtime) |
| `previews` | Composed previews; not device screenshots |
| `shared/.../ForestEngine.kt` | Pure growth engine |
| `shared/.../ForestLayout.kt` | Stable square-spiral placement and spatial index |
| `androidApp/.../ForestAssets.kt`, `ForestCanvas.kt` | Android bitmap loader and Compose Canvas renderer |
| `docs/` | Growth, art, integration, renderer, storage, QA notes |

## 2. Runtime asset contract

### Trees

- Five species: `oak`, `pine`, `maple`, `cherry`, `willow`.
- Six stages per species, zero-indexed `0..5` (Seed → Fully grown).
- Runtime size **384×384** for detail; completed-tree LOD **192×192**.
- Root anchor **x = 0.5, y = 353/384 ≈ 0.91927**. Keep the root pinned while the tree grows and
  while wind moves the crown.
- Stage height targets in the 384 canvas: 66, 122, 183, 239, 293, 332 px (subject to fit).
- File format: lossless WebP with alpha; no JPG for runtime sprites.
- Keep the transparent padding; do not crop to the visible pixels. The shared canvas and anchor
  depend on normalized positioning.
- Completed trees always render stage 5 (Fully grown); the active tree uses its current stage.

### Environment

- `ground.webp` — repeating ground/terrain.
- `shadow.webp` — soft root contact shadow.
- Props: `rock_cluster`, `flower_bush`, `fallen_log`, `lantern`, `fern`, `mushrooms`, `daisies`,
  `grass`.
- Ambient: `leaf`, `butterfly`, `bird`, `deer`, `squirrel`.
- Screen-space: `sunlight`, `vignette`.
- The pond, ripples, selection ring, fireflies and growth crossfade are procedural Canvas effects,
  not shipped images.

### Manifest

The shipped `forest/manifest.json` must match the files. Each entry includes:

```json
{
  "id": "trees/oak/5",
  "path": "trees/oak/5.webp",
  "size": [384, 384],
  "anchor": [0.5, 0.92],
  "original_crop_size": [286, 204],
  "origin": "generated atlas crop, resampled"
}
```

Asset QA must fail the build if a manifest entry is missing, a file does not decode, dimensions are
wrong, the anchor is missing, or a stage file is absent.

## 3. Packaging in Nudgey

- The current static UI and Canvas renderer package the kit's 30 stage PNGs, 5 LODs, ground/shadow/
  sunlight/vignette and 13 environment props in
  `feature/forest/src/commonMain/composeResources/drawable` (Compose resources currently use PNG).
  A future renderer can switch to the kit's lossless WebP + manifest.
- Do not ship `art/source`, concept boards, previews, GIFs or unused masters in the APK/AAB.
- Keep the source kit in the docs repository for provenance and regeneration.
- Use a single `ForestAssetLoader` (Android, IO dispatcher) that maps asset IDs to decoded
  `Bitmap`s/`ImageBitmap`s. It must be shared across screens, not instantiated per tree or tile.
- Prefer an asset manifest parser in common/Android code with a version field; no hardcoded stage
  file lists scattered across composables.

## 4. Loading and memory budgets

The kit's full 30-sprite set decodes to roughly **16.9 MiB** (`384 × 384 × 4 bytes` per sprite)
before props. Loading all of it on Home would be wasteful. The production loader must be lazy.

| Surface | Load |
| --- | --- |
| Home card | Active species/stage only (optionally next stage for crossfade) |
| Growing Tree | Active stage, next stage, ground/shadow/light + a few ambient props |
| My Forest | Five mature stage sprites (stage 5), active stage, five LODs, visible props |
| Tree detail | That tree's mature stage + species portrait |
| Collection list | Mature stage thumbnails (shared bitmaps) |

- Cache key: asset ID + requested decode size; one bitmap per key.
- Preload the next stage when the active tree is within one session/minute of a threshold.
- Default budget: **≤ 32 MiB decoded forest assets** on normal devices; **≤ 16 MiB** on low-RAM.
  If exceeded, drop props/LODs first, then use static fallbacks.
- Never decode on the main thread; never allocate a bitmap per tree per frame.
- Use `Bitmap.Config.ARGB_8888`; no oversized 4× assets.
- Add a memory-pressure strategy: clear non-visible prop/detail caches; keep the active tree.
- Cache lifetime: screen-scoped or process-scoped? Recommend a process-wide LRU keyed by asset; clear
  on low-memory and when the forest is not visible for a configurable period.

## 5. Renderer contract

- Compose `Canvas` with a 2.5D scene; no 3D engine.
- Layer order: ground → pond → root shadows → trees/props sorted by root Y → wildlife → fireflies/
  leaves/sunlight/vignette → Compose controls.
- Stable placement via `ForestLayout.position(index)`; no layout jump when the forest grows.
- Camera: `screen = viewportCenter + (world - cameraCenter) × scale`; zoom 0.45–3.2; clamp to world
  extents + padding. Tap selection uses a spatial index and frontmost silhouette bounds; not
  alpha-pixel-perfect in V1.
- Wind: 8×8 `drawBitmapMesh`, horizontal sine displacement multiplied by distance from the root
  squared. Root and lower trunk pinned. Turn off at distance and under reduced motion.
- Scene clock: Compose frame clock; read frame state in the draw callback, not as a per-frame
  recomposition. Stop when the screen is not resumed; cancel on disposal.
- Reduced motion: static sprites, no wind/fireflies/leaves, stage cut instead of crossfade.
- Battery/power saver: cap ambient to 30 fps; no animation while backgrounded.
- No full-screen blur or GIF/video backgrounds; Home never runs the scene clock.
- Text is always native Compose; never bake labels into the art.

## 6. Art direction and visual quality

- Palette: forest-black `#071C14`, emerald glass `#123327`, active lime `#B0F76C`, muted moss
  `#B5CABB`, warm light `#FFE7A0`, warm soil. Use the Nudgey Forest theme tokens for UI; the art
  uses the authored palette.
- Lighting: dark green ambient shadows, golden top-right diffuse light, varied silhouettes, real
  scale relationships (seed small, mature tree dominant).
- Species identity must be obvious at a glance:
  - Oak: rounded broad crown, heavy branches.
  - Pine: tall needle silhouette, tiered.
  - Maple: warm orange-red canopy.
  - Cherry: pink floral canopy.
  - Willow: drooping layered foliage.
- Stage progression must read as the same individual tree, not six unrelated images; anchors and
  scale ratios are normalized.
- Ambient effects are background details, not full-screen glitter.

### Known quality limitations

The kit's sprites are 384×384 crops from generated art; original crops are smaller and resampled.
They are acceptable for a first release but are not hero-resolution art. A production upgrade should
author 768–1024 px sprites in the same camera/lighting with registered growth components, and
8–12-frame or rigged wildlife. Do not block V1 on this if device acceptance passes; document the
upgrade path and keep asset IDs stable.

## 6.1 Production status

All current runtime art is **PROTOTYPE** (384 px composites, no layers/rigs). The production
contract and release gate live in [`docs/forest/`](../../forest/README.md):

- [`ART_ASSET_INVENTORY.md`](../../forest/ART_ASSET_INVENTORY.md)
- [`MISSING_ART_ASSETS.md`](../../forest/MISSING_ART_ASSETS.md)
- [`ASSET_VALIDATION_REPORT.md`](../../forest/ASSET_VALIDATION_REPORT.md)

`./gradlew forestAssetReleaseGate` must fail until every contracted asset and licence is approved.

## 7. Provenance and licensing

- The kit's assets are original generated or procedural, not scraped third-party game art.
- Track provenance for every runtime asset; verify usage rights with the organization before Play
  release.
- No third-party audio is bundled in the kit; any future forest sound needs its own license review.
- Do not ship the concept boards or source atlas as runtime art.
- Keep the `manifest.json` origin fields; they document resampling and source crops.

## 8. Asset QA

Run before any device/release build:

1. Every manifest entry resolves to a file; every runtime file is in the manifest.
2. Each tree stage and LOD decodes; dimensions match; alpha exists; no black/white matte.
3. Anchor is present and correct; root aligns across stages.
4. Species/stage count is exactly 5 × 6 + 5 LODs + expected environment set.
5. Visual inspection at actual render size on phone/tablet; edges, halos, and clipping.
6. No text or baked UI in art; no copyrighted logos/characters.
7. File sizes and decoded memory are within budget; WebP lossless where required.
8. Screenshot the six stages for each species in the app; verify crossfade/cut and root pinning.
9. Verify asset failure fallback by renaming/removing one file in a debug build.
10. Re-run the kit's `check_assets.py` equivalent and record results.

## 9. Acceptance criteria

- [ ] Only runtime assets are in the app bundle; source/previews are not.
- [ ] Active stage and next stage load lazily; Home decodes only what it shows.
- [ ] 30 stage sprites + 5 LODs are accounted for; no per-tree bitmap duplication.
- [ ] Decoded forest memory meets the normal/low-RAM budgets.
- [ ] Root stays pinned during stage changes and wind; no layout jump on completion.
- [ ] Reduced-motion mode has no forest animation.
- [ ] Every asset has provenance and passes decode/alpha/anchor checks.
- [ ] Placeholder/fallback path works when an asset is missing.
- [ ] No text is baked into art; all labels are localized Compose text.
