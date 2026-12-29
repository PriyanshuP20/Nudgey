# Nudgey Master Roadmap — Plan Everything, Build One By One

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:writing-plans at the start of each phase (spec → plan → native execution with verification-before-completion). Steps use checkbox (`- [ ]`) syntax.

**Goal:** Sequence all agreed improvements after the grove branch lands: finish Everything Grows, add live co-focus, harden App Gate, ship quick retention wins, then seasonal/impact differentiators — one verified phase at a time, on the physical LM-F100.

**Architecture:** Mainline is `feature/notifications-mindful-center`. The grove stack (Living Vine notifications, Everything Grows Wave 1, 3D Garden/Reef/Ride, phenology) fast-forwarded onto it 2026-12-20 (80 commits, `a367c909..b2cc7e2f`). Each phase below lands as its own spec+plan+commits on this branch, device-verified, before the next starts. `docs/APP_IMPROVEMENTS_100.md` remains the UI-polish backlog executed interleaved (its waves are referenced, not duplicated).

**Tech Stack:** Kotlin Multiplatform + Jetpack Compose, SQLDelight local-first, Firebase auth/FCM, existing backend (`backend/`), Three.js WebView garden (`feature/progress/.../assets/grove3d/`), Gradle host tests + lint, LM-F100 device verification.

**Spec:** `docs/superpowers/specs/2026-12-14-everything-grows-design.md` (Wave 2 signatures), `docs/superpowers/specs/2026-12-16-garden-3d-design.md`, `docs/superpowers/specs/2026-12-17-grove-realism-ux-design.md`, `docs/superpowers/specs/2026-12-18-grove-deeper-realism-design.md`, `docs/APP_IMPROVEMENTS_100.md`, `docs/STATUS.md`

## Global Constraints

- One phase at a time, each ending green (host tests + lint + assemble + device smoke) before the next begins; no big-bang rewrites.
- Preserve calm positioning: no default hard blocking, no shame mechanics; strictness is always opt-in.
- Compatibility: keep bridge contracts, deep-link allowlist, and feature-flag defaults safe; new capabilities flag-gated where user-facing risk exists.
- Reduced motion, RTL (EN/HI/ES), and accessibility are acceptance criteria per phase (see `docs/RTL.md`, 200%-font pass UI-11 in the 100-doc).
- Device hygiene: explicit device id from `adb devices -l`; pin/restore screen timeout; restore any temporarily flipped verification setting (theme, Reduce motion) exactly as found.
- Push/merge to shared branches only with explicit user approval (local commits are the default delivery unit).

## Review Focus

- Merge regressions in notifications (Living Vine vs mindful-center fixes were stacked, but navigation/DI wiring must be smoke-tested on device, not just compiled).
- Presence/co-focus privacy: shared-session presence must be opt-in, minimise retained data, and never expose focus content to other users.
- App Gate strengthening must not break the calm loop: schedules/budgets are user-configured, always escapable by the device owner outside strict opt-in.
- Seasonal/phenology changes must not alter growth math shared with non-3D surfaces (Focus Tree stages stay authoritative).
- Any new backend surface (rooms, planting ledger) needs auth, rate limits, and offline behaviour decided before build.

---

### Phase 0: Land the grove branch (DONE 2026-12-20, verification in flight)

**Files:** whole-branch fast-forward `a367c909..b2cc7e2f`; this plan doc.

