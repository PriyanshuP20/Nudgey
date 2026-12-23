# Grove Deeper Realism Design

Date: 2026-12-18
Branch: `feature/notifications-living-grove`
Primary file: `feature/progress/src/androidMain/assets/grove3d/index.html` (only file)
Builds on: `2026-12-17-grove-realism-ux-design.md` (implemented, commits 18cfe558..251ab7e3)

## Intent

Second realism iteration on the 3D grove: replace remaining CG-perfect
procedural patterns (sine-only water normals, hard sphere clouds) with
noise-textured, organic motion; add ground-level detail (grass blades,
dirt trail) and sky life (soft clouds already exist as spheres → sprites,
cloud shadows, distant bird flock). UI, bridge, and composition unchanged.

## Goals

- **D1 Water noise.** JS-generated seamless value-noise canvas texture
  (128px, two octaves, wrapping) sampled in river/pond/fall shaders:
  scrolling normal perturbation and sparkle breakup (river/pond), alpha
  breakup (falls). Shared `sharedSunI` dimming and shared sky gradient
  (Task 1–2 of previous plan) preserved; ember stays un-dimmed lava.
- **D2 Clouds.** Replace sphere-puff clouds with clustered soft sprites
  (canvas puff texture, one shared material tinted per phase via TOD:
  bright day, dim blue night, warm dusk). Same ring positions/drift.
- **D3 Cloud shadows.** 4–5 large soft dark ellipses drifting slowly over
  the meadow (sample terrain height per frame, opacity ~0.13), giving
  moving light variation. Static under reduced motion (loop stopped).
- **D4 Bird flock.** One V-formation of 7 simple birds crossing the sky
  periodically (visible window inside a ~50s cycle, low altitude so it
  enters the default frame), grove/ember only, hidden under reduced
  motion (critters group), wing flap animated.
- **D5 Grass blades.** Instanced cross-quads with canvas blade alpha
  texture in the foreground (r<13), wind-swayed via the existing shared
  wind chunk (per-instance phase from the Task 5 fix), placed clear of
  river/pond/tree trunk, instance colour jitter. No shadow casting.
- **D6 Trail.** Dirt tint baked into terrain vertex colours along an
  S-curve polyline (foreground → tree → crossing the river at the log →
  falls), soft-edged width ~1.2m, build-time only cost.
- **D7 Deer idle life.** Head yaw look-around + subtle weight shift added
  to existing graze/ear/tail animation; no rig or placement changes.

## Non-goals

- No planar reflection render targets, no post-processing composer
  (DOF/bloom passes), no new external assets/deps, no UI or Kotlin changes.
- No hero-tree regeneration changes; no new animal species.
- Ember/reef get parametric equivalents only where the shared builders
  already branch (cloud tint, flock in ember; reef unchanged except
  water/clouds/trail/blades tints).

## Constraints

- Same as previous plan: single file, bundled Three.js APIs only, GLSL
  ES 1.0, reduced-motion freezes (wind time / loop stop / critters hidden),
  landscape per-world rebuild guard, perf gate generate ≲120ms on LM-F100,
  no per-frame allocations beyond existing patterns (cloud-shadow height
  sampling is 5×sinusoid calls/frame — acceptable).
- Device verification needs Reduce motion OFF to see critters/flock
  animation — flip app preference temporarily, restore ON after; theme
  switches restore Ocean at the end; screen timeout pin/restore as before.

## Approaches considered

1. **Noise-texture + sprite-cloud + ground-detail pass (chosen).** Bounded,
   single-file, leverages existing wind/TOD/shared-uniform systems.
2. Planar reflections via cube render target on water materials.
   Rejected: converts custom shaders to env-mapped materials or adds a
   second scene render per frame on a phone GPU already at budget;
   fresnel sky (already shared with dome) carries the look.
3. Composer-based bloom/DOF. Rejected: bundled three.min.js may lack
   examples passes; perf and integration risk disproportionate.

## Verification

Per-task `node --check` + assemble; device captures grove noon/dawn/night
(RM temporarily off, restored after), falls/river alignment unchanged,
flock visible in at least one capture window (may need 1–2 attempts —
cycle is periodic), cloud shadows visible as moving dark patches across
two captures ≥6s apart, blades/trail visible at noon, deer idle motion
between paired captures. Ember spot-check only if cheap; otherwise
UNVERIFIED with rationale (shared code paths proven on grove+reef).

## Builder discretion

Exact noise scales/opacities, cloud sprite counts/scales, flock timing
window, blade density/height, trail width/tint strength, deer idle
amplitudes — all within the perf/RM constraints above.
