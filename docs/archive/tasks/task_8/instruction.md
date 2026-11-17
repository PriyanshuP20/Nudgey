# Task 8 — Backend Integration Planning (write the plan here first)

Status: **Planning complete — decision recorded; review-resolved 2026-10-31.** The backend architecture
was selected on 2026-10-29 (external advisory guide, reviewed and adapted):
**Ktor REST API on Render · Supabase PostgreSQL as source of truth · Firebase
Auth as identity provider · app stays offline-first**. Canonical documents:
`planning.md` (decision §3, data model §4, sync §5, phases §12, checklist
§13) and `api_inventory.md` (modular API contract v4: 14 standards ST-01…14,
5 modules M-1…M-5, operation model, error registry, 15-case edge ledger,
per-endpoint schemas §13). Component/physical architecture: `architecture.md`
(Android-first, module tree, data model, hosting posture). Requirement
ledger: `requirements_gap.md`
(34 items, all ruled, R-01…R-34 — binding for implementation).
Implementation follows in the next task number against those documents.

Date: 2026-10-29

## Purpose

The app runs fully device-local today: real domain data lives in SQLDelight
stores (`core/data`: focus sessions, missions, activities, notification
history, user data export). There was no backend at planning time; a
placeholder Ktor service now exists under `backend/` (R-10 override,
2026-10-31). Firebase is present for analytics/crashlytics and auth is
landing via task 7 (`nudgey-littlebridge`, Spark plan, billing **disabled**).

This task produces the **backend integration plan** for Nudgey: which backend,
which services, which data syncs, how offline-first behavior stays intact,
security, and rollout. The plan document is the deliverable; implementation
follows in a later task number.

## What exists (verified 2026-10-29)

- `core/network`: Ktor `HttpClientFactory` (expect/actual android/ios),
  `NetworkModule`, plus template leftovers `PostApi`/`PostDto` and
  `core/data`'s `PostRepositoryImpl`/`PostLocalDataSource`/`PostRemoteDataSource`
  (scaffolded template, safe to delete when the plan lands).
- `core/common/TokenProvider` — implemented by `AuthRepository` (task 7); any
  REST-style backend gets Authorization headers through the network module DI.
- `AppConfig.apiBaseUrl` per build type in `app/build.gradle.kts`.
- Local data surfaces that the backend must respect:
  `focus/active-or-completed sessions` (mono-clock semantics, mid-flight pause
  persistence), `SqlDelightMissionStore` (claim-once XP semantics),
  `SqlDelightActivityStore`, `SqlDelightNotificationHistoryRepository`,
  `SqlDelightUserDataManager` (export/delete — privacy-critical contract).
- `core/featureflags` exists and is the sanctioned way to stage rollout.
- Firebase tooling: OpenCode MCP server connected to `nudgey-littlebridge`
  (tasks: read env, list/create Firestore databases and indexes, app
  registration, SDK config, auth users). Console-only capabilities: enabling
  services (Functions/Storage/RTDB for this project), App Check toggling,
  billing (Blaze). Do not promise MCP actions for those.

## Constraints for the plan

1. **Free-first.** Everything considered must state its cost on the Spark
   plan and what flips the project to Blaze. Cloud Functions requires Blaze
   (attach billing) even at zero usage — if the chosen architecture depends on
   Functions, the plan must say exactly when that switch happens and why.
2. **Offline-first, additive sync.** SQLDelight stores stay the source of truth
   on device. The backend layer must be removable: feature apps keep working
   when offline and when the flag is off. No repository rewrite — sync/remote
   attach alongside existing repositories.
3. **KMP-aware.** All shared decisions expect compiler targets android+ios
   (`iosMain` exists across core modules). Any service SDK must have a KMP path
   or a platform abstraction (`expect/actual`) defined in the plan.
4. **Privacy by design.** The app already exposes export/delete UX plans
   (`SqlDelightUserDataManager`, Status_Report delete flows). The backend plan
   must cover account deletion backend-side, data export parity, and what
   happens to the FERPA-style "raw session history" data — minimize PII.
5. **Auth precedent.** Task 7 lands Firebase Auth (email/Google/anonymous).
   The backend decision should default to reusing that identity unless a strong
   argument justifies a second auth system (dual-identity is a non-goal).
6. **Single-developer reality.** Ops budget ≈ zero: no exotic infra, no
   VPS with manual certs; prefer managed/cloud-run-able things.

## Decision catalog (options the plan must weigh)

Fill `/planning.md § Options` with honest trade-offs for at least:

| Option | Sketch | Key factors to score |
|---|---|---|
| A. Firebase-native | Firestore (+ optional RTDB) for sync, Functions only where the client cannot do it, App Check, Storage if files | Works with task-7 auth out of the box; client SDK quality; free-tier fit; data-model granularity; Functions ⇒ Blaze moment |
| B. Supabase | Postgres + Realtime + RLS via auth | SQL ally of SQLDelight models; kmp client exists; self-host escape hatch; free tier limits |
| C. Self-hosted Ktor API (Fly/Render/Cloud Run) | Reuse Ktor client; own schema, own auth verification (Firebase Admin if keeping task-7 auth) | Full control; deploy/monitoring burden; Blaze for Cloud Run; scaling discipline |
| D. No backend v1 | Keep device-local, ship a background-ish export (file), defer sync | Zero cost; does not solve multi-device; may be the honest v1 |

Score them against: data-fit with existing domain, engineering cost, cost now
and at ~1k users, KMP support, security surface, migration-out pain.

## The plan document must answer (all of these)

1. **Functional scope:** which domain models sync (sessions? missions? profiles?
   reminders?), what stays local-only, and why.
2. **Data model + mapping:** target schema/collection/table shapes, mapping to
   the SQLDelight entities (dual-write vs single-source migration path).
3. **Sync strategy:** ordering/conflict rules for focus sessions and mission
   claims (monotonic counters, server timestamps, last-write-wins scope),
   backfill from Android-only installs, tombstones for deletion.
4. **Identity mapping:** uid from task 7 → data partition keys; anonymous →
   upgraded account behavior; per-uid isolation guarantees.
5. **Network/transport:** endpoints or SDK determinism, rate/quota handling,
   `core/network` changes (interceptors, retry, authorization wiring through
   `TokenProvider`), request logging/redaction rules.
6. **Security:** rules/RLS/verifier per option, App Check plan, secrets (none in
   repo), tokens-in-logs redaction.
7. **Cost table:** per option, now / 1k users / 10k users, plus the "what
   triggers Blaze" list per option.
8. **Rollout:** feature-flag design (`core/featureflags`), staging order
   (read-only shadow → opt-in sync → default-on), kill switch, per-flag
   observability, first-mile smoke checklist.
9. **Deletion & export:** server-side account deletion flow, export endpoint or
   client-rebuild approach, keeping UI parity with device-local export.
10. **Implementation phases:** small, individually shippable steps with exit
   criteria each (each phase must leave the app fully functional when
   aborted).

## Process

1. Fill `planning.md` sections in order; keep the Options matrix honest — no
   option is invalidated by "we already started Firebase".
2. Where a fact about Firebase quotas/services is load-bearing, verify against
   live docs/queries rather than memory (MCP env + official pricing pages at
   https://firebase.google.com/pricing).
3. End state of this task: one **recommended option** with a dated decision in
   `planning.md § Decision`, plus the implementation phase list ready to be
   split into an implementation task (next task number).
4. Non-goals for the plan itself: payments/monetization backend, push backend
   design (FCM exists already for notifications), admin dashboards, iOS shipping
   — they may be listed as "future" only.
