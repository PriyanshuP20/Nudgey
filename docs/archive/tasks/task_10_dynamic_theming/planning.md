# Task 10 — Dynamic Theme System (Forest · White · Dark)

Status: **planning** · Owner: Priyanshu Patel · Created: 2026-11-01 · Rev: 2 (full-asset theming)
Related: task_7 (auth), task_8 (backend GA), UI-design debt (hardcoded colors)

---

## 1. Objective

Introduce a **centralised theme manager** so the app ships three user-selectable
themes — **Forest** (current identity), **Basic White**, **Basic Dark** -
switchable at runtime. **Every visual asset class is theme-addressable**:
colors, glass chemistry, screen backdrops, art, **iconography**, **loading
animations**, **splash**, **auth (login / guest upgrade / logout) flows**, and
notification surfaces — using one semantic slot registry so new content
(e.g., the future **music** feature) automatically inherits per-theme assets.

Today the forest look is baked in: `MaterialTheme` schemes exist and even
switch (LIGHT/DARK/SYSTEM), but every screen paints its identity with
hardcoded colors and forest PNGs on top of it. Theming therefore never really
"worked" — the design system has to own the pixels, not the screens.

## 2. Ground truth (audit, 2026-11-01)

| Fact | Value |
|---|---|
| Theme infrastructure | `ThemeMode{SYSTEM,LIGHT,DARK}`, `ThemeController`, `ThemeStore` (+Android/iOS impls, tests) **already exist** in `core/designsystem` |
| Plumb-through | `MainActivity` collects `controller.mode` → `AppTheme(darkTheme)` → M3 `LightColorScheme`/`DarkColorScheme`; system-bar icons already adapt |
| Default value mismatch | `DefaultThemeController` defaults to **LIGHT**, yet the shipped look is **forest dark** (screens hardcode it) |
| M3 schemes | `DarkColorScheme` = forest surfaces; `LightColorScheme` = green-tinted light (`PureSurface` ink) — usable as the White theme base |
| Hardcoded color literals (screens/components, excluding `Color.kt`) | **≈237** across 22 files. Top: LoginScreen 88, MissionsComponents 38, SettingsComponents 33, FocusScreen 33, ProgressComponents 28, HomeScreen 23 |
| `NavColors` object (bottom nav) | 16 forest hexes in a static object |
| Forest-specific images | 6 screen backdrops (`*_forest_bg`, auth), saplings ×6 states, leaves, bell — `feature/*/composeResources` |
| Custom **icon-shaped** images | home activity icons (music/read/stretch/walk), recommendation art (journal/music/walk), notification bell, `google_g`, `profile_avatar`, `nudgey_logo` |
| Loaders/animation | M3 `CircularProgressIndicator` + hand-drawn glass shimmer/sheen (breathing glows in Focus, LiquidGlassSheen in nav) |
| Splash | `NudgeySplashScreen` (in-app, Compose) + Android carrier flash (windowBackground) |
| Android notification drawables | glass XML backgrounds + nodpi art per state (active/break/completed/paused) |
| Icons (vector) | Material icon set, tinted at call sites — theme-neutral by construction |

## 3. Scope

**In (v1)**

- Theme engine + 3 bundles (Forest, White, Dark)
- Full screen/component migration off hardcoded colors
- Per-theme screen backdrops + glass palettes
- **Icon indirection layer** — custom icon-shaped PNGs resolve per theme
  (activity, recommendations, bell); Material vector icons tint per theme;
  **reserved slots for future features (music player, workout …)**
- **Themed loaders** — one `NudgeyLoader`/`NudgeyShimmer` component family
  drawing from the palette (accent + glass + glow); per-theme animation art
  where needed
- **Themed splash** — cold-start windowBackground per theme (no color flash),
  in-app splash continuity per theme
- **Themed auth suite** — login/signup, guest upgrade, logout/switch
  transitions all palette-driven (backgrounds, glass, buttons, glows)
