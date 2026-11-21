# RTL readiness checklist

Nudgey ships English, Hindi and Spanish today, all LTR. `android:supportsRtl="true"` is set and the
layout uses logical `start`/`end` padding and alignment almost everywhere. This checklist records what
is already direction-safe and what to verify before adding the first RTL language (for example Arabic
or Hebrew).

## Already direction-safe

- **Onboarding tap zones** invert with `LocalLayoutDirection`: tapping the trailing side advances and
  the leading side goes back.
- **Navigation** uses `Icons.AutoMirrored.*` for back, forward, chevrons and disclosure indicators in
  Home, Activities, Notifications, Progress, Settings and Tide Garden.
- **Charts** pin the time-series plot to `LayoutDirection.Ltr`, so time always flows left → right while
  labels remain localised.
- **Row order** for settings, profile details, notification cards and activity metadata uses logical
  start/end padding rather than physical left/right.
- **Gestures**: notification swipes are start-to-end (read) and end-to-start (delete), so they mirror
  with the layout direction. The streak calendar's horizontal swipe is direction-independent (the
  accumulated drag distance selects previous/next month, not a physical side).
- **Dialogs and sheets** use symmetric insets and stacked full-width actions; no physical corner or
  side alignment depends on the reading direction.

## Verify before shipping an RTL locale

1. Run a pseudo-RTL build (`adb shell settings put global debug.layout rtl` or a `values-ar` test
   locale) and walk Home, Focus, Activities, Progress, Notifications, Settings, Profile and onboarding.
2. Check every `Canvas`/`drawBehind` that computes a side from `size.width` (Home decorations, Tide
   Garden fish, progress rings). Time/meaning that must not mirror needs an explicit LTR scope.
3. Check horizontally scrolling rows (date ranges, activity chips) for clipped first/last items.
4. Check mixed-direction copy: numerals and Latin brand names inside Arabic/Hebrew strings should use
   bidi isolation markers where the platform does not already isolate them.
5. Check keyboard traversal order: Compose follows composition order, which mirrors with the layout
   direction; confirm no explicit `traversalIndex` pins a physical side.
6. Check notification and widget layouts: `RemoteViews` does not inherit Compose layout direction, so
   mirror any start/end gravity in the XML.
7. Add an instrumentation test that wraps a representative screen in
   `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)` and asserts that the
   primary action and back affordance remain reachable and labelled.

## Out of scope today

Arabic/Hebrew translations and full bidi copy review are not part of the current release. The audit
above is the gate for adding them.
