# Grove Realism + Immersive UI Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the 3D grove render like a real place (sky dome, tone mapping, TOD hemisphere shifts, richer water/terrain/mountains/vegetation) and give it immersive auto-hiding UI with a time-of-day chip for everyone.

**Architecture:** Single-file change in the existing Three.js scene (`index.html`): Phase 1 extends the current TOD/lighting/water/scenery builders in place; Phase 2 reworks the existing DOM overlay (bars, hint, stage card, reset, debug panel) in the same file. No Kotlin, bridge, or asset changes.

**Tech Stack:** Three.js (bundled version in `three.min.js` — verify before using any API), ES 1.0 GLSL shaders, vanilla JS/CSS DOM overlay, Gradle assemble + on-device capture verification on LM-F100.

**Spec:** `docs/superpowers/specs/2026-12-17-grove-realism-ux-design.md`

## Global Constraints

- Single file: `feature/progress/src/androidMain/assets/grove3d/index.html` only (docs aside). No new assets, dependencies, or Kotlin changes.
- GLSL ES 1.0 style matching existing shaders; only APIs present in the bundled Three.js build.
- Reduced motion: new animation must freeze with the stopped loop (shared wind time / uTime patterns); critters already hide via `landscapeCritters.visible`.
- Landscape rebuild guard (`landscapeWorld` in `rebuild()`) and world-switch disposal unchanged.
- Bridge contract unchanged (`setGrowth/setWorld/setReducedMotion/setTimeOfDayOverride/setDebugEnabled/setOverlay` signatures identical; `setTimeOfDayOverride(null)` already clears to live clock).
- Perf gate on LM-F100: generate log ≲120ms, no visible jank in capture sequences; shadow-map 2048 only if it stays smooth, else 1024.
- Device hygiene: explicit device id from `adb devices -l`; pin `screen_off_timeout` during long chains and restore `60000`; restore `animator_duration_scale=1` after RM checks; restore user's Ocean theme after Forest verification captures.
- Verification artifacts under `build/ui-verification/grove-realism-ui/<run-id>/`; report gates PASS/FAIL/UNVERIFIED/NOT APPLICABLE.

## Review Focus

- Secure lockscreen blocks capture/unlock (seen 2026-12-17 ~01:30): user expects verification to proceed after they unlock; never force-bypass. Test: settled-garden captures succeed after unlock; if capture fails with screencap exit 1, stop and report UNVERIFIED instead of looping.
- Fresh-garden taps dropped in first seconds: user expects Debug/Noon/chip taps to work. Test: settle ≥12s (30s before first tap) in every capture chain; pilot capture must show the panel before tapping presets.
- Sky dome clipped at max zoom-out (far plane): user expects sky fills frame at all zooms. Test: default framing + reset-view framing captures show gradient to frame edges, no CSS seam; far plane raised to 220 with dome radius 85.
- Reduced-motion freeze: with animator scale 0, user expects static scene, hidden critters, no auto-hide transitions. Test: capture under RM and compare to motion capture; restore scale 1 after.
- Time chip vs Live: after cycling back to Live, user expects real clock lighting. Test: chip cycle captures at each stop incl. Live (matches device clock time of day).

---

### Task 1: Realism core — sky dome, tone mapping, TOD hemisphere/exposure

**Files:**
- Modify: `feature/progress/src/androidMain/assets/grove3d/index.html` (renderer setup, `TOD_KEYS`, `applyTimeOfDay()`, `rebuild()` hemi lines, sun sprite, stars untouched)

**Interfaces:**
- Consumes: existing `sunState {dir, color, intensity}`, `TOD_KEYS`, `applyTimeOfDayFn`, `worldPreset(state.world)`, camera far currently 100.
- Produces: `skyDome` mesh + `skyUniforms {uZenith, uHorizon, uSunDir, uSunColor, uSunI, uNight}`; `applyHemisphere()` (single helper used by `applyTimeOfDay()` and `rebuild()`); TOD keyframes extended with `hemiSky`, `hemiGnd`, `exposure` per key; `renderer.toneMapping = ACESFilmicToneMapping`; camera far = 220; `sunSprite.visible = false` when dome active.

