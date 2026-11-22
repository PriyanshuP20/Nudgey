# 02 — System Architecture

```text
focus_completed_session (canonical focus)
        │
        ▼
ForestProjector (Mutex + SQLDelight transaction)
        │  ordered completed sessions, idempotent by session_id
        ▼
ForestEngine (pure common Kotlin)
        │
        ▼
forest_account / forest_event / forest_tree / forest_rule_snapshot
        │
        ▼
SqlDelightForestRepository ── Flow<ForestState> ──► NudgeyApp
        │                                      │
        │                                      ├─ Home card
        │                                      ├─ Progress card
        │                                      ├─ Growing Tree
        │                                      └─ My Forest / Collection
        ▼
Feature flags: LIVING_FOREST, LIVING_FOREST_WORLD
```

## Module boundaries

| Module | Responsibility |
| --- | --- |
| `core/domain/forest` | Models, `GrowthRules.V1`, engine, layout/spatial index, repository contract |
| `core/data/forest` | `ForestProjector`, `SqlDelightForestRepository`, row mapper |
| `core/database` | `Forest.sq`, migration `9.sqm` |
| `feature/forest` | Summary card, Growing Tree, Canvas world, collection, tree detail, artwork, renderer |
| `feature/home`, `feature/progress` | Slots for the shared forest summary card |
| `app` | DI, flags, routes, state collection, sync trigger, export/delete |

## State flow

`NudgeyApp` collects `ForestRepository.observeState()` and calls `syncFromHistory()` when the flag is
on and the completed-session count changes. Home and Progress receive a `ForestSummaryCard` slot;
the world receives the full immutable `ForestState`. Rendering uses local camera/time state and does
not mutate progression.

## Architectural rules

- Domain has no Android imports.
- The renderer cannot award credit; it only draws immutable state.
- Projection is the only writer; all writes are transactional.
- Rules are versioned; V1 is pinned.
- Feature flags gate projection and UI, never delete data.
- Backend sync is deliberately not part of V1; the local ledger is the source of truth.
