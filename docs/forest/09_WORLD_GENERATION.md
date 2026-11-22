# 09 — World Generation

- `ForestLayout.position(index)` uses a deterministic expanding square spiral with stable slots and
  small deterministic jitter.
- Current spacing: 340 × 260 world units; tree sprites are drawn at 320 world units so canopies can
  overlap naturally without heavy intersections.
- Tree IDs/slots do not change when a new tree is added; the active tree occupies the next slot.
- Completed trees are drawn at stage 5; the active tree at its current stage.
- A `SpatialIndex` with 512-unit chunks supports viewport culling; the layout test verifies 10,000
  unique positions.
- Decorative props are deterministic per tree/clearing; no collision system yet.
- No terrain chunks, procedural collision, rivers/streams, bridges or world-seed persistence.
  The current pond is a procedural oval placed relative to the active tree.
- The world is expandable logically, but 1k/10k rendering and distant grouping are not measured.
- World coordinates/slots/visual seeds are **derived from the layout algorithm**, not persisted in
  `forest_tree`. Changing `ForestLayout` shifts every tree. V1 therefore treats the layout as a
  versioned algorithm; a production migration must persist `world_x`, `world_y`, `slot`, and
  `layout_version` before changing it again.
