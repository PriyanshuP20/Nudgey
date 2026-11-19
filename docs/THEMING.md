# Theming — packs, art slots, and Ocean

> **Current build:** System, Forest, Ocean, Ocean Light, Simple Light, and Dark; default **Forest**.
> System resolves to Simple Light on a light OS and Dark on a dark OS. Current status: [`STATUS.md`](STATUS.md).

Nudgey treats a theme as a small bundle of **color + copy + art**, not just a color scheme.

```
ThemeId / ThemeChoice
        │
        ▼
NudgeyThemeBundle
  ├─ material ColorScheme
  ├─ NudgeyPalette         37 semantic tokens
  ├─ NudgeyThemeCopy       identity-specific wording
  └─ theme assets           ThemeAssetSlot → drawable
```

`NudgeyPalette` also exposes `accentSecondary` and `accentTertiary` for gradients, progress rings, and glows. Ocean maps these to aqua and coral; Ocean Light swaps in deep teal, ocean blue, sand, and coral on pale surfaces; Simple Light uses charcoal and zinc only; Forest/Dark keep the existing green stops. Theme-aware components change with the identity instead of importing Forest constants.

## Shipped identities

| Theme | Backdrop | Content art | Copy |
|---|---|---|---|
| Forest | Bundled PNGs | Bundled PNGs | Focus Tree |
| Ocean | Procedural deep-water painter | Generated Ocean PNGs | Tide Garden / reef copy |
| Ocean Light (`OCEAN_LIGHT`) | Bright aqua palette gradient | Shipped Ocean PNG pack | Tide Garden / reef copy |
| Simple Light (`LIGHT`) | Neutral paper gradient | Generated neutral line-art pack | Focus journey copy |
| Dark | Palette gradient | Forest fallbacks | Focus Tree |

## Adding art

Art slots live in `core/designsystem/.../theme/ThemeAssets.kt`.

```kotlin
enum class ThemeAssetSlot {
    HOME_CARD, HOME_ACTIVITY_WALK, …,
    ACTIVITY_FOREST, ACTIVITY_WALK, …,
    FOCUS_SAPLING, PROGRESS_SAPLING, …,
    LOGO, NOTIFICATION_BELL, …
}
```

Screens keep their bundled Forest drawable as the fallback and ask the active theme for an override:

```kotlin
Image(
    painter = themePainter(ThemeAssetSlot.HOME_CARD, HomeRes.drawable.nudgey_home_card_bg),
    …
)
```

Adding a full theme means adding one asset map (`OceanThemeAssets`) and one bundle — not editing every screen.

### Generated Ocean assets

Ocean artwork is deterministic and replaceable. Regenerate it with:

```bash
python3 scripts/generate_ocean_art.py
```

Output: `core/designsystem/src/commonMain/composeResources/drawable/ocean_*.png`.

Android notification art and wave icons live in `app/src/main/res/drawable-nodpi/` and
`app/src/main/res/drawable/ocean_ic_*.xml`.

### Generated Simple Light assets

Simple Light uses a separate neutral line-art pack, also deterministic:

```bash
python3 scripts/generate_light_art.py
```

Output: `core/designsystem/src/commonMain/composeResources/drawable/light_*.png`.
The pack is grayscale geometry only — rings, glyphs, and paper gradients.

## Backdrops
`themedBackdrop(slot, forestPainter)` now resolves:

- **Forest** → the bundled PNG passed by the feature
- **Ocean** → bundled deep-water scene (`ocean_backdrop.jpg`: surface rays + reef floor), with the glass overlays preserving text contrast
- **Ocean Light / Simple Light / Dark** → `palette.backdropGradient`

All full-screen surfaces that already call `themedBackdrop` get Ocean automatically:
login, home, focus, missions, progress, settings, splash.

## Copy

`NudgeyThemeCopy` currently covers the highest-signal identity metaphors:

- `focusJourneyTitle` — “Your Focus Tree” / “Your Tide Garden”
- `focusJourneyBody`
- `ambientDescription`

Add fields here when a new theme needs different wording rather than duplicating whole screens.

Ocean and Ocean Light share both the growth journey (“Your Tide Garden”) and the break flow (“Tidal pause”, “Let the tide reset”, “Drift a little longer”). `ThemeId.isOcean` is the identity check; `ThemeId.OCEAN_LIGHT` is the light member of that family. `ThemeId.LIGHT` is the separate neutral theme.

## Adding another theme

1. Add `ThemeId` and `ThemeChoice` values (`ThemeId.isOcean` stays false unless it belongs to the Ocean family).
2. Add a palette + Material scheme (and a copy pack if the metaphor changes).
3. Add a `NudgeyThemeBundle`.
4. Add `ThemeAssetSlot` entries to that theme's asset map.
5. Add the window-background style/color and the Settings picker label.
6. Run the asset-size budget check (Ocean is ~3.5 MB of PNGs; keep new packs lean).
