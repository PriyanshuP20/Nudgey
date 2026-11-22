# 07 — Animation System

## Current implementation

- A `withFrameNanos` loop updates a float state read only inside the Canvas draw lambda, so animation
  invalidates drawing rather than recomposing the screen.
- Reduced motion sets time to zero and stops the loop.
- Wind: species-specific whole-sprite rotation around the root anchor (Oak 0.9°, Pine 0.6°,
  Maple 1.1°, Cherry 1.4°, Willow 2.4°).
- Fireflies: 2/4/9/14 by Day/Morning/Evening/Night.
- Falling leaves/petals: deterministic time-based ovals colored by active species.
- Butterflies/birds: procedural movement and wing-scale; squirrel/deer: static cutouts.
- Lighting: Morning, Day, Evening, Night tints; manual toggle in My Forest.

## Honest limits

The kit ships composite tree sprites, not separate canopy/branch layers, so true branch deformation,
layered reveals and physical growth interpolation are not delivered. The current motion is
root-pinned and restrained, and is documented as a stylized approximation.
