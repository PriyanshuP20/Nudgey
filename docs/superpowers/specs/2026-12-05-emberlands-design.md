# Emberlands — the Fire world redesign

**Date:** 2026-12-05
**Status:** implemented on `feature/fire_theme`
**Scope:** replace the generic Fire treatment with a living volcanic fantasy world across
the app, preserving all existing themes, data and interactions.

## Intent

Ocean is a living underwater ecosystem. Fire must be a comparable world, not an
orange color scheme: **Emberlands**, a cozy magical volcanic kingdom of fire
spirits, a phoenix growth companion, crystal life, lava rivers and ancient
temples.

The previous Fire pass proved the theme plumbing but stopped at color, ember
particles and generic flame art. This redesign replaces that identity layer.

## Visual direction

- Obsidian and volcanic charcoal surfaces, molten orange and golden magical
  light, deep burgundy shadow, crystal amber.
- Rare violet, turquoise and mint accents for crystals, moths, mushrooms and
  mystic spirits — not everything is orange.
- Premium stylized fantasy, warm and mysterious, playful but not childish;
  no destructive wildfire, skulls or aggressive dragons.
- Creatures have silhouettes, faces, eyes and personalities; the environment
  has depth, material and restrained motion.

## World cast

### Fire spirits (procedural vector characters)

| Spirit | Personality | Visual identity |
|---|---|---|
| Emberling | curious | small round flame body, one curl, oversized eyes |
| Sol | cheerful | golden body, star crest, smiling crescent eyes |
| Cinder | shy | compact dark-ember body, droopy eyes, ash cheeks |
| Flare | energetic | elongated swept flame, flared crest, wide eyes |
| Pyra | mystic | tall elegant flame, violet/aqua crescent halo, crystal heart |

Each supports idle float, look-around, blink, tap bounce/sparkles and a
celebration ring. Variants are deterministic from palette + art materials.

### Phoenix

Five stages tied 1:1 to the existing `ProgressTreeStage` index (no new XP,
level or thresholds): Egg, Hatchling, Young, Growing, Evolved. The phoenix is
the Progress growth hero and the focus-completion reward. Wings, tail and halo
animate on one shared phase.

### Supporting fauna

Lava slug, magma beetle, crystal moth and volcanic bird appear sparsely in
scenes (one or two per environment), never as a full second cast.

## Environment

`EmberlandsScene` paints a layered volcanic kingdom:

- deep sky gradient and distant glowing volcano;
- layered obsidian ridges with gentle parallax;
- flowing lava river and warm river highlights;
- floating rock islands with crystal clusters;
- violet/aqua/gold crystals, mushrooms and volcanic plants;
- atmospheric fog, sparse embers and rare fauna;
- FOCUS variant adds a temple sanctuary; APP_LIMITS adds an ancient gate;
  SETTINGS uses a subdued, creature-free plate; SPLASH/LOGIN use horizon and
  arch compositions.

Static geometry and brushes are cached per size/variant/palette. One infinite
phase drives the whole scene; reduced motion and low-RAM devices get a static
frame.

## Original asset strategy

Image generation is unavailable on the current account (empty API balance), so
the world uses **original procedural Compose art** rather than external
illustrations or stock assets:

- `EmberlandsScene` / `EmberlandsFauna`: layered vector environments.
- `EmberSpirit`: hand-authored vector characters with material gradients,
  expressive eyes and animated states.
- `Phoenix`: hand-authored vector growth stages.
- `EmberlandsSigil`: original obsidian crystal/phoenix-feather crest replacing
  generic flame icons/logos.
- Existing generated Fire PNGs remain only for secondary slots (notifications,
  minor art) until replaced; hero surfaces use the new world art.

This keeps the APK lean, avoids asset licensing, scales on every density and
makes the character animation state machine deterministic.

## Screen integration

- **Home:** Emberlands scene + floating companion; welcome, focus entry, stats,
  missions and activities preserved.
- **Focus:** temple sanctuary scene, steady timer ring; completion transforms
  into a phoenix reward and existing completion result.
- **Activities:** discovery environment, Sol recommendation, existing filters,
  search, trail and activity logic.
- **Missions:** quest-world hero with Flare/Sol, crystals/relics and existing
  XP/level/ring.
- **Progress:** phoenix growth hero driven by real `treeStage`/`treeLevel` and
  existing stats/charts.
- **App Limits:** ancient gate/barrier behind the existing controls.
- **Settings/Profile:** subdued world backdrop, no creature clutter.
- **Splash/Login:** Emberlands horizon/arch + original sigil.
- **Theme picker:** Emberlands crest/phoenix preview.
- **Remaining screens/dialogs/notifications:** Fire palette, surfaces and
  ember ambience; notifications keep their existing Fire layouts/art.

## Motion and performance

- One infinite phase per world layer/character; no per-frame recomposition:
  all animated values are read in Canvas draw or graphicsLayer lambdas.
- Event-driven touch/celebrate animations; blink/look derived from the idle
  phase.
- Freeze under reduced motion / `LocalNudgeyLowRam`.
- No new dependencies, no external assets, no background work.
- Settings and Focus reduce/disable fauna and particle density.

## Non-goals

- No new XP, currency, streak, mission or garden mechanics.
- No changes to existing Ocean/Forest/neutral palettes or behavior.
- No new navigation, backend, database or feature flags.
- No iOS-specific shell; shared Compose code only.

## Verification

- `:app:testDebugUnitTest testAndroidHostTest :app:lintDebug :app:assembleDebug`
- `python3 scripts/check_ui_colors.py`
- LM-F100 connected suite: theme switching, onboarding, Fire ambient/identity,
  completion, notifications, existing Forest/Ocean ambient tests.
- Screenshot tour on LM-F100 for Home, Focus, Activities, Missions, Progress,
  App Limits, Settings, Login, Splash, picker, completion.
- 2× font / reduced-motion checks for the new hero surfaces where the device
  allows.
