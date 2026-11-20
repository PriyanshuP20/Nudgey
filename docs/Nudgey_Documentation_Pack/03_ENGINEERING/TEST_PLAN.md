# Test Plan

Version 3.0 | Updated 17 November 2026

## 1. Strategy

Layers:

- Pure unit tests for domain logic and controllers.
- Android host tests for KMP modules.
- Backend integration tests against embedded PostgreSQL.
- Compose UI tests for critical flows (planned).
- Device and OEM manual tests.
- Privacy, security, accessibility, and performance review.

Priorities: session correctness, data integrity, permission fallbacks, accessibility, sync, and
export/delete safety.

## 2. Current automated coverage

| Area | Tests |
|---|---|
| `:core:auth` | `AuthModuleTest`, `DefaultAuthRepositoryTest` |
| `:core:data` | `PostRepositoryImplTest` |
| `:core:designsystem` | `DefaultThemeControllerTest`, `ThemeAssetsTest` |
| `:core:featureflags` | `DefaultFeatureFlagsTest` |
| `:core:localization` | `DefaultLocaleControllerTest` |
| `:core:navigation` | `DefaultDeepLinkResolverTest` |
| `:feature:focus` | `FocusSessionManagerTest`, `BreakSessionManagerTest`, `FocusStatsCalculatorTest`, `FocusViewModelTest` |
| `:feature:activities` | `ActivityContentAssemblerTest`, `ActivityFiltersTest`, `ActivitySessionManagerTest` |
| `:feature:notifications` | `NotificationsStateTest` |
| `:app` | `ExampleUnitTest` |
| `backend/` | `BackendIntegrationTest` (30 integration tests: migrations/content, auth/serialization/sync, content revisions, notifications/internal jobs, account deletion, admin roles/registry/drafts/publish/rollback, force-update/maintenance, device token rebinding) |

Current baseline: **178 Android host tests**, **19 app unit tests**, and **30 backend integration
tests**, all passing on 21 November 2026.

## 3. Commands

```bash
# Android host tests (all KMP modules)
./gradlew testAndroidHostTest --rerun-tasks

# App JVM unit test
./gradlew :app:testDebugUnitTest

# Build/install
./gradlew :app:assembleDebug
./gradlew :app:installDebug

# Backend integration suite (embedded PostgreSQL)
cd backend && ./gradlew test --rerun-tasks
```

Localization and hardcoded-text checks are part of the CI workflow definition. CI is not currently
the release gate; run the commands locally until it is restored.

## 4. P0/P1 scenarios

| ID | Scenario | Expected result | Status |
|---|---|---|---|
| TC-001 | Fresh install | Value proposition shown; no permission requested | Implemented |
| TC-002 | Skip onboarding | N/A — carousel has CTA, no skip | Partial |
| TC-003 | Select goal | Goal persists after restart | Planned (goal selection not built) |
| TC-004 | Start session | Exactly one RUNNING session exists | Implemented |
| TC-005 | Rapid double tap Start | No duplicate active sessions | Implemented |
| TC-006 | Pause/resume | Paused time is not counted as active | Implemented |
| TC-007 | Complete session | One completion record; summary updates once | Implemented |
| TC-008 | Early end | Ended early; no shame copy; not counted complete | Implemented |
| TC-009 | Process recreation | State reconciles from persisted timestamps | Implemented |
| TC-010 | Reboot during session | No phantom elapsed duration; recovery verified | Partial |
| TC-011 | Offline operation | Core flows work; cached content fallback | Partial |
| TC-012 | Empty progress | Empty state with next action | Implemented |
| TC-013 | Delete data | Local data and preferences cleared | Implemented |
| TC-014 | Export data | User-controlled JSON export | Implemented |
| TC-015 | Usage access denied | Manual focus works; no crash/nag loop | Planned |
| TC-016 | Usage access granted | Aggregates correct for range | Planned |
| TC-017 | Permission revoked | App detects on resume and shows fallback | Implemented |
| TC-018 | Reminders off | No scheduled focus reminders | Partial |
| TC-019 | Notification denied | App works and explains status | Implemented |
| TC-020 | Timezone change | Day buckets recompute without duplicates | Partial |
| TC-021 | Dynamic font | Essential actions remain usable | Partial |
| TC-022 | TalkBack | Labels, order, and actions understandable | Partial |
| TC-023 | Themes | Contrast and selected states clear across all seven themes | Implemented |
| TC-024 | Analytics opt-out | Telemetry flag disables events | Partial |
| TC-025 | Network inspection | No unexpected session/usage data | Partial |
| TC-026 | Storage migration | Existing data preserved | Partial |
| TC-027 | Repeated completion | Exactly one completion stored | Implemented |
| TC-028 | Small screen (320 dp) | No horizontal overflow | Partial (website verified; app tablet tested) |
| TC-029 | OEM battery management | Timer remains accurate within documented limits | Partial |
| TC-030 | Uninstall/reinstall | Backup behavior matches policy | Partial |

## 5. Device matrix

- Minimum supported API 29.
- Current Android release.
- Pixel or AOSP-like device.
- Samsung device.
- Xiaomi/Redmi or another OEM with aggressive background restrictions.
- 320 dp width and large-screen/tablet checks.
- At least one low-memory/mid-range physical device.

Last full device smoke test (2026-11-17): Samsung SM-X115, Android 16 / API 36, 800×1340. Flows covered:
onboarding, Home, Focus start/pause/end, Activities list/detail/session/end, Missions, all Progress
tabs, Notifications, Settings, all seven themes, and persistence after force-stop.

Release smoke test (2026-11-21): signed `1.0.0` (`versionCode 3`) release APK on the same device —
cold launch, Home, Settings, Progress; no FATAL/ANR. The full instrumentation re-run that day was
blocked by the tablet sleeping on the lock screen.

## 6. Defect severity

- P0/blocker: data loss, privacy leak, broken session state, crash on core path.
- P1/high: major flow broken, permission fallback broken, inaccessible core action.
- P2/medium: visual or secondary feature defect with a workaround.
- P3/low: polish issue.

## 7. Release gate

No release while any P0 test is failing, any critical/high defect is open, Play App Signing/upload
certificate is unconfirmed, or privacy disclosures do not match the binary.
