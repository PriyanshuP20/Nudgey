# Task 15 — Implementation Plan (v2)

Companion to [instruction.md](instruction.md) and [feature_inventory.md](feature_inventory.md).
Status: planning complete, not started · Estimate: **30–40 dev-days** · One engineer ≈ 6–8 weeks; two engineers ≈ 4–5 weeks.

## 1. Environment & access

| Need | Plan |
|---|---|
| Android builds/tests | Local Gradle + connected LG Wing (1080×2460) and SM-X115 tablet (800×1340, override to 1920×1200 for UI captures) |
| Backend | Local Ktor + embedded/local Postgres for migrations and admin tests |
| Production DB | **Read-only** via Supabase MCP; no DDL/writes. 38 users / 65 sessions today |
| Migrations | Flyway only (`backend/src/main/resources/db/migration/V5__…`); never Supabase `apply_migration` |
| Firebase | MCP for test users + `role: admin` claims; service account for local backend/FCM; web config for the dashboard |
| Dashboard | Next.js dev server locally; Browser MCP for auth, role gate, publish/rollback, CORS/network checks |
| FCM | Data-only ping via backend `PushSender` or a local script; Firebase MCP can send notification messages but **not** data-only |
| Production | No config writes, no disruptive policy tests. Force-update/maintenance tests target local versions |

## 2. Phase plan

### Phase 0 — Inventory, schema freeze, conventions (2–3 dev-days)

| Work package | Deliverable |
|---|---|
| P0.1 Feature inventory | Complete every row in [feature_inventory.md](feature_inventory.md); classify eligible/never; assign owner; define typed parameters and safe defaults |
| P0.2 Eligibility review | Remove flag sprawl; confirm security/auth/data-integrity exclusions |
| P0.3 Wire + DB schema freeze | `schemaVersion`, `rules`, `values`, `killSwitches`, `maintenance`, `updatePolicy`, headers; V5 table design; publish/rollback semantics |
| P0.4 Precedence + validation rules | S-07 precedence, cycle/version/typed-value validation, critical-flag guardrails |
| P0.5 Test baseline | Confirm CI green; list existing tests that must keep passing; define fixtures (legacy bool-only config) |
| P0.6 Flag guide | `docs/FLAGS.md`: add-a-flag workflow, types, defaults, ownership, lifecycle, review date |

**Exit criteria:** inventory reviewed; wire/schema frozen; no open product decisions; estimate confidence ±20%.

### Phase 1 — Engine, wire & cache (5–7 dev-days)

| Work package | Files |
|---|---|
| P1.1 Typed registry | `core/featureflags/.../Feature.kt`, new `FeatureParam`, registry, validation, defaults |
| P1.2 Rule model + precedence | `FeatureFlagRule.kt`, `DefaultFeatureFlags.kt`: kill switch → debug override → targeting → rollout → default; version/platform/channel bounds; cycle detection |
| P1.3 Wire DTOs | `core/network/.../NudgeyDtos.kt`, `NudgeyApi.kt`: `rules`, `values`, `killSwitches`, `maintenance`, `schemaVersion`, headers, ETag send |
| P1.4 Cache state machine | revision-aware cache, LKG, atomic replace, schema version + migration, states (empty/invalid/304/network) |
| P1.5 Provider mapping | `ApiFeatureFlagProvider`: map rules/values, unknown-key tolerance, legacy aliases |
| P1.6 Tests | typed values, precedence, kill switches vs overrides, determinism, bounds, cycles, cache states, 304 |

**Exit criteria:** legacy bool-only payload produces identical behavior; all existing flag tests pass; new engine tests green.

### Phase 2 — Backend config platform (6–8 dev-days)

| Work package | Files / area |
|---|---|
| P2.1 Migration | `V5__remote_config_platform.sql`: `config_versions`, `admin_roles`, `audit_log`, `flag_registry` |
| P2.2 Domain + validation | revision lifecycle, typed values, rule validation, policy validation, registry |
| P2.3 Admin auth | `AuthPrincipal.roles`, `requireAdmin`, revoked-token checks, single admin role, bootstrap script |
| P2.4 Admin API | draft CRUD, preview/diff, publish with `If-Match`, 409, rollback, history, audit, registry, update, maintenance |
| P2.5 Config API | backward-compatible payload, ETag/304, schemaVersion, headers, empty/invalid semantics |
| P2.6 Enforcement | unsupported-version + maintenance middleware, structured errors, exemptions, global enforcement kill switch |
| P2.7 Hardening | CORS allowlist, rate limits, request validation, audit coverage, transaction tests |
| P2.8 Tests | auth/role, publish/rollback, concurrency, validation, ETag, enforcement, legacy compatibility |

**Exit criteria:** publish → config API → rollback round-trip on local DB; 409 and audit verified; no production access.

### Phase 3 — Admin dashboard (6–8 dev-days)

| Work package | Area |
|---|---|
| P3.1 Auth shell | Next.js `/admin`, Firebase web SDK, ID token to API, admin gate, 403/re-auth states |
| P3.2 API client | typed client for admin endpoints, error handling, ETag/revision, conflict UX |
| P3.3 Overview | real revision, counts, kill switches, rollouts, force/soft, maintenance, recent changes, last publish |
| P3.4 Features | search/categories, typed editors, rollout/allowlist/prereqs/version/channel, kill switch, effective rule, diff preview, validation |
| P3.5 Update page | version codes, force/soft toggles, localized copy, destination, reminders, channels, history/rollback |
| P3.6 Maintenance page | toggle, message, ETA, retry, history, confirmation |
| P3.7 History/audit | drafts/published, diff, actor, timestamp, rollback, audit view |
| P3.8 Tests | auth gate, edit/validation, publish/conflict/rollback, error/loading, responsive |

