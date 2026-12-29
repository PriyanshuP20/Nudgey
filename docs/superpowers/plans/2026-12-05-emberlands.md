# Emberlands Implementation Plan

> **For agentic workers:** Use subagent-driven development or execute inline. Track
> steps with `- [ ]`.

**Goal:** Replace the generic Fire treatment with a living Emberlands world —
five fire spirits, a five-stage phoenix, layered volcanic environments, crystal
life and screen-wide integration — without changing data or existing themes.

**Architecture:** Extend the existing Fire bundle. New original procedural vector
primitives live in `core/designsystem/.../component/emberlands/`; each screen
composes the relevant scene/creature through existing theme branches. No new
theme engine, dependency, backend or reward rule.

**Spec:** `docs/superpowers/specs/2026-12-05-emberlands-design.md`

## Global Constraints

- `ThemeId.FIRE` / `ThemeChoice.FIRE` and persistence stay unchanged.
- Existing themes and their tests remain green.
- Phoenix stages map to existing `ProgressTreeStage` indexes; no new XP/thresholds.
- One infinite phase per scene/character; draw-pass/layer reads only; reduced
  motion and low-RAM freeze.
- No external art, stock assets or new dependencies; original vector art only.
- Preserve all existing tags, semantics, navigation, filters and reward logic.
- LM-F100 only for device verification; no tablet/emulator.
- Do not push/merge without approval.

## Tasks

- [x] **World primitives:** `EmberlandsStyle`, `Emberlings`, five `EmberSpirit`
  variants, `Phoenix` five stages, `EmberlandsScene`, `EmberlandsFauna`,
  `EmberlandsSigil`; compiled and committed.
- [x] **Copy:** phoenix stage names in en/es/hi.
- [ ] **Home/Focus:** scene + companion; Focus sanctuary + phoenix reward.
- [ ] **Progress/Missions:** phoenix growth hero; quest-world hero.
- [ ] **Activities/App Limits:** discovery world, Sol recommendation, gate.
- [ ] **Settings/Splash/Login/picker:** subdued scene, sigil logo/motif/preview.
- [ ] **Tests/QA:** full native gate, LM-F100 connected suite, screenshots,
  reduced-motion/2× where possible.
- [ ] **Docs/report:** update THEMING/STATUS and deliver the final report.

## Review Focus

1. **World, not palette:** creatures/environment are visible and distinct on
   every hero surface; no generic flame-as-identity.
2. **Real progression:** phoenix stages only use existing `treeStage` data;
   mission/garden/reward logic untouched.
3. **Existing themes:** Forest/Ocean/neutral paths and tests unchanged.
4. **Motion budget:** no extra per-screen loops, no per-frame recomposition,
   reduced-motion/low-RAM freeze, Settings/Focus restraint.
5. **Functionality:** focus timer, activities filters, app-limit controls,
   navigation, onboarding and theme switching all still work.
