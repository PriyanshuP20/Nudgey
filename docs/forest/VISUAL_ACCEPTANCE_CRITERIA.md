# VISUAL_ACCEPTANCE_CRITERIA

## Art direction

- Premium stylized-realistic Nudgey Forest sanctuary; calm, organic, spacious; no cartoon/vector
  canopy circles, emoji, neon outlines, pasted rectangles or obvious tiles.
- Forest palette: deep emerald, moss, soil, warm golden light, restrained lime UI accent.
- Species silhouettes must be distinguishable at collection-card size and in the forest overview.
- Consistent perspective, scale and top-right light direction across trees and props.
- UI glass/typography follows the existing design system; no baked labels in art.

## Technical acceptance

- [ ] 30 native composite masters ≥1024×1024, approved.
- [ ] Required layer sets registered to the 1024 frame; root anchor 0.5/0.92.
- [ ] Shadow, wind mask, selection bounds and rig authored per eligible stage.
- [ ] 512/256/LOD runtime variants generated from approved masters; no upscaled prototypes.
- [ ] Alpha is clean: no matte, white/black fringe, checkerboard, background fragments or text.
- [ ] Tree depth/root contact is correct in the Canvas scene; no root sliding.
- [ ] Wildlife has genuine frames/rigs and stable pivots; no static-slide claim.
- [ ] Environment assets share scale/lighting/perspective and have documented anchors/layers.
- [ ] Runtime manifest drives loading; replacing an approved asset requires no renderer code change.
- [ ] Decoded memory and frame-time budgets pass on target devices.
- [ ] Licence/provenance approved for every runtime asset.

## Device visual QA

- Forest theme on SM-X115 and LM-F100; phone/tablet, portrait/landscape.
- 1× and 2× pixel ratio; 100% and 200% text for UI overlays.
- Morning/day/evening/night states; reduced motion; low-RAM profile.
- 1, 10, 100, 1,000 tree scenes; depth/overlap, LOD transition, culling artifacts.
- Screenshots captured for Home card, Growing Tree, My Forest, Collection, tree detail and lighting.
- Compare against approved composites and the reference boards; record deviations.

## Rejection criteria

- Any 384 px prototype declared as a native master.
- Any missing layer/rig/wind mask/selection bounds in a released tree stage.
- A tree/composite whose root moves between stages or wind frames.
- Any static animal cutout described as frame/skeletal animation.
- Visible tiling, scale mismatch, baked text/checkerboard or UI text inside art.
- An asset without a licence/provenance record.
- A release build with the forest asset gate failing.
