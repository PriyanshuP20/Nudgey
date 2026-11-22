# Living Forest — Privacy & Policy

## 1. Summary

The Living Forest is a **local-only visual projection of focus history**. It adds no permissions, no
network calls, no third-party SDKs and no new personal data collection. The only new data is a small
derived ledger of completed focus sessions, tree credits and completed trees, stored in the existing
on-device SQLDelight database.

## 2. Data inventory

| Data | Source | Purpose | Storage |
| --- | --- | --- | --- |
| Focus session ID | Existing `focus_completed_session` | Idempotent credit | `forest_event.session_id` |
| Focused seconds | Existing completed session duration | Time bank | `forest_event.focused_seconds`, account banks |
| Completion timestamp | Existing completed session | Ordering, tree dates | `forest_event.ended_at_epoch_ms`, tree rows |
| Session credit | Derived (completed + ≥5 min) | Dual-gate growth | `forest_account`, tree allocations |
| Tree index/species/dates | Derived | Permanent collection | `forest_tree` |
| Rule version/snapshot | App code | Reproducible growth | `forest_rule_snapshot` |
| Derived totals/banks | Derived | UI and carryover | `forest_account` |

No app usage/screen-time data, contacts, location, device identifiers, advertising IDs, installed
app list, notification content or health data is used.

## 3. Permissions

**No new Android permissions.** The feature does not use:

- Usage Access (`PACKAGE_USAGE_STATS`)
- Display over other apps (`SYSTEM_ALERT_WINDOW`)
- Accessibility services
- Exact alarms
- Location, camera, microphone, contacts or storage
- Foreground services or background workers

It runs entirely in the existing app process and DB. The existing focus timer and its permissions
are unchanged.

## 4. Network and third parties

- No network requests are made for forest growth, storage, rendering or analytics.
- No third-party analytics, ads, crash-reporting payloads or remote assets are added.
- Assets are bundled in the APK/AAB, not fetched at runtime.
- Remote feature flags may gate visibility, but must not receive forest history or session IDs.

## 5. User controls

| Control | Behavior |
| --- | --- |
| `Feature.LIVING_FOREST` kill switch | Hides UI and stops projection; does not delete trees |
| Theme switch | Forest UI hides outside Forest; data remains |
| Export data | Existing JSON export includes forest account/trees/events or a reproducible summary |
| Delete local data | Existing delete-all clears all forest tables atomically |
| Account deletion | Existing account/data deletion path clears forest data with the rest |
| App uninstall | Local forest is removed with app data, like focus history |
| No individual tree deletion | Intentional in V1; global deletion is the only removal path |

Export and delete must be verified with tests; the UI must not claim data is deleted while forest
rows remain.

## 6. Telemetry

- **V1 recommendation: no new telemetry events.** Forest value is local and the feature should not
  send session-level data.
- If product analytics are later required, only opt-in aggregate events such as
  `forest_tree_completed` (count) or `forest_view_opened`, with no session IDs, exact timestamps,
  durations or species-level history tied to a user.
- Do not send the ledger, tree list or focus durations to a server in V1.
- Do not use forest data for advertising or cross-app tracking.

## 7. Account and sync

- V1 is **single local profile**: `owner_id = "local"`.
- The local forest is not part of the sync outbox; no backend endpoint is added.
- If the existing focus-session sync imports completed sessions, the local projector may catch up on
  that device. It must not claim cross-device forest continuity.
- A future authenticated multi-device forest would require:
  - a privacy-policy update,
  - authenticated owner/server ordering,
  - idempotent event IDs and conflict rules,
  - user consent/export/delete coverage,
  - a separate technical design and security review.
- Do not silently merge two local forests by summing totals.

## 8. Security and integrity

- Data lives in the existing app-private SQLDelight database (`allowBackup=false` already set in the
  app manifest; verify before release).
- No secrets, tokens or PII are stored in forest tables.
- The projector is the only writer; it uses a Mutex + DB transaction.
- Duplicate session IDs cannot double-award. Conflicting payloads are rejected and logged locally
  without data loss.
- Corruption/transaction failure must preserve the DB and offer Retry; never auto-reset progress.
- Asset files are app-bundled and read-only; no dynamic code or remote asset loading.

## 9. Play Store policy

- No new sensitive/restricted permissions, so no new Play permission declaration is required for this
  feature.
- The feature is a wellbeing/progress visual, not a medical or therapeutic claim. Copy must avoid
  diagnosis/treatment claims.
- No gambling, loot boxes, paid random rewards, public competition or ads.
- Tree art is original generated/procedural; verify provenance and licensing. Do not use third-party
  copyrighted game art or characters.
- The app's existing privacy policy and Data Safety form should mention local focus history and
  derived progress if they enumerate data types. Forest data is a local derivation of data already
  disclosed.
- If cloud forest sync is added later, update the Data Safety form, privacy policy and consent flows
  before shipping.

## 10. Risk register

| Risk | Mitigation |
| --- | --- |
| Users think trees can die/decay | Never implement decay; copy says “permanent”; detail sheet reassures |
| Backfill appears to “demote” old levels | One-time explainer; no lost focus history; no “reset” language |
| Forest data survives delete-all | Add forest tables to `SqlDelightUserDataManager` and test |
| Duplicate credit from sync/import | Stable session IDs + unique `forest_event` PK + projector tests |
| Hidden telemetry leaks durations | No events in V1; aggregate-only policy if added later |
| Art provenance challenge | Keep manifest/source provenance; legal review before release |
| Performance/battery regression | Home static; scene only on dedicated screens; budgets and device tests |

## 11. Acceptance checklist

- [ ] No new permissions in the merged manifest.
- [ ] No new network calls, SDKs or remote assets.
- [ ] Forest data included in export and delete-all tests.
- [ ] Feature-off leaves data intact but invisible; no hidden writes.
- [ ] No session IDs/durations in analytics.
- [ ] `allowBackup=false` verified for release.
- [ ] Art provenance recorded and approved.
- [ ] Copy avoids medical/competitive/death language.
