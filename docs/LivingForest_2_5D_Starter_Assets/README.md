# Nudgey — Living Forest 2.5D Starter Asset Pack

A **real collection of standalone RGBA PNG cutout sprites** and atmospheric overlays, extracted from newly generated illustrative sprite sheets and organized for Compose Multiplatform. The two source sheets are included for provenance and art revision.

## Contents

- `sprites/trees/`: oak (5 named growth stages including alternate mature) plus mature oak, willow, cherry blossom, maple, pine.
- `sprites/props/`: saplings, shrubs, flowers, rocks, logs, stump, mushrooms, grass, pond, waterfall.
- `sprites/wildlife/`: bird, squirrel, fawn, four blue butterfly poses.
- `sprites/effects/`: separable firefly glows, floating leaves/petals, mist cutout, selection ring.
- `atmosphere/`: screen-scale transparent mist and sun shafts.
- `composeResources/drawable/`: flattened resource IDs ready to copy into your shared KMP resources folder.
- `manifest.json`: individual image dimensions, normalised anchor locations and asset provenance.
- `preview/`: a contact sheet so you can review what is really in the ZIP.
- `sample/`: example Compose Multiplatform scene instructions.

## Using with KMP/Compose Multiplatform

Copy `composeResources/drawable/*.png` into `shared/src/commonMain/composeResources/drawable/` (adjust module path to your project). After regenerating Compose resources, refer to images through `painterResource(Res.drawable.trees_oak_young)` and friends; the actual generated `Res` import comes from your configured namespace. Use `Image` and `graphicsLayer` for scene layering and a pivot near the base of each tree.

**Suggested 2.5D depth order:** background gradient/world backdrop → distant scenery → mist → rocks/terrain → selection ring → trees → animals and butterflies → sun shafts / fireflies → UI controls. Per-object ground Y controls draw order and visual scale; keep UI independent of zoom/pan.

**Important caveat:** The original sheets are 1536×1024 compositions, not native 1024-pixel individual character masters. Large zoom can expose softness. Wind-sway motion should be added using mild `graphicsLayer.rotationZ`, or better by authoring independent branch/canopy sprites; this pack does not contain rigged animation frames. New illustration work is required for non-oak growth stages and authentic multi-layered forest backdrops.

## QA requirements

Confirm chroma fringe quality at 200% zoom, test dark/light backdrops, and check texture memory use on a physical device. Keep filter-quality decisions tailored to the device and screen density. Do not stretch low-resolution extracted props into full-screen images.