- Settings → Appearance picker (preview cards), flag-gated rollout
- System-status-bar + system-navigation-bar styling per theme
- Notification theming: resolved **when each notification is built** (alarm
  fire / session tick / FCM arrival — all build on-device); live theme switch
  silently relabels the posted ones (same ID, `setOnlyAlertOnce`); nothing
  dismissed; channel color is the one-time brand constant
- `ThemeGallery` debug screen (story-book) for QA matrix

**Out (v1, non-goals)**

- Downloadable/remote theme packs (plugin seam documented; see D-08/D-15)
- Per-theme typography or shapes (shared globally; only Color + Assets vary)
- Custom user themes / accent color picker
- Watch/wear surfaces
- Live restyling of *already posted* system notifications (Android remakes
  them on our next schedule; the app always uses the current theme)

## 4. Decisions (fixed unless overruled)

- **D-01 Engine home** — all theming lives in `core/designsystem/theme`.
  Features never import color values or forest drawables again; they ask the
  local theme (checklist-enforced by CI lint).
- **D-02 Theme = Bundle** — `NudgeyThemeBundle` = M3 `ColorScheme` + extended
  semantic palette (glass/text/nav loaders) + `NudgeyAssets` (slot-registry
  of painters/animation providers). Colors *and* images *and* animations
  resolve through it.