- [x] Verify no secrets/sensitive files in the 80-commit diff.
- [x] Fast-forward `feature/notifications-mindful-center` to `feature/notifications-living-grove` (local only, unpushed).
- [x] Full gate on merged tree: `:feature:progress:testAndroidHostTest`, `:feature:notifications:testAndroidHostTest`, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug` — BUILD SUCCESSFUL (build `1002098`, 2026-12-20).
- [x] Device smoke (LM-F100, build `1002098`): Home renders grove-native, Notifications shows Living Vine spine, Progress → 3D Tide Garden (Ocean reef) opens — captures in `build/ui-verification/master-roadmap-phase0/500–502`. Timer start/complete recording not re-exercised this round (covered by Phase 1 acceptance captures).
- [ ] Push only on explicit approval.

### Phase 1: Everything Grows Wave 2 — Activities, Missions, Onboarding signatures

**Spec first:** extend `2026-12-14-everything-grows-design.md` Wave-2 section into a buildable spec (screen-by-screen signatures, state grammar reuse from Wave 1, text twins).

- [x] Spec written: `docs/superpowers/specs/2026-12-20-everything-grows-wave2-design.md` (builder-check from 3 parallel scouts).
- [x] Activities slice 1 (build `1002100`): presence-scaled "conditions" ambient behind the energy dial + trail sapling watermarks (dormant→sprouting→crest), living worlds only. Independent review fixes applied (guard, no title squeeze). Device-verified Ocean (`512–516`).
- [x] Activities slice 2 (build `1002101`): completion trail-crest sapling inside the ring + dormant-seed empty/not-found states. Device-verified Ocean (`517` empty, `524` completion after full 5-min session).
- [ ] Activities item 3 (featured-card presence halo) deferred: full-bleed photo card — halo would overlay the photo; revisit with a design pass. Forest-theme captures + RM-off ambient motion still UNVERIFIED for Activities.
- [x] Missions Pilgrimage slice 1 (build `1002102`): pure `MissionStoneState` (LIT/NEXT/DORMANT) mapping extracted from existing completion state (identical rendering, locked by host tests) + presence-scaled ambient field behind `MissionsHeroScene`, living worlds only. XP ladder/level copy untouched. Device-verified Ocean (`600–601`). Gate-card/horizon-quest art deferred to a later slice (no new composables in slice 1).
- [x] Onboarding slice 1 (build `1002104`): living-postcard ambient layer, goal-badge first-seed ring, first-session ring preview (all living-worlds-only, draw-only), Account Transplant glyph + hint copy (EN/HI/ES, gated to living worlds + create mode after review). Persisted flags, pager state, goal math untouched. **Device-verified Forest** (backup→clear→capture→restore cycle, `700–703`, `710`): postcard ambient, selected-goal ring, first-session ring (15-min goal math intact), Transplant glyph+hint. App data restored **hash-identical** (22 focus + 1 activity sessions verified via pulled DB); note `pm clear` wipes the AndroidKeyStore key so Firebase sign-in must be redone, and guest sign-in clears the local user DB (observed) — sign in with Google, not Guest. Still UNVERIFIED: Ocean postcard captures, RM-off spot-checks, instrumented onboarding suites.
- [x] Full gate (2026-12-21, build `1002105`): all-module host tests (`testDebugUnitTest` + `testAndroidHostTest`) + `:app:lintDebug` + `:app:assembleDebug` green; instrumented on LM-F100: OceanOnboardingTest 9/9, CriticalFlowTest 7/7, MissionsQuestTrailTest 10/10, ActivityLandingTest 5/5, ActivityFlowTest 4/4, TalkBackSemanticsTest 1/1 (36/36). First instrumented run failed 27/27 on entry timeouts = signed-out device state (environmental, proven by guest-session re-run); user DB restored hash-identical after the runs.
- [ ] Exit criteria remaining: 200%-font spot-checks, Ocean-theme onboarding captures, RM-off spot-checks (TalkBack-semantics instrumented coverage ✓).

### Phase 2: Co-focus groves (live shared sessions)

**Spec first:** rooms model (invite code/link), presence transport (existing backend/Firestore presence from Wave 1 — verify before designing new infra), privacy (presence-only, no content sharing), offline behaviour, abuse limits.

- [ ] MVP: create/join shared timer room; participants see each other's presence + joint session progress; each user's own garden grows locally.
- [ ] Phase 2b (later): friend trees visible inside the 3D garden (remote stage snapshots only — no live avatars in WebGL).
- [ ] Exit criteria: two-device session completes end-to-end (LM-F100 + second device/emulator-free second handset or debug pair), abandonment/timeout paths safe.

### Phase 3: App Gate hardening

**Spec first:** from STATUS partial table (lifecycle/permission/overlay risks) + FEAT-32 experiment notes.

- [ ] Per-app schedules + one unified daily distraction budget across apps.
- [ ] Break windows (e.g. 5 min every 2h) inside blocks.
- [ ] Opt-in strict mode (harder to bypass; explicit interstitial, never default).
- [ ] Exit criteria: gate survives reboot/process death, battery check on LM-F100, accessibility-service-free design retained unless spec proves otherwise.

### Phase 4: Quick retention wins bundle

- [ ] Today screen: make goal editable (STATUS blocker), flip `Feature.TODAY` on in live config after device pass.
- [ ] Streak freeze: 1 grace day/month, earnable via missions, transparent UI copy (no shame).
- [ ] Notification digest scheduling polish (FEAT-34) if not already landed by Phase 0.
- [ ] Each item independently flag-gated and revertible.

### Phase 5: Seasonal 3D tree

- [ ] Phenology extension: month-driven leaf tint (spring bright, autumn amber, winter sparse/bare), blossom/fruit windows shift by season; grove + reef (coral spawning season tint) equivalents.
- [ ] Exit criteria: January/July captures differ visibly; growth math untouched.

### Phase 6: Shareable progress cards (FEAT-22 execution)

- [ ] Render weekly card (tree stage, streak, focus time) to bitmap, Android share sheet; privacy-safe defaults (no exact times unless user opts in).

### Phase 7: Real-tree planting tie-in (partner-gated)

**Spec first:** partner/cost model decision required from user before build (per-session coin → funded sapling, public ledger page). No partner, no build — spec + impact-page mock only until then.

### Standing workstream: APP_IMPROVEMENTS_100 execution

Interleave its waves between phases (motion tokens UI-01 first — Wave 2 signatures depend on it; skeleton/offline/error systems UI-04/UI-06; contrast UI-15; perf UI-43). This roadmap does not duplicate those tasks; phase specs reference them.

### Explicitly deferred / not recommended

- iOS parity (shell stubs remain; Android depth first).
- AI chat coaching (privacy/cost; FEAT-33 heuristic smart-timing first).
- Default hard blocking (contradicts calm positioning; strict mode opt-in only, Phase 3).
