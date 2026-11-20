# Nudgey Brand System

Version 1.0 | Source: Nudgey Visual Identity System v1.0

Nudgey should feel like a premium digital-wellbeing companion, not a strict screen-time blocker. The
visual identity makes taking a break feel rewarding, calm, and positive rather than restrictive.

The approved Mindful Pause icon is the anchor: deep emerald, luminous green, glossy depth, and a pause
symbol. The UI keeps those cues while staying simpler and more readable than the icon itself.

## 1. Brand foundation

- Name: **Nudgey**
- Tagline: **A little nudge toward a better day.**
- Splash tagline: **A little more you**
- Promise: **Less mindless scrolling. More life outside your screen.**
- Personality: supportive, playful, trustworthy, growth-oriented.
- Avoid: medical claims, clinical symbols, shame, punitive language, guaranteed outcomes.

## 2. Logo and icon

- Use the approved Mindful Pause artwork as supplied.
- Do not stretch, recolor, redraw, crop, or apply extra effects.
- Keep the mark centered with safe margins.
- The launcher uses the complete rounded-square artwork as PNG resources. The forest adaptive icon
  insets those exact PNGs to the visible viewport, so the launcher mask only trims the outer plate
  edge and never crops the mark. Do not hand-trace a replacement foreground.

## 3. Color palette

| Token | Hex | Usage |
|---|---|---|
| Nudgey Emerald | `#0F9D58` | Primary actions, selected navigation |
| Growth Green | `#22C55E` | Progress, positive states |
| Electric Lime | `#A3F75A` | Signature accent; completion and reward moments |
| Forest Night | `#071A16` | Dark background, focus mode |
| Deep Surface | `#102A22` | Dark cards and surfaces |
| Warm Canvas | `#F8FAF6` | Default light background |
| Pure Surface | `#FFFFFF` | Light cards and sheets |
| Ink | `#0B1220` | Primary text on light |
| Slate | `#64748B` | Secondary text |
| Soft Mint | `#D9FBE5` | Primary container, gentle emphasis |
| Warm Amber | `#FFB84D` | Warning and attention |
| Soft Coral | `#FF6B6B` | Errors, destructive actions |

Usage ratio:

- 60% neutral backgrounds and whitespace.
- 30% green family surfaces, cards, progress, navigation states.
- 10% accents: lime, amber, coral, status colors.

Do not fill every card with bright green. Reserve lime glow for meaningful moments such as completing
a focus session.

## 4. Typography

Recommended and implemented families:

- **Manrope ExtraBold** — display and milestone moments.
- **Manrope Bold** — screen titles and section headings.
- **Manrope SemiBold** — card titles and section titles.
- **Inter Regular** — body, onboarding, settings, supporting content.
- **Inter Medium** — captions.
- **Inter SemiBold** — buttons and changing numerals.

| Role | Size | Weight |
|---|---|---|
| Display | 32–40 sp | ExtraBold |
| Screen title | 26–30 sp | Bold |
| Section title | 18–22 sp | SemiBold |
| Body | 14–16 sp | Regular |
| Button | 14–16 sp | SemiBold |
| Caption | 12–13 sp | Medium |

Use `sp`, support font scaling, and use tabular numerals for timers and changing values. Fonts are
bundled so rendering is consistent across devices. Licenses are in `docs/licenses/`.

## 5. Shape and components

| Component | Styling |
|---|---|
| Buttons | 48–56 dp height, 14–16 dp radius |
| Cards | 20–24 dp radius, 1 dp subtle border |
| Text fields | 14–16 dp radius, clear focus outline |
| Bottom navigation | Floating translucent pill, 4 destinations, selected item on lime/mint |
| Progress rings | 6–10 dp stroke, lime/green gradient |
| Icons | Rounded outline, consistent 2 dp strokes |
| Spacing | 4 dp base grid; 8, 12, 16, 24, 32 dp common |

Use gradients selectively on hero elements, focus rings, and reward moments. Keep most UI flat and
crisp. Reserve elevation for meaningful hierarchy.

## 6. Themes

- Shipped identities: **System, Forest, Ocean, Ocean Light, Simple Light, Charcoal, Plain Dark**.
- **Forest is the default** and the core Nudgey identity.
- **System** follows the OS: light → Simple Light, dark → Plain Dark.
- Ocean adds a deep-water backdrop, Tide Garden copy, and teal accents.
- Focus mode remains visually quiet; the active theme still applies.
- Never rely on color alone for success, warning, or completion.

## 7. Illustration, iconography, and motion

- Illustrations: soft geometric plants, sunlight, paths, and everyday activities. Suggest life
  outside the phone; never shame phone use.
- Icons: rounded outline with consistent stroke width. Use filled green for selected navigation.
- Motion: 180–280 ms transitions, gentle progress-ring animation, soft glow on completion, restrained
  haptics. Avoid endless or distracting animation.

## 8. Accessibility

- Maintain WCAG AA contrast for text and controls.
- Never use color alone for meaning.
- Respect font scaling and reduced-motion preferences.
- Keep touch targets at least 48 dp.
- Avoid red error styling for ordinary usage; keep the tone supportive.
- Keep focus screens quiet: no unnecessary badges, animations, or competing calls to action.

## 9. Implementation map

| Brand token | Code |
|---|---|
| Palette and Material color schemes | `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/theme/Color.kt` |
| Typography | `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/theme/Typography.kt` |
| Shapes | `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/theme/Shape.kt` |
| Theme entry point | `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/theme/Theme.kt` |
| Bundled fonts | `core/designsystem/src/commonMain/composeResources/font/` |
| Window and splash colors | `app/src/main/res/values*/colors.xml`, `themes.xml` |

The Compose theme is the source of truth for on-screen styling. XML theme values exist only for the
launch window and splash screen.
