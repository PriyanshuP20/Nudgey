# Minimal Focus Screen — Design

**Goal:** Make the focus session screen calm and timer-first by removing non-essential chrome, while keeping the two optional focus helpers available from Settings → Focus Mode.

## Focus screen (READY / RUNNING / PAUSED)

Keep:
- Top-left close button (`X`, closes / asks to end a running session)
- Timer ring: time + `FOCUS TIME` / `PAUSED` state label
- Intention pill only when the session has an intention
- One primary circular Start / Pause / Resume button (`focus_pause_resume`)
- `End session` only while a session is running or paused (hidden in READY)

Remove:
- Nudgey logo, `FOCUS MODE` eyebrow, “Time for yourself.” headline, subtitle
- Session rhythm preset chips
- Controls legal note
- Daily motivational quote card
- Bottom dock with Block notifications / Keep me in focus toggles and their permission hints

Unchanged: break screen, completion screen, theme backgrounds/ambient layers, timer ring art, session/break/completion behaviour, and all existing test tags/semantics (`focus_close`, `focus_pause_resume`, `focus_timer_ring`, `focus_state_label`, `focus_timer_pane`, `focus_controls_pane`, `focus_end_session`).

Layout: header becomes just the close button; the centered column holds intention pill → ring → primary button → optional End session. Portrait uses `heightIn(min = viewportHeight)` + vertical centering inside the existing scroll container so 200% font still scrolls. Landscape/book/tabletop keep the timer pane / controls pane split.

## Optional helpers move to Settings → Focus Mode

A new “Focus session controls” section with two switches (same titles as before):

1. **Block notifications** — new local-only preference `FocusPreferences.blockNotifications` (default `false`; not in sync/backend payload, preserved across remote preference applies like volume). When enabled and Do Not Disturb access is granted, starting/resuming a focus session silences non-priority alerts; existing completion/end-session paths continue to restore the previous filter. Tapping on without DND access shows the existing permission dialog (Open settings → system DND access).
2. **Keep me in focus** — existing `FocusPreferences.keepMeInFocus` preference. Tapping on without notification permission shows the existing notification permission dialog (Open settings → app notification settings). FocusViewModel already reads this preference at session start and starts the reminder service; completion/end resets it as before.

The Settings screen refreshes permission flags on `ON_RESUME` so returning from system settings reflects the real state.

**Cleanup:** the Focus-screen-only toggle/permission state and ViewModel methods are removed; the now-dead “Show motivational quotes” settings row is removed while the preference field remains for data/sync compatibility.

## Constraints

- No new behavior for Fire/plain themes; all existing instruments remain untouched.
- No new strings beyond two description strings (EN/HI/ES) for the moved Settings rows; reuse existing permission dialog strings.
- Host tests cover preference round-trip and FocusViewModel block-notifications/keep-me-in-focus behaviour; instrumented focus suites and LM-F100 captures verify the minimal screen and Settings section.
