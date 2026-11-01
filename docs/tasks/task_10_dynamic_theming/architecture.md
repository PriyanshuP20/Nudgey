# Task 10 — Dynamic Theme System · Architecture

Companion to `planning.md` (rev 2 — full-asset theming: icons, loaders, splash,
auth flows, notifications, future music slots). All code sketched here is
`commonMain` unless noted; iOS keeps working automatically (UserDefaults store).

---

## 1. Current data flow (what exists, what leaks)

```
MainActivity (app module)
  themeController.mode (StateFlow<ThemeMode>)          ← exists
  → darkTheme: Boolean  (SYSTEM→isSystemInDarkTheme)   ← boolean collapse
  → AppTheme(darkTheme) → MaterialTheme(dark? Dark : Light)  ← exists
  → system bar icon polarity via systemBarsAppearance  ← exists

Leakage (why the app "looks forest" regardless):
  screens/components hardcode colors    (≈237 literals / 22 files)
  NavColors static object (16 hexes)    (bottom nav)
  per-feature forest PNGs as backdrops  (6 screens + content art)
  loaders use default M3 spinner + hand-rolled forest glows
  splash painted by hand (in-app) and fixed windowBackground (cold start)
  notification drawables fixed forest glass XML + nodpi art
  default ThemeMode = LIGHT ≠ shipped forest-dark identity
```

## 2. Target model

### 2.1 Identity

```kotlin
enum class ThemeId { FOREST, WHITE, DARK }              // v1 set
enum class ThemeChoice { SYSTEM, FOREST, WHITE, DARK }  // picker entry
```

### 2.2 Bundle — colors + assets together

```kotlin
data class NudgeyThemeBundle(
    val id: ThemeId,
    val isDark: Boolean,
    val material: ColorScheme,   // M3 surface semantics
    val palette: NudgeyPalette,  // extended semantic tokens (§4)
    val assets: NudgeyAssets,    // slot registry (§5)
)
val FOREST_BUNDLE = NudgeyThemeBundle(...)   // immutable static objects
val WHITE_BUNDLE  = NudgeyThemeBundle(...)
val DARK_BUNDLE   = NudgeyThemeBundle(...)
```

### 2.3 Controller / store (schema v2)

```kotlin
interface NudgeyThemeController {
    val bundle: StateFlow<NudgeyThemeBundle>  // resolved (SYSTEM→dark/light)
    val choice: StateFlow<ThemeChoice>
    fun setChoice(choice: ThemeChoice)
}
```

- Store: one string `choice.name`.
- Legacy migration at first load: `"LIGHT"→WHITE`, `"DARK"→DARK`,
  `"SYSTEM"→SYSTEM`, `null→FOREST` (fresh install; fixes LIGHT default), bad
  value→FOREST + one log.
- `DefaultThemeController`/`ThemeMode` removed (tests updated); `ThemeStore`
  interface stays as-is.

### 2.4 Composition plumbing

```kotlin
val LocalNudgeyTheme = staticCompositionLocalOf<NudgeyThemeBundle> {
    error("NudgeyThemeBundle not provided")
}

@Composable
fun AppTheme(choice: ThemeChoice, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val bundle = remember(choice, systemDark) { resolve(choice, systemDark) }
    CompositionLocalProvider(LocalNudgeyTheme provides bundle) {
        MaterialTheme(bundle.material, nudgeyTypography(), NudgeyShapes) { content() }
    }
}

@Composable fun nudgeyTheme(): NudgeyThemeBundle = LocalNudgeyTheme.current
```

`MainActivity`: collect `controller.choice` (+ a one-shot collector for
`bundle.isDark` into `SystemBarsAppearance`). Splash handled in §6.

## 3. M3 schemes per theme

| Theme | Material scheme | Notes |
|---|---|---|
| FOREST | today's `DarkColorScheme` verbatim | zero-risk carry-over |
| WHITE | today's `LightColorScheme`, neutralised | drop green-tinted containers → grays; lime-family primary |
| DARK | **new** `NeutralDarkColorScheme` | charcoal family `#101210/#171917/#1E211F`, lime accent, no green hue |

