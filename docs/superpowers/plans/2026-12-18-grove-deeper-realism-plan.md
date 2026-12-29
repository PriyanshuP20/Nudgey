# Grove Deeper Realism Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Second realism iteration on the 3D grove — noise-textured water, soft sprite clouds with travelling shadows, a distant bird flock, foreground grass blades, a dirt trail, and deer idle life. No UI/Kotlin changes.

**Architecture:** All changes inside the existing single-file scene: two new canvas textures (water noise, cloud puff, blade alpha — three small generators beside the existing dot/ground texture makers), shader uniform/sampling additions in the existing water/fall/pond materials, landscape-builder additions (clouds, flock, blades, cloud shadows) with animation refs driven from the existing `updateAmbientLife`, and a vertex-colour trail in `shapeTerrain`. Execution: native inline (chosen for the previous plan; same session, device-iteration-heavy work).

**Tech Stack:** Three.js (bundled), ES 1.0 GLSL, canvas 2D textures, Gradle assemble, on-device capture verification (LM-F100).

**Spec:** `docs/superpowers/specs/2026-12-18-grove-deeper-realism-design.md`

## Global Constraints

- Single file `feature/progress/src/androidMain/assets/grove3d/index.html`; no new assets/deps/Kotlin.
- GLSL ES 1.0; bundled-Three APIs only (`CanvasTexture`, `InstancedMesh.setColorAt`, `Sprite` all present).
- Reduced motion: flock follows critters visibility; sway/cloud drift/water scroll freeze with stopped loop/shared wind time (existing mechanisms only).
- Perf: generate log ≲120ms on LM-F100; no per-frame allocations in animate beyond the 5 cloud-shadow height samples.
- Device hygiene: explicit device id; temporarily flip app Reduce-motion OFF only for animation captures and restore ON after; restore Ocean theme, `screen_off_timeout=60000`, animator=1 at the end.
- Capture protocol from previous plan rulings: settle ≥12s, pilot capture before taps, dummy+evidence capture pairs, input nudge before evidence when WebGL state changed.

## Review Focus

- Reduced-motion entry: flock/critters hidden, cloud shadows static — user expects a calm still scene, not missing geometry holes.
- Flock visibility window: user expects to actually see it when watching ~1 minute at noon (not permanently above frame or behind peaks).
- Cloud sprites at night: user expects dim blue-grey clouds, never bright white puffs against night sky (TOD tint path must cover the shared material).
- Blades in river/pond: placement rejection (river polyline + pond radius) must hold — blades standing in open water look broken.
- Trail crossing: dirt tint must not paint over the river surface downstream (vertex tint is on terrain under the ribbon — river renders above, acceptable; verify no sandy band visible through water).

---

### Task 1: Water noise texture (river, pond, falls)

**Files:**
- Modify: `feature/progress/src/androidMain/assets/grove3d/index.html` (near `makeDotTexture`/`makeGroundTexture`; `waterMaterial`; pond material in `buildAmbientLife`; `fallMaterial`)

**Interfaces:**
- Consumes: `mulberry32`, `clamp`, existing `waterMaterial(deep, sky, horizon, flowSpeed, sunDim)` (note: `sky`/`horizon` params now unused after Task 1 of previous plan — leave signatures alone), `sharedSunI`, `skyUniforms`.
- Produces: `makeNoiseTexture()` → `THREE.CanvasTexture` (128px seamless value noise, `RepeatWrapping`), `waterNoiseTex` var; river/pond/fall uniforms gain `uNoise: { value: waterNoiseTex }`.

- [ ] **Step 1: Failing check** — `grep -c "makeNoiseTexture\|uNoise" index.html` returns 0.
- [ ] **Step 2: Noise texture generator** — 128×128 canvas, two-octave wrapped value noise (seeded `mulberry32(90210)`), `CanvasTexture` with repeat wrap. Place beside existing texture makers; assign `var waterNoiseTex = makeNoiseTexture();` after `dotTexture` creation.
- [ ] **Step 3: River** — add `uNoise` uniform; sample two scrolling layers (`nUV1` ~0.35 scale slow, `nUV2` ~0.9 faster) before normal build; perturb `nx/nz` by `(n-0.5)*0.35`; add subtle sparkle `smoothstep(0.78,0.95,n1*n2*1.7)*0.05*(0.4+0.6*uSunI)` before the dim multiply.
- [ ] **Step 4: Pond + falls** — pond: `uNoise` uniform, perturb `N` after `waterNormal()` with two scrolled samples (×0.35). Falls: `uNoise` uniform, `fallBreak = 0.75+0.45*sample(uv.y*3, uv.x*1.5 - uTime*0.35)` multiplying final alpha.
- [ ] **Step 5: Verify** — `node --check`; assemble (next versionCode from 1002085); install; grove night+noon captures (RM off temporarily — see Task 4 for the flip protocol; if RM flip is deferred to Task 4, verify river/falls statically here and animate in Task 4): water sparkle/foam still reads, falls breakup visible, no shader compile errors in logcat, generate ≲120ms.
- [ ] **Step 6: Commit** — `feat(garden): noise-textured water and falls breakup`.

### Task 2: Soft clouds, cloud shadows, bird flock

**Files:**
- Modify: `feature/progress/src/androidMain/assets/grove3d/index.html` (cloud build in `buildLandscape`, `applyTimeOfDay` cloud tint, `updateAmbientLife` landscape block)

**Interfaces:**
- Consumes: `dotTexture` (shadow blobs), `todNightF`/`sunState` (already computed in `applyTimeOfDay`), `landscapeRefs`, critters group.
- Produces: `makePuffTexture()` (128px clustered radial blobs), shared `cloudSpriteMat` (module var `cloudMatShared`, null-guarded in `applyTimeOfDay` by `todNightF` tint), `refsL.cloudShadows[]`, `refsL.flock {group, birds:[{pivL,pivR,off}]}`.

