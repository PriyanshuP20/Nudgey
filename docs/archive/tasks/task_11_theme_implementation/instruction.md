# Task 11 — Dynamic Theming Implementation (execute the approved task_10 plan)

Date: 2026-11-01 · Status: **Implemented & device-verified — P1–P4 done, P5 done except ThemeGallery, P6 done**

## Implementation progress

| Phase | State | Evidence |
|---|---|---|
| P1 — Engine | **Done** | `d6cf073`: `ThemeId`/`ThemeChoice` (+legacy store migration), `NudgeyThemeBundle`+3 bundles, `NudgeyPalette` (Forest byte-identical), `LocalNudgeyTheme`/`nudgeyTheme()`, controller v2, cold-start windowBackground styles, Settings picker → 4 choices; tests + both variants green |
| P2 — Designsystem | **Done** (gallery deferred) | `9fadb3a` + `f319919`: palette-driven bottom nav (NavColors removed), loader family, themed splash, glass dialog/snackbar palette defaults, `themedBackdrop` helper. `ThemeGallery` storybook deferred (device screenshots used instead) |
| P3 — Feature sweeps | **Done** | auth 120→2 (Google brand), home/focus 0, missions/activities/notifications 0, settings/progress only intentional hue constants remain; `scripts/check_ui_colors.py` enforces |
| P4 — White/Dark tuning | **Done (v1)** | Tier-A palettes validated on device (see screenshots); contrast passes at current values; further polish optional |
| P5 — Surfaces | **Done** (gallery deferred) | Appearance picker flag-gated (`Feature.THEMES`), themed splash, system-bar polarity + nav-bar color theme-driven, notification `setColor` at build time. `ThemeGallery` deferred |
| P6 — Hardening | **Done** | UI color lint (engine files `theme-allow`-marked) wired into `ci.yml`; store/asset tests green |

### Device verification (2026-11-01, LG F100 / Android 13)

- Cold start in each stored theme (Forest/White/Dark/SYSTEM-follow resolution)
- Live switching Forest → White → Dark → Forest through Settings → Appearance
- Persistence after force-stop (`theme_mode=FOREST`), zero `FATAL EXCEPTION`
- Screenshots: [`screenshots/home_forest.png`](screenshots/home_forest.png),
  [`home_white.png`](screenshots/home_white.png), [`home_dark.png`](screenshots/home_dark.png),
  [`missions_white.png`](screenshots/missions_white.png), [`missions_forest.png`](screenshots/missions_forest.png)
- Verification driver (state-aware uiautomator taps): `/private/var/folders/.../verify_themes.py` (ad-hoc, not committed)
- Fixed during device pass: bars followed stale per-route forest flags (now resolved-theme based),
  nav bar color pinned per theme, `FocusSystemBars` no-op (dispose restored stale forest bars),
  splash polarity gates removed.

## Purpose

This task **implements** the approved dynamic theme system: Forest/White/Dark,
switchable at runtime, with the theme manager owning **all** resource classes
(colors, glass, backdrops, icons, loaders, splash, auth surfaces,
notifications). The plan and its 16 decisions (D-01…D-16) are binding; this
doc adds the execution checklist, contracts, and acceptance criteria per phase.

## What you inherit (ground truth, verified 2026-11-01)