## 4. Extended palette `NudgeyPalette`

Semantic tokens distilled from observed hardcodes:

```kotlin
data class NudgeyPalette(
    // accents & inks
    val accent: Color,               // ElectricLime / deep lime (W) / lime (D)
    val accentInk: Color,            // darker accent for small text/icons on light
    val onAccent: Color,             // ink on accent fills
    val accentGlow: Color,           // glow underlines, focal halos
    val danger: Color, val onDanger: Color,

    // text ramp (replaces Color.White.copy(alpha=…))
    val textHigh: Color, val textMid: Color, val textLow: Color, val textFaint: Color,

    // glass chemistry (nudgeyStaticGlass + dialogs + nav + loaders)
    val glassTintTop: Color,        // forest 0xF20A2419
    val glassTintBottom: Color,     // forest 0xF2051A12
    val glassBorderTop: Color,      // white .22 per theme
    val glassBorderBottom: Color,   // white .05 per theme
    val glassSheenAlpha: Float,     // .08 forest / .10 white / .06 dark
    val glassOverlaySolid: Color,   // solid dialogs, forest 0xF2091D16

    // screen chrome
    val screenOverlayTop: Color,    // 0x8A04150F  (login gradient)
    val screenOverlayMid: Color,    // 0xB304150F
    val screenOverlayBottom: Color, // 0xE605130E
    val navActive: NavPillTokens,   // icon/label/border/fillTop/fillBottom/glow
    val navInactive: Color,
    val navBadge: Color,

    // drawn backdrops (when asset backdrops are null)
    val backdropGradient: List<Color>,
)
data class NavPillTokens(
    val iconOn: Color, val labelOn: Color, val borderOn: Color,
    val fillTop: Color, val fillBottom: Color, val glow: Color,
)
```

Starting values per theme (tuned in P4):

| Token | Forest (=today) | White | Dark |
|---|---|---|---|
| accent | `#A3F75A` | `#A3F75A` fills, `#5FA824` accentInk | `#A3F75A` |
| glassTint | `F20A2419→F2051A12` | `FFF6FBF5@.92→FFFFFF@.88` | `F31A1C1A→EE141614` |
| glassBorder | `FFFFFF@.22→@.05` | `0B1220@.18→@.04` | `FFFFFF@.14→@.03` |
| sheen | white .08 | black .06 | white .06 |
| text ramp | white .82/.70/.58/.45 | ink `#0B1220` ramp | warm gray ramp `#F1F2F1…` |
| overlay | TODAY's login values | white aurora gradient | charcoal gradient |

## 5. Asset layer — `NudgeyAssets` (the centership)

### 5.1 Slot registry

```kotlin
enum class AssetSlot {
    // backdrops
    BACKDROP_LOGIN, BACKDROP_HOME, BACKDROP_FOCUS, BACKDROP_PROGRESS,
    BACKDROP_MISSIONS, BACKDROP_SETTINGS, BACKDROP_SPLASH,

    // sets & content art
    ACTIVITY_WALK, ACTIVITY_READ, ACTIVITY_STRETCH,
    ACTIVITY_MUSIC,              // ← reserved now, music feature lands later
    RECO_JOURNAL, RECO_MUSIC2, RECO_WALK,
    SAPLING_ACTIVE, SAPLING_BREAK, SAPLING_COMPLETED, SAPLING_PAUSED,
    SAPLING_GROWING_STAGES_G1…G3,  // progress/missions growth stages
    BELL_SETTINGS, BELL_NOTIFICATIONS, LEAVES,
    AVATAR_FALLBACK, GOOGLE_G, LOGO,

    // loaders (art slots; defaults are palette-drawn)
    LOADER_SPLASH, LOADER_FOCUS_PULSE, LOADER_SYNC,
}

enum class IconSlot { /* subset of AssetSlot for icon-shaped art */ }

sealed interface ThemedResource {
    data class Static(val painter: Painter) : ThemedResource
    data class Animated(val render: @Composable (Color) -> Unit) : ThemedResource
    object Neutral : ThemedResource   // draw with palette defaults
}
```

