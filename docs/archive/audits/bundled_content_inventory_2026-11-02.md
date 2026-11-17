# Bundled & Hardcoded Content Inventory — Nudgey app

Date: 2026-11-02 · Scope: everything shipped inside the Android app (KMP shared code,
Android resources, build config), plus the server-side seed content that many screens
*read from the app package today*. Runtime user data is listed separately because it is
**not** bundled — it lives in local SQLDelight and is syncable.

Legend:

- **BUNDLED** — shipped in the APK (resources/assets/constants); changing it needs a build.
- **STATIC CODE** — hardcoded in Kotlin (lists, enums, defaults, rules).
- **REMOTE** — fetched from the backend; changeable without releasing the app.
- **SERVER-SEED** — content seeded in Postgres migrations; changeable via DB, no deploy.
- **RUNTIME** — created on device at use time (local DB / prefs / auth session).

---

## 0. Executive summary

| Area | Today | Change without release? |
|---|---|---|
| Activity catalog (“Try something instead”) | **REMOTE** since task_12 (bundled 10-item fallback) | ✅ (DB payload revision) |
| Activities copy/steps/tips (shipped ids) | **BUNDLED** localized strings (server copy used only for new ids) | ❌ |
| All UI chrome/copy (every screen) | **BUNDLED** 925 localized entries × 3 locales | ❌ |
| Theme colors/backdrops/art | **BUNDLED** (3 palettes + PNGs) | ❌ |
| Missions (definitions, copy, XP, levels) | **STATIC CODE** (+ bundled copy); server missions exist but are **not consumed** | ❌ |
| Progress/goals/tree rules | **STATIC CODE** defaults; values computed **RUNTIME** | ❌ rules / ✅ data |
| Focus defaults/ranges/quote | **STATIC CODE** + **BUNDLED** quote string | ❌ |
| Notification recommendations | **STATIC CODE** 3 items + **BUNDLED** art | ❌ |
| Notification history | **RUNTIME** (SQLDelight) + server announcements merged | ✅ (announcements table) |
| Feature flags | 13 flags, **STATIC** defaults, backend kill-switches for sync/backend | partially ✅ |
| Force/soft update policy | **SERVER-SEED** exists at `/v1/content/config` | not consumed yet |
| Identity/API/build constants | **STATIC** (gradle/manifest/keystore) | ❌ |

---

## 1. Screen-by-screen

### 1.1 Splash
- **BUNDLED art:** `nudgey_splash_background.png`, `nudgey_launcher_original.png` (`app/src/main/res/drawable-nodpi`).
- **BUNDLED copy:** `brand_name`, `splash_tagline`; 3 theme palettes.
- **STATIC:** splash duration `SPLASH_DURATION_MS = 1400` (`MainActivity`), reveal `700ms`; per-theme window backgrounds `#071A16 / #F8FAF6 / #0B0C0B` (`colors.xml` + `Theme.Nudgey.WindowBg.*`).
- **REMOTE:** theme choice → local pref only.

### 1.2 Onboarding (value propositions)
- **BUNDLED:** 3 full-screen images `nudgey_value_prop_1..3.png`; `value_prop_page_1..3_description`, `value_prop_cta`, `value_prop_page_indicator`; 3-dot indicator.
- **STATIC:** 3-page list order; auto-hide hints after 5 s; skip-tap zone (`y > 82%`).
- **RUNTIME:** `nudgey_onboarding / value_props_seen` pref decides first-run.

### 1.3 Auth suite (Login · Sign-up · Guest upgrade)
- **BUNDLED:** `auth_background.png`, `google_g.png`; **55** `auth_*` strings ×3 locales; legal footer copy; guest merge/discard dialogs; error map (`validation_*`, `error_*`).
- **STATIC:** Google brand colors `GoogleWhite #F2F4F1`, `GoogleInk #111A14`; legal URLs:
  `https://nudgey-littlebridge-terms.web.app`, `https://nudgey-littlebridge-privacy.web.app` (`LegalUrls.kt`).
- **REMOTE:** Firebase Auth identities (email/Google/anonymous); Firestore none.
- **EXTERNAL:** Firebase project config in git-ignored `app/google-services.json`; debug keystore committed (`keystores/debug.keystore`).

