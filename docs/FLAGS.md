# Feature Flags & Typed Config — Developer Guide

**Last updated:** 20 November 2026
**Scope:** `core/featureflags`, `/v1/content/config`, admin dashboard
**Spec:** [docs/tasks/task_15_feature_flags_updates_dashboard/instruction.md](tasks/task_15_feature_flags_updates_dashboard/instruction.md)

## Two kinds of remote control

| Kind | Use for | Registry | Default |
|---|---|---|---|
| **Availability flag** | Is a whole capability on/off? | `Feature` enum | `defaultValue` |
| **Typed parameter** | How should it behave? (numbers, copy, enums) | `FeatureParams` | `defaultValue` + constraints |

Never gate security, authorization, account deletion, privacy consent, legal/age gates, data-integrity
rules, or accessibility user preferences.

## Adding a flag

1. Add an entry to `Feature` in `core/featureflags/src/commonMain/.../Feature.kt`.
   - `key` = `feature.<area>`; `defaultValue` must preserve current behavior; mark `networkBacked = true`
     for features that must be disabled by global safe mode.
2. Gate at the navigation/use-case boundary (`FeatureGate` or `FeatureFlags.isEnabled`). Do not gate
   individual widgets.
3. Add a test proving the gate changes behavior.
4. Update [feature_inventory.md](tasks/task_15_feature_flags_updates_dashboard/feature_inventory.md)
   with owner, default, lifecycle and the test name.
5. Backend/default config: leave the flag absent until the dashboard publishes it; old builds ignore
   unknown keys and use the enum default.

## Adding a typed parameter

1. Register it in `FeatureParams` (`FeatureParam.kt`) with the narrowest type and constraints:
   `BoolParam`, `IntParam`, `LongParam`, `DoubleParam`, `StringParam`, `EnumParam`, `StringListParam`,
   `JsonParam` (escape hatch, capped).
2. Read it through `FeatureFlags.value(param)`; it falls back to the default on missing/invalid data.
3. Add a test for the default, a valid remote value, and an out-of-range value.
4. Add it to the inventory with a unit and validation rule.

## Evaluation precedence

1. **Mandatory update** (app shell blocks)
2. **Maintenance** (app shell blocks)
3. **Kill switch** (`kill.<key>` or `rule.killSwitch`) — cannot be bypassed by debug overrides
4. **Debug override** — `BuildConfig.DEBUG` only
5. **Version / platform / channel / allowlist / prerequisites / rollout**
6. **Compile-time default**

Global safe mode (`kill.global`) disables only `networkBacked` features; local screens remain usable.

## Targeting rules

`FeatureFlagRule`: `enabled`, `rolloutPercentage` (0–100), `allowlist`, `prerequisites`,
`killSwitch`, `minVersionCode`, `maxVersionCode`, `platforms`, `channels`.
- Rollout is deterministic per `anonymousId + key`; reinstall re-buckets.
- Version bounds apply only when the client sends `versionCode`; old builds pass.
- Channel restrictions apply only when the client sends a channel; old builds pass.
- Allowlist matches raw anonymous IDs or `uid:<hash>`; it force-enables and bypasses prerequisites.
- Cycles are rejected by the engine and must be rejected by the backend.
- Unknown keys are ignored; old clients never crash on new config.

## Admin access and roles

The launch scope has one role: `admin`.

- `/v1/admin/*` requires a verified Firebase ID token with revocation checking. `AUTH_DEV_MODE`
  always rejects admin routes.
- Authorization resolves in this order: an active `admin_roles` row admits; a revoked row blocks
  even if the token still carries an `admin` claim; a token claim admits only when no row exists
  (bootstrap path).
- `POST /v1/admin/roles` with `{"uid":"<firebase-uid>"}` grants/reactivates.
  `DELETE /v1/admin/roles/{uid}` revokes and leaves a tombstone. `GET /v1/admin/roles` lists all
  managed roles. Every mutation writes an `audit_log` row (`admin.role.grant` / `admin.role.revoke`).
- First admin or lockout recovery: run the bootstrap script against the same database:
  `DATABASE_URL=... scripts/grant_admin.sh <firebase-uid>` (`--revoke`, `--list` also supported).
  The script writes the role and audit entry directly, so it works before any admin exists.
- `PUT /v1/admin/registry/{key}` creates or updates a flag/value definition; `kind` and `type` are
  immutable for an existing key, and every write is audited (`registry.upsert`).
- Drafts: `GET/PUT/DELETE /v1/admin/config/draft` store one validated draft per env with the
  published revision it was based on (`expectedRevision`, 409 when stale). `POST /v1/admin/config/preview`
  returns `{valid, errors, diff}` without persisting. Publish/rollback consume the draft atomically;
  save/discard are audited (`config.draft.save` / `config.draft.discard`).

## Wiring and cache

- `/v1/content/config` sends `schemaVersion`, `revision`, `flags` (legacy), `rules`, `values`,
  `killSwitches`, `maintenance`, `updatePolicy`.
- The client sends `X-App-Version-Code`, `X-App-Version-Name`, `X-App-Platform`, `X-App-Channel` and
  `If-None-Match`.
- `304` keeps the cache; a valid empty config clears rules; invalid config/network failure keeps the
  last-known-good cache. Cache replacement is atomic and revision-aware.

## Test checklist

- default, remote enable, remote disable
- kill switch beats debug override
- global safe mode only hits network-backed features
- rollout 0/100 + deterministic bucket
- allowlist, prerequisites, cycle rejection
- min/max versionCode, platform, channel, unknown-channel compatibility
- typed value default/valid/invalid
- `304`, valid empty, invalid schema, offline failure
- feature gate changes visible behavior

## Debug tools

Debug builds expose **Settings → Developer tools**: per-flag overrides, reset, test events, deep-link
simulation, and (planned) copy-anonymous-ID. Release builds have no override path.