**Exit criteria:** dashboard drives the local backend; publish via UI is visible in the config API; no hardcoded values.

### Phase 4 — Android integration (7–9 dev-days)

| Work package | Files / area |
|---|---|
| P4.1 Feature wiring | gate every eligible inventory row; typed parameter consumption; remove dead placeholders |
| P4.2 Force update | `UpdateGate`/new blocking screen: versionCode, retry, support, back/gesture block, resume re-check |
| P4.3 Soft update | session limit, interval, persisted dismissal, reset on `policyRevision`, Update/Later |
| P4.4 Play in-app updates | `AppUpdateProvider` + PlayCore immediate/flexible + store fallback + fake provider |
| P4.5 Maintenance | screen, message, ETA, retry, offline TTL, precedence |
| P4.6 Refresh/reliability | FCM data handler, launch/foreground/explicit/expiry/network triggers, coalescing, backoff |
| P4.7 Diagnostics | debug panel: revision, source, ETag, age, last error, evaluation trace, copy anonymous ID |
| P4.8 Tests | precedence, gates, force/soft, maintenance, cache, process death, FCM, Play provider |

**Exit criteria:** a dashboard publish changes app behavior; force/maintenance block correctly; soft update behaves; offline recovery verified.

### Phase 5 — QA, E2E, hardening, docs (4–5 dev-days)

- Run the full test matrix.
- Execute the 15-step E2E on local backend + local DB + Firebase test users + dashboard + device.
- Security review: roles, CORS, rate limits, token revocation, no secrets in browser, audit.
- Update the remediation tracker and coverage matrix.
- Write the runbook (publish, rollback, kill switch, maintenance, force-update incident).
- Capture evidence: revision/audit screenshots, test output, DoD checklist.

## 3. Dependencies & parallelization

```text
Phase 0 (inventory + wire/schema freeze)
   ├─► Phase 1 (engine/wire/cache) ─────────────► Phase 4 (Android)
   └─► Phase 2 (backend) ─► Phase 3 (dashboard) ─┘
                                   └────────────► Phase 5 (E2E/hardening)
```

- Phase 0 blocks everything.
- With two engineers: A owns Phase 2 → 3 (backend/dashboard); B owns Phase 1 → 4 (engine/app). Phase 5 is joint.
- Phase 3 cannot publish until Phase 2 is real; build the shell against local fixtures, then wire.
- Phase 4 needs the frozen wire from Phase 0 and the engine from Phase 1; it can start feature wiring before the dashboard is done.

## 4. Test matrix (minimum)

| Layer | Cases |
|---|---|
| Engine | precedence, kill switch vs debug override, rollout 1/99 + determinism, allowlist, prerequisites + cycles, version/channel bounds, typed values + invalid fallback, unknown keys, revision cache, empty/invalid/304/network states |
| Wire | legacy bool-only fixture, new rules/values, unknown fields, schemaVersion mismatch, ETag 304 |
| Backend | role gate, revoked token, dev-mode refusal, publish atomicity, 409, rollback-as-new-revision, validation 422, audit rows, maintenance/unsupported enforcement, exemptions, CORS, rate limit |
| App | feature visibility, force block (back/gesture/resume/retry), soft reminders/session/reset, Play provider + fallback, maintenance precedence/TTL, FCM data ping, process death |
| Dashboard | login/admin gate, edit/validate, diff/publish, conflict, rollback, update/maintenance pages, history/audit, error/loading, responsive |
| E2E | doc §11 15-step scenario, plus kill-switch round-trip and maintenance recovery |

## 5. Risks & mitigations

| Risk | Mitigation |
|---|---|
| Locking out real users during force/maintenance tests | Local test versions + local DB; production policy untouched; enforcement kill switch |
| Old 1.0.0 builds lack version headers | Client-gated only; server enforcement skips requests without headers |
| VersionName → versionCode migration | Publish both; validate ordering; display name in UI |
| FCM delivery unverified (FEAT-05) | Polling is the correctness path; data ping tested via backend/local script; Firebase MCP covers notifications only |
| Cache zombies / invalid payloads | Revision-aware replace, schema validation, LKG, explicit empty vs invalid |
| Dashboard CORS/auth mistakes | Local origin allowlist, bearer tokens, revoked-token checks, Browser MCP E2E |
| Play in-app updates untestable locally | Provider interface + fake; store fallback; real-device test when available |
| Scope creep (experiments, GitOps, signing) | Deferred list in instruction §6; no work without a new decision |
| Production writes | Supabase MCP read-only; Flyway local; explicit approval required for any prod change |

## 6. Reviews & checkpoints

| Checkpoint | Gate |
|---|---|
| C0 | Inventory + schema/wire approved; flags declared eligible |
| C1 | Engine/wire tests green; legacy fixture identical |
| C2 | Backend publish/rollback/roles/audit green on local DB |
| C3 | Dashboard overview + feature editing read/write against local API |
| C4 | Dashboard publish → app feature toggles (live smoke) |
| C5 | Force/soft/maintenance E2E; enforcement verified |
| C6 | Full matrix + 15-step E2E evidence; DoD signed off |

## 7. Branching & delivery

Follow [docs/BRANCHING_STRATEGY.md](../../BRANCHING_STRATEGY.md):

- One feature branch per work package, cut from `development`, PR back to `development`.
- Suggested branches: `feature/remote-config-engine`, `feature/admin-config-api`, `feature/admin-dashboard`, `feature/update-maintenance-app`, `feature/config-delivery-hardening`.
- No release branch until the full E2E is green; then cut `release/1.1.0` from `release/1.0.0`, bump version, PR `development → release/1.1.0`.
- Commit groups: migration/domain, API, dashboard, Android, tests/docs. Do not mix generated artifacts.
