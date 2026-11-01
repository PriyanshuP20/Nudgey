# Task 10 — Dynamic Theme System (instruction record)

Date: 2026-11-01 · Status: **Planning complete — approved by owner (chat session); implementation pending**

## Canonical documents

| Document | Contents |
|---|---|
| [`planning.md`](planning.md) | Objective, ground-truth audit, scope (in/out), **decision ledger D-01…D-16**, asset disposition (slot table), open questions (all resolved), phase plan P0–P6 (~8 d), risk table, 3×20 launch checklist |
| [`architecture.md`](architecture.md) | Current vs target data flow, `NudgeyThemeBundle` model, controller/store schema v2 + legacy migration, M3 schemes per theme, `NudgeyPalette` token table, `NudgeyAssets` slot registry + KMP resolution pattern, loaders, splash/cold-start hook, hex→token migration map, file-change ledger, verification plan |

## Session record (what was approved and added, in order)

1. **Rev 1** (static plan): three themes (Forest/White/Dark), engine in
   `core/designsystem/theme`, bundle model, sweep of ≈237 hardcoded color
   literals, Settings picker behind `Feature.THEMES`, `ThemeGallery`
   storybook, CI color lint.
2. **Rev 2** (full-asset theming — owner request: "everything theme specific"):
   icons (custom PNG art + Material tints), **future music slots reserved**,
   loader family, splash (cold-start windowBackground + in-app), auth suite
   (login/guest/logout), notification surfaces. Introduced the asset
   slot registry + tier system (capability complete, art work tiered).
3. **Decision refined — notifications (D-15, locked 2026-11-01)**: themes
   resolve **when each notification is built** (alarm fire / session tick /
   FCM arrival — all paths build on-device via `FocusNotificationFactory`;
   FCM goes through `NudgeyMessagingService` → `NotificationService.notify`).
   On a live theme switch the currently posted surfaces relabel **silently**
   via the existing tick re-post machinery (`manager.notify` same ID +
   `setOnlyAlertOnce(true)`); an optional immediate re-post is allowed for
   instant relabel. **Never dismiss-all** on theme change — the active
   session notification carries user actions/state. Channel colors stay a
   one-time brand constant (`ensureChannels`); per-notification
   `setColor(palette.accent)` is what varies. Evidence: `factory.buildActive`
   built at fire time; line 269 `setOnlyAlertOnce`; tick-driven updates.

## Decision ledger (D-01…D-16 one-liners)

| ID | Gist |
|---|---|
| D-01 | Engine + all theming in `core/designsystem/theme`; features import no colors/drawables |
| D-02 | Theme = immutable bundle: M3 scheme + `NudgeyPalette` + `NudgeyAssets` |
| D-03 | Choices: System / Forest / White / Dark; default **Forest** (fixes accidental LIGHT default) |
| D-04 | SYSTEM-follow resolves to neutral White/Dark only; never Forest |
| D-05 | ElectricLime accent family in all themes (`accentInk` for small text on light) |
| D-06 | Tiered art: Tier A palette-driven (all themes free); Tier B per-theme PNGs (Forest full; White/Dark reuse→replace) |
| D-07 | Picker behind `Feature.THEMES` (debug ON, release OFF until QA) |
| D-08 | New theme = one bundle object; remote packs = future `RemoteBundleProvider` seam |
| D-09 | No restart; compile-time `when(theme)` maps for per-theme `Res.drawable.*` (KMP has no `-night` qualifiers) |
| D-10 | Hex→token sweep by module, compile-green per batch; CI lint blocks regressions |
| D-11 | Icon indirection: `IconSlot` for custom art; Material glyphs shared, tinted per theme |
| D-12 | Loader family (`NudgeyLoader`, `NudgeyGlassPulse`, `NudgeyShimmer`); art loaders optional above palette-drawn default |
| D-13 | Splash: sync store read pre-`setContent` → per-theme `windowBackground`; in-app splash bundle-drawn |
| D-14 | Auth suite fully bundle-driven (login/guest/logout/swicth) |
| D-15 | Notifications: build-time resolution; live switch = silent re-post; never dismiss; channel color constant |
| D-16 | Music (future) slots reserved now; future art lands directly in Tier B |

## Execution protocol (when implementation starts)

1. **P0 first**: freeze the hex→token table (architecture §7) — it is the
   contract for every sweep. No sweeping before P1 lands.
2. **Engine before pixels**: `ThemeId`/`ThemeChoice` → bundles →
   `LocalNudgeyTheme`/`nudgeyTheme()` → controller v2 + store migration →
   unit tests for legacy strings (`LIGHT/DARK/SYSTEM` → new ids, bad →
   Forest) *before* touching any screen.
3. **Byte-identity rule**: through P1–P3 Forest must render pixel-identical
   (same hexes through tokens). Any perceived change = the sweep broke
   something — stop, diff, fix before proceeding.
4. **Sweep order** (P3): auth suite → home → missions → settings → progress →
   focus → notifications → activities → app-level. Compile-green + gallery
   spot-check per batch; the batch that introduces the loader family lands
   together with the focus sweep.
5. **Guardrails while sweeping**: no new `Color(0x`/`Color.White`/`Res.drawable.*`
   imports in feature UI (CI lint joins when P6 lands; until then honor the
   convention); loaders only via the family; screens read `nudgeyTheme()`, not
   `Color.kt` vals.
6. **P5 surfaces**: Settings `AppearanceSection` shows 3 bundle-drawn preview
   cards; ensure persistence + process-death/rotation; notification factory
   gets `setColor` + optional immediate re-post hook; `ThemeGallery` debug
   route gated the same way as the picker.
7. **Release posture**: `Feature.THEMES` OFF in release until the 3×20
   checklist passes; then flip ON and keep Forest as default install state.

## Out of scope record (so it isn't re-litigated)

- No remote/downloadable themes in v1 (seam documented in D-08).
- No per-theme typography/shapes; no user-picked accents.
- Posted system notifications are not live-restyled (impossible on Android;
  D-15 defines the healing behavior).
- iOS: nothing Android-only enters commonMain; `UserDefaultsThemeStore` keeps
  parity; the KMP no-qualifiers rule applies there too.
