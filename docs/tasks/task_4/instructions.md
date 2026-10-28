# Nudgey Home Screen Redesign — Premium Emerald Glow & Ambient Motion

## Objective

Redesign the existing Nudgey Home screen to match the approved premium dark-emerald visual direction.

**Do not redesign the entire screen from scratch.** Preserve the original Home screen's content, information hierarchy, navigation, and functionality. Improve the background, surfaces, and visual emphasis so the main “Start Your Break” card becomes the clear focal point.

Use the existing Nudgey brand identity:
- Deep forest green and emerald surfaces.
- Bright lime and yellow-green accents.
- Premium botanical imagery.
- Soft atmospheric lighting.
- Rounded glass-like cards.
- Manrope headings and Inter body text.
- Restrained, fluid animations.

The final result should feel premium, calming, tactile, and alive—not like a neon gaming interface.
Also match the bottom item cards(time card/days card/ 4 suggested something else card to match the theme)

## 1. Preserve the original Home screen structure

Keep these sections in their current order:

1. Status bar and Nudgey brand header.
2. Notification and profile actions.
3. Date and “Make room for life.” heading.
4. Supporting tagline.
5. Main “Start Your Break” card.
6. Daily focus-time and streak statistics.
7. “Try something instead” activity section.
8. Existing bottom navigation.

Retain the existing functionality of every interactive element. Do not remove sections, replace navigation destinations, change product behavior, or introduce unnecessary new content.

The main focus card should gain visual prominence through depth, lighting, contrast, and motion—not by making every other section brighter.

## 2. Background redesign

Replace the flat or overly bright background with a dark, atmospheric botanical environment.

### Base surface
- Use deep forest green, approximately `#03130F`.
- Blend into dark emerald, approximately `#06271B`.
- Keep the lower screen slightly darker so the activity cards and bottom navigation remain readable.
- Use a restrained radial gradient behind the main focus card.

### Botanical imagery
Use the approved Nudgey background assets wherever available.

- Place soft, out-of-focus leaves around the outer edges.
- Keep the center behind the main focus card relatively calm and uncluttered.
- Introduce subtle green and golden bokeh near the upper corners.
- Use a soft vignette to draw attention toward the main card.
- Apply a dark overlay wherever background details interfere with text.

Do not place large leaves behind headings or icons. Do not reuse the same obvious leaf pattern repeatedly.

### Depth layers
Create a layered visual hierarchy:

1. Base forest-green background.
2. Blurred botanical background imagery.
3. Subtle ambient light and bokeh.
4. Foreground cards and content.
5. Main focus card with the strongest elevation and glow.

Background effects must remain behind all interactive elements and must not intercept touch events.

## 3. Main “Start Your Break” card — Primary focal point

This card must be the most visually prominent element on the Home screen.

Preserve its existing content, including:
- “START YOUR BREAK”
- “Take 10 minutes back.”
- Supporting description.
- “Start Focus” primary action.
- Duration and benefit chips.
- Approved scenic artwork.

### A. Card surface and shape

- Use a deep emerald surface with a subtle dark-to-green gradient.
- Keep the approved scenic image visible, with its brightest region positioned toward the right where possible.
- Use rounded corners consistent with the existing reference, approximately 26–32 dp.
- Add a thin emerald or lime-tinted border.
- Preserve sufficient contrast behind all text.
- Avoid excessive transparency or a glass effect that reduces readability.

### B. Elevation

Give the card a clear sense of physical depth above the background.

- Add a soft, wide, low-opacity green shadow beneath the card.
- Add a subtle dark shadow for separation from the background.
- Use a slight luminous edge around the card's border.
- Keep the shadow soft rather than sharp or black.
- Maintain consistent elevation when the card is idle.

The card should feel elevated, but it must remain integrated with the surrounding screen rather than appearing to float disconnected from the layout.

### C. Ambient lime glow

Create a subtle lime glow around the card's outer edge.

Suggested starting color: `#A3F75A`.

The glow should be strongest around the corners and upper edge, with a softer halo extending outward. The border itself should remain crisp.

Implement the glow as a separate, non-interactive visual layer behind the card.

Recommended construction:
- A rounded shape slightly larger than the card.
- A blurred lime or emerald stroke.
- Low opacity.
- A second, wider and softer halo with even lower opacity.

Use restrained alpha values and test on the actual background. Avoid a thick, uniformly bright neon outline.

The glow should make the card stand out immediately without overpowering the Start Focus button or scenic artwork.

## 4. Main card animations

All animations must be subtle, continuous where appropriate, and optimized for Android.

### A. Breathing glow

Create a slow breathing animation around the card.

