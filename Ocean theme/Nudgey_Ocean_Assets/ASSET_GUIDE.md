# Nudgey Ocean Asset Guide — Purpose of Every Item

**Reviewed:** 17 November 2026
**Pack root:** `Ocean theme/Nudgey_Ocean_Assets`
**Items reviewed:** 93 files (89 images, 2 macOS `.DS_Store` files, `README.md`, `asset_manifest.json`)
**Source:** Crops and mockups from generated Ocean contact sheets, supplied as a prototyping/reference pack.

> This guide explains what each file is for. It does **not** claim every crop is production-ready. Read the status column before importing anything.

## Status legend

| Status | Meaning |
|---|---|
| **Prototype** | Useful crop, but must be cleaned (background removed, UI overlays cropped, or upscaled) before shipping |
| **Reference** | Full-screen or composite image; use to guide implementation, do not ship as an interactive asset |
| **Provenance** | Source sheet or manifest; keep for traceability only |
| **Housekeeping** | Non-design file; remove or ignore |

## Folder summary

| Folder | Files | Purpose |
|---|---:|---|
| `app_icons/set_01` | 10 | Five Ocean launcher/logo directions + 512 px previews |
| `app_icons/set_02` | 8 | Four alternate logo directions + 512 px previews |
| `feature_icons/set_01` | 12 | Illustrated feature/navigation icons |
| `feature_icons/set_02` | 10 | Alternate flatter feature icons |
| `illustrations/marine_life` | 6 | Transparent-style marine decorations for Progress, onboarding, empty states |
| `backgrounds/preview_options` | 4 | Low-resolution background moodboard |
| `backgrounds/cropped_scenes` | 2 | Header/footer background fragments |
| `hero_compositions` | 2 | Marketing hero composites (logo/text baked in) |
| `activities/gallery_thumbnails` | 6 | Activity card artwork |
| `activities/featured_and_quickpicks` | 5 | Featured activity and quick-pick art |
| `reference_screen_mockups` | 21 | Full-screen UI references |
| `source_contact_sheets` | 2 | Original generated sheets used for crops |

---

## Root files

| File | Type / size | Status | Purpose |
|---|---|---|---|
| `README.md` | Markdown | Reference | Pack overview, folder map, provenance, and limitations. Start here before using art. |
| `asset_manifest.json` | JSON, 30 KB | Provenance | Machine-readable inventory: source sheet, crop box, resolution, and notes for each cropped asset. Use this to regenerate or audit crops. |
| `PREVIEW_CONTACT_SHEET.jpg` | 1110×2945 | Reference | Visual index of all 56 cropped assets and the 21 screen mockups. Use to choose an asset quickly. |
| `.DS_Store` | macOS metadata | Housekeeping | Finder metadata. Not a design asset; delete or ignore. |
| `activities/.DS_Store` | macOS metadata | Housekeeping | Finder metadata. Not a design asset; delete or ignore. |

---

## App icons — `app_icons/set_01`

All five originals have transparent outer corners; 512 px versions are convenient upscales, not higher-detail sources.

| File | Size | Status | Purpose |
|---|---|---|---|
| `wave_leaf_classic.png` | 159×156 | **Prototype** | Primary Ocean launcher direction: Nudgey columns inside a curling wave with a leaf accent. Candidate for adaptive-icon foreground after padding/mask testing. |
| `breaking_wave.png` | 156×157 | **Prototype** | High-energy wave + columns. Alternative launcher or splash/store-art direction. |
| `sunset_wave.png` | 159×153 | **Prototype** | Warm sunset variant. Seasonal/alternate icon; not the default Ocean identity. |
| `reef_growth.png` | 156×154 | **Prototype** | Columns surrounded by reef and coral. Good fit for Progress/Tide Garden branding or a feature illustration. |
| `glowing_wave.png` | 160×156 | **Prototype** | Glowing wave variant. Candidate for dark-mode launcher, notification icon, or store feature graphic. |
| `upscaled_512/wave_leaf_classic.png` | 512×512 | Prototype | Import preview for design tools. No additional detail vs. the 159 px crop. |
| `upscaled_512/breaking_wave.png` | 512×512 | Prototype | Import preview. No additional detail. |
| `upscaled_512/sunset_wave.png` | 512×512 | Prototype | Import preview. No additional detail. |
| `upscaled_512/reef_growth.png` | 512×512 | Prototype | Import preview. No additional detail. |
| `upscaled_512/glowing_wave.png` | 512×512 | Prototype | Import preview. No additional detail. |

## App icons — `app_icons/set_02`

Alternate logo explorations; transparent corners, same crop/upscale caveat.

