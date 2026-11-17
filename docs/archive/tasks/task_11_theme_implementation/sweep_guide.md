# Theme sweep guide (task_11 P3)

Shared contract for migrating feature screens off hardcoded colors. Follow it
exactly — do not invent tokens, do not change layout, strings, or behavior.

## Engine API

```kotlin
// inside any @Composable:
val theme = nudgeyTheme()          // NudgeyThemeBundle
val palette = theme.palette        // NudgeyPalette
val scheme = MaterialTheme.colorScheme
```

Package: `com.littlebridge.nudgey.core.designsystem.theme` (already a dependency
of every feature). `nudgeyTheme()` is a @Composable — call it at the top of the
composable and capture it in lambdas (drawBehind, click handlers, etc.).

## Mapping table (replace → with)

| Current | Replace with |
|---|---|
| `ElectricLime`, `Color(0xFFA3F75A)` | `palette.accent` (fills/icons/gradients). Small text on light surfaces → `palette.accentInk` |
| `SoftCoral`, `Color(0xFFFF6B6B)` | `palette.danger` |
| `ForestNight` as ink/icon on lime fills | `palette.onAccent` |
| `ForestNight` as full-screen bg / gradient base | `theme.material.background` (or `palette.backdropGradient`) |
| `Color.White.copy(alpha = x)` | text ramp by bucket: x ≥ .78 → `palette.textHigh`; .68–.77 → `palette.textMid`; .52–.67 → `palette.textLow`; < .52 → `palette.textFaint` |
| White text/icons on coral/danger fill | `palette.onDanger` |
| `Color(0xF20A2419)` / `Color(0xF2051A12)` (glass card tints) | `palette.glassTintTop` / `palette.glassTintBottom` |
| `Color(0xF2091D16)` / solid dialog bg | `palette.glassOverlaySolid` |
| Glass border `Color.White.copy(alpha = .22f)` / `.05f` | `palette.glassBorderTop` / `palette.glassBorderBottom` |
| `sheenAlpha = 0.08f` / `0.06f` / `0.02f` params | `sheenAlpha = palette.glassSheen.alpha` |
| `Color(0x8A04150F)`, `Color(0xB304150F)`, `Color(0xE605130E)` (screen overlays) | `palette.screenOverlayTop`, `palette.screenOverlayMid`, `palette.screenOverlayBottom` |
| Nav colors | already migrated — do not touch `NudgeyBottomNavigationBar` |
| Material icon tint `Color.White` inside a glyph | `palette.textHigh` (or accent if it is a branded icon) |

Keep as-is (do NOT theme): `Color.Transparent`; `Color.Black` used as shadow/scrim
with low alpha; Google brand colors (`GoogleWhite`, Google logo blues/reds);
avatar photo placeholders; `Color.Unspecified`.

## Loading surfaces

Replace bare `CircularProgressIndicator(...)` with
`NudgeyCircularLoader(...)` (`com.littlebridge.nudgey.core.designsystem.component.loader`).
Replace hand-rolled pulsing dots/glows with `NudgeyGlassPulse(...)` where it is a
simple pulse; if the glow is part of a complex custom drawing, keep the drawing
but source colors from the palette.

## Per-theme backdrops

Each feature has a `*_forest_bg.png` backdrop. Replace the direct
`Image(painterResource(...))` with the themed helper:

```kotlin
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop

when (val backdrop = themedBackdrop(BackdropSlot.HOME, painterResource(HomeRes.drawable.home_forest_bg))) {
    is ThemedBackdrop.Artwork -> Image(
        painter = backdrop.painter,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
    is ThemedBackdrop.Gradient -> Box(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(backdrop.colors)),
    )
}
```

- Forest returns `Artwork` (identical to today); White/Dark return `Gradient`
  from `palette.backdropGradient`.
- Keep any pager/scroll behavior attached to the same Box/Image position.
- If a screen draws its overlay gradient over the artwork, use the palette
  overlay tokens for `Artwork`; for `Gradient` skip the extra overlay.
- Slots: `LOGIN`, `HOME`, `FOCUS`, `PROGRESS`, `MISSIONS`, `SETTINGS`.

## Hard rules

1. **No layout, spacing, shape, string, logic, or API changes.** Only color /
   painter / tint / brush sources change.
2. Use `val palette = nudgeyTheme().palette` at composition start; capture it in
   lambdas. Never call `nudgeyTheme()` inside `DrawScope`/non-composable code.
3. Do not touch files outside your assigned scope. Do not edit
   `NudgeyPalette.kt` / `Color.kt` / `Theme.kt` / engine tests.
4. Do not add new colors. If a value has no token, map it to the nearest ramp
   bucket and note it in your report (do not invent a token).
5. Remove now-unused imports of `ElectricLime`/`SoftCoral`/`ForestNight` etc.
   from swept files (compiler warnings only, but keep it clean).
6. Finish with `./gradlew :app:compileDebugKotlin` green (fix every error you
   caused). Do not commit.