- Gradually increase and decrease the glow opacity.
- Make a very small change to the glow radius or spread.
- Keep the card's actual dimensions and layout unchanged.
- Use a smooth ease-in-out curve.
- Complete one full breathing cycle approximately every 3.5–5 seconds.

Suggested ranges:
- Glow opacity: approximately 0.10–0.25.
- Blur radius: approximately 12–24 dp.
- Optional halo scale: approximately 1.00–1.015.

These are initial tuning values, not fixed requirements. Adjust them to match the visual reference.

**Important:** Animate the glow layer, not the card's layout size. The text, button, chips, and card boundaries must not move during the breathing cycle.

### B. Circling light animation

Add a small, soft lime light that travels slowly around the card's rounded perimeter.

The light should follow the card's outline rather than moving randomly across the content.

Behavior:
- Follow the rounded-rectangle path.
- Move clockwise at a slow, steady speed.
- Use a soft luminous head and a short, fading tail.
- Keep the effect subtle enough that users notice it peripherally.
- Complete one circuit approximately every 8–12 seconds.
- Fade the light smoothly at the end of the path before it repeats, avoiding a visible jump.

Implementation options:
- Draw the path using Compose `Canvas` and a rounded-rectangle path.
- Use a path-measure utility to obtain the position of the moving light.
- Draw a soft radial gradient or blurred circle at the current path position.
- Optionally render a short, fading trail behind the light.

Clip the effect to the card's perimeter region so it does not spill over the text, button, or scenic artwork.

Do not animate a bright ring continuously around the entire card. Only a small moving light should be visible at a time.

### C. Ambient background movement

Use optional, very subtle movement in the background:
- Slowly drift a few approved leaf particles.
- Move soft bokeh highlights by a few dp.
- Keep background movement independent of the card's breathing animation.

Avoid creating a particle system if the existing artwork already provides enough depth.

### D. Animation synchronization

Do not synchronize every animation to the same period.

For example:
- Card glow: 4.2-second breathing cycle.
- Perimeter light: 10-second circuit.
- Background drift: a much slower, independent cycle.

Vary the phase or starting offset so the entire screen does not brighten and dim simultaneously.

This creates a more organic and premium result.

## 5. Start Focus button

The primary button must remain the most important interactive element inside the card.

### Visual treatment
- Bright lime-to-green gradient.
- Dark emerald or near-black text and play icon.
- Fully rounded pill shape.
- Strong text contrast.
- Subtle elevation.
- Clear pressed state.

The button should be visually brighter than the card border but should not cast an equally strong glow.

### Interaction animation
On press:
- Scale down very slightly, around `0.98`.
- Reduce elevation briefly.
- Restore smoothly on release.
- Use a restrained ripple or equivalent press indication.

Do not apply an endless pulse to the button. The main card glow provides the ambient invitation; the button should remain calm and immediately actionable.

On click, preserve the existing Start Focus navigation and session behavior.

Prevent duplicate navigation events from rapid repeated taps.

## 6. Header and hero section

Keep the header and “Make room for life.” section visually calm.

### Header
- Preserve the approved Nudgey logo without alteration.
- Use white text for the brand name.
- Use muted sage for the tagline.
- Keep notification and profile actions in dark translucent circular containers if that matches the approved design.
- Preserve existing notification badges and click behavior.

### Hero heading
- Keep “Make room for life.” as the primary heading.
- Use white for the main text and lime for the emphasized word or existing leaf accent.
- Maintain clear typography and line breaks.
- Keep the supporting tagline in muted sage.

The heading should lead the eye toward the focus card, but must not compete with its brighter visual treatment.

Do not apply the same intense glow to the logo, heading, or every icon.

## 7. Focus statistics cards

Preserve the existing focus-time and streak statistics.

Use:
- Dark emerald surfaces.
- Thin green borders.
- Soft elevation.
- Green accent for focus duration.
- Warm amber accent for streak.
- Clear white values and muted supporting text.

The statistic cards should remain visually secondary to the main focus card.

Do not add a persistent neon glow to these cards. A subtle border highlight on interaction is sufficient.

## 8. “Try something instead” section

Preserve the existing section heading, “See all” action, and activity cards.

### Activity cards
- Keep the approved lifestyle images.
- Use dark emerald lower surfaces where text is displayed.
- Apply rounded corners and thin emerald borders.
- Keep duration labels readable.
- Use consistent icon containers.
- Maintain the existing horizontal scrolling behavior.

Give the cards moderate elevation, but significantly less than the main focus card.

Avoid a strong glowing perimeter around every activity card. The visual hierarchy should remain:

1. Main focus card.
2. Daily statistics.
3. Activity discovery cards.
4. Header and secondary actions.

## 9. Bottom navigation

Reuse the existing Nudgey bottom navigation component without changing its route behavior.