*(names finalised during P0; MUSic slots get stable names when the feature
design exists — registry reserves their keys today, D-16.)*

### 5.2 Resolution (KMP has no resource qualifiers)

```kotlin
data class NudgeyAssets(
    val entries: Map<AssetSlot, ThemedResource>,
) {
    fun painterAt(slot: AssetSlot, themeId: ThemeId): Painter? = ...
}
```

Themes resolve per theme id via a compile-time `when(theme)` map referencing
static generated `Res.drawable.*` values:

```kotlin
private fun forest(): Map<AssetSlot, ThemedResource> = mapping of
    BACKDROP_FOCUS -> static(Res.drawable.focus_forest_bg), ...
private fun white(): Map<AssetSlot, ThemedResource> = mapping ...
private fun dark():  Map<AssetSlot, ThemedResource> = mapping ...
```

**Fallback chain enforced in one helper:**
`themed painter → optional shared art (tier content) → palette-drawn fallback`.
All consumers go through `rememberNudgeyResources()`; features never import
their own `Res.drawable.*` for themed art.

### 5.3 Icons

- **Material vector icons**: shared glyphs, theme via `palette.accent`/text
  ramp at call sites — free after P3.
- **Custom icon art** (activity/reco/bell PNGs): `IconSlot` → per-theme
  painter or *tinted neutral* (Tier B fallback). Forest = current refs verbatim.
- Future **music** artwork: created per-theme directly as Tier B files into
  the same slots — zero manager changes.

### 5.4 Loaders

```kotlin
@Composable fun NudgeyLoader(slot: LoaderSlot, modifier: Modifier = Modifier) {
    when (val r = nudgeyTheme().assetAt(slot)) {
        is ThemedResource.Animated -> r.render(nudgeyTheme().palette.accent)
        else -> NudgeyCircularLoader(); // palette-drawn default
    }
}
```

- `NudgeyCircularLoader` = M3 indicator, `color = palette.accent`.
- `NudgeyGlassPulse` replaces hand-rolled focus glows (breathing lime dots,
  sheen drift) — geometry shared, colors from palette (Tier A per every theme).
- `NudgeyShimmer` for list placeholders — sheen from `glassSheenAlpha`.
- Sweep rule: no `CircularProgressIndicator(...)` outside the loader family
  (CI lint additive: flag bare imports).

## 6. Splash & cold start (D-13)

```
Activity.onCreate:
  1. store.load()  (sync, prefs)   → choice
  2. bundle = resolve(choice)      (before setContent)
  3. windowBackground = chosen android style overlay
     Widget.Nudgey.Sp1_windowBg{ Forest|White|Dark } (tiny values/ files)
  4. super.onCreate + setContent { AppTheme(choice){ ... } }
```

- No flash of wrong color on cold start (incl. SYSTEM: resolves via
  `isSystemInDarkTheme()` pre-composition).
- Android 12+ system splash icon: brand logo + `windowSplashScreenFamily`
  default; the themed in-app splash covers the rest of the animation path.
- `NudgeySplashScreen` (Compose) redraws from bundle (logo, backdrop slot,
  loader) rather than hardcoding.

## 7. Migration map (hex → token) for the sweep

