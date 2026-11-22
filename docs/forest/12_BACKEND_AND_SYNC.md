# 12 — Backend and Sync

## Existing backend

- Ktor API with Firebase auth, focus/activity outbox sync, missions, content, lifecycle export and
  deletion, admin config revisions/audit/rollback.
- `SyncCoordinator` backfills local completed sessions once, pushes `FOCUS_SESSION_COMPLETED`,
  pulls feed/announcements and updates device state.

## Forest V1

- **Local-only.** No forest endpoint, no forest outbox type, no server-authoritative ordering.
- Backfill uses local `focus_completed_session`; sync-imported sessions are picked up by a later
  local sync.
- Guest and authenticated local profiles use the same rules.
- Two devices can currently produce independent forests; do not describe this as multi-device.

## Required contract for a future phase

1. Authenticated owner; canonical server sequence.
2. Idempotent `POST /forest/events` keyed by session ID, with server validation of focused seconds.
3. Snapshot endpoint with bank/tree/rule revision and cursor.
4. Server-side duplicate/concurrent handling and conflict reconciliation.
5. Guest→account migration and deletion/export.
6. Client optimistic ledger + reconciliation without summing two forests.
7. Admin-controlled rule/asset versions with per-tree pinning.

This is a backend release, not a client-only change.
