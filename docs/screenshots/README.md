# Screenshot Registry

Latest verified screenshots of Nudgey screens, captured from the connected device.

Device: LG Wing (LM-F100), Android 13, 1080 x 2460.

| Screen | File | Notes |
|---|---|---|
| Splash | `splash.png` | Custom full-screen splash: leaf background, Mindful Pause icon, “A little more you” |
| Value proposition 1 | `value_props_1.png` | “Less mindless scrolling. More life.” |
| Value proposition 2 | `value_props_2.png` | “Real activities. Real progress.” |
| Value proposition 3 | `value_props_3.png` | “Small changes. A brighter you.” |
| Home | `home.png` | Dark emerald Home with atmospheric forest art, glass header controls/stat/activity cards, breathing focus-card glow, and KMPLiquidGlass floating nav |
| Focus in progress | `focus_in_progress.png` | Full-screen focus timer, progress ring, optional controls, and quote |
| Focus completed | `focus_completed.png` | Completed focus state with sapling art, real session stats, and Continue |
| Settings | `settings.png` | Dark forest settings with backdrop-sampled glass sections, glass icon tiles, and glass dialogs |
| Profile | `profile.png` | Dark forest profile with glass stats, Focus Tree, quote, and journey sections |
| Progress — Overview | `progress_overview.png` | Level/XP tree, period metrics, Time/Sessions chart, and session-backed insights |
| Progress — Focus Time | `progress_focus_time.png` | Time metrics, Daily/Weekly/Monthly chart, duration breakdown, and focus insights |
| Progress — Streak | `progress_streak.png` | Current/longest streak metrics, month calendar, milestones, and consistency insights |
| Progress — Goals | `progress_goals.png` | Daily/weekly/monthly goal summaries, goal list, categories, and persisted goal management |
| Notifications — permission denied, populated | `notifications_permission_denied_feed.png` | Permission banner above persisted reminder/update/tip history, filters, and actions |
| Notifications — permission denied, empty | `notifications_permission_denied_empty.png` | “Stay in the loop” permission state with benefits, Enable, and Maybe later |
| Notifications — permission granted, populated | `notifications_granted_feed.png` | Today/Yesterday grouped feed with categories, unread state, actions, overflow, mark-all/clear |
| Notifications — permission granted, empty | `notifications_granted_empty.png` | “All caught up!” state with activity recommendations |
| Activity landing | `activity_landing.png` | “Try something instead” discovery: search, categories, featured activity, quick picks, and saved state |
| All activities | `activity_all.png` | Searchable library with duration/category filters, sorting, result count, favorites, and two-column grid |
| Activity details | `activity_detail.png` | Walk details at the top: hero, metrics, Why it helps, Steps, and pinned Start activity |
| Activity details — scrolled | `activity_detail_steps.png` | Same details route scrolled to the five steps and tips with the pinned action |
| Activity session | `activity_session.png` | Persistent mindful activity timer with progress ring, pause/resume, guidance, and End |
| Activity completed | `activity_completion.png` | Success reveal, actual duration, completion state, activity streak, and Done / Find another |
| Missions | `missions.png` | Dark forest mission dashboard: level/XP, tab filters, session progress, rewards, and completed states |
| Mission detail | `mission_detail.png` | Daily mission detail: reward, progress, three-step guide, why-it-matters card, and Start Focus |
| Focus Mode settings | `focus_mode_settings.png` | Backdrop-sampled glass sections, selection pills, steppers, behavior toggles, and About card |
| Focus notification — active | `notification_focus_active.png` | Expanded custom notification with remaining time, progress, Pause, and End Session |
| Focus notification — paused | `notification_focus_paused.png` | Paused custom notification with Resume and End Session |
| Focus notification — completed | `notification_focus_completed.png` | Completed custom notification with session summary, View Progress, and Start Another |
| Mindful break notification | `notification_mindful_break.png` | Custom reminder with stacked-stone art, Start Focus, and Dismiss |

## Update policy

- One stable file per screen, named `<screen>.png`. Tabbed screens may use one stable file per tab state.
- When a screen changes, replace its existing file with a fresh capture. Do not add dated copies or
  keep superseded images.
- Add a new file when a new screen is developed.
- Capture after installing the current debug build on a physical device.
- Keep the registry table in sync when files are added or renamed.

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