- Dark emerald translucent surface.
- Thin emerald outline.
- Soft elevation from the background.
- Existing lime selected-state bubble.
- Muted inactive icons and labels.

The selected bubble must continue to wrap both its icon and label and fill almost the full usable height of the navigation bar.

Do not add a second glow animation that competes with the focus card.

Keep the navigation bar visually stable while the background and focus card animate.

## 10. Jetpack Compose implementation guidance

Inspect the existing project before implementing the effects.

Reuse the existing design tokens, assets, navigation, and composables.

Possible implementation structure:

- `HomeBackground`: base gradient, botanical artwork, and optional ambient effects.
- `HomeHeader`: logo, notification action, and profile action.
- `HomeHeroSection`: date, heading, and tagline.
- `StartBreakCard`: card content, scenic image, button, and benefit chips.
- `FocusCardGlow`: outer blurred halo.
- `FocusCardPerimeterLight`: rounded-path light animation.
- `FocusStatisticsSection`: focus duration and streak.
- `ActivitySuggestionsSection`: horizontally scrolling cards.
- Existing `NudgeyBottomNavigationBar`.

These are conceptual boundaries. Reuse existing components where possible rather than creating duplicate implementations.

### Animation APIs

Use suitable Compose APIs such as:
- `rememberInfiniteTransition` for slow, repeating ambient effects.
- `animateFloat` for glow opacity and perimeter progress.
- `Canvas` for drawing the perimeter light.
- `Path` and path-measure functionality for rounded-rectangle traversal.
- `graphicsLayer` for lightweight visual transforms.
- Existing elevation and shadow APIs for static depth.

Use the APIs available in the project's Compose version. Do not add dependencies solely to create the glow.

### Performance requirements

- Avoid rebuilding expensive bitmap filters every frame.
- Do not continuously blur the entire screen.
- Prefer static, preprocessed background artwork and small animated overlays.
- Keep animation state local to the card or background component.
- Stop or reduce decorative animation when the screen is not visible.
- Respect Android reduced-motion or animator-duration settings where practical.
- Do not use unmanaged coroutine loops for visual effects.
- Ensure all animation layers are non-interactive and cannot intercept taps.

If the perimeter light is too expensive to render on lower-end devices, retain the breathing glow and use a simpler border-light animation as a fallback.

## 11. Accessibility and usability

- Keep text contrast sufficient against the scenic artwork.
- Preserve minimum touch targets.
- Do not communicate focus state through color alone.
- Avoid rapid flashing, abrupt brightness changes, or distracting pulsing.
- Keep the Start Focus button accessible throughout the glow animation.
- Reduce or disable decorative movement when reduced-motion settings are enabled.
- Ensure the screen remains readable if background effects are disabled.

## 12. Acceptance criteria

### Background
- [ ] The Home screen uses a cohesive dark emerald botanical background.
- [ ] Background imagery remains behind the content.
- [ ] Text and cards remain readable.
- [ ] Background effects do not interfere with scrolling or taps.

### Main card
- [ ] The Start Your Break card is the dominant visual element.
- [ ] Its approved content and artwork remain unchanged.
- [ ] The card has visible elevation and soft emerald/lime ambient lighting.
- [ ] The card remains visually distinct from the surrounding background.
- [ ] Its dimensions do not change during animation.

### Glow
- [ ] The outer glow breathes slowly and smoothly.
- [ ] The glow never becomes excessively bright.
- [ ] The glow remains behind the card's content.
- [ ] The perimeter light follows the rounded rectangle accurately.
- [ ] The perimeter light moves slowly with a soft head and fading tail.
- [ ] The light loops without visible jumps or abrupt resets.
- [ ] The animation does not interfere with button interaction.

### Remaining Home screen
- [ ] Header and hero retain the original layout and behavior.
- [ ] Statistics remain secondary to the focus card.
- [ ] Activity cards retain their approved imagery and functionality.
- [ ] Bottom navigation remains unchanged in behavior and geometry.
- [ ] No unrelated feature or navigation behavior changes.

### Engineering
- [ ] The screen builds successfully.
- [ ] Animations are scoped and performant.
- [ ] No unnecessary dependencies are added.
- [ ] Decorative animations stop or reduce when the screen is not visible.
- [ ] Reduced-motion behavior is respected where practical.
- [ ] The result is visually compared against the approved Nudgey reference.

## Final instruction

First inspect the existing Home screen and the approved assets. Implement the redesign directly in the current project without replacing working features.

The desired result is a calm, atmospheric forest-green Home screen where the main Start Your Break card feels gently elevated and alive through a soft breathing glow and a slow moving perimeter light.

**The glow must attract attention without becoming a distraction. The focus card should stand out because of contrast, depth, and carefully controlled motion—not because every component on the screen is glowing.**