### 1.4 Home
- **REMOTE:** “Try something instead” featured tiles (top 4 by popularity) + membership/order/art refs from `/v1/content/activities`; task_12.
- **BUNDLED fallback seeds (4):** `go-for-a-walk`/`read-a-book`/`listen-to-music`/`stretch` with titles, durations, `home_activity_*.png`, icons, tints (`HomeFeaturedActivities.kt`).
- **BUNDLED copy:** 45 `home_*` strings — headline, subtitle, greeting variants, section title/see-all, stat labels (“Focus time today”, “Current streak”), focus hero copy.
- **STATIC:** date format `"EEEE, MMM d"`; greeting cutoffs (morning/afternoon/evening); daily-goal default `4`; focus default `25 min`; “0 / 4” goal ring; card glow/orbit animation timings; `home_forest_bg.png`, `nudgey_home_card_bg.png`, 4 activity thumbnails.
- **RUNTIME:** sessions today, minutes, streak (local DB).

### 1.5 Focus session
- **BUNDLED:** `focus_forest_bg.png`, `focus_sapling.png`; **102** `focus_*` strings; quote card text — single hardcoded quote: `focus_quote` = “Discipline today, freedom tomorrow.”
- **STATIC defaults/ranges** (`FocusPreferences`): duration `25` (1–180), short break `5` (1–30), long-break interval `2` (1–10), daily goal `4` (1–12), auto-start break **on**, quotes **on**, ambient animation **on**, screen-awake **on**, sound `FOREST`, schedule `OFF`, end-on-exit **off**.
- **STATIC enums:** `FocusSound { FOREST, RAIN, OCEAN, NONE }` — **no audio files bundled** (UI hidden); `FocusSchedule { OFF, DAILY, WEEKDAYS }` — **no scheduler built**.
- **RUNTIME:** timer/session rows, break sessions, stats.

### 1.6 Missions
- **STATIC definitions** (`MissionId`, 7): FOCUS_25 (daily, 1, 50 XP), SHORT_BREAK (daily, 1, 20, manual), SOCIAL_FREE (daily, 1, 30, manual), WEEKLY_SESSIONS (5, 150), WEEKLY_STREAK (3, 100), WEEKLY_FOCUS_TIME (120 min, 120), SEVEN_DAY_CHALLENGE (7, 500).
- **STATIC rules:** XP thresholds `0/100/250/500/900/1400/2000`; level stages `SEEDLING→GROWING→FLOURISHING→BLOOMING→ROOTED`; history limit `20`; Monday week start; auto-claim on progress; manual confirm for 2 daily missions.
- **BUNDLED:** 41 `missions_*` + 33 `mission_*` strings (titles/descriptions/why/steps); `missions_forest_bg.png`, `missions_sapling.png`; Material icons.
- **SERVER EXISTS BUT UNUSED:** `/v1/content/missions` (7 defs) and `mission_definitions` table — app still uses the enum above.
- **RUNTIME:** claims stored locally (SQLDelight); `/missions/{id}/claim` endpoint defined but not called by the app today.

### 1.7 Progress
- **STATIC rules:** tree = `20` sessions per level; stages at levels 1–5 (`SEEDLING, GROWING, FLOURISHING, BLOOMING, ROOTED`); goal defaults from `ProgressModels`: daily `4`, weekly `28`, monthly `120`; “goal days/habit range” `0` default; chart buckets/time filters.
- **BUNDLED:** **176** `progress_*` strings; `progress_forest_bg.png`, `progress_sapling.png`; 4 tabs (Overview, Focus Time, Streak, Goals).
- **RUNTIME:** all statistics computed from local focus sessions.

### 1.8 Activities (“Try something instead” detail flows)
- **REMOTE:** list membership, order, duration/energy/bestTime/category, popularity/addedOrder, `art.ref`, steps/tips for **new** ids; server filters `category/energy/durationBand` exist (client filters locally over the snapshot).
- **BUNDLED fallback catalog** (10, `ActivityCatalog`): walk 5m, music 10m, stretch 5m, journal 10m, read 15m, cook 15m, tidy 10m, creative 15m, call 10m, long walk 30m — full localized copy incl. 3–5 steps + tips (176 `activity_*` strings).
- **BUNDLED art (8):** `activity_walk`, `activity_sapling{,_bright,_dim,_glow}`, `activity_stones`, `activity_leaves`, `activity_forest`.
- **STATIC enums/filters:** categories `MOVE, CREATE, UNWIND, LEARN, CONNECT`; energy `LOW/MEDIUM/HIGH`; best time `ANY_TIME/MORNING/EVENING`; duration buckets `ALL/FIVE/TEN/FIFTEEN_PLUS/THIRTY_PLUS`; sorts `POPULAR/SHORTEST/LONGEST/RECENT/ALPHABETICAL`.
- **STATIC:** share template `activity_share_message` = “Try “%1$s” with Nudgey: %2$s” (no link); 15-min/30-min thresholds inline.
- **RUNTIME:** favorites, sessions, completion history.

