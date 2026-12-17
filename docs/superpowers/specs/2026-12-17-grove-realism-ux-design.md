# Grove Realism + Immersive UI Design

Date: 2026-12-17
Branch: `feature/notifications-living-grove`
Primary file: `feature/progress/src/androidMain/assets/grove3d/index.html`
(Three.js scene + in-page DOM overlay; Kotlin bridge contract unchanged)

## Intent and why

The 3D grove evolved feature-by-feature (grassland, pond, birds, sun/TOD,
debug panel, full scenery). It now looks busy-stylized in places and its
overlay UI still reads as stickers on glass: a plain title bar, a large stage
card, a floating hint pill, a lone reset glyph, and day/night + growth
controls hidden in a debug-only panel. The user wants it to feel **realistic**
and for the UI/UX to belong to the place.

Chosen approach (user pick, 2026-12-17): **Both, realism first** — rendering
realism pass, then immersive UI pass, verified on the physical LM-F100 after
each half. Alternatives considered: rendering-only (UI stays sticker-like;
rejected because the user explicitly asked for UI/UX too) and UI-only
(rejected because the user explicitly asked for realism).

## Goals

### Phase 1 — Rendering realism

- **R1 Sky dome.** Replace the CSS-gradient sky with an in-scene sky dome
  (sphere radius ~85, world-fixed, BackSide, fog-exempt, depthWrite off;
  camera far plane raised 100→220 so the dome is never clipped at max
  zoom-out): vertical gradient (zenith→horizon) driven by time-of-day
  phase, sun disc + halo and moon disc drawn in the shader from the
  existing sun direction. The existing sun glow sprite is hidden whenever
  the dome is active (single source of truth, never a double disc). Stars
  (existing points, world-fixed inside the dome) remain and fade by phase
  as today. CSS body background becomes a pre-init fallback only (keep it
  harmless; the dome must fully cover the frame). The water fresnel (R4)
  reuses the same zenith→horizon gradient as a duplicated GLSL snippet
  driven by the same TOD uniforms (no render target / composer).
- **R2 Tone mapping.** ACESFilmic tone mapping with exposure lerped by phase
  (dawn ~1.0, day ~1.15, dusk ~1.05, night ~0.85). Keep sRGB output.
  `antialias` and the pixel-ratio cap of 2 already exist — only tone
  mapping/exposure are new. No post-processing composer passes (perf budget).
- **R3 Time-of-day hemisphere shifts.** Extend the existing TOD keyframes
  with hemisphere sky/ground colours so dawn warms, day freshens, dusk
  gilds, and night deepens (blue), instead of only scaling intensity of the
  per-world preset colours. World presets keep their identity (reef stays
  aqua, ember stays warm); implement as preset colours modulated by TOD
  keyframe colours/factors, through a single shared `applyHemisphere()`
  helper called from both `applyTimeOfDay()` and `rebuild()` (rebuild
  currently overwrites hemi colours/intensity from the preset — without
  the shared path, TOD modulation would be lost on every rebuild).
- **R4 Water richness.** River, pond, and waterfall share the improved
  shading model: warped dual-frequency scrolling normals (no dash-grid
  artefacts at night — already mitigated once, keep that), fresnel sky
  reflection sampled from reflect-vector Y (align with R1 dome colours),
  sun glitter path, foam banding at river edges and waterfall impact zone,
  falls get stronger vertical streak + lace breakup and a foam gradient at
  the base. Ember variants keep lava colours and additive falls; ember
  river stays un-dimmed at night (lava glow), grove/reef dim with sun
  intensity (existing uSunI/uDim mechanism — reuse, do not reinvent).
- **R5 Vegetation and terrain detail.** Grass tufts sway with the existing
  wind system (gust-weighted shared wind time; per-instance phase from
  instance position so no per-frame matrix updates). Tuft/ flower colour
  jitter per instance where cheap. Terrain vertex colours gain slope-based
  rock tint on rises. (Sandy riverbank tint was considered and dropped for
  this pass — scope control, builder-check agreement.)
- **R6 Mountains.** Displace cone vertices with seeded ridge noise and
  vertex-colour the snowline (noise-eased edge) plus subtle strata banding,
  keeping flat-shaded low-poly read and fog falloff. Hero peak keeps its
  waterfall slope alignment: jitter excludes the fall-face sector
  (preserves the ribbon anchors; re-derive anchors only if a visible seam
  appears on device).
- **R7 Shadows and performance.** Try 2048px PCF-soup shadow map on the
  LM-F100; keep 1024 if frame pacing visibly suffers (judge by on-device
  capture smoothness / generate+render behaviour, not by feel). No new
  per-frame allocations in the animate loop; reuse existing temp objects.
  Draw-call count stays in the same ballpark (instancing preserved).
- **R8 Wildlife polish (bounded).** Deer two-tone coat with darker legs and
  ear inners, same rig/animations (graze, ear twitch, tail wag). No new
  species, no rig changes. (Critter *visibility* on device is a known
  open verification item from `2d2acb44`; if the builder's first capture
  shows animals missing at natural scale in default framing, fix placement
  concretely — foreground-left stag / wading doe positions from that commit
  — and re-capture. Do not ship another unverified placement silently.)

### Phase 2 — Immersive UI/UX

All DOM overlay work in the same file; Kotlin bridge payloads unchanged
(`setOverlay` fields incl. `resetLabel` already exist; use them).

