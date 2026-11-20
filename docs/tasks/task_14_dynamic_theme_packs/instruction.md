# Task 14 — Dynamic Theme Pack Download (instruction record)

Date: 2026-11-20 · Status: **Backlog — planning complete, not scheduled**
Backlog ID: **E-11** · P2 · Effort: **L (3–5 d)** · Area: theming/perf · Pairs with: E-02 (asset size), realizes task_10 D-08 seam (`RemoteBundleProvider`)
Backlog: [`../BACKLOG.md`](../BACKLOG.md)

## Objective

Ship the APK with only the neutral themes (**SYSTEM, Simple Light, Plain Dark, Charcoal**) bundled. The identity themes (**Forest, Ocean, Ocean Light**) become on-demand downloadable packs, cutting ~30 MB of artwork + 2 soundscapes from the install size. Forest and Ocean share no pack; Ocean Light shares the Ocean pack.

## Canonical documents

| Document | Contents |
|---|---|
| This file | Scope, decision ledger (D-01…D-12), phase plan P0–P5, risks, out-of-scope |
| (on start) `planning.md` | Ground-truth audit of call sites, per-file size table, final pack inventory |

## Decisions (locked 2026-11-20, owner-approved in chat)

| ID | Gist |
|---|---|
| D-01 | Bundled themes: SYSTEM, LIGHT, DARK_PLAIN, **DARK (Charcoal)**. Charcoal currently borrows Forest's feature art via the fallback path → it switches to the bundled neutral line-art pack |
| D-02 | Downloadable packs: `forest`, `ocean` (OCEAN_LIGHT shares `ocean`). Pack = artwork + soundscape (`soundscape_forest.ogg` / `soundscape_ocean.ogg`; rain stays bundled) |
| D-03 | Fresh-install default theme changes FOREST → **SYSTEM** (`ThemeChoice.fromStored(null)` and `SettingsViewModel` default); new bundled neutral splash + value-props art |
| D-04 | Hosting: versioned `theme-packs/{packId}/` deployed with the website (`website/public/theme-packs/`), manifest.json with version, file list, sizes, sha256 |
| D-05 | Downloads are **manual from the theme picker only** — no auto-download. Tile shows size, progress ring, retry on failure, Remove to reclaim space |
| D-06 | Self-hosted packs, **not** Play Asset Delivery (sideload/`adb install` workflow must keep working). Ktor (existing) downloads; sha256 verify; extract to temp dir; atomic rename into `filesDir/theme-packs/{id}/{version}/` |
| D-07 | Release-build stripping: release APK ships slim; **debug/test builds keep packs bundled** so the existing 30+ device tests stay green |
| D-08 | Android-first. iOS gets expect/actual stubs (`ThemePackStorage` returns NotInstalled) and keeps bundled art |
| D-09 | Art loading for pack themes: Coil3 (already in catalog) `rememberAsyncImagePainter(File)` with a neutral placeholder while loading; bundled themes keep `painterResource` |
| D-10 | `ThemeController.setChoice` is gated: a theme whose pack is not installed cannot be selected. Startup fallback: selected theme with missing pack → resolves to SYSTEM + one-time notice (never a broken UI) |
| D-11 | Installed pack version persisted like the existing SharedPreferences stores (mirrors `SharedPreferencesThemeStore`) |
| D-12 | Motion layers (fireflies, leaf trail, aquarium, lighting) are code-gated on theme id — **zero changes**; they light up automatically once the pack is installed |

## Ground truth (verified 2026-11-20)

- Artwork ≈ 34 MB in APK: 9.2 MB themed packs in `core/designsystem` (`ocean_*`/`light_*`/`plain_*`), ~25 MB Forest fallback art inside feature modules, 656 KB raw soundscapes in `app/res/raw`.
- Single resolver choke point: `themePainter`/`themeDrawable`/`themePainterOrNull` in `core/designsystem/.../theme/ThemeAssets.kt` — 29 call sites.
- **Larger mechanical migration**: Forest fallback art is referenced directly per feature (`painterResource(HomeRes.drawable.home_forest_bg)` etc.); those files move out of `composeResources` into the pack source dir, and call sites move to the resolver with a bundled neutral fallback.
- Existing infra: Ktor 3.6 client (`core/network`), Coil 3.3 in `gradle/libs.versions.toml` (needs wiring into the design system module), website static hosting, `SoundscapePlayer` maps `FocusSound` → `R.raw`.
- Theme picker: `SettingsThemeDialog` → `ThemePreviewTile` grid in `feature/settings/.../SettingsScreen.kt`.

## Execution protocol (when implementation starts)

1. **P0 — Measure & inventory**: release APK size before/after; per-file size table; freeze the pack file list per pack id.
2. **P1 — Pack pipeline**: `scripts/pack_theme_packs.py` (copies Forest art out of feature modules + Ocean art from core into `theme-packs/src/{forest,ocean}/`, writes manifest.json, outputs to `website/public/theme-packs/`); release-build stripping flag; publish v1 packs.
3. **P2 — `core/themepacks` module**: `ThemePackId`, `ThemePackManifest` + JSON parsing, `ThemeChoice.packId()` mapping, `ThemePackRepository` (state machine `NotInstalled → Downloading(progress) → Installed(version) | Failed`, cancel/remove), expect/actual `ThemePackStorage`, Ktor downloader. iOS stubs.
4. **P3 — Resolver & migration (largest)**: Coil-based pack painter in `ThemeAssets.kt`; migrate every feature-level Forest fallback call site to the resolver (per-module batches, compile-green each); neutralize splash/onboarding; `SoundscapePlayer` pack resolution; default → SYSTEM; selection gating + startup fallback.
5. **P4 — Settings UX**: tile states (Download / progress / installed / error / remove), localized EN/ES/HI strings.
6. **P5 — QA & docs**: commonTest (manifest parsing, state machine, pack mapping, fallback resolution, storage verify/remove with fake downloader); androidTest download flow against a bundled fixture pack (progress → installed → select → applied) + missing-pack fallback; size before/after recorded; update `docs/THEMING.md`, `ASSET_GUIDE.md`, `UX_UI_TRACKER.md`; CI publishes packs with releases.

## Risks

- Release-only stripping means debug APKs don't reflect final size (measured on release only).
- Feature-art migration touches most feature modules mechanically — highest-churn phase; resolver + neutral fallback is the safety net.
- Coil3 file decoding must be wired into `core/designsystem` (catalog has it; wiring + config only).
- Offline users on a pack theme after an app update → SYSTEM + notice (D-10).

## Out of scope

- Play Asset Delivery; auto-downloads / auto-update of packs (D-05).
- iOS dynamic packs (D-08 — seam only).
- Making palettes/copy downloadable — code stays in the APK; only artwork + soundscapes are packs.
- Launcher icons and app-level chrome stay bundled (tiny).
