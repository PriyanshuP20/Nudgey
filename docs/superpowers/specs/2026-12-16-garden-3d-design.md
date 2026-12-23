# 3D Garden (Progress) — design

Date: 2026-12-16
Status: Spike-verified pattern, awaiting builder check + owner approval of this doc.
Spike evidence: branch `spike/progress-3d-tree` (`1339f045` inline attempt, `43db4738` isolation, `8aa88511` fullscreen garden), worktree `grove3d-spike`, device LM-F100 screenshots `build/ui-verification/everything-grows-wave1/2026-12-15/device-pass/94_spike_standalone2.png`, `104_garden_framed2.png`.
Base branch for production: `feature/notifications-living-grove` (Everything Grows Wave 1 @ `2dcf4dbc`).

## Intent and the why

The Progress living tree (2D Canvas circles, ~1,800 lines of bespoke art) reads as basic next to the living-world ambition. A real 3D tree — grown from the user's actual stage/sessions, swaying in wind, breathing with presence — turns Progress from a chart page into a place you visit. The hero stays the calm Canvas teaser; tapping it opens the immersive garden.

Success: opening the garden feels alive within a second (sway, fireflies/bubbles/embers), the tree visibly reflects *your* stage and within-stage progress, and leaving/re-entering never stutters, leaks, or breaks reduced-motion expectations.

## Spike findings that constrain this design (evidence, not opinion)

1. **WebGL in Android WebView works perfectly standalone on LM-F100** (60fps, 4 calls, 35k tris, fullscreen Activity).
2. **The same WebView does not composite inside the Progress hero hierarchy** (clip + backdrop + glass ancestors): invisible across alpha/opaque/software-layer/factory variants, while DOM overlays in the same WebView render fine. Inline hero 3D is therefore **not** the production pattern on this device class.
3. **Fullscreen garden page works end-to-end**: hero tap → Activity → framed tree with wind sway, presence particles, stage growth, 60fps. This is the production pattern.
4. Camera framing must be computed from viewport aspect (portrait fullscreen vs hero box differ wildly); JS `frameCamera()` by aspect is proven.

## Goals

- Fullscreen 3D garden per world (Forest grove, Ocean reef, Emberlands), entered by tapping the Progress hero.
- Tree generated with Sapling-grade structure (see Generator), driven by real data: `ProgressTreeStage` (5 stages), within-stage fraction, `worldPresence`, theme world, reduced-motion.
- Wind sway + idle camera drift that freeze completely under reduced motion (static render, no rAF loop).
- Graceful degradation: any WebGL/context failure falls back to closing back to the Canvas hero — never a crash, never a black page.
- Zero changes to data model, sync, navigation destinations (one new Activity, exported=false, launched only from the hero entry).

## Non-goals / anti-goals

- No inline-in-hero 3D (proven non-compositing on the target device).
- No orbit-controls/gestures in v1 (camera drift idle sway only; touch orbit is a follow-up candidate).
- No new progression mechanics: stage math stays exactly as shipped (`gardenProgressFor` 20/level, stage cap ROOTED).
- Anti-goal: a spinning-for-its-own-sake demo that ignores battery, TalkBack, or low-end GPUs.

## Generator: Sapling port (runtime, in-page)

