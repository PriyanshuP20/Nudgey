# Everything Grows Wave 2 — Activities, Missions, Onboarding signatures

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:writing-plans before implementation. This spec is principle-level for all three surfaces and buildable detail for Activities (first build). Missions and Onboarding each get a short builder-check addendum before their build step.

**Goal:** Extend the Wave 1 grove grammar (presence made visible, dormant-seed empty states, text twins for every growth beat) to the three remaining surfaces — Activities ("Foraging"), Missions ("Pilgrimage"), Onboarding ("living postcards" + Account Transplant) — with **zero behaviour, data, or navigation changes**.

**Architecture:** Read-only seams only. Surfaces consume `LocalNudgeyWorldState.current.presence` (already provided at app root) inside visual composables to modulate ambient alpha/density, exactly as `ProgressEcosystemArt` does. No ViewModel fields, no new stores, no route changes. The two growth ladders stay separate: Missions XP ladder (`MissionLevelStage`, thresholds `[0,100,250,500,900,1400,2000]`) and Progress session ladder (`ecosystemStageOrdinal`, 20 sessions/level) are never merged.

**Tech Stack:** Kotlin Multiplatform + Compose (commonMain), existing designsystem tokens (`NudgeyAmbientField`, `StateViews`/`StateMotif`, `NudgeyCelebrationBloom`, `NudgeySharedKeys`), existing theme asset slots. Host tests + LM-F100 device captures per surface.

## Global constraints

- Visual-only: tags, semantics, selection, filters, completion exactly-once behaviour, and copy meaning are preserved; existing instrumented tests (`ActivityLandingTest`, `ActivityFlowTest`, `MissionsQuestTrailTest`, `OceanOnboardingTest`) must stay green unmodified unless a tag genuinely moves (then justify in the commit).
- Theme gating mirrors Wave 1: FOREST → grove signatures, OCEAN/OCEAN_LIGHT → reef signatures, FIRE and plain themes keep current rendering (Emberlands discovery branch untouched). `ecosystemVariantFor` lives in progress; a shared variant in designsystem is allowed only if needed by two+ surfaces — otherwise use `nudgeyTheme().id` checks in-module.
- Reduced motion: every new ambient/animation element has a static settled twin; ambient clocks are read only inside draw scopes (Wave 1 rule).
- Accessibility: every growth beat keeps/extends an existing polite live region or `stateDescription` text twin; nothing is conveyed by art alone; 48dp targets preserved.
- No new dependencies, no new flags (signatures are theme-driven, not experiments). If a surface needs a kill-switch, it is the theme itself.

## Shared grammar reused (Wave 1, verified present)

- `worldPresence(sessionsToday, streakDays, stageOrdinal)` 0..1 via `LocalNudgeyWorldState` / `WorldStateProducer.gatedWorldState` (guest-gated to empty world).
- `NudgeyAmbientField` → `ForestAmbientFireflies` / `OceanAmbientBubbles` / `FireAmbientEmbers`, RM-static.
- `StateViews`: `StateMotif { MIST, SEED, FROST, GATE }` for loading/empty/error/permission.
- `NudgeyCelebrationBloom` / `NudgeyCelebrationState` exactly-once events.
- `SeedState`/`seedSlots` precedent (Home), `StoneDaySummary` precedent (Progress) — patterns, not imports, where module boundaries forbid.

## Surface 1 — Activities Foraging (build first)

Signature (from `2026-12-14-everything-grows-design.md`): energy selection reads as today's conditions over the clearing; Move/Create/Unwind/Learn are winding paths; featured activity is a landmark clearing; completion plants a trail crest.

Buildable changes (all in `feature/activities`, visual-only composables):

1. **Conditions over the clearing** — `ActivityMoodDial` gains a grove/reef backdrop layer keyed on `worldPresence`: dormant (low presence) = muted mist over the dial; present = fireflies/bubbles density scales with presence. Selection semantics, tags (`activity_energy_*`), and `filterActivities` unchanged.
2. **Winding paths with seed state** — category trail cards (`ActivityTrailCard`) render dormant-seed vs sprouted affordance from existing tried data (`trailProgressFor`, `localTried`): untried categories show `ThemeAssetSlot.ACTIVITY_SAPLING_DIM`, partially/fully tried show bright/glow. Tags (`activity_trail_<category>`) and navigation unchanged.
3. **Landmark clearing** — `FeaturedActivityCard` gets a presence-scaled ambient halo (no layout change); tried state already communicated via existing copy/semantics.
4. **Trail crest on completion** — `ActivityCompletionScreen` adds a static grove crest glyph beside the existing `NudgeyCelebrationBloom` (id `activity-completed-$sessionId`) and `completionGrowthLine`; exactly-once behaviour and `activity_completion` tag unchanged.
5. **State grammar** — `ActivityEmptyState` (zero results/not found) and completion load-failure restyle through shared `StateMotif.SEED`/`FROST` glyphs; actions/snackbars identical.

Explicitly out: drag-to-path tray (not selected in Wave 1 resolutions), weather/discovery reveals that add creatures to Progress (needs its own spec — data change), any ViewModel/state changes.

Exit: `ActivityLandingTest` + `ActivityFlowTest` green; host tests for any new pure presence→visual mapping; device captures Forest + Ocean, RM on/off.

## Surface 2 — Missions Pilgrimage (builder-check before build)

Signature: firefly-lit path, rest stops (breaks), daily stepping-stones, gate card, horizon quest; session lights the next stone.

Integration points (verified): `MissionsHeroScene` (procedural grove/reef/ember art, `artScale` by XP `levelStage`), `MissionQuestComponents.ExpeditionDotPath` (stone path seam), `MissionsLanding` text twins (polite live regions exist). Builder-check must confirm: (a) stone lighting keyed on existing completion state only — no new claim logic; (b) XP ladder untouched; (c) `MissionLevelStage` copy (`missionLevelStageLabel`) unchanged. Non-goals: hold-to-claim seal, custom missions/goals (FEAT-44, separate).

## Surface 3 — Onboarding homeland/seed/ring-preview + Account Transplant (builder-check before build)

Signature: living postcards per homeland theme, first seed planted at goal selection, breathing ring preview, gentle-wake permission framing, named world + first-session plan.

Integration points (verified): `ValuePropositionArt.valuePropositionArt(themeId)` (postcard seam), `ValuePropositionScreen` goal steps (tags `onboarding_goal_*`), `FirstSessionScreen`, `LoginScreen.GuestUpgradeScreen`/`GuestProgressChoiceDialog` (Transplant framing: guest grove → rooted account, copy + glyph only). Builder-check must confirm: (a) persisted flags (`hasSeen`, `showValueProps`, `showFirstSession`, page/goal) untouched; (b) Ocean/Fire/Forest scrim behaviour preserved; (c) goal → `firstSessionMinutes` math untouched. Non-goals: new onboarding steps, permission-timing changes.

## Review focus

- Any change that alters semantics/tags must be justified per-test; prefer additive art over replaced content.
- Presence must never leak across the guest gate (`gatedWorldState`) — surfaces read the provided local only.
- Fire/plain themes byte-identical rendering path (guard every new layer behind `isForest`/`isOcean`).
- Ambient layers must respect RM and low-RAM: static twins, no per-frame allocation (Wave 1 draw-scope clock rule).

## Verification per surface

Host tests for pure mappings; affected module host tests; `:app:lintDebug` + `:app:assembleDebug`; LM-F100 captures (Forest + Ocean; RM on/off spot-check); instrumented suites named above. One surface lands per commit batch; branch stays local/unpushed pending explicit push approval.