- [ ] **Step 1: Failing check** — `grep -c "makePuffTexture\|cloudShadows\|flock" index.html` returns 0.
- [ ] **Step 2: Sprite clouds** — replace sphere-puff loop: per cloud 3 sprites (shared material, scales ~(9–16, 3.5–5.5)), tints by world at build; store material in `cloudMatShared`. In `applyTimeOfDay`, tint it: day white ×1, night lerp to `0x5a6d8a`, opacity 0.78 day → 0.5 night (lerp by `todNightF` — add `night` already exists).
- [ ] **Step 3: Cloud shadows** — 5 ellipse planes (dot texture, black, opacity 0.13, depthWrite false, renderOrder 1) in landscape group; per-frame: slow orbit (angle `ph + t*sp`, radius 6–16), y = terrainHeight+0.05, scale ellipse (4–7 × 2.5–4), rotation.z aligned to orbit tangent.
- [ ] **Step 4: Flock** — 7 birds (cone body + 2 wing-plane pivots each, dark Lambert by world), V offsets, added to critters; cycle 50s: visible crossing phase 0–0.76 along A(-24,6.5,-6)→B(24,5.5,8) with bob; hidden (visible=false) outside window. Wing flap `sin(t*6+i*0.7)*0.7` in landscape update.
- [ ] **Step 5: Verify** — `node --check`; assemble; install; captures: noon (clouds soft, no hard spheres), night (clouds dim), two captures ≥6s apart (cloud shadows moved, flock caught in at least one frame if window aligns — retry once with longer wait if missed, else record UNVERIFIED-flock-window), zero JS errors.
- [ ] **Step 6: Commit** — `feat(garden): soft sprite clouds, travelling cloud shadows, distant bird flock`.

### Task 3: Grass blades, dirt trail, deer idle polish

**Files:**
- Modify: `feature/progress/src/androidMain/assets/grove3d/index.html` (`shapeTerrain`, `buildLandscape` critters/vegetation section, `updateAmbientLife` deer loop)

**Interfaces:**
- Consumes: `makeWindMaterial` (incl. per-instance hash from previous fix), `nearRiver` helper + `riverPts` (landscape scope), `terrainHeight`, deer refs (`dr.neck/ears/tail/phase`).
- Produces: `makeBladeTexture()` (64×64 alpha blades), `bladeGeo` cross-quads in `buildLandscape`, trail tint in `shapeTerrain` via distance-to-polyline (control points `[(9,7),(5.5,4.5),(3.2,2.6),(0.5,0.4),(-2.5,-1.5),(-5,-4),(-8,-7)]`, width ~1.2m soft edge, sandy multiplier clamped), deer yaw/weight-shift in update loop.

- [ ] **Step 1: Failing check** — `grep -c "makeBladeTexture\|trailPts\|neck.rotation.y" index.html` returns 0 (adapt if identifiers differ; record final names in commit body).
- [ ] **Step 2: Trail tint** — in `shapeTerrain` vertex loop, compute min distance to trail polyline segments; multiply colour toward sand `(1.06, 0.92, 0.68)` by `smoothstep(1.1, 0.4, dist) * 0.55` (implement smoothstep manually with clamp to avoid helper assumptions).
- [ ] **Step 3: Grass blades** — cross-quad geometry (two planes, uv 0..1), canvas blade texture (5 tapered blades), Lambert alphaTest 0.35 DoubleSide wrapped in `makeWindMaterial(mat, 3.0)`, InstancedMesh 260, placement attempts loop rejecting river (`nearRiver(x,z,0.5)`), pond (dist to (1.55,0.95) < 2.2), trunk (r<0.5); instance colour jitter (world-tinted); `frustumCulled=false`, no shadow casting.
- [ ] **Step 4: Deer idle** — in deer update: `dr.neck.rotation.y = sin(t*0.23+dr.phase*2)*0.18`; group weight shift `dr.group.rotation.z = sin(t*0.4+dr.phase)*0.015` (note: group rotation.z with rotation.y preset — set only rotation.z component, preserve yaw).
- [ ] **Step 5: Verify** — `node --check`; assemble; install; grove noon captures (blades visible foreground, trail visible leading to tree/log, no blades in river), paired captures 6s apart (deer head yaw differs if visible), generate ≲120ms (trail adds build-time math — watch the log line).
- [ ] **Step 6: Commit** — `feat(garden): foreground grass blades, dirt trail, deer idle life`.

### Task 4: Independent review, full gate, final verification + device restore

**Files:** review diff vs `251ab7e3` (pre-plan HEAD).

- [ ] **Step 1: Independent review** — fresh read-only reviewer on the whole diff (shader compile risks, texture gen cost, flock path vs frame top, cloud tint at night, blade placement leaks, RM behaviour, trail cost in generate time). Fix Critical/Important in one pass; record rulings.
- [ ] **Step 2: Full gate** — `node --check`; `./gradlew :feature:progress:testAndroidHostTest :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` once; record results.
- [ ] **Step 3: Final captures** — grove dawn/noon/night (RM temporarily OFF via app toggle, restored ON after; Ocean theme restored after Forest captures), flock window attempt, cloud-shadow motion pair, blade/trail noon frame, zero JS errors. Ember: quick night spot-check only if theme switch is smooth; otherwise UNVERIFIED with rationale.
- [ ] **Step 4: Restore + report** — animator=1, timeout=60000, Ocean theme, RM preference as found; gates PASS/FAIL/UNVERIFIED with artifact paths under `build/ui-verification/grove-realism-ui/final2/`; commit review fixes as `fix(garden): reviewer fixes for deeper realism pass`.
