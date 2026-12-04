# Home App Limits discovery card — short design

Date: 2026-11-28
Branch: `feature/ui-ux-improvements` (from `development`)

## Intent

Users cannot tell that Nudgey supports app limits until they find the Settings entry and create a rule. Show the capability on Home as a discovery card from the first launch, and remove the low-value "How are you arriving?" check-in card for now.

## Goals

- Show the App Limits card on Home whenever `Feature.APP_GATE` is enabled, even with zero rules or missing permissions.
- Keep the existing count/usage content when rules do exist.
- Hide `HomeCheckInCard` on Home in both phone and wide layouts.
- Place the App Limits card below the Start Break/Focus card and the two stat cards on phone.

## Non-goals

- No change to the App Limits screen, rule engine, permissions or notifications.
- No new strings or visual redesign of the card itself.
- No restructuring of the wide two-column layout into one column.

## Approaches considered

1. **Reuse `appLimitsCount > 0` as the visibility signal.** Rejected: it cannot distinguish "flag off" from "flag on but no rules", which is exactly the discovery case.
2. **Pass an explicit `appLimitsEnabled` flag from `NudgeyApp` to `HomeScreen`.** Chosen. `appLimitsCount` remains the data payload; the flag controls visibility.
3. **Restructure the wide layout into a single column.** Rejected as out of scope; keep the existing columns and put the card after `FocusCard` in the left column.

## Design

- `NudgeyApp`: pass `appLimitsEnabled = appGateEnabled` into `HomeScreen` alongside existing app-limits props.
- `HomeScreen`: add `appLimitsEnabled: Boolean = false`; render `HomeAppLimitsCard` when `appLimitsEnabled`, regardless of count.
- Remove both `HomeCheckInCard` call sites from `HomeScreen` (wide and narrow); keep the composable definition for later restoration.
- Phone order: Header → Intro → FocusCard → HomeStats → HomeAppLimitsCard → TideReset (if any) → HomeActivities.
- Wide layout: Header → two columns; left = Intro → FocusCard → HomeAppLimitsCard, right = HomeStats → TideReset → HomeActivities.
- Preserve existing test tags (`home_app_limits`, `home_scroll`, etc.) and click behaviour.

## Constraints

- Compose Multiplatform `commonMain`; no Android-only APIs.
- Feature flag remains off by default; live remote config currently has it on.
- Existing accessibility/theme tokens and localization must be reused.

## Verification

- `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, `:app:lintDebug`.
- Instrumented Home/Accessibility tests on the connected SM-X115.
- On-device visual check with Maestro: flag on + zero rules shows the card in the new position; check-in card absent.
