# Screenshot Registry

Latest verified screenshots of Nudgey screens, captured from the connected device.

Device: Samsung SM-X115 (Android 16, 800 x 1340) for the refreshed Phase 1 captures; earlier captures are from LG Wing (LM-F100, Android 13, 1080 x 2460). The 2026-11-17 device smoke test used the SM-X115 and verified all seven themes, but this registry still contains Forest captures unless a screen is explicitly noted otherwise.

| Screen | File | Notes |
|---|---|---|
| Splash | `splash.png` | Custom full-screen splash: leaf background, glass medallion around the Mindful Pause icon, “A little more you” |
| Value proposition 1 | `value_props_1.png` | “Less mindless scrolling. More life.” — glass page indicator and pager arrow |
| Value proposition 2 | `value_props_2.png` | “Real activities. Real progress.” — glass page indicator and pager arrows |
| Value proposition 3 | `value_props_3.png` | “Small changes. A brighter you.” — glass page indicator |
| Home | `home.png` | Dark emerald Home with atmospheric forest art, glass header controls/stat/activity cards, breathing focus-card glow, and KMPLiquidGlass floating nav |
| Focus in progress | `focus_in_progress.png` | Full-screen focus timer, progress ring, optional controls, glass close, and quote |
| Focus completed | `focus_completed.png` | Completed focus state with sapling art, real session stats, glass stats card, and Continue |
| Settings | `settings.png` | Dark forest settings with backdrop-sampled glass sections, glass icon tiles, and glass dialogs |
| Profile | `profile.png` | Dark forest profile with glass stats, Focus Tree, quote, and journey sections |
| Progress — Overview | `progress_overview.png` | Level/XP tree, period metrics, Time/Sessions chart, and session-backed insights; backdrop-glass cards and tab/date chrome |
| Progress — Focus Time | `progress_focus_time.png` | Time metrics, Daily/Weekly/Monthly chart, duration breakdown, and focus insights; backdrop-glass cards and segmented chrome |
| Progress — Streak | `progress_streak.png` | Current/longest streak metrics, month calendar, milestones, and consistency insights; backdrop-glass cards |
| Progress — Goals | `progress_goals.png` | Daily/weekly/monthly goal summaries, goal list, categories, and persisted goal management; backdrop-glass cards |
| Notifications — permission denied, populated | `notifications_permission_denied_feed.png` | Glass permission banner above persisted reminder/update/tip history, glass filter chips, and actions |
| Notifications — permission denied, empty | `notifications_permission_denied_empty.png` | “Stay in the loop” permission state with glass back control, benefits, Enable, and Maybe later |
| Notifications — permission granted, populated | `notifications_granted_feed.png` | Today/Yesterday grouped feed with categories, unread state, actions, overflow, mark-all/clear |
| Notifications — permission granted, empty | `notifications_granted_empty.png` | “All caught up!” state with activity recommendations |
| Activity landing | `activity_landing.png` | “Try something instead” discovery: glass search, categories, featured activity, glass pills, glass back/favorite controls, and saved state |
| All activities | `activity_all.png` | Searchable library with glass search/pills, duration/category filters, sorting, result count, favorites, and two-column grid |
| Activity details | `activity_detail.png` | Walk details: hero, glass controls/pills, glass metrics, Why it helps, Steps, and pinned glass Start dock |
| Activity details — scrolled | `activity_detail_steps.png` | Same details route scrolled to the steps/tips with the glass sticky top bar and pinned Start dock |
| Activity session | `activity_session.png` | Mindful activity timer with progress ring, pause/resume, glass guidance panel, and End dialog |
| Activity completed | `activity_completion.png` | Success reveal, actual duration, glass completion metrics, activity streak, and Done / Find another |
| Missions | `missions.png` | Dark forest mission dashboard: level/XP, tab filters, session progress, rewards, and completed states; backdrop-glass level card and glass back/help controls |
| Mission detail | `mission_detail.png` | Daily mission detail: reward, progress, three-step guide, why-it-matters card, and pinned glass Start Focus dock |
| Focus Mode settings | `focus_mode_settings.png` | Backdrop-sampled glass sections, selection pills, steppers, behavior toggles, and About card |
| Focus notification — active | `notification_focus_active.png` | Expanded custom notification with remaining time, progress, Pause, and End Session |
| Focus notification — paused | `notification_focus_paused.png` | Paused custom notification with Resume and End Session |
| Focus notification — completed | `notification_focus_completed.png` | Completed custom notification with session summary, View Progress, and Start Another |
| Mindful break notification | `notification_mindful_break.png` | Custom reminder with stacked-stone art, Start Focus, and Dismiss |

> **Pending refresh:** `focus_completed.png`, `activity_completion.png`, and the Focus error state
> still predate the latest glass/theme passes. Ocean, White, and Dark theme screen sets are not yet
> represented in this registry. Re-capture after a full timed-session/error-state run and per-theme
> pass; do not treat older files as current theme evidence.

## Update policy

- One stable file per screen, named `<screen>.png`. Tabbed screens may use one stable file per tab state.
- When a screen changes, replace its existing file with a fresh capture. Do not add dated copies or
  keep superseded images.
- Add a new file when a new screen is developed.
- Capture after installing the current debug build on a physical device.
- Keep the registry table in sync when files are added or renamed.

## Feature QA evidence

- Living Forest, 23 Nov 2026: [`living-forest-qa/`](living-forest-qa/README.md) — 25-tree QA world,
  detail/collection/lighting states, clean-install Oak · Seed state and the known prototype halo
  artifact.

## Capture commands

```bash
./gradlew :app:installDebug
adb shell am force-stop com.littlebridge.nudgey
adb shell am start -n com.littlebridge.nudgey/.MainActivity
adb exec-out screencap -p > docs/screenshots/splash.png
```

For screens after startup, navigate to the screen, then:

```bash
adb exec-out screencap -p > docs/screenshots/<screen>.png
```

To inspect notification states in a debug build:

```bash
adb shell am broadcast -n com.littlebridge.nudgey/.focus.notification.FocusNotificationPreviewReceiver \
  --es state active   # active | paused | completed | break | clear
```

To replay the first-run value-proposition carousel:

```bash
adb shell run-as com.littlebridge.nudgey rm -f shared_prefs/nudgey_onboarding.xml
```
