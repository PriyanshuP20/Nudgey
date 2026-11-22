# WILDLIFE_ANIMATION_CONTRACT

Current wildlife art is **single-frame prototype cutouts**; no frame animation or articulated rigs
exist. Rabbit and dragonfly are entirely missing. Translating a static cutout is not accepted as
character animation.

## Required states

| Species | States | Minimum frames | Atlas/size | Required behavior |
| --- | --- | ---: | --- | --- |
| Butterfly | rest, flap, glide | 4/6/4 | 256 px, horizontal atlas | Wing flap, curved flight, rest on flowers |
| Bird | fly, perch, takeoff | 8/4/4 | 512 px | Wing beat, perch idle, takeoff/landing |
| Deer | idle, walk, graze | 6/8/6 | 1024 px | Breathing, slow walk, grazing/head movement |
| Squirrel | idle, run, climb | 4/6/6 | 512 px | Ground burst, idle, climb where artwork permits |
| Rabbit | idle, hop, graze | 4/6/4 | 512 px | Idle ear/breath, hop, graze |
| Dragonfly | hover, dart | 6/4 | 512 px | Hover, dart, return |

## Contract

- Frame count, frame order, FPS, atlas dimensions, pivot/ground anchor and loop mode are declared in
  the animation manifest. No runtime guessing.
- All frames share a stable pivot; the animal must not slide during idle.
- State transitions are explicit (`rest→flap→glide`, `walk→graze→idle`) with blend/cut rules.
- Wildlife is decorative; it never awards progression or requires user maintenance.
- Reduced motion: static idle or a very low-frequency idle; no darting/particle storm.
- Licensing/provenance approved before release.

## Current status

- Prototypes: butterfly, bird, deer, squirrel (one frame each, 192×192).
- Missing: rabbit, dragonfly, all multi-frame atlases, pivots, behavior metadata.
- Acceptance A6 in `MISSING_ART_ASSETS.md`.
