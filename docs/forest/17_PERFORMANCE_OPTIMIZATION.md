# 17 — Performance

## Implemented safeguards

- Home/Progress cards are static; only My Forest runs a frame clock.
- Frame time updates a draw-only float state; camera/visible-tree computation happens on state
  changes, not per animation frame.
- Textures are shared per asset ID; completed trees use one mature bitmap per species + LODs.
- Viewport culling via `SpatialIndex`; depth sorting per visible set; no Compose per tree.
- LOD switch below ~92 px; root-anchored shadows; no image decode in the draw loop.
- Reduced motion stops the frame loop; no background rendering when the screen is not composed.

## Gaps

- No measured FPS/memory/thermal results on SM-X115 for 1/10/100/1k/10k trees.
- Visible-list query allocates per camera change; prop drawing and particles are not pooled.
- Ground is stretched rather than chunked; no static terrain cache.
- No Macrobenchmark/baseline profile or automatic quality selection yet.
- Decoded memory for 30 stages would be ~16.9 MiB if all loaded; the world loads 5 mature + active +
  LODs + props, which is safer but still not formally budgeted in code.