Reference: [viridia/sapling](https://github.com/viridia/sapling) (Apache-2.0, Raph Levien) — TypeScript/Three.js procedural low-poly tree generator. We port its core generation math to plain JS in our page (no React/property-editor baggage):

- **Branching:** dichotomous growth (Sapling default): recursive forks with per-level length/angle ranges, arc-length taper contraction (`radius *= taper^(len × contractionRate)`), gravity flex bend per segment, 6-sided tapered segments merged into one `BufferGeometry` (bark).
- **Leaves:** Sapling-style leaf cards — 2×2 quads with a center crease — instanced at branch endpoints with droop angles, textured by a generated 128px canvas leaf texture (leaf outline path + gradient stamps, simplified port of `genLeafShape`/`genLeafTexture`).
- **Seeding:** mulberry32/Prando-equivalent seeded RNG (stable shape per stage+world; seed from stage index so growth is deterministic and rebuilds are consistent).
- **Stage mapping:** continuous growth `g = stageOrdinal + withinStage` (0..~5) interpolates Sapling parameter sets per stage (trunk length 1.2→3.2, radius 0.10→0.22, branch levels 2→5, leaf count/size up). Rebuild throttled during transitions (existing spike easing pattern).
- **Attribution:** Apache-2.0 — ship Sapling's `LICENSE.txt` credit in the asset folder + an entry in the app's legal/licenses attribution list if one exists; note in code comments that generation math is adapted from viridia/sapling.

Fallback considered: pre-generating GLBs offline with Sapling's editor and shipping meshes. Rejected for v1 because runtime generation keeps stage transitions smooth (continuous `g`), assets stay tiny (three.min.js dominates), and per-world recolor/particles are parameter tweaks. Revisit if runtime generation measures >100ms on device.

## Scene composition (per world)

Shared: ground disc, fog-free transparent clear over activity window background, hemisphere+key+rim lighting, wind sway in vertex shader scaled by per-vertex height (flutter ∝ y²) + whole-canopy gust noise uniform; idle camera drift (position sway ±0.2 units, lookAt tree mid) unless reduced motion.

- **Forest/Grove:** brown tapered bark, green leaf cards (hue variation per instance), firefly points (count/alpha by presence), soft green ground.
- **Ocean/Reef:** coral-bark tint (red-orange), leaf cards become kelp/anemone hues (teal-green-pink variation), particles become rising bubbles/plankton (upward drift, wobble), ground sandy-teal. Tree silhouette = coral/https://en.wikipedia.org/wiki/Coral branch forms via same generator with wider angles/shorter trunk.
- **Emberlands:** charred bark (dark brown-black), leaf cards ember orange/red/yellow, particles = rising embers (orange additive, flicker), ground dark ash. Entered via the existing `EmberHero` in the Garden surface (builder-check correction: `GardenVariant.EMBER` already exists; the 3D page is its immersive counterpart). Emberlands gauges/stage math unchanged (`treeStage` caps at ROOTED as shipped).

Stage presets (params per stage index 0..4, interpolated by `within`):
seedling (short trunk, 2 levels, sparse small leaves) → growing (default Sapling-ish) → flourishing (4 levels, full canopy) → blooming (5 levels, flowers: subset of leaf instances tinted pink/white blossom colors + fruit dots) → rooted (5 levels, thickest trunk, widest canopy, densest particles via presence).

## Entry, navigation, lifecycle

- **Bright line from the spike:** the garden page must not live inside the clipped/backdrop-blur Compose hierarchy (proven non-compositing on LM-F100). Entry points open the standalone garden Activity (own window), which is the proven pattern. Decided 2026-12-16 (owner, builder-check round): the 3D garden is entered from **both** the Progress hero and the existing Garden surface — upgrading the shipped Garden (`ProgressOverlay.Garden` → `TideGardenDialog`/`TideGardenScreen` with `GardenHero`) rather than a parallel-only entry. All existing Garden paths (next-stage card, Focus Journey card, `GARDEN` deep link) therefore reach the 3D garden through its hero tap.
- **Progress hero entry (Forest GROVE + Ocean REEF):** visible affordance chip (primary target, ≥48dp, button semantics, "Enter your grove in 3D" label) plus tap on the tree/reef area itself (bonus target, same action, `Role.Button`). FIRE/neutral themes have no `LivingEcosystemHero`, so their Progress screens get **no** 3D entry in v1 (Canvas fallback stands).
- **Garden entry (all living variants incl. EMBER):** `GardenHero` tap → same garden Activity with `world` extra from the variant (GROVE/REEF/EMBER). This is the Emberlands entry (correction to earlier draft: `GardenVariant.EMBER`/`EmberHero` already exist in the Garden surface; the 3D page is their immersive counterpart, not the first Ember surface).
- **Page:** `Grove3DActivity` (feature/progress androidMain) hosting the WebView fullscreen + Compose overlay (top bar: back chevron ≥48dp, world name; bottom-left: stage text twin "Growing · 2 of 20 sessions · 18 to Flourishing" from existing strings; reduced-motion note when active). Overlay is Compose in the same Activity window above the WebView.
- **Compositing gate (builder-check resolution):** Compose-over-WebView in the garden Activity is **not yet device-verified** (spike Activity used a plain FrameLayout; only DOM overlays inside the WebView were proven). Implementation Task 1 is a verification spike: Compose `AndroidView` (fillMaxSize) + overlay text/buttons in the standalone Activity on LM-F100. If the overlay does not composite, fall back to DOM overlays inside the page (HTML top/bottom bars driven by the same bridge) — decision point recorded in the plan before any surface work proceeds.
- **Data bridge:** Activity receives stage/within/presence/world/reducedMotion via Intent extras from the entry (real values); QA can override via `adb am start --ei` extras (documented, harmless in prod).
- **Lifecycle/battery:** rAF loop pauses on `visibilitychange` hidden + WebView.onPause on activity pause; clock frozen under reduced motion (render once per resize/stage-change, no continuous loop); pixelRatio capped at 2; geometries disposed on rebuild; WebView destroyed in onDestroy.
- **Fallback:** WebGL context creation failure or page-load failure → Activity finishes immediately (user lands back on Progress Canvas hero; no error UI beyond returning). Detect via JS bridge `window.Grove3D.ready` callback timeout (2.5s) in Kotlin.

## Assets and code placement

- `feature/progress/src/androidMain/assets/grove3d/index.html` — scene (generator port + shader sway + particles + bridge). Assets in the feature androidMain source set merge into the app APK.
- `feature/progress/src/androidMain/assets/grove3d/three.min.js` — Three.js r128 UMD (MIT) bundled; no network at runtime.
- `sapling-LICENSE.txt` alongside assets (Apache-2.0 attribution for the ported generation math).
- Kotlin: `Grove3DSpike.kt` (common expect, renamed conceptually to garden entry), androidMain actual (entry + activity in `feature/progress/spike` package — rename to `garden` on productionize), iosMain actual (Canvas-only tap no-op... actually iOS entry absent: hero tap does nothing on iOS, matching no-shell status).
- Remove spike debug: FPS overlay div, console logging, WebContentsDebugging.

## Accessibility plan

- Garden page is decorative-plus: all information (stage, sessions, next stage, streak presence) is already available as text on Progress; the 3D page overlays the stage text twin (above) and the Activity is fully traversable by TalkBack via Compose overlay semantics (WebView itself marked not-important-for-accessibility / hidden from traversal so the canvas isn't a focus trap).
- Reduced motion: sway/camera/particles freeze (static frame); entry chip and hero remain usable.
- 200% font: overlay text scales with system font scale (Compose), WebView canvas is decorative.

## Performance budget (acceptance thresholds)

- ≥30fps sustained on LM-F100 at pixelRatio ≤2, ≤1M tris... target ≤60k tris, ≤6 draw calls (instancing/merging as in spike).
- Generation rebuild ≤120ms on device per stage change (measure via console timing in QA build; if exceeded, move to pre-generated meshes).
- Idle page (visible, untouched) must not hold wakelock or run rAF when backgrounded (verified via dumpsys/status bar + battery spot check in QA).

## Open calls (builder defaults; owner may override)

1. Affordance: visible chip on hero (recommended) vs tap-the-tree only — **decided in builder-check round: chip primary + tree tap bonus, on both Progress hero and GardenHero entries.**
2. Bloom stage flower tinting via leaf instance colors (no new geometry) — acceptable v1.
3. Ocean tree semantics: coral-from-tree-generator recolor (v1) vs dedicated coral generator (follow-up).
4. Sound: none in v1 (silent page; system focus sounds unaffected).

## Builder-check resolutions (2026-12-16)

Owner decisions (◆) and author calls from the builder check:

1. ◆ **Entry scope:** upgrade the existing Garden surface too — Progress hero (GROVE+REEF) **and** `GardenHero` (all living variants) tap → 3D garden. All existing Garden paths (next-stage card, Focus Journey, `GARDEN` deep link) reach it through the Garden hero.
2. ◆ **Emberlands entry:** via existing `EmberHero` in the Garden surface. FIRE/neutral Progress screens get no new entry UI in v1 (no `LivingEcosystemHero` there); plain/light/dark themes: no garden entry.
3. ◆ **Ocean REEF hero:** tappable entry included in v1 (chip + scene tap), world extra = REEF.
4. **Compose-overlay compositing gate:** unverified on device (spike proved plain-Activity + DOM overlay only). Implementation starts with a verification task: Compose `AndroidView` + overlay in the standalone Activity on LM-F100; DOM-overlay fallback if it fails. No surface work proceeds until this gate passes.
5. **Correction:** earlier draft claimed Emberlands had no ecosystem surface — false (`GardenVariant.EMBER`/`EmberHero` shipped). Spec text fixed above; no scope change beyond entry wiring.

## Verification plan (for the implementation plan)

- Host tests: existing progress suite green; bridge param mapping pure-logic test if extracted (stage/within → generator params).
- Device matrix on LM-F100: Forest × stages (via QA extras 0..4 screenshots + fps), Ocean, Emberlands, reduced-motion freeze screenshot pair (two frames 2s apart identical), background/resume (no freeze/black on return), WebGL-failure path (disable via QA flag → falls back to Progress, no crash), battery spot check (10 min garden open, drain % vs baseline).
- Regression: hero Canvas tree path unchanged when flag/entry disabled; Wave-1 suites green.

## Evidence

Spike branch `spike/progress-3d-tree` commits `1339f045`, `43db4738`, `8aa88511`; device screenshots `94_spike_standalone2.png` (fullscreen proven), `104_garden_framed2.png` (hero tap → garden, 60fps). Sapling: github.com/viridia/sapling (MeshGenerator.ts growBranch/dichotomous, genLeafShape/genLeafTexture, GLTF export).
