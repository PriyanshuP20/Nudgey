# Task 15 — Backend-Driven Feature Flags, Updates & Admin Dashboard (instruction record)

Date: 2026-11-20 · Status: **Backlog — planning complete, not scheduled**
Backlog ID: **E-12** · P1 · Effort: **L (3–5 d)** · Area: flags/ops · Pairs with: F-07, B-08/F-09, X-10 (absorbs), M-03, H-10 (touches)
Backlog: [`../BACKLOG.md`](../BACKLOG.md)

## Objective

Make every remote capability — feature toggles, soft/force updates, maintenance mode — controllable from a web dashboard by authorized admins, without an app release. Ships: versioned flag/update config model + admin API, admin roles (Firebase claims + DB table), a `website/admin` dashboard, FCM flag-change propagation, and a documented add-a-flag workflow scoped to app-side flag-dependent feature handling.

## Canonical documents

| Document | Contents |
|---|---|
| This file | Scope, decision ledger (D-01…D-14), ground truth, phase plan P0–P5, risks, out-of-scope |
| (on start) `planning.md` | DB schema DDL, admin API contract (OpenAPI-ish), dashboard route map, flag registry payload, FCM ping payload |

## Decisions (locked 2026-11-20, owner-approved in chat)

| ID | Gist |
|---|---|
| D-01 | Dashboard lives in the existing Next.js website as an `/admin` section (shared deps, one deploy) |
| D-02 | Admin roles: Firebase custom claim `role: admin` enforced server-side (`AuthPrincipal.roles` + `requireAdmin`) **and** a DB `admin_roles` table managed through the admin API; grants sync claims via the Admin SDK |
| D-03 | First admin bootstrap: one-time script (`scripts/bootstrap_admin.sh`) + console fallback |
| D-04 | Flag propagation: existing startup/sync polling + ETag stays; a **FCM data ping** on publish gives near-real-time kill switches |
| D-05 | Maintenance mode is in scope: config entry (message + optional version allowlist) → blocking in-app screen, admin-visible state |
| D-06 | History: every publish creates a version; dashboard can diff and roll back to any published config; audit log for all admin mutations |
| D-07 | Config model: versioned documents (`config_versions`: draft → published → superseded) replacing today's single JSON blob; wire format stays backward-compatible (`flags: Map<String,Boolean>` + legacy aliases) so existing app builds keep working |
| D-08 | Flag definition: key + enabled + env + min/max app version + rollout % (+ segments reserved, **deferred**) — the existing app `FeatureFlagRule` already evaluates rollout deterministically per user |
| D-09 | Update policy model extends the existing one (minSupported/softPrompt/latest/storeUrl/releaseNotes) with per-env values; `UpdateGate` UI unchanged unless a policy field demands it |
| D-10 | Registry: backend exposes the flag registry (keys shipped per app version); the dashboard renders unknown keys with a "create flag" affordance |
| D-11 | Add-a-flag workflow: enum entry in `Feature.kt` → registry auto-discovery → single entry-point gate in app code → conventions doc (default-on UI, default-off risky/network, QA override tag, localized "flag off" states) |
| D-12 | App flag handling pattern (scoped): entry-point gate only, enum-default fallback, offline last-known snapshot, debug overrides, unknown keys ignored; kill-switch propagation through D-04 |
| D-13 | First real consumer of the workflow: `feature.theme.packs` gates the dynamic theme-pack downloader (task_14 / E-11) so it rolls out/back without a release |
| D-14 | Play In-App Updates (M-05) stays out of this task; the update-policy model leaves a seam for it |

## Ground truth (verified 2026-11-20)

- **Already built:** typed `Feature` enum + reactive `FeatureFlags` (rules, rollout %, overrides, local store) in `core/featureflags`; `ApiFeatureFlagProvider` maps `/v1/content/config` onto the enum; `UpdateGate` force/soft dialogs with offline cache (`BackendUpdatePolicyRepository`); backend serves config from a DB payload with revision + ETag (`ContentService.config`); Firebase token verification yields `AuthPrincipal` — **no roles**.
- **Missing:** any admin role concept, admin API, dashboard UI, versioned config + audit, FCM ping, maintenance mode, registry, documented flag workflow.

## Execution protocol (when implementation starts)

1. **P0 — Model & DB**: `config_versions` + `admin_roles` migrations; flag/update/maintenance models; backward-compatible `/v1/content/config` payload; seed current config as v1.
2. **P1 — Roles**: `AuthPrincipal.roles` from claims; `requireAdmin`; admin API role management (claims sync); `scripts/bootstrap_admin.sh`; 403/audit semantics.
3. **P2 — Admin API** (`/v1/admin/*`): flag CRUD, update-policy edit, publish-with-diff, rollback, audit, registry, maintenance-mode toggle.
4. **P3 — Dashboard** (`website/admin`): Firebase email login → role gate; flag list/search/edit (env tabs, rollout slider, version ranges); update-policy form; publish diff review; history + rollback; audit view; dev/prod env switcher.
5. **P4 — App side**: FCM data ping on publish → `FeatureFlags.refresh()`; maintenance-mode blocking screen; add `feature.theme.packs` flag and gate task_14's downloader behind it; flag conventions doc.
6. **P5 — QA & docs**: backend tests (role gating, publish/rollback, wire compat); app tests (flag gates, maintenance mode, kill-switch propagation via ping, rollout determinism); docs (flag guide, tracker, backlog cross-refs); security review per H-10 (claims verification, audit retention).

## Risks

- Wire-compat regression: the config payload must keep the flat flags map + legacy aliases or existing app builds misread kill switches — P0 test-first.
- Claims lag: newly granted admin may hold stale tokens until refresh — dashboard must handle 403 + re-auth cleanly.
- FCM ping adds a publish-time dependency on Firebase; failures must degrade to polling (never block publish).
- Rollback must be transaction-safe: a partial publish must not leave apps on a half-flag state (ETag/revision guards this).

## Out of scope

- Play In-App Updates (M-05) — seam only (D-14).
- Per-user segments / A/B targeting (deferred, D-08).
- Remote config for copy/content payloads (M-02/M-03 territory).
- iOS-specific push/UI (Android-first; iOS keeps polling).
- Rewriting the existing app-side flag engine — it is reused as-is.