### 1.9 Notifications (in-app center)
- **STATIC recommendations (3):** walk (`go-for-a-walk`, 5m), music (`listen-to-music`, 10m), journal (`journal`, 10m) — with `recommendation_*.png` and Material icons.
- **BUNDLED:** 61 `notifications_*` strings; `notifications_bell.png`, `notifications_all_caught_up.png`; categories `REMINDER/UPDATE/TIP` + filter labels; permission/DND dialogs.
- **REMOTE:** server announcements via `/v1/notifications` (sync pull, **English copy only**) merged into local history; action types `none/focus/progress/activity_landing/activity`.
- **RUNTIME:** history rows (SQLDelight), read state, local completion notifications.

### 1.10 Settings
- **BUNDLED copy:** 120 `settings_*` strings.
- **Sections/rows:** Account (profile, guest upgrade, sign out, delete account) · Focus Experience (Focus Mode, Notifications, Do Not Disturb) · Personalization (Appearance: System/Forest/White/Dark, Language: System/English/Hindi/Spanish) · Data & Privacy (Export JSON, Delete local data) · About (version, API base URL, auth mode, telemetry mode + copy) · Developer (feature flags — 13, config, simulate deep link `nudgey://home`, test analytics event, record non-fatal) — Developer rows debug-only.
- **STATIC defaults:** feature flags all `true` (keys below); theme default **FOREST**; language default system; focus options ranges as §1.5.
- **BUNDLED art:** `settings_forest_bg.png`, `focus_settings_hero_leaves.png`, `profile_sapling.png`, `profile_avatar.png`, `settings_hero_bell.png`.
- **RUNTIME:** identity (auth), local data counters, prefs.

### 1.11 Profile
- **BUNDLED:** `profile_avatar.png`, `profile_sapling.png`; **80** `profile_*` strings; identity fields from auth session; local avatar file pick; XP/level/tree summary computed locally.

### 1.12 System notifications (lock screen / shade)
- **BUNDLED:** 4 state arts `notif_art_{active,break,completed,paused}.png`; 2 density backgrounds `notif_bg_{collapsed,expanded}.png`; 13 XML drawables (glass backgrounds, action icons); RemoteViews layouts; **channel names/descriptions from localized strings**.
- **STATIC:** channel IDs `nudgey_focus`, `nudgey_focus_updates`, `nudgey_breaks`; legacy channel/meta-data id `sample_general` (still referenced by FCM meta + core notification service); request codes `3110–3113`; notification id scheme; deep links `nudgey://focus`, `nudgey://home`; badge cap “9+”; theme accent color at build time.
- **RUNTIME:** focus/break state rendering.

### 1.13 Themes (task_10/11)
- **STATIC:** 3 palettes (`FOREST`, `WHITE`, `DARK`) — all accent/glass/text/nav tokens; `NeutralDarkColorScheme`; `WHITE`/`DARK` tuning values.
- **BUNDLED:** logo, 6 forest backdrops (home, focus, progress, missions, settings, auth), saplings/bells/leaves, activity art, notification art (listed above); Material vector icons via dependency.
- **RUNTIME:** selected theme + system-follow in prefs (`nudgey_theme / theme_mode`).

### 1.14 Legal documents (opened from auth)
- **STATIC:** the two `.web.app` URLs.
- **EXTERNAL/BUNDLED-WEB:** page content lives in repo `web/legal/` and is deployed separately to Firebase Hosting; support email `littlebridge.team@gmail.com` appears only on those pages.

---

## 2. Bundled resources (counting)

| Resource kind | Count / notes |
|---|---|
| Localized UI entries | **925** per locale (`en`, `hi`, `es`): 915 strings + 10 plurals; parity holds (hi/es at 915 strings after recent fill) |
| Compose drawables (KMP modules) | **33 PNGs**: designsystem 1, activities 8, auth 2, focus 2, home 6, missions 2, notifications 5, progress 2, settings 5 |
| Android res drawables | **25**: 13 XML vector/shape, 10 `drawable-nodpi` PNGs, 2 `drawable-xxxhdpi` backgrounds |
| Launcher icons | `mipmap ic_launcher`, `ic_launcher_round` (+ source art `nudgey_launcher_original.png`) |
| Audio | **none** (sound enum exists but no files and UI hidden) |
| Fonts | system default (no bundled fonts) |
| Network security config | main = HTTPS-only; debug overlay permits cleartext for `127.0.0.1/localhost/10.0.2.2` |

