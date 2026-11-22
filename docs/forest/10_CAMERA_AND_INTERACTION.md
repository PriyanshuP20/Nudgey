# 10 — Camera and Interaction

Implemented in `ForestRenderModels.kt` and `ForestWorldScreen.kt`.

- World camera: `centerX`, `centerY`, `zoom`; base width 720 world units.
- `worldToScreen`/`screenToWorld` round-trip; host test verifies precision.
- Zoom range 0.5×–3.0×; clamp to forest bounds with viewport half-extents.
- Gestures: one-finger pan, pinch zoom with centroid focal-point preservation; tapped tree selection.
- Controls: recenter on active tree, zoom in/out, collection, lighting, back.
- Hit testing uses sprite bounds around the root and selects the frontmost root-Y candidate; it is
  approximate because transparent padding is included.
- The collection list is the accessible non-gesture path; camera controls have content descriptions.
- No double-tap zoom, keyboard pan or alpha-mask hit testing yet.
