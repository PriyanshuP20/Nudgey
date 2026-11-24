# Filament Living Forest — Phase 3 environment pass

Date: 24 November 2026. Prototype environment systems, not production-approved art.

## Added

### Wind

- Procedural completed/active trees now sway with a gust envelope: species-dependent amplitude,
  deterministic phase and a slow 0.18 Hz gust. Trunk sway is intentionally small; the hero cherry
  and hero oak add baked bough/foliage animation on top.
- The cinematic cherry (12 s, 258 channels) and ancient oak (12 s, 711 channels) play their embedded
  glTF animations every frame through gltfio's `Animator`.
- Falling cherry petals use a CPU-instanced particle system; the hero packs add falling petals and
  oak leaves of their own.
- **Still missing:** per-blade grass wind and GPU vertex deformation for non-hero trees.

### Water

- New custom Filament material `forest_water.mat` / `forest_water.filamat`.
- Lit, transparent water with two scrolling normal-map samples, low roughness, metallic reflection
  of the IBL, and animated time uniform.
- Applied to the pond surface only; lily pads keep their original material.
- The pond sits at the far-left basin of the 100 m terrain, so it is most visible when the camera
  orbits toward it.

### Wildlife

- Six ambient CPU-instanced butterflies with deterministic 3D flight paths, banking and bobbing.
- The cinematic cherry adds four butterflies, three birds and falling petals/leaves.
- The ancient oak adds eight butterflies, four birds and 180 falling leaves.
- **Still missing:** deer/ground animals, reactive flocking, collisions and per-wing flap for the
  ambient butterflies (their wing geometry is static; the hero packs have flapping wings).

### Sun and sky

- Default lighting mode is now **AUTO**: a 180-second day/night cycle starting at 09:00.
- The sun direction, colour, intensity and IBL intensity are recomputed through the cycle. Sunrise
  and sunset warm the light; night switches to a moonlit directional light.
- New night environment: `forest_night_ibl.ktx` and `forest_night_skybox.ktx`, generated with
  Filament `cmgen` from a procedural starry sky with a moon glow.
- Fog colour also switches between daylight haze and night blue.
- Lighting button cycles **AUTO → DAY → EVENING → NIGHT → MORNING**. Choosing a fixed preset pauses
  the cycle; choosing AUTO restarts it.
- **Still missing:** true sky/sun alignment (the HDR sky is not re-rendered as the sun moves) and
  cross-fading between day/night environments.

## Device result

Samsung SM-X115, 26 trees, 1,089 renderables (both hero packs, ambient butterflies, petal system):

- **~33.5 fps** sustained at 0.45 dynamic resolution.
- GPU frame ≈27.5 ms; display interval 16.67 ms.
- 30 fps low-tier target is met; 60 fps high-tier remains unverified.
- The ancient oak ultra is the dominant runtime cost (806 meshes / 436k tris). It must move behind
  a quality tier before release.

## Evidence

- `docs/screenshots/filament-phase3/01_auto_sun_day.png`
- `docs/screenshots/filament-phase3/02_night_sun.png`
- `docs/screenshots/filament-phase3/03_butterflies.png`

## Remaining work

1. GPU grass/undergrowth wind material with per-clump phase.
2. Water refraction/reflection pass, rain ripples, stream/waterfall geometry.
3. Ground wildlife with state machines; reactive birds/butterflies.
4. Sun-and-sky consistency: bake a sky per time slice or use a procedural sky shader.
5. Quality tiers and batching for the hero tree meshes; 1,089 renderables is not a shipping budget.
6. Production asset review and licence sign-off for the ChatGPT-generated packs.
