# 05 — Storage, sync, migrations, feature configuration

## Prototype storage versus production

The sample stores the authoritative ordered final session events in a local AtomicFile, and replays them into forest state. Encoding has a version/rules header and strict IDs; exact duplicates are no-op at record time and conflicting records reject. It is intentionally small and dependency-light. Copying the processed map and replaying the entire file become expensive over very large histories; production should use a normalized DB and aggregate snapshot with transactional inserts and indexed IDs. Do not use the demo file format for cross-device synchronization or long-term storage without migration.

### Suggested DB schema (adapt to your actual KMP persistence library)

```sql
CREATE TABLE forest_account (
  owner_id TEXT PRIMARY KEY,
  active_tree_index INTEGER NOT NULL,
  rule_version INTEGER NOT NULL,
  session_bank INTEGER NOT NULL CHECK(session_bank >= 0),
  seconds_bank INTEGER NOT NULL CHECK(seconds_bank >= 0),
  total_sessions INTEGER NOT NULL,
  total_seconds INTEGER NOT NULL,
  planted_at_ms INTEGER,
  applied_seq INTEGER NOT NULL DEFAULT 0
);
CREATE TABLE forest_event (
  owner_id TEXT NOT NULL,
  session_id TEXT NOT NULL,
  focused_seconds INTEGER NOT NULL,
  completed INTEGER NOT NULL CHECK(completed IN (0,1)),
  ended_at_ms INTEGER NOT NULL,
  applied_seq INTEGER NOT NULL,
  PRIMARY KEY(owner_id, session_id),
  UNIQUE(owner_id, applied_seq)
);
CREATE TABLE forest_tree (
  owner_id TEXT NOT NULL,
  tree_index INTEGER NOT NULL,
  species TEXT NOT NULL,
  rule_version INTEGER NOT NULL,
  planted_at_ms INTEGER,
  completed_at_ms INTEGER NOT NULL,
  allocated_sessions INTEGER NOT NULL,
  allocated_seconds INTEGER NOT NULL,
  PRIMARY KEY(owner_id, tree_index)
);
CREATE TABLE forest_rule_snapshot (
  version INTEGER PRIMARY KEY,
  payload_json TEXT NOT NULL
);
```

SQL is a suggested schema, not an executed migration. Existing canonical focus session table should ideally supply forest events by reference. For production Room/KMP or SQLDelight, adapt transactions and DAOs; do not guess your existing schema. In a single transaction, validate finalized session ownership/status, insert immutable event only if new, update credit banks, archive every completed tree with its rule snapshot, increment active index, and persist snapshot/outbox. Use unique constraints and retry aborted transaction. UI only sees state after commit. Concurrent events must serialize at database/server scope. The sample only guarantees serialized writes within one repository instance.

### Cloud ordering / offline / multi-device

Assign canonical server `applied_seq` per owner, including previously offline events. Local offline progress may be provisional. Validate event against authenticated owner and canonical finalized session record; client timestamps/duration alone are not trustworthy. Reconcile server acknowledgements by stable event ID, replay new canonical events in server sequence, and avoid duplicate rewards. If offline order differs, aggregate credits remain conserved for V1, but tree completion timestamps/attribution can change, so use server order and immutable published tree IDs. Do not silently merge two ledgers by summing totals. For guest account link, migrate canonical session IDs atomically and deduplicate; an existing account's remote ledger wins for already accepted events. Persist session-scoped local identity, isolate profile storage, clear/remove per account when user deletes data, avoid third-party analytics unless opted in. A real backend, authenticated endpoints, conflict repair, and canonical event ordering are not included; these are required integration contracts.

Possible endpoint contract (example, not an existing API): `POST /forest/events` (idempotency key = session ID, owner inferred from auth, server returns authoritative sequence and aggregate revision), `GET /forest/snapshot?after=<revision>` (active, archived trees, rule versions, applied sequence), `GET /forest/rules` (versioned validated config). Prefer deriving credits in the existing focus-session completion service instead of exposing a client reward API. Retain event log only per product privacy policy; forest export can include JSON of tree history, derived totals, and necessary event IDs/durations; deletion should cascade owner-specific forest data and caches.

### Migration from existing focus history

1. Add schema without destructive migrations. Deploy behind feature flag. Snapshot rule V1.
2. Query genuine previously finalized focus sessions, sorted by canonical server sequence or `endedAt, stableSessionId` for local-only legacy data. If only aggregate totals exist, do not fabricate historical session IDs; use a separately tracked migration grant event audited once with explicit assumptions.
3. Backfill via the same reducer in one or chunked atomic transactions; record migration watermark. Preserve dedupe IDs. If current app already has a one-tree visual counter, avoid granting both that counter and the underlying sessions.
4. Re-run migration to verify idempotence; compare totals against original session history. On error preserve DB, feature hidden until repaired. Test migrations from actual app versions on backups.
5. Reconcile in-flight focus session (award only when finalized); do not count current timer and its eventual completion separately.

### Remotely configurable rules

`growth_rules_v1.json` is a proposed admin/config shape. Enforce increasing thresholds, six stages, positive bounds and known schema; authenticate admin roles, validate on server, audit changes, preview rollout, keep prior snapshots, reject unsupported schema. Pin a growth rule revision to each planted tree and to the award threshold policy; changing version cannot move existing progress backward. The first sample uses V1 forever. To activate V2 safely, apply V2 only when a new tree is planted; initialize target from recorded rule revision; when surplus loops across multiple trees each consumes its own pinned rule; persist exact rule applied and event order. Add a migration strategy for changing `minCompletedSeconds` (don't retroactively reclassify events). Test replay across version boundaries. Rollback affects future trees only. Do not silently substitute config if a tree's pinned revision is missing. Remote rules are proposed, not implemented in demo storage.
