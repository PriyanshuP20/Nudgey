# 01 — Product Requirements

Canonical detail: [`features/living-forest-progress/PRODUCT_SPEC.md`](../features/living-forest-progress/PRODUCT_SPEC.md).

## Delivered scope

- One growing tree, permanent completed forest.
- Five species and six stages.
- Dual gates: 20 eligible sessions and 500 focused minutes per tree (V1 defaults).
- Session credit only for completed sessions ≥ 300 focused seconds; time credit for every completed
  session; paused/break time excluded.
- Surplus session/time credits carry into the next tree.
- Deterministic species rotation in the current engine.
- Forest-only Home/Progress cards, Growing Tree, immersive My Forest, collection grid, tree details.
- Backfill from completed focus history; local-only, no new permissions.

## Delivered UX

| Surface | Current behavior |
| --- | --- |
| Home | Static glass card with active stage art, stage, dual counters, progress, My Forest link |
| Progress | Same card replaces the session-only tree card in Forest |
| Growing Tree | Large stage art, six-stage rail, dual bars, next-stage remaining, Start Focus, My Forest |
| My Forest | Pannable/zoomable Canvas scene with trees, props, pond, wildlife, day/night toggle |
| Collection | Accessible grid of every active/completed tree; tap for details |
| Tree details | Species, stage, tree number, allocated credit, growing/permanent state |

## Specified but not yet delivered

Species unlock/selection UI and persistence; growth-stage and tree-completion celebrations; new
species unlock dialog; forest timeline; forest settings screen; ambient soundscape; backend
progression; admin controls; iOS renderer; 10k-tree performance evidence. See
[`21_KNOWN_LIMITATIONS.md`](21_KNOWN_LIMITATIONS.md).

## Acceptance rules already enforced

- Both thresholds must be met at each stage.
- A long session cannot skip the session gate; short sessions cannot skip the time gate.
- Completed trees are immutable; next tree is created in the same projection.
- Duplicate session IDs do not award twice; conflict is rejected.
- Feature-off is a no-op and does not delete progress.
- Guest and authenticated local profiles use the same rules.
