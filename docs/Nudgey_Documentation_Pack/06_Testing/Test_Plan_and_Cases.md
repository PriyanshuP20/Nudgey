# Test Strategy and Test Cases
## Unscroll MVP

## 1. Test strategy
Test layers: pure unit tests, Room/DataStore integration tests, Compose UI tests, device/manual tests, privacy/security review, performance checks. Prioritize session correctness, data integrity, permission fallbacks, accessibility, and delete/export behavior.

## 2. Entry / exit criteria
Entry: build installs; test data reset documented; feature flags known.
Exit: all P0 tests pass; no open critical/high defect; privacy disclosures match behavior; release checklist signed off.

## 3. Test cases
| ID | Priority | Scenario | Steps | Expected result |
|---|---|---|---|---|
| TC-001 | P0 | Fresh install | Install, launch | Welcome shown; no permission requested |
| TC-002 | P0 | Skip onboarding | Tap skip | Today screen works with General defaults |
| TC-003 | P0 | Select goal | Choose Study | Goal persists after restart |
| TC-004 | P0 | Start session | Tap Start once | One RUNNING session exists |
| TC-005 | P0 | Rapid double tap | Tap Start repeatedly | No duplicate active sessions |
| TC-006 | P0 | Pause/resume | Start, pause, wait, resume | Paused time not counted as active focus |
| TC-007 | P0 | Complete session | Complete valid session | One completion record; summary updates once |
| TC-008 | P0 | Early end | End before threshold | ENDED_EARLY; no shame copy; not counted completed |
| TC-009 | P0 | Process recreation | Start, background/kill/reopen | State reconciled per documented timer policy |
| TC-010 | P0 | Reboot during session | Start, reboot, reopen | Safe recovery; no phantom elapsed duration |
| TC-011 | P0 | Offline operation | Disable network | Core flows remain functional |
| TC-012 | P0 | Empty progress | New install, open Progress | Empty state with next action |
| TC-013 | P0 | Delete data | Settings, confirm delete | Sessions/preferences/cache cleared; app returns to initial state |
| TC-014 | P0 | Export data | Export | User-controlled file; schema documented; no hidden fields |
| TC-015 | P0 | Usage access denied | Decline permission | Manual focus works; no crash or nag loop |
| TC-016 | P0 | Usage access granted | Grant then open insights | Aggregates appear with correct range and timestamp |
| TC-017 | P0 | Permission revoked | Revoke in system Settings | App detects on resume and shows fallback |
| TC-018 | P1 | Reminder disabled | Leave reminders off | No scheduled reminders |
| TC-019 | P1 | Notification denied | Deny notification permission | App works and explains status |
| TC-020 | P1 | Timezone change | Change timezone | Day buckets recompute without duplicate sessions |
| TC-021 | P1 | Dynamic font | Set largest font | Main actions remain usable; no clipped essential text |
| TC-022 | P1 | TalkBack | Navigate key screens | Labels/order/actions understandable |
| TC-023 | P1 | Dark mode | Switch theme | Contrast and selected states remain clear |
| TC-024 | P1 | Analytics opt-out | Disable analytics | No optional remote events emitted |
| TC-025 | P1 | Network inspection | Run MVP | No session/usage data transmitted unexpectedly |
| TC-026 | P1 | Storage migration | Upgrade previous DB version | User sessions preserved |
| TC-027 | P1 | Repeated completion | Trigger completion callback twice | Exactly one completion stored |
| TC-028 | P2 | Small screen | Use 320dp width | No horizontal overflow |
| TC-029 | P2 | OEM battery management | Lock screen/background | Timer remains accurate; documented limitations |
| TC-030 | P2 | Uninstall/reinstall | Reinstall | Behavior matches backup/data retention policy |

## 4. Device matrix
- Minimum supported API (proposed Android 8 / API 26).
- Current Android version at release.
- Pixel/AOSP-like device.
- Samsung device.
- One Xiaomi/Redmi or other OEM with aggressive background restrictions.
- 320dp width and large-screen/tablet layout checks.
- At least one physical low-memory/mid-range device.

## 5. Defect severity
P0/blocker: data loss, privacy leak, broken session state, crash on core path.
P1/high: major flow broken, permission fallback broken, inaccessible core action.
P2/medium: visual or secondary feature defect with workaround.
P3/low: polish issue.