| File | Size | Status | Purpose |
|---|---|---|---|
| `bright_light.png` | 118×119 | **Prototype** | Bright white/blue columns-and-leaf mark. Candidate for a light Ocean launcher or website favicon. |
| `ocean_mint.png` | 118×116 | **Prototype** | Mint rounded-square logo. Candidate for an alternate Ocean app icon. |
| `sunset_aqua.png` | 119×118 | **Prototype** | Sunset aqua mark. Seasonal/alternate icon direction. |
| `wave_crest.png` | 119×119 | **Prototype** | Blue wave-crest mark. Strong candidate for a simplified notification/status icon. |
| `upscaled_512/bright_light.png` | 512×512 | Prototype | Import preview; no added detail. |
| `upscaled_512/ocean_mint.png` | 512×512 | Prototype | Import preview; no added detail. |
| `upscaled_512/sunset_aqua.png` | 512×512 | Prototype | Import preview; no added detail. |
| `upscaled_512/wave_crest.png` | 512×512 | Prototype | Import preview; no added detail. |

---

## Feature icons — `feature_icons/set_01`

Rich illustrated icons. Most retain an opaque navy/blue tile background, so they are best for marketing, onboarding, and large feature cards; production navigation should keep its vector icons.

| File | Size | Status | Purpose |
|---|---|---|---|
| `home.png` | 137×108 | Prototype | Home / dashboard feature art. |
| `missions.png` | 133×109 | Prototype | Missions / scroll-and-starfish feature art. |
| `progress.png` | 132×109 | Prototype | Progress / coral bar-chart feature art. |
| `settings.png` | 134×109 | Prototype | Settings / coral gear feature art. |
| `profile.png` | 136×110 | Prototype | Profile / figure-and-wave feature art. |
| `notifications.png` | 133×109 | Prototype | Notifications / bell-and-bubbles feature art. |
| `focus.png` | 134×119 | Prototype | Focus / target-and-arrow feature art. |
| `streak.png` | 130×119 | Prototype | Streak / water-flame feature art. |
| `goals.png` | 136×120 | Prototype | Goals / trophy feature art. |
| `analytics.png` | 127×120 | Prototype | Analytics / pie-and-coral feature art. |
| `calendar.png` | 129×119 | Prototype | Calendar / date-tile feature art. |
| `theme.png` | 132×120 | Prototype | Theme / artist-palette-and-coral feature art. |

## Feature icons — `feature_icons/set_02`

Alternate, simpler icon set. Same opaque-tile caveat; useful when the larger set feels too detailed.

| File | Size | Status | Purpose |
|---|---|---|---|
| `calendar.png` | 82×74 | Prototype | Compact calendar icon for schematics or small cards. |
| `do_not_disturb.png` | 88×74 | Prototype | Moon / Do Not Disturb icon. |
| `focus.png` | 86×77 | Prototype | Compact focus-target icon. |
| `focus_time.png` | 86×74 | Prototype | Clock / Focus Time icon. |
| `goals.png` | 88×77 | Prototype | Trophy / Goals icon. |
| `growth.png` | 84×74 | Prototype | Leaf / growth icon. |
| `notifications.png` | 85×77 | Prototype | Bell / Notifications icon. |
| `progress.png` | 84×77 | Prototype | Bar-chart / Progress icon. |
| `settings.png` | 85×74 | Prototype | Gear / Settings icon. |
| `streak.png` | 82×77 | Prototype | Flame / Streak icon. |

---

## Marine-life illustrations — `illustrations/marine_life`

These crops retain their source background in most cases (corners are opaque). Use them as card art or after background removal; they are ideal for Progress, onboarding, empty states, and marketing.

| File | Size | Status | Purpose |
|---|---|---|---|
| `coral_cluster.png` | 173×131 | Prototype | Colourful reef cluster. Best for Tide Garden, Progress, and activity discovery. |
| `dolphin.png` | 163×116 | Prototype | Friendly dolphin. Onboarding, welcome, or celebration art. |
| `glowing_jellyfish.png` | 154×133 | Prototype | Bioluminescent jellyfish. Ambient decoration, empty state, or notification illustration. |
| `manta_ray.png` | 175×130 | Prototype | Manta ray silhouette. Background/ambient art for login, splash, or Progress. |
| `pearl_oyster.png` | 170×139 | Prototype | Oyster with pearl. Reward, milestone, or "all caught up" empty state. |
| `sea_turtle.png` | 177×109 | Prototype | Sea turtle. Progress hero, onboarding, or marketing accent. |

---

## Backgrounds

### Preview options — `backgrounds/preview_options`

Only ~220×167 previews. Use as moodboard choices; do **not** ship as full-screen wallpapers.

| File | Size | Status | Purpose |
|---|---|---|---|
| `moonlight_at_sea.png` | 220×167 | Reference | Moonlit sea mood; candidate for a future Dark/Ocean hybrid. |
| `ocean_sunset.png` | 218×167 | Reference | Sunset mood; candidate for a warm Ocean variant. |
| `rolling_wave.png` | 219×167 | Reference | Wave-crest mood; candidate for splash/hero art direction. |
| `underwater_reef.png` | 222×167 | Reference | Reef mood; visual target for the app's Ocean backdrop. |

