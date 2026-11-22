# 03 — Growth Engine

Implemented: `core/domain/forest/ForestEngine.kt`, `ForestModels.kt`.

## Rules

| Stage | Sessions | Focused seconds |
| --- | ---: | ---: |
| Seed | 0 | 0 |
| Sprout | 2 | 3,000 |
| Sapling | 5 | 7,500 |
| Young | 10 | 15,000 |
| Mature | 15 | 22,500 |
| Complete | 20 | 30,000 |

`growth = min(sessions/requiredSessions, seconds/requiredSeconds, 1)`.

## Credits

- Completed session ≥ 300 focused seconds → 1 session credit.
- Completed session < 300 seconds → time credit only.
- Completed session duration → focused seconds (integer division by 1,000).
- Abandoned/paused/break time → no V1 credit because no canonical completed record exists.
- Duplicate same payload → no-op; same ID/different payload → `ForestSessionConflictException`.
- Surplus is preserved; a `while` loop can complete multiple trees from a bank.

## Completion transaction

The projector inserts the event, archives every tree completed by the event, subtracts exactly
20 sessions/30,000 seconds per tree, writes the next state and account row, and inserts the V1 rule
snapshot in one transaction. Tree IDs are stable `tree-{index}` in V1.

## Tests delivered

13 host tests cover stage boundaries, short/long sessions, five-tree rotation, sixth-tree Oak reset,
surplus, duplicates, invalid rules, summary and deterministic layout. See
[`18_TESTING_STRATEGY.md`](18_TESTING_STRATEGY.md).