- **D-03 Choices** — `System`, `Forest`, `White`, `Dark`. Persisted string.
  Installs default to **Forest** (fixes today's accidental LIGHT default).
- **D-04 System-follow** — maps to the *neutral* White/Dark bundles; never to
  Forest (Forest is an explicit identity choice).
- **D-05 Accent continuity** — ElectricLime `#A3F75A` family stays the accent
  in all three themes, tuned per theme for contrast (White small-text uses
  deeper lime; fills stay full lime).
- **D-06 Tiered art (revised)** — theming *capability* is complete for every
  asset class; *art production* is tiered to protect one-dev bandwidth:
  - **Tier A (all themes, already free after P1–P2)** — colors, tints, glass,
    gradients, loaders (palette-drawn), splash chrome, notification colors,
    Material-icon tinting.
  - **Tier B (Forest full now; White/Dark fallback → replace over time)** —
    per-theme PNG art: backdrops, saplings, bells, activity/reco icons.
    Fallback chain: themed variant → palette-tinted neutral art.
  - Future feature art (music) lands in **Tier B with its own slots from
    day one** — no redesign of the manager.
- **D-07 Rollout flag** — picker behind the existing FeatureFlagProvider
  (`Feature.THEMES`; debug ON, release until QA pass OFF). Mirrors
  `nudgey.authMode`/telemetry gating.
- **D-08 Extensibility rule** — a new theme = one bundle object. No screen
  edits. Remote packs later: a `RemoteBundleProvider` seam behind the same
  interface (not built now).
- **D-09 No restart** — switching recomposes live via StateFlow. KMP
  resources have **no `-night` qualifier** → per-theme images resolve via a
  compile-time `when(theme)` map to static `Res.drawable.*` refs.
- **D-10 Migration by sweep** — fixed hex→token mapping (architecture.md §7),
  module-by-module, compile-green each step; CI lint stops regressions.
- **D-11 Icon indirection (new)** — every *custom* icon-shaped image moves to
  an `IconSlot` key; themes may override (Forest keeps current refs;
  White/Dark v1 = tint/fallback). Material glyph icons are NOT duplicated;
  only their tint color changes.
- **D-12 Loaders (new)** — all loading UI funnels into designsystem components
  (`NudgeyCircularLoader`, `NudgeyGlassPulse`, `NudgeyShimmer`) parameterised
  by palette. Per-theme *art* loaders (e.g., themed sprout animation) are a
  Tier B asset slot (`AnimationSlot`), defaulting to palette-drawn.
- **D-13 Splash (new)** — the Activity resolves the stored theme
  synchronously *before* `setContent` and applies a matching
  `windowBackground` overlay so cold starts never flash the wrong theme;
  the in-app `NudgeySplashScreen` draws fully from the bundle. The Android
  12+ system splash icon stays brand-logo (acceptable flash-window); the
  restyled in-app splash hides it.
- **D-14 Auth/flow theming (new)** — Login/Sign-up, Guest upgrade, logout and
  account-switch transitions consume the bundle (backdrops, glass cards,
  button chemistry, glows). Guest account data note unchanged (local-only).
- **D-15 Notification theming (new, refined)** — resolved **when each
  notification is built** (alarm/tick/FCM render through
  `FocusNotificationFactory` on-device). On a live theme switch the currently
  posted ones (active focus/break) relabel silently — same ID, existing
  `setOnlyAlertOnce` tick re-post (optional immediate re-post for instantly).
  **Never dismiss all** on theme change: users depend on live session
  indicators. Channel colors = one-time brand constant; per-notification
  `setColor(palette.accent)` is what varies (channels can't re-theme).
- **D-16 Music (future) provisioning (new)** — registry reserves
  `RECO_MUSIC`, `GENRE_*`, `PLAYER_*` slots; when the music feature lands,
  artists ship per-theme sets straight into Tier B — manager untouched.

## 5. Asset disposition (per theme slot registry)

| Slot (illustrative) | Existing source | Forest | White | Dark |
|---|---|---|---|---|
| `BACKDROP_HOME / FOCUS / PROGRESS / MISSIONS / SETTINGS / AUTH` | `*_forest_bg.png`, `auth_background.png` | PNG (current) | drawn gradient (T1) → PNG (T2) | drawn gradient (T1) → PNG (T2) |
| `SAPLING_ACTIVE / BREAK / COMPLETED / PAUSED / …` | activity_sapling*.png | PNG | reused + tint (T1) → variant (T2) | same |
| `PROGRESS_SAPLING / MISSIONS_SAPLING` | progress/missions_sapling | PNG | reused (T1) | reused (T1) |
| `ACTIVITY_WALK/READ/STRETCH/**MUSIC**` | home_activity_*.png | PNG | reused (T1) | reused (T1) |
| `RECO_JOURNAL / RECO_MUSIC / RECO_WALK` | recommendation_*.png | PNG | reused (T1) | reused (T1) |
| `BELL_SETTINGS / NOTIF_BELL`, `LEAVES` | settings_hero_bell, notifications_bell, activity_leaves | PNG | reused (T1) | reused (T1) |
| `AVATAR_FALLBACK`, `GOOGLE_G`, `LOGO` | profile_avatar, google_g, nudgey_logo | shared | shared | shared |
| `LOADER_*` | palette-drawn (new) | palette | palette | palette (+T2 art) |
| `SPLASH_BACKDROP` | new (palette gradient) | per theme | per theme | per theme |
| `NOTIF_ART_{ACTIVE,BREAK,COMPLETED,PAUSED}` + `NOTIF_BG_*` | app/res drawables | current | VLC tint (T1) → art (T2) | same |
| Material vector icons | call-site tints | palette accent | palette accent | palette accent |

*(T1 = tier-1 fallback via tint/neutral; T2 = dedicated art. Concrete tier
checklists live in the P4 exit criteria.)*

## 6. Open questions (defaults applied, push back if wrong)

1. White = **pure neutral** surfaces (near-white glass, ink text) — confirmed
   direction from previous message; still adjustable.
2. Dark = **neutral charcoal** (no green hue) — confirmed direction.
3. Picker art: 3 mini preview cards **drawn from each bundle** (no new PNGs).
4. Splash: brand-logo system flash window is acceptable on Android 12+;
   in-app splash continuity fully themed (D-13).
5. ✓ **Resolved** — notifications: build-time theme resolution + silent
   re-post of currently visible ones (`D-15`); no dismiss-all.

## 7. Phase plan (solo-dev, order matters)

| # | Phase | Contents | Est. | Exit criterion |
|---|---|---|---|---|
| P0 | Token extraction | Full hex→token table; define `NudgeyPalette`, slot registry field list | 0.5 d | table reviewed |
| P1 | Engine | `ThemeId`+`ThemeChoice`, `NudgeyThemeBundle`(palette+assets), 3 bundles, `LocalNudgeyTheme`, `AppTheme(choice)`, controller v2 + store schema legacy-map (default Forest), no-flash splash hook | 1.25 d | bundle + migration tests green |
| P2 | Designsystem internals | Nav `NavColors`→palette; glass components; dialogs/snackbars/state views; **loader family (`NudgeyLoader`, `NudgeyGlassPulse`, `NudgeyShimmer`)** | 1 d | component gallery ×3 themes |
| P3 | Feature sweeps | auth suite (login/guest/logout) → home → missions → settings → progress → focus → notifications → activities → app-level; compile-green per batch | 2.5–3 d | zero literals (lint) |
| P4 | Scheme/art tuning | neutral Light & Dark M3 schemes, glass alphas, contrast passes, drawn backdrops, icon tint audit, notification color/manifest tie-in | 1.25 d | side-by-side approved |
| P5 | Surfaces | Settings Appearance picker (flag-gated), system bars, **notification factory schedule-time theme hook**, `ThemeGallery`, cold-start splash matrix | 1 d | picker persists; rotation/process-death ok |
| P6 | Harden + CI | color lint, store tests, docs update, task_10 README to Status_Report | 0.5 d | CI green incl. lint |

Total ≈ **8 days** focused. Flag OFF at any time keeps Forest-only app.

## 8. Risks & mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| 237 literals → regression tail | Medium | Fixed mapping + per-module sweeps + lint + gallery review |
| Glass-on-white looks weak | Med/High | Light glass recipe: darker borders, 10–14% tint, neumorphic shadow; device check |
| Art workload bloat ("everything themed") | High | D-06 tiers + slot registry; T1 fallbacks unblock v1; T2 art scheduled later |
| Lime-on-white small text contrast | Medium | Per-theme accent text variant (`#5FA824`) for text/icons; lime only on fills |
| Custom loader art for 3 themes | Medium | D-12: palette-drawn default Loader; art slots optional |
| Cold-start theme flash | Low | D-13 pre-setContent windowBackground switch; verified per theme |
| Notification theme drift (posted ≠ current) | Low | Build-time resolution + tick re-post auto-heals; optional immediate silent re-post via same ID (`setOnlyAlertOnce`)
| Forest art too dark on Dark theme | Low | Backdrop is per-theme; content art audited in P4 |
| `LocalX` misuse (components ignoring theme) | Low | CI lint also flags direct `MaterialTheme.colorScheme` bypass? (keep M3 allowed) |
| Recomposition cost on theme switch | Low | One-time full-tree recomposition; bundles are static vals |

## 9. Launch checklist (3 themes × the screen/asset matrix)

- [ ] Cold start splash per theme (`windowBackground` flash matrix incl. SYSTEM-follow)
- [ ] Login / Sign-up / Guest upgrade / logout-switch ×3 (backgrounds, glass, buttons, glows)
- [ ] Value propositions ×3
- [ ] Home incl. activity cards (walk/read/stretch/**music slot tests**) ×3
- [ ] Focus session + in-session pulse/glow loaders ×3
- [ ] Progress ×4 tab ×3 (saplings contrast)
- [ ] Missions + details ×3
- [ ] Activities + session ×3
- [ ] Notifications + recommendation cards (incl. music reco slot) ×3
- [ ] Settings / Profile / Focus settings (bell art) ×3
- [ ] Bottom nav pill/badges/glow ×3 (+ 90°-rotation corners)
- [ ] Dialogs, snackbars, empty/error states ×3
- [ ] All loading surfaces use themed loader family (no default M3 spinner left)
- [ ] Notifications: collapsed/expanded + build-time themed art; **live theme
      switch relabels an active session notification silently (same ID, no
      re-alert); nothing is dismissed**
- [ ] System bars polarity across themes (+SYSTEM follow mid-app OS toggle)
- [ ] Picker persistence, process death, rotation, flag OFF
- [ ] Store migration: legacy `LIGHT/DARK/SYSTEM` strings, bad string
- [ ] Legal link sites unaffected (web pages already themed, separate track)
- [ ] Accessibility contrast spot-check (esp. lime-on-white text)

---

*Architecture: engine, palette tables, slot registry, KMP resolution pattern,
file ledger — see `architecture.md`.*