### Cropped scenes — `backgrounds/cropped_scenes`

Opaque background fragments, sized for headers/footers rather than full screens.

| File | Size | Status | Purpose |
|---|---|---|---|
| `ocean_floor_ripples.png` | 510×198 | Prototype | Sandy ocean-floor ripples. Footer strip, card texture, or bottom-of-screen wash. |
| `sunbeams_and_turtle_header.png` | 1024×237 | Prototype | Sunbeams + turtle header strip. Settings/Progress/hero header band after legibility scrim. |

---

## Hero compositions — `hero_compositions`

Both contain baked-in logos and text. Use as marketing layout references; never ship them as app UI or as text-bearing images.

| File | Size | Status | Purpose |
|---|---|---|---|
| `hero_01.png` | 969×817 | Reference | Ocean hero composite with logo and tagline. Reference for website/app-store hero direction. |
| `hero_02.png` | 1024×774 | Reference | Alternate hero composition with logo and underwater background. Reference for campaign art. |

---

## Activity artwork

### Gallery thumbnails — `activities/gallery_thumbnails`

Rounded transparent corners; several include a clock/time badge from the source mockup. Use for activity cards after checking/cropping the badge.

| File | Size | Status | Purpose |
|---|---|---|---|
| `cook_something_simple.png` | 297×199 | Prototype | Cooking / fruit-bowl activity card (15 min badge). |
| `go_for_a_walk.png` | 301×196 | Prototype | Beach-walk activity card (5 min badge). |
| `journal.png` | 301×199 | Prototype | Journal / coral-desk activity card (10 min badge). |
| `listen_to_music.png` | 285×196 | Prototype | Jellyfish/music activity card. |
| `read_a_book.png` | 287×199 | Prototype | Book/shell activity card (15 min badge). |
| `stretch.png` | 294×196 | Prototype | Stones/stretch activity card (5 min badge). |

### Featured and quick picks — `activities/featured_and_quickpicks`

| File | Size | Status | Purpose |
|---|---|---|---|
| `go_for_a_walk_featured.png` | 874×311 | Prototype | Wide featured activity banner (sunset walk); use in Activity discovery/featured rail. |
| `journaling_jellyfish.png` | 240×266 | Prototype | Quick-pick card: journaling with jellyfish. |
| `meditation_stones.png` | 243×266 | Prototype | Quick-pick card: meditation/stones. |
| `music_corals.png` | 240×266 | Prototype | Quick-pick card: music and corals. |
| `reading_pearl.png` | 141×266 | Prototype | Narrow quick-pick card: reading/pearl. |

---

## Reference screen mockups — `reference_screen_mockups`

Full-screen generated concepts. These are the visual source of truth for Ocean direction, but they contain baked text/data and must be rebuilt natively.

| File | Size | Status | Purpose |
|---|---|---|---|
| `activity_completion_ocean.png` | 969×1624 | Reference | Activity completion: check ring, stats, Done/Find another action. |
| `activity_details_ocean.png` | 969×1624 | Reference | Activity detail: hero art, benefits, steps, Start activity. |
| `activity_discovery_ocean.png` | 941×1672 | Reference | "Try something instead" discovery cards and featured rail. |
| `activity_session_ocean.png` | 969×1624 | Reference | Active activity timer with pause and underwater backdrop. |
| `all_activities_ocean.png` | 969×1623 | Reference | Full activity catalogue grid and category filters. |
| `focus_settings_ocean.png` | 969×1624 | Reference | Focus Mode settings: duration cards, break intervals, toggles. |
| `focus_timer_ocean.png` | 969×1624 | Reference | Full-screen focus countdown, ring, pause/end controls. |
| `guest_logout_ocean.png` | 941×1672 | Reference | Guest/logout confirmation state. |
| `home_ocean.png` | 941×1672 | Reference | Home dashboard: focus hero, stats, quick picks. |
| `login_ocean.png` | 941×1672 | Reference | Login options and Ocean-backed auth screen. |
| `missions_ocean.png` | 969×1624 | Reference | Missions: XP, daily/weekly tabs, mission rows. |
| `notification_permission_ocean.png` | 969×1624 | Reference | Notification permission explainer and enable CTA. |
| `notifications_empty_ocean.png` | 969×1623 | Reference | "All caught up" empty state with suggested activities. |
| `notifications_feed_ocean.png` | 969×1624 | Reference | Notification feed with filters and grouped items. |
| `profile_ocean.png` | 969×1624 | Reference | Profile dashboard: avatar, stats, edit action. |
| `progress_focus_ocean.png` | 969×1624 | Reference | Progress → Focus Time tab. |
| `progress_goals_ocean.png` | 969×1624 | Reference | Progress → Goals tab. |
| `progress_overview_ocean.png` | 969×1624 | Reference | Progress → Overview with Focus Tree/Tide Garden card. |
| `progress_streak_ocean.png` | 969×1624 | Reference | Progress → Streak calendar and milestones. |
| `settings_ocean.png` | 969×1624 | Reference | Main Settings list with Ocean glass cards. |
| `splash_ocean.png` | 941×1672 | Reference | Splash/logo state over underwater artwork. |

