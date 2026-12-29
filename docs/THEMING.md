# Theming — packs, art slots, and identities

> **Current build:** System, Forest, **Emberlands (Fire)**, Ocean, Ocean Light, Simple Light, Charcoal, and Plain Dark; default **Forest**.
> **Updated 2026-12-05:** Emberlands — a living volcanic fantasy world of fire spirits,
> a phoenix growth companion and procedural crystal/lava environments — is implemented
> on `feature/fire_theme` and device-verified on the LM-F100.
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
  ├─ NudgeyPalette         extended semantic tokens
  ├─ NudgeyThemeCopy       identity-specific wording
  └─ theme assets           ThemeAssetSlot → drawable
```

`NudgeyPalette` also exposes `accentSecondary`, `accentTertiary`, `success`,
`actionGradient` and `controlBorder` for gradients, progress rings, glows,
success states, primary fills and non-text control boundaries. Ocean maps these to aqua and coral; Ocean Light swaps in deep teal, ocean blue, sand, and coral on pale surfaces; Simple Light and Plain Dark use charcoal and zinc only; Forest/Charcoal keep the existing green stops. Theme-aware components change with the identity instead of importing Forest constants.

## Shipped identities

| Theme | Backdrop | Content art | Copy |
|---|---|---|---|
| Forest | Bundled PNGs | Bundled PNGs | Focus Tree |
| **Emberlands (`FIRE`)** | **Procedural volcanic kingdom + ember field** | **Procedural spirits/phoenix/scene; generated PNGs for secondary slots** | **Ember Path / Ember Garden / Phoenix stages** |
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

Adding a full theme means adding one asset map (`OceanThemeAssets`) and one
bundle, plus any identity-owned ambient/copy/onboarding branches. Feature
screens keep consuming semantic tokens; they do not own theme hexes.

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

### Emberlands world

Ember is a world, not a palette pass. `core/designsystem/.../component/emberlands/`
owns the original procedural art:

- **Five fire spirits** (`EmberSpirit`): Emberling, Sol, Cinder, Flare and Pyra,
  each with a distinct silhouette, personality, crest, eyes and idle/blink/
  look/touch/celebrate animation.
- **Phoenix** (`PhoenixCompanion`): Egg, Hatchling, Young, Growing and Evolved
  stages mapped 1:1 to the existing `ProgressTreeStage` indexes. No XP or
  threshold is invented.
- **EmberlandsScene**: cached layered volcano, lava river, floating islands,
  crystals, mushrooms, fog, embers and rare fauna; variants for Home, Focus,
  Activities, Missions, Progress, App Limits, Settings, Splash and Login.
- **Rare fauna**: lava slug, magma beetle, crystal moth and volcanic bird.
- **EmberlandsSigil**: the original obsidian crystal/phoenix-feather crest used
  as the Fire motif, logo and theme preview.

All animation phases are read in Canvas draw/layer passes only; reduced motion
and low-RAM devices freeze the world. Settings uses a restrained, creature-free
variant; Focus uses a dark sanctuary scrim.

### Generated Ember assets

Ember's **hero surfaces** use the procedural Emberlands world above. The
deterministic PNG pack still supplies secondary slots and notification art;
regenerate it with:

```bash
python3 scripts/generate_fire_art.py
```

Output:

- `core/designsystem/src/commonMain/composeResources/drawable/fire_*.png` for
  all 33 `ThemeAssetSlot`s, plus `first_session_fire.png`;
- `app/src/main/res/drawable-nodpi/nudgey_value_prop_fire_1..3.png`;
- `app/src/main/res/drawable-nodpi/fire_notif_art_{active,paused,break,completed}.png`.

The pack is ~1.7 MB (41 files) and is inside the ≤4.5 MB theme budget. The
script is deterministic: a second run produces no diff. The art language is
basalt darkness, one warm light source, molten gradients, ember sparks, warm
rim light and vignette; no Ocean/Forest motifs and no baked text/dots/CTA in
the onboarding pages.

The signature atmosphere is procedural: `FireAmbientEmbers` (one canvas, one
18 s loop, frozen under reduced motion/low-RAM) supplies the radial glow and
rising embers; `FireCelebration` is a one-shot 900 ms focus-completion bloom.
Fire notifications have their own layouts, backgrounds, small/timer icons and
four state artworks; action icons stay the neutral brand set.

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
- **Ember** → `palette.backdropGradient` plus the `FireAmbientEmbers` field (volcanic surfaces, molten glow)
- **Ocean** → bundled deep-water scene (`ocean_backdrop.jpg`: surface rays + reef floor), with the glass overlays preserving text contrast
- **Ocean Light / Simple Light / Charcoal / Plain Dark** → `palette.backdropGradient`

All full-screen surfaces that already call `themedBackdrop` get the active
identity automatically: login, home, focus, missions, progress, settings,
splash. Ember gets the palette gradient plus the ember field; Ocean gets its
deep-water painter.

## Copy

`NudgeyThemeCopy` currently covers the highest-signal identity metaphors:

- `focusJourneyTitle` / `focusJourneyBody` — “Your Focus Tree” / “Your Tide Garden” / “Your Ember Path”
- `ambientDescription`
- `completionGrowthLine` — “added a leaf to your tree” vs “fed your ember”
- `settingsTuneTitle` — “Tune your grove” vs “Tune your fire”
- `streakCalendarDescription`
- `reportTitle` / `reportSubtitle` / `reportStageLabel` / `reportShareBody`
- `moodLowTitle` / `moodHighTitle`
- `resetTitle` / `resetBody` / `resetAction` (the streak-reset card)

Add fields here when a new theme needs different wording rather than duplicating whole screens.

Ocean and Ocean Light share both the growth journey (“Your Tide Garden”) and the break flow (“Tidal pause”, “Let the tide reset”, “Drift a little longer”). `ThemeId.isOcean` is the identity check; `ThemeId.OCEAN_LIGHT` is the light member of that family. `ThemeId.LIGHT` and `ThemeId.DARK_PLAIN` are the separate neutral themes; `ThemeId.isNeutral` covers both.

Ember is the dark-only Fire identity (`ThemeId.FIRE`, `ThemeId.isFire`). It
ships its own palette, generated art, ambient field, motif, garden variant,
onboarding pages, window background and notification surfaces. `ThemeChoice.FIRE`
persists as `FIRE`; `fromStored` also accepts `EMBER`.

## Adding another theme

1. Add `ThemeId` and `ThemeChoice` values (add an identity helper such as `isFire`; `isOcean` stays false unless it belongs to the Ocean family).
2. Add a palette + Material scheme (and a copy pack if the metaphor changes).
3. Add a `NudgeyThemeBundle`.
4. Add a deterministic generator and `ThemeAssetSlot` map if the theme owns artwork.
5. Add the window-background style/color, the Settings picker label and any notification layouts.
6. Run the asset-size budget check (Ocean is ~5.7 MB; Ember is ~1.7 MB; keep new packs lean).
7. Run the identity branches (Home/Focus/Progress/Missions/garden/onboarding) and verify on the physical device.