- [ ] **Step 1: Failing check** — `grep -c "skyDome\|ACESFilmicToneMapping\|applyHemisphere" index.html` returns 0.
- [ ] **Step 2: Renderer changes** — set tone mapping + exposure control; raise camera far to 220; shadow map size 2048 (revert rule in Task 5 if jank).
- [ ] **Step 3: Sky dome** — add world-fixed BackSide sphere r=85, ShaderMaterial (fog:false, depthWrite:false): zenith→horizon mix by normalized y; sun disc+halo from `uSunDir` (smoothstep disc, halo pow(dot,8)*0.35); moon disc+halo when `uNight` (phase-driven uniform 0/1 lerped); colours from TOD uniforms. Hide sun sprite.
- [ ] **Step 4: TOD keys + applyHemisphere** — add per-key `hemiSky/hemiGnd/exposure` (grove reference values; other worlds modulate preset colours by the same keyframe factors — document choice in code comment); `applyHemisphere()` lerps preset×TOD and sets hemi colour/ground/intensity + `renderer.toneMappingExposure`; call it from `applyTimeOfDay()` and replace direct hemi writes in `rebuild()` with it. Stars opacity logic unchanged.
- [ ] **Step 5: Verify** — `node --check` extracted script; `./gradlew :app:assembleDebug -Pnudgey.versionCode=<next>`; install; settled capture chain (settle ≥12s, pilot panel capture) at Dawn/Noon/Dusk/Night in grove (switch theme Forest→restore Ocean after): dome fills frame, no CSS seam, sun/moon disc present, night darker/bluer, dawn/dusk warm. Check generate log (≲120ms) and zero JS errors.
- [ ] **Step 6: Commit** — `feat(garden): realistic sky dome, tone mapping and TOD hemisphere light` (index.html only).

### Task 2: Water, terrain, mountains, vegetation richness

**Files:**
- Modify: `feature/progress/src/androidMain/assets/grove3d/index.html` (`waterMaterial`, `fallMaterial`, pond shader if cheap to align, `shapeTerrain`, tufts instancing in `buildScenery`, mountain builder in `buildLandscape`, deer materials)

**Interfaces:**
- Consumes: Task 1 `skyUniforms` gradient colours (same TOD uniforms duplicated as GLSL snippet), `sunState`, existing `terrainHeight`, river curve samples, wind uniforms (`windTime`, `windSwayUniforms`).
- Produces: shared GLSL sky-gradient snippet (string constant used by dome + water); foam terms in river/fall shaders; tuft wind sway via `onBeforeCompile` on the tuft Lambert material (instance-phase from instance matrix translation hash); slope-tinted terrain vertex colours; ridge-jittered mountains with vertex-colour snowline (fall sector excluded); two-tone deer coat materials. Critter placements from current commit unchanged unless Task 5 capture shows occlusion — then fix concretely and re-capture.

- [ ] **Step 1: Failing check** — `grep -c "foamBand\|tuftSway\|snowline" index.html` returns 0 (names may vary; adapt grep to planned identifiers and record them in the commit message body).
- [ ] **Step 2: Water** — add shared gradient snippet; river: foam band at edges (`edge` noise breakup), keep warped normals + `uSunI/uDim` behaviour (ember un-dimmed); falls: stronger streak/lace + base foam gradient via vUv.x; pond: align sky colours to snippet if one-line uniform change, else leave pond as-is.
- [ ] **Step 3: Terrain + tufts** — slope tint in `shapeTerrain` vertex colours (steep→rock grey-brown, gentle→keep green variation); tuft material sway chunk using shared `windTime` × gust uniform already maintained for trees (reuse `windSwayUniforms` entry with small base), phase from `instanceMatrix` translation.
- [ ] **Step 4: Mountains + deer** — seeded vertex jitter on cones (exclude hero fall sector angle range around the falls azimuth), vertex colours: snow above noise-eased height line (grove only), subtle strata bands; deer: darker legs/ear-inner material, coat stays two-tone.
- [ ] **Step 5: Verify** — `node --check`; assemble (next versionCode); install; grove day+night captures (settled chain), ember day spot-check (lava fall/river unchanged in character); confirm no dash-grid regression at night, falls hug slope, generate ≲120ms, zero JS errors. Critter visibility check in these captures: if stag/doe still not discernible at natural scale in default framing, record placements tried and fix once (foreground placements), re-capture.
- [ ] **Step 6: Commit** — `feat(garden): richer water, terrain, mountains and vegetation`.

### Task 3: Immersive chrome — vignette, auto-hide bars, hint, reset label, stage card

**Files:**
- Modify: `feature/progress/src/androidMain/assets/grove3d/index.html` (overlay CSS `:59-160` area, overlay HTML, hint/reset JS ~`:183-210` and pointer handlers)

**Interfaces:**
- Consumes: existing `#garden-top-bar`, `#garden-bottom-bar`, `#garden-hint`, `#garden-reset`, `setOverlay` payload incl. `resetLabel`, existing pointer/orbit handlers, `document.body[data-rm]`.
- Produces: `#garden-vignette` div (pointer-events:none, z-index below bars); `.garden-chrome-dim` class toggled on bars by idle timer (~2.5s, refreshed on any `pointerdown` at document level); hint dismissal state (first orbit/pinch or 6s timer → fade class, session-only var); reset button content = `↺` + visible label span filled from `resetLabel` (fallback "Reset view"); slimmer stage-card CSS (padding, progress track height/contrast, tabular-nums already on detail if present).