| Today | Token |
|---|---|
| `ElectricLime` / `0xFFA3F75A` | `palette.accent` (text uses `accentInk` on light) |
| `ForestNight` as text/ink | `onAccent` / `textHigh` (context) |
| `Color.White.copy(.55…-.82)` | text ramp buckets (`textLow/Mid/High/Faint`) |
| `0xF20A2419` / `0xF2051A12` | `glassTint{Top,Bottom}` |
| `0xF2091D16` (dialogs) | `glassOverlaySolid` |
| `0x8A04150F / 0xB304150F / 0xE605130E` | `screenOverlay{Top,Mid,Bottom}` |
| `NavColors.BarTop/BarBottom/BarMid (0xD90C271D/0xEE071A16/0xE30A211A)` | nav pill glass colors |
| `NavColors.Active{Icon,Label,Border,FillTop,FillBottom} / Inactive{Icon,Label} / Badge / Glow` | `navActive` / `navInactive` / `navBadge` |
| `SoftCoral` (+ containers) | `palette.danger` (+ M3 errorContainer) |
| every `Res.drawable.*_forest_bg` import | `AssetSlot.BACKDROP_*` resolution |
| bare `CircularProgressIndicator` | `NudgeyLoader(slot)` |

Rule: **semantic token > M3 scheme > (rare) literal inside the bundle only.**

## 8. File-change ledger

| Area | Files | Change |
|---|---|---|
| Engine | `theme/ThemeId.kt`, `NudgeyThemeBundle.kt`, `asset/AssetSlot.kt`, `asset/ThemedResources.kt` (new) | add |
| Engine | `theme/Theme.kt` (AppTheme + Local), `ThemeController.kt` (v2) | rewrite |
| Schemes | `theme/Color.kt` (+ `NeutralDarkColorScheme`, tuned light) | extend |
| Store | android/ios store impls (interface unchanged) | keep; new string semantics |
| DI | `theme/di/ThemeModule.kt` | controller v2 |
| Splash | `app/main/res/values/widget_themes.xml` (3 windowBackground styles), `MainActivity.kt` pre-setContent switch | add/rewire |
| App | `NudgeySplashScreen.kt` (bundle-drawn), `SystemBarsAppearance` consumers | rewire |
| Designsystem | `NudgeyBottomNavigationBar` (NavColors→palette), `GlassDialog`, `GlassSnackbar`, `StateViews`, `GlassSurface` defaults, `loader/NudgeyLoader.kt` (new family) | consume palette |
| Feature sweeps | auth (login/guest/logout), home, missions, settings, profile, progress, focus, notifications, activities, app-level `ValuePropositionScreen` | literal removal + slot resolution |
| Notifications | `FocusNotificationFactory.kt` (+ `NudgeyMessagingService` path via `NotificationService.notify`) resolves the **current** theme at *build* time (alarm/tick/FCM); per-notification `setColor`; on theme change an optional immediate silent re-post of posted app IDs; channels keep one-time brand color | rewire |
| Settings | `SettingsScreen` + `AppearanceSection.kt` (flag-gated), `SettingsViewModel` | picker |
| Debug | `ThemeGalleryScreen` (debug route, switch bundle in place) | add |
| CI | `scripts/check_ui_colors.py` + ci.yml step | add |
| Strings | appearance picker strings ×3 locales | add |

## 9. Verification plan

1. **Unit** — controller/store migration table (legacy + bad + fresh),
   SYSTEM resolution, slot fallback chain (themed→shared→palette-drawn).
2. **Component gallery** — `ThemeGalleryScreen`: static screenshots of key
   components ×3 themes in one screen (P2 exit).
3. **Feature screenshots** — per §9 of planning.md; P4 gate approves
   side-by-sides.
4. **Device matrix** — 3 themes × 20 checklist rows; cold-start splash matrix
   across 4 choices + SYSTEM OS toggle hypervisors.
5. **CI** — color lint (regex scans feature/app commonMain: banned `Color(0x`,
   `Color.White`, direct forest drawable imports outside bundle; allowlist
   engine files), loader-family lint, existing localization/parity checks.

## 10. Sequencing guarantee

Nothing user-visible changes until **P5**: P1–P2 add the engine and re-route
components through tokens with byte-identical Forest values; P3 makes screens
token-driven (still byte-identical); P4 tunes only White/Dark; P5 *reveals*
the picker behind the flag. The artwork of Forest is preserved exactly, and
every future asset/theme lands by adding bundle data — not code edits.