Material icons are code references from the Compose icons dependency (not app assets).

---

## 3. Hardcoded defaults & business rules (all app-release bound)

| Rule | Value | Source |
|---|---|---|
| Focus duration | 25 min default, 1–180 | `FocusPreferences` |
| Short break | 5 min default, 1–30 | same |
| Long-break interval | every 2 sessions, 1–10 | same |
| Daily goal | 4 sessions, 1–12 | same |
| Break/mission toggles | auto-break on, quotes on, ambient on, screen-awake on, schedule off, end-on-exit off | same |
| XP ladder | 0/100/250/500/900/1400/2000 | `MissionCenter.levelFor` |
| Tree levels | 20 sessions/level; 5 stages | `ProgressViewModel` |
| Progress goal defaults | 4/day, 28/week, 120/month | `ProgressModels` |
| Mission definitions | 7 fixed missions with targets/XP/manual flags | `MissionModels` |
| Mission history | 20 rows | `MissionCenter` |
| Week start | Monday (`(day+3)%7`) | same |
| Daily goal on Home | 4 | `HomeScreen` param default |
| Notification recommendations | 3 fixed cards | `NotificationRecommendations` |
| Focus quote | 1 fixed quote | `focus_quote` string |
| Splash timing | 1400 ms (+700 ms reveal) | `MainActivity` |
| “9+” badge cap | 9 | bottom nav badge |
| Date label | `"EEEE, MMM d"` | `NudgeyApp` |
| Onboarding pages | 3 images/copy | `ValuePropositionScreen` |
| Feature flags (13, default ON) | `feature.home/focus/settings/missions/progress/activities/notifications/deeplinks/telemetry/backend/sync/themes/content.remote` | `Feature.kt` |

---

## 4. Identifiers, infrastructure & build config (hardcoded)

| Item | Value |
|---|---|
| Application ID | `com.littlebridge.nudgey` |
| Version | code `1`, name `1.0` |
| SDK | min 29, target/compile 37; Java 11 compatibility |
| Toolchain | Kotlin 2.4.21, AGP 9.6.0-alpha01, Gradle 9.6.0, Ktor 3.6.0, Compose MP 1.12.2 |
| API base URL | `https://nudgey.onrender.com` (debug **and** release, `gradle.properties`) |
| Auth/telemetry defaults | `nudgey.authMode=provider`, `nudgey.telemetry=firebase` |
| Google Services | `app/google-services.json` (git-ignored), Firebase project `nudgey-littlebridge` |
| Debug signing | repo-committed `keystores/debug.keystore` (alias `androiddebugkey`) |
| Deep links | scheme `nudgey`, hosts **home / settings / focus only** (validated by `DeepLinkResolver`) |
| Notification channels | `nudgey_focus`, `nudgey_focus_updates`, `nudgey_breaks`, legacy `sample_general` |
| Notification request codes | 3110 pause, 3111 resume, 3112 end, 3113 dismiss break |
| FCM meta-data | `default_notification_channel_id = sample_general` |
| Preference stores | `nudgey_theme/theme_mode`, `nudgey_language/language_tag`, `nudgey_auth/{session,signed_out}`, `nudgey_local_auth/credentials`, `nudgey_feature_flags/{anonymous_id,cached_rules,overrides}`, `nudgey_onboarding/value_props_seen` |
| Local DBs | `PostDatabase` + `FocusDatabase` (focus sessions, breaks, activities, notification history, sync outbox, mission claims, content cache v6) |
| Backend API surface (client) | `/v1`: me, me/preferences, me/export(+download/status), me/deletion/{job}, devices, sync/push+pull, missions/{id}/claim, notifications(+read/test), progress, rewards/balance, feedback, **content/activities**, **content/config** |
| Backend routes not consumed by app | `/content/missions`, `/content/quotes`, `/content/reminder-templates`, `/bootstrap` (app doesn’t call bootstrap), rewards/progress (debug only), `/sync/outbox-status` |
| Update policy | server `/content/config` has `updatePolicy` (min/soft/latest 1.0.0, Play/App Store URLs) — **app does not implement force/soft update yet** |

