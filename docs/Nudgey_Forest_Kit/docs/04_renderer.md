# 04 — Living forest renderer

## Layer order

1. Ground texture repeats in world coordinates; only visible chunks are drawn.
2. Pond with gradient water and animated ripples.
3. Root shadows; active/selected root marker.
4. Trees and static props are sorted by root Y, so foreground overlaps background.
5. Wildlife moves on deterministic short paths near active tree, not a behavior simulation (deer at 3 grown trees, squirrel at 5).
6. Screen-space fireflies, falling leaves, sunlight and vignette.
7. Native Compose controls above scene, outside Canvas. UI remains clear and tappable.

`ForestLayout.position(index)` places trees in an outward square spiral, staggered and slightly jittered. Stable placement happens independently of viewport or zoom. Trees are not placed into a fixed image; world grows as count grows. The active tree is last placement; center command returns to it. Props use deterministic positions relative to tree slots. V1 has one decorative pond in interstitial space, no generated river network or collision/terrain editing. At extreme counts, build persistent world chunks, ecology zones and design paths instead of merely repeating one ground texture.

## Camera math

World coordinates use arbitrary 2D units; base view scales 720 world units to screen width. Transform `screen = viewportCenter + (world - cameraCenter) × scale`. Inverse mapping converts hit positions to world positions. Gesture code preserves the pinch focal point approximately while translating and clamps center to world extents plus padding. Relative zoom range 0.45–3.2. Tap selection searches a bounded spatial index, then chooses frontmost bounding silhouette; this is not alpha-mask precision. Provide collection view for users who cannot use gestures. Consider double tap/focus-on-tree and exact alpha hit testing later. No camera rotation or perspective orbit.

## Motion

`sceneClock` uses the Compose frame clock. Updated frame state is read from the draw callback, not a full recomposition of the app. View lifecycle stops clock when not resumed; screen removal cancels composition. Explicit reduced motion removes moving effects and disables stage crossfade. Use system-level animator/accessibility settings in production in addition to explicit toggle, persist preference, and respect device power mode. Clock is local decoration only; growth uses finalized events.

Wind mesh: `drawBitmapMesh` 8×8 vertices, with horizontal sine displacement multiplied by distance from root squared. Root and lower trunk stay pinned; whole upper sprite bends slightly. At distant zoom use mature LOD and turn wind off. This is not a realistic anatomical branch rig. Crossfade in `TreePortrait` is 550ms (0 reduced motion); fully grown sprite in completion dialog; the world updates to grown and next seed. Each stage is independent artwork. Higher-quality physical growth requires intermediate frames/skeleton, not an aggressive scale transform.

## Resource budgets and measurements

- A 384×384 ARGB bitmap is ~0.56 MiB decoded, regardless of WebP disk size. Thirty total are ~16.9 MiB. 5 LODs ~0.7 MiB; environment assets add several MiB. `tests/asset-results.txt` calculates runtime texture estimate. Share by asset key, release cache when appropriate, do not recreate on draw, and never allocate one bitmap per tree.
- Target 60 fps midrange, 30 fps battery mode; no measured FPS available. Track frame time p50/p95/p99, jank, allocation, GC, decode latency, peak PSS and thermal impact on actual devices. Use Android Studio profiler / Macrobenchmark and physical low/mid/high-end devices.
- The sample culls visible trees/props with `SpatialIndex`. It still allocates/sorts visible list per frame, which should be optimized if profiling shows jank: cache ordered draw list while camera stationary, track viewport chunk revisions, pool arrays, cap ambient wildlife, move mesh wind updates to 30fps, cache static shadows. At 1000+ trees, render clusters or tile baked terrain at far zoom. Fixed minimum zoom does not show an entire arbitrarily huge forest at once; users can recenter and pan. Collection list is virtualized.
- Avoid full scene blur, unbounded overlays, all-screen GIFs, animated cards on every screen, texture decoding on UI thread. These hurt focus-app battery requirements.

## Visual/animation acceptance criteria

Roots stay planted during wind/transition. Ground contact and shadows agree. Cherry and maple instantly distinct from green trees, pine tall, willow draping. Dark UI labels remain readable over art. No forest-wide layout jump when a tree completes. No animation runs when screen backgrounded, and reduced motion has negligible frame activity. Every accessible tree list item opens the same details as a map tap. No negative zoom or infinite gesture movement. Native UI respects device insets, large font and RTL; art must not include strings.