- **U1 Auto-hiding chrome.** Top and bottom bars fade to reduced opacity
  after ~2.5s without pointer input; full opacity on pointerdown anywhere
  (canvas, bars, or document — controls stay visible while in use).
  Transitions disabled under reduced motion. Bars never fully disappear
  (discoverability + stage info stays glanceable).
- **U2 Time-of-day chip for everyone.** A small glass chip (sun/moon glyph
  + phase/time label, e.g. "☀ Noon · 12:00") sits in the header.
  Tapping cycles Dawn → Noon → Dusk → Night → Live (real clock). It reuses
  the existing hour-override mechanism (`qaHourOverride`, null = live) —
  generalise the debug panel's apply-hour helpers so chip and panel share
  one path, and the chip label always reflects the *effective* phase/time
  (updated from the same applyTimeOfDay path, throttled to minute changes).
  `aria-label` announces phase and the cycle action. Debug builds keep the
  Debug button beside it; release builds show only the chip.
- **U3 Stage card slimming.** Keep title/detail/progress semantics from
  Kotlin; tighten padding, strengthen the progress track and fill contrast
  over bright scenery (scrim), tabular numerals. No copy changes.
- **U4 Reset-view affordance.** Replace the lone `↺` glyph with icon +
  localized "Reset view" label (existing `resetLabel` overlay field;
  today it only sets aria-label/title — render it visibly). ≥44px tall target.
- **U5 Hint pill.** Per-session coaching only (no storage): visible until
  first orbit/pinch or ~6s timeout, then fades out for the session via a
  real fade class (replacing today's dim-on-drag behaviour; no transition
  under reduced motion). Never reappears in the same session after
  dismissal. Contrast scrim behind text.
- **U6 Debug panel restyle.** Same controls/ids/behaviour (time slider,
  presets, speeds, play/pause, stage stepper, within/presence, reset);
  glass intensified to match new bars, section spacing cleaned, close
  target ≥44px, sliders keep accent colour. Panel still debug-builds /
  `qaDebug` only.
- **U7 Photographic vignette.** A static, pointer-transparent CSS radial
  vignette above the canvas (below bars) for depth. Subtle (≤0.18 edge
  alpha). No animation (reduced-motion safe by construction).

## Non-goals

- No new external assets, models, textures, fonts, or dependencies.
- No post-processing composer (bloom/DOF) — perf budget on LM-F100.
- No Kotlin bridge contract changes; no navigation/data changes.
- No new animal species; no physics; reef/ember keep parametric variants
  of the same features (ember: no land animals, as today).
- No behaviour change to growth/TOD data flow (stage/within/presence and
  real-clock defaults identical when the user touches nothing).

## Constraints

- Single-file scene (`index.html`), Three.js version already bundled —
  use only APIs present in that build (check the file header/`three.min.js`
  version before using any API).
- GLSL stays ES 1.0-style like existing shaders (WebGL1-safe).
- Reduced motion: critters/ambient already hide; water/fall/cloud
  animation already freezes because the rAF loop stops — new animated
  bits (tuft sway uniform, sky) must follow the same rule (sway via the
  shared wind time that stops advancing; sky is static per phase).
- World switching: landscape rebuilds per world through the existing
  `landscapeWorld` guard in `rebuild()`; sky/lighting must key off
  `state.world` + phase the same way (worldPreset), with grove as the
  reference look and reef/ember tinted equivalents.
- Perf gate on LM-F100: scene generate log stays ≲120ms; no visible
  frame drops in captures; if 2048 shadows hurt, revert to 1024 (R7).
- Accessibility floor: existing focus-visible outlines and aria labels
  preserved; new chip gets label + ≥44px target; text keeps scrims over
  scenery. (DOM overlay does not follow Android font scale — pre-existing
  limitation, not in scope; note it, don't regress it.)

## Parts already decided (by user / prior commits)

- Both halves, realism first; verified on physical device after each half.
- TOD system, debug panel controls, scenery composition, and living-vine /
  garden entry points are as shipped in `b7bed86a`, `44b33913`, `2d2acb44`.
- Time chip cycles presets then back to Live (real clock) — user-visible
  version of the debug presets, not a new time system.

## Left to the builder

- Exact colours/exposure values per phase × world; mountain jitter
  amplitude and snowline noise; tuft-sway shader chunk details; shadow map
  size verdict from device feel; whether the sun sprite survives R1;
  whether riverbank sand tint (R5 optional) is included; chip glyph choice
  (inline SVG sun/moon preferred over emoji for style consistency);
  auto-hide timings within the stated behaviour; critter placement fix if
  first capture shows them missing/occluded (R8).

## Verification (both halves)

- `node --check` on extracted scene script; `./gradlew :app:assembleDebug`
  (add `:feature:progress:testAndroidHostTest` + lint if Kotlin is touched).
- On LM-F100 (explicit device id from `adb devices -l`; wake/unlock in the
  same chained shell call; pin screen timeout during long chains and
  restore 60000 after): captures of grove at dawn/day/dusk/night (Debug
  presets, then chip cycle), clean no-panel frames, ember day/night spot
  check, UI auto-hide (idle 3s vs touch), chip cycle incl. back-to-Live,
  debug panel regression (stage ±, 3600× play, reset), reduced-motion
  freeze check (animator scale 0 → restore), generate-ms log line, zero
  JS console errors. Store artifacts under
  `build/ui-verification/grove-realism-ui/<run-id>/` and report gates as
  PASS / FAIL / UNVERIFIED / NOT APPLICABLE.
- Independent read-only review of the final diff before committing each
  half (reviewer does not approve its own work).