---

## Source contact sheets — `source_contact_sheets`

| File | Size | Status | Purpose |
|---|---|---|---|
| `a_high_detailed_vibrant_photoreal_stylized_illu.png` | 969×1623 | Provenance | Original generated sheet used for app icons, feature icons, marine life, and activity crops. Keep for traceability; do not ship. |
| `a_highly_detailed_vibrant_ocean_themed_mobile_a.png` | 1024×1536 | Provenance | Original mockup contact sheet used for screen references and background crops. Do not ship. |

---

## Integrated in the Ocean app

The following pack assets now drive production Ocean surfaces:

| Pack asset | App surface | Result |
|---|---|---|
| `illustrations/marine_life/coral_cluster.png` | Progress — hero, Tide Garden card, streak, Tide Garden reef | Circular coral medallion |
| `illustrations/marine_life/sea_turtle.png` | Missions — hero; Tide Garden final stage | Circular turtle medallion |
| `illustrations/marine_life/dolphin.png` | Profile — hero/medallion | Circular dolphin medallion |
| `illustrations/marine_life/pearl_oyster.png` | Notifications — all-caught-up empty state | Circular pearl-oyster medallion |
| `illustrations/marine_life/glowing_jellyfish.png` | Tide Garden — Jellyfish Drift stage | Circular jellyfish medallion |
| `illustrations/marine_life/manta_ray.png` | Tide Garden — Manta Passage stage | Circular manta medallion |
| `activities/featured_and_quickpicks/go_for_a_walk_featured.png` | Activities — featured card and detail hero | Full-width 2.8:1 hero |
| `activities/gallery_thumbnails/*.png` | Activities — quick picks (music, stretch, journal, reading, cooking, walk) | Finished card art with baked duration/icon |
| `app_icons/set_01/wave_leaf_classic.png` | Appearance → App icon (“Ocean”) and launcher alias | Adaptive launcher icon |

The Ocean gear on Settings is an app-generated asset, not from this pack. Activity cards keep the pack's baked duration/icon chrome in Ocean; Forest continues to draw its native chips over its own artwork.

## Recommended use in the current app

| Need | Best candidates | Notes |
|---|---|---|
| Launcher icon | `app_icons/set_01/wave_leaf_classic` or `set_02/ocean_mint` | Needs adaptive-icon mask/padding test; 512 upscales are previews only. |
| Logo / splash mark | `app_icons/set_02/wave_crest`, `wave_leaf_classic` | Rebuild as vector or high-res source for production. |
| Progress / Tide Garden art | `illustrations/marine_life/coral_cluster`, `sea_turtle`, `pearl_oyster` | Background removal needed for transparent placements. |
| Empty states | `glowing_jellyfish`, `pearl_oyster`, `dolphin` | Use with native copy and buttons, never bake text. |
| Activity cards | `activities/gallery_thumbnails/*` | Crop out clock badges or replace badges with native time labels. |
| Featured activity | `go_for_a_walk_featured` | Wide crop is suitable for a full-width rail. |
| Settings / feature cards | `feature_icons/set_01/*` | Keep vector icons for navigation; use these as large illustrations. |
| Marketing hero | `hero_compositions/*` as layout reference; `backgrounds/cropped_scenes/sunbeams_and_turtle_header` as texture | Rebuild text/logo natively for responsive and accessible layouts. |
| Backgrounds | `reference_screen_mockups` + `backgrounds/preview_options` as direction | Do not ship the low-res previews full-screen. |

## Known gaps and cleanup checklist

- [ ] Remove both `.DS_Store` files from the pack before publishing.
- [ ] Remove source-clock badges from gallery thumbnails if they will be used as clean card art.
- [ ] Remove opaque navy backgrounds from feature icons and marine-life crops if overlay use is required.
- [ ] Replace 512 px upscales with genuine 1024/2048 px exports before store submission.
- [ ] Rebuild every reference mockup's text, buttons, and data natively; never ship a flattened screen.
- [ ] Check licence/provenance of the generated source sheets before public distribution.
- [ ] Keep `asset_manifest.json` in sync if crops are renamed or replaced.

---

*Reviewed file-by-file against the supplied contact sheet and image metadata. Dimensions are the actual pixel sizes of each file; transparency notes are based on corner-alpha inspection, not assumption.*
