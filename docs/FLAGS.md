# Feature Flags & Typed Config — Developer Guide

**Last updated:** 1 January 2027
**Scope:** `core/featureflags`, `/v1/content/config`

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
4. Update the feature-flag inventory (archived task record) with owner, default, lifecycle
   and the test name.
5. Backend/default config: add the key to the config JSON blob in
   `backend/src/main/resources/db/migration/` (or a new content revision) so
   the live config matches `Feature.kt`; old builds ignore unknown keys and use
   the enum default. Keep the backend config contract test updated.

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

## Updating remote config

There is no admin dashboard or publish API. Remote config is one JSON blob
stored as the latest `content_payloads` row for `kind = 'config'`:

1. Edit or add a migration that inserts the next config revision and updates
   `content_revisions` (see `V13__align_content_config.sql`).
2. Keep `flags` keys in 1:1 sync with `Feature.entries` (15 keys today); the
   backend integration suite pins this contract.
3. Apply with the migration role and verify `GET /v1/content/config` (revision
   and ETag advance).

## Wiring and cache

- `/v1/content/config` sends `revision`, `flags`, `killSwitches`, `thresholds`, `updatePolicy`
  (and optional `rules`/`values`/`maintenance` when present in the blob).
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
