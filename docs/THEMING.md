# Theming — packs, art slots, and Ocean

> **Current build:** System, Forest, Ocean, Ocean Light, Simple Light, Charcoal, and Plain Dark; default **Forest**.
> **Updated 2026-11-29:** the Ocean/Ocean Light value-proposition art and the themed goal step are
> shipped on `feature/ui-ux-improvements`; the dated product/UX audit is
> [`reviews/2026-11-29-product-ux-audit.md`](reviews/2026-11-29-product-ux-audit.md).
> System resolves to Simple Light on a light OS and Plain Dark on a dark OS. Current status: [`STATUS.md`](STATUS.md).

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

`NudgeyPalette` also exposes `accentSecondary` and `accentTertiary` for gradients, progress rings, and glows. Ocean maps these to aqua and coral; Ocean Light swaps in deep teal, ocean blue, sand, and coral on pale surfaces; Simple Light and Plain Dark use charcoal and zinc only; Forest/Charcoal keep the existing green stops. Theme-aware components change with the identity instead of importing Forest constants.

## Shipped identities

| Theme | Backdrop | Content art | Copy |
|---|---|---|---|
| Forest | Bundled PNGs | Bundled PNGs | Focus Tree |
| Ocean | Procedural deep-water painter | Generated Ocean PNGs | Tide Garden / reef copy |
| Ocean Light (`OCEAN_LIGHT`) | Bright aqua palette gradient | Shipped Ocean PNG pack | Tide Garden / reef copy |
| Simple Light (`LIGHT`) | Neutral paper gradient | Generated neutral line-art pack | Focus journey copy |
| Charcoal (`DARK`) | Palette gradient | Forest fallbacks | Focus Tree |
| Plain Dark (`DARK_PLAIN`) | Neutral charcoal gradient | Generated neutral line-art pack | Focus journey copy |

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

### Onboarding value-proposition art

The first-run carousel is baked art selected by theme in
`app/.../ValuePropositionArt.kt`:

- Forest, Charcoal, Simple Light, Plain Dark → `nudgey_value_prop_1..3`
- Ocean and Ocean Light → `nudgey_value_prop_ocean_1..3`

The Ocean pages are full-bleed mockup art with the status bar, top chrome,
Back label, and CTA removed; live Compose still owns Skip, page counter, Back,
Next/Get started, the goal step, and the first-session card. Ocean pages keep
their baked progress dots in portrait, so the live dots pill is suppressed
there; on short/wide windows where `Crop` + `TopCenter` hides the baked dots,
the live pill returns. The side pager arrows are suppressed for Ocean because
the translucent Forest-style arrows lose contrast over the bright artwork.

The goal step is Compose-owned and theme-aware: Forest uses a warm
cream-to-sage surface with a leaf motif, Ocean/Ocean Light a pale-aqua surface
with a waves motif, and the selected card/CTA use the theme accent. A
full-bleed goal-step backdrop variant with per-goal motifs is present in the
working tree as of 2026-11-29 (uncommitted, compiles, not yet device-verified);
treat it as WIP until it is committed and verified.

The three Ocean onboarding PNGs add ~5.5 MB to the app resources. Keep the
asset-size budget in mind when adding further onboarding variants.

### Generated neutral assets

Simple Light and Plain Dark share one deterministic generator with two modes:

```bash
python3 scripts/generate_neutral_art.py light
python3 scripts/generate_neutral_art.py plain
```

Output: `core/designsystem/src/commonMain/composeResources/drawable/light_*.png` and
`plain_*.png`. The packs are grayscale geometry only — rings, glyphs, and paper gradients.

## Backdrops
`themedBackdrop(slot, forestPainter)` now resolves:

- **Forest** → the bundled PNG passed by the feature
- **Ocean** → bundled deep-water scene (`ocean_backdrop.jpg`: surface rays + reef floor), with the glass overlays preserving text contrast
- **Ocean Light / Simple Light / Charcoal / Plain Dark** → `palette.backdropGradient`

All full-screen surfaces that already call `themedBackdrop` get Ocean automatically:
login, home, focus, missions, progress, settings, splash.

## Copy

`NudgeyThemeCopy` currently covers the highest-signal identity metaphors:

- `focusJourneyTitle` — “Your Focus Tree” / “Your Tide Garden”
- `focusJourneyBody`
- `ambientDescription`

Add fields here when a new theme needs different wording rather than duplicating whole screens.

Ocean and Ocean Light share both the growth journey (“Your Tide Garden”) and the break flow (“Tidal pause”, “Let the tide reset”, “Drift a little longer”). `ThemeId.isOcean` is the identity check; `ThemeId.OCEAN_LIGHT` is the light member of that family. `ThemeId.LIGHT` and `ThemeId.DARK_PLAIN` are the separate neutral themes; `ThemeId.isNeutral` covers both.

## Adding another theme

1. Add `ThemeId` and `ThemeChoice` values (`ThemeId.isOcean` stays false unless it belongs to the Ocean family).
2. Add a palette + Material scheme (and a copy pack if the metaphor changes).
3. Add a `NudgeyThemeBundle`.
4. Add `ThemeAssetSlot` entries to that theme's asset map.
5. Add the window-background style/color and the Settings picker label.
6. Run the asset-size budget check (Ocean is ~3.5 MB of PNGs; keep new packs lean).
