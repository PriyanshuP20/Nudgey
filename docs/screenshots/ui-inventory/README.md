# UI Inventory Screenshot Capture

Device: Samsung SM-X115 tablet, native **800×1340 portrait**, density 213.
Theme order: **Forest, then Ocean**.
Source list: [UI_INVENTORY.md](../../UI_INVENTORY.md)

## Status

| Theme | Directory | Surfaces |
|---|---|---|
| Forest | `forest/` | **54 captured** |
| Ocean | `ocean/` | **54 captured** |

Each theme contains the same numbered set:

| # | File | Surface |
|---|---|---|
| 01 | `01_home.png` | Home |
| 02 | `02_missions.png` | Missions |
| 03 | `03_mission_detail.png` | Mission detail |
| 04 | `04_progress.png` | Progress overview |
| 05 | `05_notifications.png` | Notifications feed |
| 06 | `06_settings.png` | Settings |
| 07 | `07_settings_scrolled.png` | Settings (scrolled) |
| 08 | `08_appearance_dialog.png` | Appearance dialog |
| 09 | `09_focus_mode.png` | Focus Mode settings |
| 10 | `10_profile.png` | Profile |
| 11 | `11_focus.png` | Focus screen |
| 12 | `12_focus_end_dialog.png` | Focus end-session dialog |
| 13 | `13_home_activities.png` | Home scrolled to activities |
| 14 | `14_activities.png` | Activities landing |
| 15 | `15_activity_detail.png` | Activity detail |
| 16 | `16_activity_session.png` | Activity session |
| 17 | `17_activity_end_dialog.png` | Activity end-session dialog |
| 18 | `18_splash.png` | Splash |
| 19 | `19_value_props_1.png` | Value proposition 1 |
| 20 | `20_value_props_2.png` | Value proposition 2 |
| 21 | `21_value_props_3.png` | Value proposition 3 |
| 22 | `22_login.png` | Login |
| 23 | `23_guest_upgrade.png` | Guest upgrade |
| 24 | `24_focus_completed.png` | Focus completion |
| 25 | `25_focus_permission_dialog.png` | Focus permission dialog |
| 26 | `26_activities_all.png` | All activities |
| 27 | `27_activity_completion.png` | Activity completion |
| 28 | `28_progress_date_range.png` | Date range dialog |
| 29 | `29_progress_manage_goals.png` | Manage goals dialog |
| 30 | `30_progress_milestones.png` | Milestones dialog |
| 31 | `31_progress_month_picker.png` | Month picker dialog |
| 32 | `32_progress_tide_garden.png` | Tide Garden |
| 33 | `33_progress_info.png` | Info dialog |
| 34 | `34_progress_goal_details.png` | Goal details dialog |
| 35 | `35_settings_notifications_dialog.png` | Notifications settings dialog |
| 36 | `36_settings_dnd_dialog.png` | Do Not Disturb info dialog |
| 37 | `37_settings_language_dialog.png` | Language dialog |
| 38 | `38_settings_accessibility_dialog.png` | Accessibility dialog |
| 39 | `39_settings_about_dialog.png` | About dialog |
| 40 | `40_settings_developer_dialog.png` | Developer tools dialog |
| 41 | `41_settings_delete_account_dialog.png` | Delete account confirmation |
| 42 | `42_settings_log_out_dialog.png` | Log out confirmation |
| 43 | `43_settings_delete_local_data_dialog.png` | Delete local data confirmation |
| 44 | `44_journal.png` | Journal |
| 45 | `45_journal_dialog.png` | Journal entry dialog |
| 46 | `46_help.png` | Help |
| 47 | `47_help_article_dialog.png` | Help article dialog |
| 48 | `48_help_contact_dialog.png` | Help contact dialog |
| 49 | `49_notifications_permission_denied_empty.png` | Notifications denied (empty) |
| 50 | `50_notifications_permission_denied_feed.png` | Notifications denied (feed) |
| 51 | `51_notifications_granted_empty.png` | Notifications granted (empty) |
| 52 | `52_update_force_dialog.png` | Force update dialog |
| 53 | `53_update_soft_sheet.png` | Soft update sheet |
| 54 | `54_diagnostics_dialog.png` | Remote config diagnostics |

## Capture notes

- Guest mode throughout; no personal account data.
- Confirmations were opened and cancelled. Delete account, delete local data, and update actions were not confirmed.
- Notification permission states were produced by revoking/clearing/granting `POST_NOTIFICATIONS`.
- Update surfaces were produced with the cached update policy; no production data was changed.
- Tide Garden was opened from the Ocean Progress tree card and via `nudgey://garden` in Forest.
- Splash captures used a cold start; value propositions were replayed by clearing onboarding state.
- Value proposition screens are intentionally light in both themes.

## Rules

- Portrait only; no display overrides (native 800×1340).
- No personal account data: tablet is in **Guest** mode.
- Do not modify production data; confirmations are opened and cancelled.
- Re-capture if UI changes.