| Fact | Consequence |
|---|---|
| Theme engine | **v2 landed** (`ThemeChoice`/`NudgeyThemeBundle`); `ThemeMode`/`DefaultThemeController` removed; legacy `LIGHT/DARK/SYSTEM` store strings migration covered by tests | No more boolean collapse — bundles resolve SYSTEM internally |
| Default identity | Default = **FOREST** (fixes accidental LIGHT default) — screens still hardcode forest until P3 sweeps | Byte-identity audit needed per sweep batch |
| ≈237 hardcoded color literals across 22 files (worst: auth 88, missions 38, settings 33, focus 33, progress 28, home 23) + `NavColors` (16 hexes) | The sweep *is* the project; follow architecture.md §7 mapping table verbatim |
| Per-theme PNGs impossible via resources (KMP, no `-night` qualifiers) | Assets resolve via compile-time `when(theme)` maps to static `Res.drawable.*` refs; one `ThemedResources.kt` owns all slots |
| Loaders are bare M3 spinners + hand-rolled focus glows | Loader family replaces them; CI lint then forbids bare `CircularProgressIndicator` |
| Splash = custom in-app composable; cold start uses fixed `windowBackground` | D-13: sync store read pre-`setContent` → per-theme windowBackground overlay style |
| Notifications build at fire time (alarm/tick/FCM → `FocusNotificationFactory`, `setOnlyAlertOnce` already present) | D-15: build-time theme resolution + optional instant silent re-post; **never dismiss**; channel colors stay brand-constant |
| Compose localization has no theme qualifier for **strings** either | Picker strings go to all 3 locale files (`en/hi/es` — note: `hi/es` already lag base by 72 keys; don't worsen) |

## Implementation contract (binding)

1. **Byte-identity rule** — from P1 until P4 completes, Forest-on-tokens must
   render **pixel-identical** to today's build. Any visual delta = stop, diff,
   fix. (Verification: side-by-side screenshots of the same screens built from
   pre-change and post-change commits.)
2. **Semantic-token precedence** — every hardcoded color lands on a token from
   architecture.md §7 (`palette.*` > `MaterialTheme.colorScheme` > literal
   only inside the engine bundle). No new transient tokens without updating
   the mapping table + planning doc.
3. **No Android-only code in commonMain**; `ThemeStore`/platform impls keep
   working (iOS `UserDefaultsThemeStore` parity).
4. **Flag safety** — until `Feature.THEMES` flips ON, the app must look and
   behave exactly like today (picker hidden, Forest default, migration
   invisible if it maps to Forest for everyone).
5. **Local-only persistence** (ThemeStore) stays offline-first — no network
   fetch of theme data in v1 (D-08 remote seam unbuilt).

## Phase execution list (P0 → P6, with acceptance checkboxes)

### P0 — Token freeze (≈0.5 d) — *do not sweep before this is done*

- [ ] Freeze the hex→token table (architecture §7) as the single mapping
      contract; add any missing rows found during a grep of the top-6 files
- [ ] Finalize `NudgeyPalette`/`NavPillTokens` field list
- [ ] Finalize `AssetSlot` list (backdrops ×7 incl. `BACKDROP_SPLASH`,
      `BACKDROP_AUTH`; content art; future music slots reserved; loaders;
      notif art) — slot *names* may change only here, never mid-sweep

### P1 — Engine (≈1.25 d)

- [ ] `theme/ThemeId.kt`, `ThemeChoice` enum
- [ ] `theme/NudgeyThemeBundle.kt` (+ `FOREST_BUNDLE`, `WHITE_BUNDLE`,
      `DARK_BUNDLE` — Forest = today's exact values; White/Dark = Tier-A
      placeholders)
- [ ] `asset/ThemedResources.kt` slot registry + fallback chain helper
- [ ] `Theme.kt` rewrite: `LocalNudgeyTheme`, `AppTheme(choice)`,
      `nudgeyTheme()` accessor
- [ ] `ThemeController` v2 (bundle `StateFlow`, `setChoice`) + legacy store
      migration; **remove `ThemeMode`/`DefaultThemeController`**; update
      `commonTest` (`DefaultThemeControllerTest` → v2 tests: legacy strings,
      bad string, null default, SYSTEM resolution)
- [ ] `MainActivity`: collect choice; pre-`setContent` windowBackground style
      switch (`values/widget_windowbg_{forest|white|dark}.xml`)
- [ ] **Accept:** unit tests pass (controller migration ×legacy/bad null);
      `:app:compileDebugKotlin` + `:app:compileReleaseKotlin` green;
      iOS klib target still compiles; side-by-side byte-identity confirm

### P2 — Designsystem internals (≈1 d)

- [ ] `NudgeyBottomNavigationBar`: `NavColors` → `palette.navActive/...`
- [ ] `GlassSurface`/`GlassDialog`/`GlassSnackbar`/`StateViews` defaults → palette
- [ ] New `loader/NudgeyLoader.kt` family (`NudgeyCircularLoader`,
      `NudgeyGlassPulse`, `NudgeyShimmer`) — palette-driven; geometry matches
      current focus glow behavior exactly
- [ ] `NudgeySplashScreen` redrawn from bundle (`BACKDROP_SPLASH`, loader)
- [ ] **Accept:** `ThemeGallery` (debug route) renders nav + glass + loaders +
      splash in 3 themes side-by-side; screenshots archived under
      `docs/tasks/task_11/` for review

### P3 — Feature sweeps (≈2.5–3 d) — order fixed

1. [ ] **auth** (`LoginScreen` 88, `AuthField` site, guest dialogs,
       backgrounds via `BACKDROP_AUTH` slot; logout/account-switch visuals)
2. [ ] **home** (23 + activity cards incl. `ACTIVITY_*` slots — music slot
       compile-ok but unused)
3. [ ] **missions** (38)
4. [ ] **settings** (33 + `SettingsComponents`) + profile
5. [ ] **progress** (28 + 4 tabs)
6. [ ] **focus** (33 + in-session pulse → loader family swap)
7. [ ] **notifications** (20 + reco cards via `RECO_*` slots; factory
       `setColor(palette.accent)` + instant silent re-post hook)
8. [ ] **activities** (18)
9. [ ] **app-level** (`ValuePropositionScreen` 5, `HomeFocusEffects` 4, misc)

Rules: compile-green after each numbered batch; one PR-free commit per batch
(landing to `main` is fine — flag is OFF); grep sweep per batch:
`Color(0x|Color.White|ForestNight` inside that feature dir should hit zero
(engine allowlist only).

### P4 — White/Dark tuning (≈1.25 d)

- [ ] `NeutralDarkColorScheme` + light scheme neutralization in `Color.kt`
- [ ] Glass values per theme (table in architecture §4), drawn backdrops
      (`palette.backdropGradient`) for White/Dark
- [ ] Icon tint audit: saplings/bells on Dark (contrast), accentInk on White
      small text
- [ ] Notification: per-notification `setColor` uses palette.accent; verify
      light/dark system surfaces readability
- [ ] **Accept:** 3-theme side-by-side of every major screen approved by owner
      (gallery screenshots committed to `docs/tasks/task_11/`)

### P5 — Surfaces (≈1 d)

- [ ] `SettingsScreen` → new `AppearanceSection` (3 bundle-drawn preview
      cards: System/Forest/White/Dark), gated on `Feature.THEMES`
- [ ] `SettingsViewModel` + `NudgeyThemeController` wiring; persistence via
      `ThemeStore`; process-death + rotation cases tested manually
- [ ] System bars polarity driven by `bundle.isDark` (all four choices incl.
      System-follow mid-app OS toggle)
- [ ] Notification instant-repost hook invoked on `setChoice` (in-app, only
      posts that exist; silently)
- [ ] `ThemeGallery` route gated (debug-only)
- [ ] Localization: picker strings in `values`, `values-hi`, `values-es`
- [ ] **Accept:** picker persists; switching is live (no restart); flag OFF →
      picker hidden + Forest stable

### P6 — Harden + CI (≈0.5 d)

- [ ] `scripts/check_ui_colors.py` (bans `Color(0x`, `Color.White`,
      `ForestNight`/`ElectricLime` imports in feature/app UI; allowlist =
      engine/bundle files) added to `.github/workflows/ci.yml`
- [ ] Bare-spinner ban regex (loader family only)
- [ ] Docs: mark task_11 phases done here; update `Status_Report.md`
      TASK-10→Completed when the flag ships; add release note text

## Verification matrix (final gate)

- `:app:compileDebugKotlin :app:compileReleaseKotlin` green
- Localization parity script green (base ↔ hi/es delta must not grow)
- All module host tests; new store/asset tests green
- Device matrix: 3 themes × the task_10 planning.md checklist (20 rows)
- Cold-start splash matrix: 4 choices + SYSTEM OS toggle + process death
- Release-build sanity: flag OFF identical to today (byte-identity again)

## Risks carried from planning (watch during sweeps)

| Risk | Watchpoint |
|---|---|
| Glass-on-white weak | P4; tune borders α↓, tint α↑, neumorphic shadow; real-device check |
| Lime-on-white small text | `accentInk #5FA824` for text/icons; lime only on fills |
| Forest art on Dark | backdrop per-theme; content art audited in P4 before T2 work |
| Recomposition cost | bundles static vals; switch = one recomposition event |
| hi/es localization lag | never add picker keys to `en` only |

## Out-of-scope reminders (do not creep)

- No remote themes, no typography/shape changes, no user accent pickers,
  no watch surfaces, no live restyle of posted notifications (D-15 scope).
- Music feature art arrives later — but **reserve slots now** so its art
  drops in without engine changes (D-16).

---

*When this task completes: update tracker row (Status_Report.md) and pointer
back to task_10 docs in the release notes.*
