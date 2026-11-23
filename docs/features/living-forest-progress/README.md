# Living Forest — Forest Theme Progress

Documentation for the permanent, focus-grown forest in the Forest theme (backlog FEAT-51).

| Document | Purpose |
| --- | --- |
| [PRODUCT_SPEC.md](PRODUCT_SPEC.md) | Goals, growth rules, user journeys, migration and rollout |
| [TECHNICAL_DESIGN.md](TECHNICAL_DESIGN.md) | Architecture, database, projector, engine, flags and file map |
| [DESIGN.md](DESIGN.md) | Home, Growing Tree, My Forest, completion, accessibility and copy |
| [ART_AND_ASSETS.md](ART_AND_ASSETS.md) | Sprite contract, asset pipeline, caching and quality gates |
| [PRIVACY_AND_POLICY.md](PRIVACY_AND_POLICY.md) | Local-only data handling, export/delete and store policy |
| [RESEARCH.md](RESEARCH.md) | Existing Focus Tree audit, kit findings, alternatives and decisions |
| [growth_rules_v1.json](growth_rules_v1.json) | Canonical V1 growth thresholds (reference fixture) |

Working plan: [`docs/tasks/FEAT-51_living_forest_progress_plan.md`](../../tasks/FEAT-51_living_forest_progress_plan.md)

Reference implementation kit: [`docs/Nudgey_Forest_Kit`](../../Nudgey_Forest_Kit/README.md)

## Status

- Branch: `feature/living-forest-progress`
- Backlog: **FEAT-51** (new, proposed)
- Phase: **implementation in progress — engine/data + static Forest UI landed**
- Feature flags: `Feature.LIVING_FOREST` (master, default off);
  `Feature.LIVING_FOREST_WORLD` (immersive My Forest map, default off until device sign-off)
- Existing users: backfill from completed focus history; no data deletion, no double credit
- Platform: Android first; shared domain is KMP-ready

### Implemented in this pass

- Pure `ForestEngine` V1 (dual gates, carryover, five-species rotation, duplication/conflict rules)
  with host tests.
- SQLDelight `forest_account` / `forest_event` / `forest_tree` / `forest_rule_snapshot` tables,
  migration `9.sqm`, row mapper and projector.
- Idempotent backfill from completed focus history; live sync tied to completed-session changes.
- `LIVING_FOREST` and `LIVING_FOREST_WORLD` flags (default off).
- Home and Progress summary cards in Forest, Growing Tree screen, an immersive pannable/zoomable
  My Forest Canvas, and a virtualized collection with tree detail.
- 110 runtime assets packaged as Compose resources: 54 starter-kit sprites, 4 generated
  composites (sprite-derived backdrop and feathered canopies) and 52 legacy atlas entries. The new
  world uses pond/waterfall, layered props, wildlife, fireflies, god rays, lighting states, selected
  tree ring and a restyled collection/detail sheet.
- Export/delete integration for forest tables.

### Not yet in this pass

- Species unlock thresholds and next-tree species selection; the engine currently uses the
  deterministic five-species rotation.
- Growth-stage and tree-completion celebration cards, the species-unlock dialog, forest timeline
  and forest settings screen.
- Backend forest ledger/sync and admin configuration for forest rules.
- Native high-resolution layered tree art, frame-rigged wildlife, audio and full world terrain.
- Projector integration tests, full TalkBack/200%/RTL device pass, 1k/10k performance benchmarks,
  signed release and Play rollout.

## One-paragraph summary

In the Forest theme, Nudgey grows one living tree from the user's real focus work. A tree advances
only when **both** the completed-session bank and the focused-time bank reach each stage, and a
finished tree is permanently added to **My Forest** while a new seed begins. The Home and Progress
cards show the active species, stage and two counters; dedicated Growing Tree and My Forest screens
make the collection explorable. The feature is local-only, uses no new permissions, never kills or
decays a tree, and is behind a server-controllable flag.

## V1 scope

- One active tree and one permanent forest per local profile.
- Five species — Oak, Pine, Maple, Cherry blossom, Willow — in a deterministic rotation.
- Six stages — Seed, Sprout, Sapling, Young tree, Mature tree, Fully grown.
- Dual-gate growth from completed focus sessions and focused time.
- Home card (Forest theme only), Progress Overview card, Growing Tree screen, My Forest, tree details,
  and a quiet post-session celebration.
- Backfill from existing completed focus history; surplus credits carry into the next tree.
- Local-only storage, export/delete integration, feature flag and kill switch.

## Explicit non-goals for V1

- No tree death, decay, watering, feeding, streak loss or punishment for missed days.
- No public competition, leaderboards, ads or purchasable trees.
- No user-selected species, terrain editing, seasonal resets or arbitrary tree placement.
- No cloud forest sync or multi-device merge; the V1 forest is local to the profile/device.
- No abandoned-focus time credit (see the decision in PRODUCT_SPEC); only completed sessions.
- No live animated forest on the Home screen; Home uses a static tree portrait.
- No non-Forest theme UI. Ocean keeps Tide Garden; other themes keep their current Focus Tree card.
- No 3D engine, skeletal rigs or photoreal terrain; V1 is the kit's 2.5D sprite renderer.

## Key decisions

| Decision | Choice | Why |
| --- | --- | --- |
| Growth metric | Sessions **and** focused time | Short-session grinding and one long session cannot complete a tree |
| Session source | Completed focus sessions only | Nudgey persists completed sessions; abandoned sessions have no canonical record |
| Backfill | Replay all completed history on first enable | Users keep the value of work already done; ledger is idempotent |
| Old session-only tree | Replace in Forest; no grandfathering | The old level was display-only; a one-time explainer avoids false "loss" |
| Species | Deterministic five-species rotation | No choice-state or duplicate/ordering complexity in V1 |
| Storage | Local SQLDelight ledger + projection | Auditable, idempotent, exportable, no new backend dependency |
| UI surface | Forest theme only | Preserves Ocean's Tide Garden and other themes' existing tree card |
| Animation | Static Home portrait; 2.5D only on dedicated screens | Protects scroll performance and battery |
| Rollout | Flag off → internal → beta → 100% Forest | Art/perf/accessibility need staged validation |

## Release gates

1. Engine, projector, migration and backfill tests pass, including idempotent replays.
2. Existing completed sessions produce the expected forest without any double credit.
3. Home/Progress cards render at 100% and 200% text in Forest and Ocean themes.
4. My Forest has a non-gesture collection path, TalkBack order and reduced-motion behavior.
5. Asset decode, memory, frame-time and cold-start budgets pass on SM-X115 and LM-F100.
6. Feature-off behavior is a no-op; re-enabling preserves the forest and catches up new sessions.
7. Export/delete includes forest data; no new permissions or network calls.
8. Signed release build verified with the flag on in an internal track before broad rollout.
