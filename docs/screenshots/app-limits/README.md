# App Limits — screenshot set

Captured on 24 Nov 2026 from the `feature/app-limits` debug build on the connected
Samsung SM-X115 (Android 16, 800 × 1340 portrait / 1340 × 800 landscape).

`Feature.APP_GATE` is enabled through a local debug override. The Home discovery-card
captures use three demo rules (Instagram, YouTube, Discord); the no-limits captures
were taken after those rules were removed. All screenshots use the current debug build.

| File | State |
| --- | --- |
| `app_limits_empty_forest.png` | No-limits state, Forest theme: hero, popular apps and How it works |
| `app_limits_empty_ocean.png` | No-limits state, Ocean theme |
| `app_limits_empty_phone.png` | Compact phone-width no-limits state with stacked How it works steps |
| `app_limits_editor_forest.png` | New-limit editor, Forest: Prevent, 45 min, Open pause on |
| `app_limits_editor_ocean.png` | New-limit editor, Ocean |
| `app_limits_permissions_forest.png` | Permission-needed cards above the rules list, Forest |
| `app_limits_permissions_ocean.png` | Permission-needed cards above the rules list, Ocean |
| `app_limits_list_forest.png` | Populated rules list with monitoring active, Forest |
| `app_limits_list_ocean.png` | Populated rules list, Ocean |
| `home_app_limits.png` | Home discovery card, Forest theme, 600 dp tablet layout |
| `home_app_limits_ocean.png` | Same card, Ocean theme |
| `home_app_limits_phone.png` | Compact phone-width Home card with Manage below the app chips |
| `app_limit_open_pause.png` | Five-second open-pause overlay before YouTube |
| `app_limit_nudge.png` | Nudge overlay with usage, Pause & focus, Snooze and Continue anyway |
| `app_limit_gate.png` | Hard gate (Prevent) overlay without a continue action |
| `app_limits_limit_reached.png` | Limit-reached state with red progress and “Limit reached today” |

Not covered yet: Ocean Light/White polish, 200% text, RTL, reduced motion and TalkBack passes.
