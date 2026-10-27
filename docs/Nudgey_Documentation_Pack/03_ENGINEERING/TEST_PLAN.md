# Test Plan

Version 2.0

## 1. Strategy

Layers:

- Pure unit tests for domain logic and controllers.
- Android host tests for KMP modules.
- Compose UI tests for critical flows (planned).
- Device and OEM manual tests.
- Privacy, security, accessibility, and performance review.

Priorities: session correctness, data integrity, permission fallbacks, accessibility, and
export/delete safety.

## 2. Current automated coverage

| Module | Test |
|---|---|
| `:core:auth` | `AuthModuleTest`, `DefaultAuthRepositoryTest` |
| `:core:data` | `PostRepositoryImplTest` |
| `:core:designsystem` | `DefaultThemeControllerTest` |
| `:core:featureflags` | `DefaultFeatureFlagsTest` |
| `:core:localization` | `DefaultLocaleControllerTest` |
| `:core:navigation` | `DefaultDeepLinkResolverTest` |
| `:app` | `ExampleUnitTest` placeholder |

Coverage today focuses on the foundation. There are no tests yet for the Nudgey product loop because
it is not implemented.

## 3. Commands

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :core:auth:testAndroidHostTest \
          :core:data:testAndroidHostTest \
          :core:navigation:testAndroidHostTest \
          :core:featureflags:testAndroidHostTest \
          :core:localization:testAndroidHostTest \
          :core:designsystem:testAndroidHostTest
```

CI (`.github/workflows/ci.yml`) also checks:

- Localization key parity across `values-*`.
- Hardcoded UI text in app, feature, and design-system source.

## 4. Target P0 cases

| ID | Scenario | Expected result | Status |
|---|---|---|---|
| TC-001 | Fresh install | Welcome shown; no permission requested | Planned |
| TC-002 | Skip onboarding | Today works with General defaults | Planned |
| TC-003 | Select goal | Goal persists after restart | Planned |
| TC-004 | Start session | Exactly one RUNNING session exists | Planned |
| TC-005 | Rapid double tap Start | No duplicate active sessions | Planned |
| TC-006 | Pause/resume | Paused time is not counted as active | Planned |
| TC-007 | Complete session | One completion record; summary updates once | Planned |
| TC-008 | Early end | ENDED_EARLY; no shame copy; not counted complete | Planned |
| TC-009 | Process recreation | State reconciles per timer policy | Planned |
| TC-010 | Reboot during session | No phantom elapsed duration | Planned |
| TC-011 | Offline operation | Core flows remain functional | Planned |
| TC-012 | Empty progress | Empty state with next action | Planned |
| TC-013 | Delete data | Sessions, preferences, cache cleared | Planned |
| TC-014 | Export data | User-controlled file with documented schema | Planned |
| TC-015 | Usage access denied | Manual focus works; no crash or nag loop | Planned |
| TC-016 | Usage access granted | Aggregates show correct range and timestamp | Planned |
| TC-017 | Permission revoked | App detects on resume and shows fallback | Planned |
| TC-018 | Reminders off | No scheduled reminders | Planned |
| TC-019 | Notification denied | App works and explains status | Planned |
| TC-020 | Timezone change | Day buckets recompute without duplicates | Planned |
| TC-021 | Dynamic font | Essential actions remain usable | Planned |
| TC-022 | TalkBack | Labels, order, and actions are understandable | Planned |
| TC-023 | Dark mode | Contrast and selected states remain clear | Partial (theme exists) |
| TC-024 | Analytics opt-out | No optional remote events emitted | Planned |
| TC-025 | Network inspection | No session/usage data transmitted unexpectedly | Planned |
| TC-026 | Storage migration | Existing sessions preserved | Planned |
| TC-027 | Repeated completion | Exactly one completion stored | Planned |
| TC-028 | Small screen (320 dp) | No horizontal overflow | Planned |
| TC-029 | OEM battery management | Timer remains accurate with documented limits | Planned |
| TC-030 | Uninstall/reinstall | Backup behavior matches policy | Planned |

## 5. Device matrix

- Minimum supported API 29.
- Current Android release.
- Pixel or AOSP-like device.
- Samsung device.
- Xiaomi/Redmi or another OEM with aggressive background restrictions.
- 320 dp width and large-screen/tablet checks.
- At least one low-memory/mid-range physical device.

## 6. Defect severity

- P0/blocker: data loss, privacy leak, broken session state, crash on core path.
- P1/high: major flow broken, permission fallback broken, inaccessible core action.
- P2/medium: visual or secondary feature defect with a workaround.
- P3/low: polish issue.

## 7. Release gate

No release while any P0 test is failing, any critical/high defect is open, or privacy disclosures do
not match the binary.
