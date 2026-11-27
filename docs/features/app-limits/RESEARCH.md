# App Limits — Platform & Policy Research

Findings from Android platform documentation, Google Play policy pages and published app
precedents, as of 22 Nov 2026. Each finding is followed by the design consequence it forces.

## 1. Accessibility is now effectively unavailable for this feature

- **Android 17.2 + Advanced Protection Mode** blocks apps whose core purpose is not
  accessibility from using accessibility services (Malwarebytes, Mar 2026).
- **Play AccessibilityService API policy** requires narrower APIs where possible and reserves
  `isAccessibilityTool` for genuine assistive tools; misdeclaring it triggers the deceptive
  accessibility-tool warning.
- **Play Protect** may flag non-assistive `isAccessibilityTool` declarations.

**Consequence:** drop the Accessibility fast-path from v1 entirely. The product works with
Usage Access + overlay + polling. Accessibility can be revisited only if Play policy grants a
wellbeing exemption; even then it is gated behind its own flag.

**Precedent:** *one sec* is Play-listed with an AccessibilityService to "detect and interrupt
user-selected target apps" and states all data stays on-device — but policy is tightening, so we
do not build the roadmap on it.

## 2. Usage Access is the sanctioned way to read screen time

- `PACKAGE_USAGE_STATS` remains the public, user-grantable permission
  (`signature|privileged|development|appop`), granted in Settings → Usage access.
- New API 37 `queryAppUsageDuration(AppUsageDurationQuery)` exists but requires
  `QUERY_APP_USAGE` (`internal|role`) — not available to third-party apps. Keep
  `queryUsageStats` / `queryAndAggregateUsageStats`.
- Check the grant with `AppOpsManager.unsafeCheckOpNoThrow(OPSTR_GET_USAGE_STATS)` before every
  query; open the grant screen with `Settings.ACTION_USAGE_ACCESS_SETTINGS` and re-check in
  `onResume`.

**Quirks that must be handled:**

| Quirk | Consequence |
| --- | --- |
| Buckets are UTC-aligned; "today" must be queried as local-midnight → UTC | Compute day ranges in UTC from the device timezone |
| Aggregation is delayed (minutes) | Limits can lag slightly; combine with monitor events |
| Android R+ returns `null`/empty while the user is locked | Treat empty as "unknown", never as zero usage |
| `queryEvents` retains only a few days | Persist daily totals ourselves; don't rely on events for history |
| `getTotalTimeInForeground` vs `getTotalTimeVisible` | Use foreground time for limits (visible includes PiP/multi-window) |
| OEM variants (MIUI/OneUI/EMUI) delay or trim stats | Poll every 15–30 s and tolerate staleness |

## 3. Overlay (SYSTEM_ALERT_WINDOW) is allowed but tightly regulated

- Draw-over-other-apps is a special app access (Settings → Display over other apps) with an
  in-app rationale + settings link required (special-permission workflow).
- **Android 15:** sideloaded apps cannot grant Usage Access / overlay / accessibility until the
  user enables them under App info → Allow restricted settings. Play-installed apps are
  unaffected; test builds must document this.
- **Android 15 FGS restriction (`FGS_SAW_RESTRICTIONS`):** a background start of a foreground
  service while holding `SYSTEM_ALERT_WINDOW` requires a **visible overlay window first**.
  Order of operations: show overlay → start/refresh service.

**Consequence:** the overlay service must exist independently of the monitor, and the monitor
must not start from the background unless an overlay is visible (or it is started by a
user-visible action).

## 4. Foreground service requires specialUse + Play declaration

- Android 14+ requires a foreground service type; the monitoring loop fits only `specialUse`
  (plus `FOREGROUND_SERVICE_SPECIAL_USE` and the
  `android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE` manifest property explaining the use).
- Play Console requires: use-case description, user-impact statements, a video demonstrating the
  feature, and justification why no other type fits.

**Consequence:** before shipping the monitor, file the Play Console declaration with a demo
video. If the monitor can be replaced by periodic WorkManager + user-initiated checks, that
would avoid the FGS entirely — evaluate during P0.

## 5. Digital Wellbeing is closed

- Third-party apps cannot read or set Digital Wellbeing app timers or Focus mode; only bedtime
  screen options are exposed (Android 15 `ZenDeviceEffects`, via AutomaticZenRule).
- Android 17 ships built-in parental screen-time limits; that competes for family use cases but
  does not serve the personal nudge product.

**Consequence:** Nudgey must implement its own tracking/limits; no DW integration exists.

## 6. App discovery without QUERY_ALL_PACKAGES

- `QUERY_ALL_PACKAGES` is restricted and Play-reviewed; avoid it.
- The picker can be built from: launcher-category queries (`Intent.ACTION_MAIN` +
  `CATEGORY_LAUNCHER`), package-visibility declarations, and packages already present in Usage
  Access data (the apps the user actually uses).

## 7. Precise timing

- Avoid `SCHEDULE_EXACT_ALARM`/`USE_EXACT_ALARM` (special access + policy review). Snooze and
  midnight rollover work with inexact alarms/WorkManager.

## 8. Precedent products (market scan)

| Product | Approach | Takeaway for Nudgey |
| --- | --- | --- |
| one sec | Accessibility interruption + breathing pause | Validates the pause-first UX; relies on accessibility we are avoiding |
| AppBlock | Strict scheduling/limits | Schedule-based hard blocking is the "Prevent" mode reference |
| Freedom | Multi-device, paid | Not a v1 goal |
| Opal | Strong on iOS; Android app relies on similar OS APIs | Reinforces on-device limits over cross-device |
| Digital Wellbeing | Built-in timers close apps at limit | Our gate must be visibly gentler/more personal |

## 9. Revised decisions

1. No AccessibilityService in v1 (policy risk). Polling monitor only.
2. `PACKAGE_USAGE_STATS` + overlay + notifications + `specialUse` FGS + boot receiver.
3. UTC-correct day windows; locked-device = unknown, not zero.
4. Overlay-before-service ordering for background FGS starts.
5. App picker without `QUERY_ALL_PACKAGES`.
6. No exact alarms.
7. Play Console declarations: Usage Access rationale, overlay rationale, FGS specialUse video.