- [ ] **Step 1: Failing check** — `grep -c "garden-vignette\|chrome-dim\|garden-reset-label" index.html` returns 0.
- [ ] **Step 2: Vignette + auto-hide** — add div + CSS (radial gradient, edge alpha ≤0.18); idle timer JS: reset on document `pointerdown` (and wheel/touchstart via pointer events already used), dim class at 2.5s; CSS transitions only when `body:not([data-rm="true"])`.
- [ ] **Step 3: Hint rework** — replace dim-on-drag: track orbit/pinch start in existing pointer handlers → dismiss (fade class + session flag); 6s timer from first show; `body[data-rm="true"]` has no transition.
- [ ] **Step 4: Reset label + stage card CSS** — render label span in `#garden-reset` from `resetLabel`; slim card padding/track; keep all ids and Kotlin payload handling intact.
- [ ] **Step 5: Verify** — `node --check`; assemble; install; settled captures: idle 4s (bars dimmed, vignette visible), after touch (bars full), hint present on fresh garden then gone after orbit drag (`input swipe` on canvas) and after 6s idle; reset button shows text; stage card readable over bright noon scenery.
- [ ] **Step 6: Commit** — `feat(garden): immersive auto-hiding chrome, labelled reset, slim stage card`.

### Task 4: Time-of-day chip for everyone + debug panel restyle

**Files:**
- Modify: `feature/progress/src/androidMain/assets/grove3d/index.html` (header HTML, chip CSS/JS, `applyTimeOfDay()` label sync, debug panel CSS, shared hour-apply helpers)

**Interfaces:**
- Consumes: `applyDebugHour(h)` / `qaHourOverride` / null-clear path from debug panel work; `setDebugEnabled` gating (chip always visible when bridge present, Debug button debug-only as today).
- Produces: `#garden-time-chip` button (inline SVG sun/moon glyph + `#garden-time-label` text like "Noon · 12:00"); `applyHour(hOrNull)` shared by chip cycle `[6.5, 12, 18.5, 23, null→Live]`, panel presets/slider/play; `syncTimeChip()` called from `applyTimeOfDay()` (throttled by minute change) and from slider/play ticks; chip cycles with wrap and highlights nothing when Live (glyph shows real phase). Panel: restyled glass/sections, ≥44px close target, same ids/handlers.

- [ ] **Step 1: Failing check** — `grep -c "garden-time-chip\|applyHour" index.html` returns 0.
- [ ] **Step 2: Refactor hour application** — extract `applyHour(hOrNull)` used by panel slider/presets/play/reset and bridge `setTimeOfDayOverride`; behaviour identical (null = live clock, presets pause playback as today).
- [ ] **Step 3: Chip UI** — header markup + glass CSS matching bars (44px min height); JS cycle handler; label sync in `applyTimeOfDay` (preset name for 6.5/12/18.5/23 when override matches within tolerance else phase name Dawn/Day/Dusk/Night + HH:MM from effective hour); aria-label updates with phase.
- [ ] **Step 4: Panel restyle** — CSS only (glass, spacing, section rows, focus outlines preserved); verify no id/handler changes break controls.
- [ ] **Step 5: Verify** — `node --check`; assemble; install; settled captures: chip visible in release-style entry (debug build still shows Debug beside it), tap chip through Dawn→Noon→Dusk→Night→Live screens (label + lighting follow), panel regression (stage +×2, 3600× play advances clock/chip, reset restores live), RM check (animator 0: chip still works instantly, no transitions; restore 1).
- [ ] **Step 6: Commit** — `feat(garden): time-of-day chip for everyone and restyled debug panel`.

### Task 5: Independent review, full gate, final captures

**Files:** review all changes from Tasks 1–4 (`git log`/`git diff` vs `2d2acb44`).

- [ ] **Step 1: Independent review** — fresh read-only reviewer subagent on the whole diff (correctness, perf allocations, RM behaviour, bridge contract, accessibility); fix verified findings only.
- [ ] **Step 2: Full gate** — `node --check`; `./gradlew :feature:progress:testAndroidHostTest :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (Kotlin untouched expected; run anyway once); record exact results.
- [ ] **Step 3: Final device verification** — grove dawn/day/dusk/night + ember spot-check + RM freeze + chip cycle, artifacts in `build/ui-verification/grove-realism-ui/final/`; restore device theme (Ocean), screen timeout 60000, animator scale 1.
- [ ] **Step 4: Report** — gates PASS/FAIL/UNVERIFIED with artifact paths; known limitations (font-scale in WebView DOM, fps not instrumented if applicable); commit any review fixes as `fix(garden): review fixes for realism/UI pass`.
