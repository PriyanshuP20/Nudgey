# 11 — Database and Migration

Schema: `core/database/src/commonMain/sqldelight/focus/.../Forest.sq`; migration `9.sqm`.

| Table | Purpose |
| --- | --- |
| `forest_account` | Rule version, session/time banks, totals, active index, planted time, sequence, backfill flag |
| `forest_event` | Idempotent processed completed-session ledger (PK owner+session) |
| `forest_tree` | Permanent completed trees, species, dates, allocated credits, rule version |
| `forest_rule_snapshot` | Pinned V1 rule payload |

- The projector uses a Mutex + SQLDelight transaction: event insert → engine apply → tree inserts →
  account upsert → rule snapshot.
- `INSERT OR IGNORE`/unique session PK prevent duplicate awards; transaction rollback preserves
  previous state.
- Backfill processes completed sessions not in `forest_event`, ordered by `completed_at, id`.
- Export includes forest account/trees/events/rules; delete-all clears all four tables.
- Verified on device: a pre-feature database migrated and backfilled one completed session into a
  seed. Full migration rollback, large-history, process-death and sync-import tests remain pending.
- `owner_id = "local"`; no account merge or server ordering in V1.