---

## 5. Server-side seeded content (changeable without an app release)

From `backend/src/main/resources/db/migration/V2__seed_content.sql` (+ V3):

| Kind | Items |
|---|---|
| `activities` rev 1 | 10 items — same as bundled catalog (id, category/energy/bestTime, duration, popularity, addedOrder, art.ref, `copy.en` title/short/why/steps/tips) |
| `missions` rev 1 | 7 definitions — same ids/targets/XP as the app enum (`copy.en` title/description) — **not consumed yet** |
| `quotes` rev 1 | 5 quotes (`quote-stillness`, `-small-steps`, `-breathe`, `-return`, `-enough`, author/tone/weight) — **not consumed yet** |
| `reminder_templates` rev 1 | 3 templates (`reminder-morning/afternoon/evening`, fixed hour windows 8–10 / 14–16 / 20–22) — **client scheduler not built** |
| `config` rev 1 | flags `backend.enable/sync.enable/content.serverDriven=true`; killSwitches empty; thresholds `syncBatchOps=100`, `syncBatchBytes=524288`; latestAppVersion `1.0.0`; updatePolicy v1.0.0 + store URLs |
| `announcements` (V3) | 2 seeded rows (TIP, UPDATE) with English copy + actions; **consumed via `/v1/notifications`** |
| `mission_definitions` (V2) | 7 DB rows mirroring the mission enum (server claim authority for later) |

Admin path: new payload revision + `content_revisions` bump (instant), or edit `announcements`.

---

## 6. Runtime data on device (not bundled, but “on screen”)

- Focus sessions, break sessions, activity sessions/favorites, notification history, mission claims, sync outbox, content cache (last server snapshot) — SQLDelight.
- Account identity: Firebase (Auth), local session in prefs; local avatar file.
- Preferences: theme, language, onboarding, focus preferences, feature-flag overrides.
- Everything is offline-first; sync pushes/pulls when signed in.

---

## 7a. Update (task_13 — 2026-11-02): newly backend-driven

The following items from §7 are now **REMOTE** (still with bundled fallbacks):
missions (definitions/copy/order/targets/rewards via `/v1/content/missions`),
quotes (5-item pool + daily rotation), notification recommendations (top-3 of the
activity snapshot), force/soft update policy (`/content/config.updatePolicy`),
and all 13 feature flags (`feature.*` keys in `/content/config`). Remaining
release-bound clusters: focus/progress tuning rules, onboarding/pages, screen copy,
themes, and reminder scheduling (templates seeded, scheduler unbuilt).

## 7. What can change without an app release **today**

1. **Activity catalog** — add/remove/reorder/edit item copy, durations, tags, art ref, popularity (payload revision).
2. **Announcements** — insert rows into `announcements` (shown in notification center; English copy).
3. **Feature kill-switches** — `/content/config.flags` for `sync.enable` and `backend.enable` only.
4. **Content cache lifecycle** — revision/ETag controlled server-side.

Not remote-changeable yet (biggest release-bound clusters):
mission definitions/copy/XP, quotes rotation (server quotes exist), reminder copy/scheduling, all settings/focus copy, Home copy, progress rules, notification recommendations, update policy enforcement.

## 8. Highest-value next candidates to un-hardcode

1. **Missions** → consume `/v1/content/missions` (definitions already mirrored; copy + rules server-side).
2. **Quotes** → rotate the 5 server quotes (replace the single hardcoded string).
3. **Update policy** → enforce force/soft gates from `/content/config` (already seeded).
4. **Notification recommendation cards** → drive from activity content (`featured`/tips) instead of 3 hardcoded entries.
5. **Focus/Progress rules** → move defaults/thresholds into config payload (`thresholds` already exists server-side).

## 9. Quirks / risks spotted during the audit

- Legacy channel id **`sample_general`** still used by core notifications + FCM meta-data (FIX-14 open).
- Two separate `FocusSound` enum + **no audio assets** (UI hidden) — remove or ship audio deliberately.
- Server `quotes`/`missions`/`reminder_templates` payloads are dead weight until consumed; they can drift from app enums (`MissionId` ↔ `mission_definitions` must stay mirrored at cutover).
- Content cache is keyed by revision but refresh does not send `If-None-Match` yet (full payload re-fetch on each launch; harmless at ~30 KB).
- `bootstrap` endpoint unused; app fetches activities directly.
- `hi/es` copy for server-only activity ids is English until locales are added to the payload.
