# App Limits — UX & Visual Design

Design intent for the Mindful App Gate. Implementation reuses the Nudgey brand system
(`docs/Nudgey_Documentation_Pack/02_DESIGN/BRAND_SYSTEM.md`) — no new palettes, typefaces or
motion curves.

## Principles

1. **Friction, not punishment.** The overlay is a pause the user controls, never a wall that
   shames them.
2. **Recovery always.** Snooze, Continue (in NUDGE mode) and the allowlist keep the user
   un-stuck.
3. **Glanceable.** Rules and remaining time read in under two seconds.
4. **Theme-native.** Every surface renders correctly in all seven themes, both brightness
   families, portrait/landscape/tablet/foldable.
5. **Device-local trust.** No usage data or app names leave the device; the UI says so.

## Information architecture

```text
Settings → App Limits ── Home card ── Post-focus row ── Insight notification
                │
        ┌───────┴────────┐
        │  Rules list    │  (usage ring, remaining, mode, edit, delete)
        └───────┬────────┘
                ├── Add/Edit rule ── app picker → mode → minutes → open pause
                └── Permission wizard (Usage Access → Overlay → Notifications)
```

## Screens & states

### 1. Setup wizard

- Step chips like the existing onboarding indicator (3 steps).
- Each permission step: themed explanation card (why + what), one primary action
  “Open settings”, a skip link, and a return-state check that advances automatically when the
  grant is detected (same pattern as the notification permission flow).
- Finish screen: “2 apps limited · 45 min total” confirmation, selection haptic.

### 2. Rules list

- Rows reuse `SettingsRow` anatomy: app icon (adaptive icon, 40 dp, circle-masked), app name,
  “1 h 12 m used today” caption, a small progress ring showing used/limit, trailing chevron.
- Header cards: total remaining minutes today, active-mode chips (NUDGE/PREVENT), global
  off switch.
- Empty state: `NudgeyEmptyState` with “Pick the apps that pull you in” and a single
  “Choose an app” action.
- Permission-missing states replace the list with a `NudgeyStatusBanner` + settings links.
- Kill-switch banner (visible only when the flag is off): “App Limits are paused by Nudgey.”

### 3. Home card

- Slim glass card under the check-in: “3 apps limited · 1 h 20 m left today”, tap → App Limits.
- Progress bar uses the chart series accent (`palette.accent`).

### 4. Intervention overlay — one surface, three modes

Anatomy (top → bottom): app icon + name → headline → time used today → breathing halo →
primary actions → secondary actions.

| Mode | Headline pattern | Actions |
| --- | --- | --- |
| **Open pause** | “One deep breath before {App}” | Breathe (10 s) · Skip |
| **Nudge (limit reached)** | “You’ve spent {time} in {App} today” | Pause & focus · Snooze 5 m · Continue anyway |
| **Gate (PREVENT)** | “{App} is paused for today” | Pause & focus · Snooze 5 m (Continue removed or hold-to-confirm) |

- Overlay: full-screen scrim (`palette.screenOverlayBottom`), centered glass card
  (`nudgeyStaticGlass`), scale+fade entrance with the motion tokens.
- Breathing: reuse the Tidal Pause halo; reduced motion swaps the animation for a static
  “Breathe” chip.
- “Continue anyway” in NUDGE is a text button, clearly secondary. In PREVENT, if hold-to-confirm
  ships, it is a 1.5 s press-hold button with a progress fill and a destructive-confirmation
  haptic (`DESTRUCTIVE_CONFIRM`).
- After any intervention, the app closes the overlay and lets the target app resume; the event
  is logged locally.

### 5. Notifications

- “10 minutes left”, “Limit reached”, digest line and weekly insight all use the existing
  themed notification chrome. Copy is plain and kind (“A little check-in…”, never “You failed”).

## Visual language

- **Color:** app accent + `onAccent` for primary actions; danger reserved for PREVENT confirm.
  Icons: `Timer`/`HourglassEmpty`, `Shield`, `VisibilityOff`, `Tune`.
- **Type:** `titleSmall`/`labelMedium` for rows, `displaySmall` for the overlay headline,
  `bodyMedium` copy — same tablet scale via `Typography.forTablet()`.
- **Spacing & radii:** standard `NudgeySpacing` scale; chips `heightIn(min = 44.dp)`,
  pill shape; cards `RoundedCornerShape(NudgeyRadius.XLarge)`.
- **Motion:** entrances `nudgeyTween(NudgeyMotion.Fast)`, breathing ring on the ambient
  duration, haptics `SELECTION` for actions and `BREATH_CUE` for the pause.
- **States:** hover (rows), pressed (chips scale 0.97), focus ring via `nudgeyFocusRing`,
  disabled (Save in the editor until valid).

## Accessibility

- TalkBack order on the overlay: app name → time used → headline → breathing → actions.
- Time text uses a polite live region when it changes.
- All actions ≥ 48 dp; labels never icon-only (tooltips via `NudgeyTooltip`).
- 200% font: overlay copy wraps, actions stack; wizard and list follow the existing large-text
  pass rules.
- RTL: mirrored icons/chevrons; time axis stays LTR.
- Reduced motion: no halo animation; overlay crossfades only.

## Localization & copy rules

- Strings live in `core/localization` (en/es/hi). No blame language (“addicted”, “wasted”).
- App names are shown as-is (system labels, not translated).

## Handoff checklist for implementation

1. All new colors/typography come from tokens; run `motionAudit` and the contrast suite.
2. Overlay must draw under `WindowInsets.safeDrawing` and above the 3-button nav bar.
3. The wizard must handle Android 15 restricted settings for sideloaded builds (show a
   “Settings → Apps → App info → Allow restricted settings” hint).
4. Screenshots: phone + tablet, Forest + Ocean Light, 100%/200%, RTL, reduced motion.
