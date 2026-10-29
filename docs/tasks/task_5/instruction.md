# Nudgey — Premium Liquid Glass Bottom Navigation

Redesign the existing Nudgey bottom navigation bar using a premium liquid-glass aesthetic, implemented directly in the existing Jetpack Compose project.

Use the approved Nudgey Home screen and the supplied liquid-glass reference as the visual source of truth. Preserve the existing destinations, navigation behavior, item order, and selected-item geometry.

## 1. Overall appearance

Create a floating, horizontally arranged, pill-shaped navigation container with four destinations:

- Home
- Missions
- Progress
- Settings

The bar should look like translucent dark emerald glass suspended above the botanical background.

Use:
- Deep emerald-tinted translucent fill.
- Thin, reflective green-white outer rim.
- Subtle inner highlights.
- Soft background separation and realistic depth.
- Gentle lime reflections.
- Rounded edges with smooth specular highlights.
- Muted sage icons and labels for inactive items.

Suggested starting colors:
- Glass tint: `#0A241B`
- Glass border: `#78DDA4` at low opacity
- Inner highlight: `#D8FFE8` at low opacity
- Emerald shadow: `#00140D`
- Lime accent: `#A3F75A`
- Selected label: `#D7FF79`
- Inactive icon: `#91A99B`
- Inactive label: `#A7B8AD`

Reuse existing Nudgey theme tokens where available. These values are fallbacks, not a separate theme.

## 2. Liquid-glass container

Build the outer container as a rounded glass surface.

- Use a fully rounded or 32–40 dp corner radius.
- Add a subtle translucent emerald fill.
- Draw a thin border with a restrained vertical or diagonal highlight.
- Add a soft shadow beneath the container.
- Add a faint inner highlight near the upper edge.
- Allow the botanical background to show through subtly where supported.

If actual background blur is available and performs well, use a small blur radius behind the bar. Otherwise, use a translucent emerald surface with layered highlights to simulate glass.

Do not blur the icons, text, or interactive content.

The result should feel like glass with depth—not a flat green rectangle or a bright neon outline.

## 3. Selected-item capsule

The selected-item indicator is the most important component.

The lime-accented capsule must wrap both the icon and its label. It should fill nearly the entire usable height of the navigation bar and occupy only the width assigned to the selected destination.

For four equal-width navigation slots:
- Keep every slot the same width.
- Position the capsule inside the active slot.
- Use consistent horizontal and vertical insets.
- Center the icon and label vertically within the capsule.
- Keep the capsule inside the outer glass container.
- Never stretch the capsule across the entire bar.
- Never reduce it to a small oval behind only the icon.

### Capsule styling

Use a translucent emerald-green glass fill with a lime-tinted reflective edge.

Add:
- A subtle lime gradient within the capsule.
- A thin luminous border.
- A restrained inner highlight near the upper edge.
- Soft lime illumination around the capsule.
- A faint shadow that gives the capsule physical depth.

The selected icon should be bright lime, with a matching but slightly softer label. Keep the text legible at normal and increased font scales.

The selected state should be luminous but not opaque neon green.

## 4. Selection animation

Animate the capsule smoothly between the four item slots.

- Use a spring or smooth easing curve.
- Target approximately 250–350 ms for the main movement.
- Keep the capsule's height and width constant.
- Animate icon and label colors separately.
- Add a very subtle settling effect only if it remains premium.
- Avoid bouncing, wobbling, or elastic overshoot that feels playful in the wrong way.

The selected route must come from the existing navigation state. Do not maintain an independent selected index that can become inconsistent with the current route.

## 5. Liquid reflections and glow

Add restrained ambient reflections to make the glass feel alive.

### Static reflections
- A thin highlight along part of the upper edge.
- A faint inner highlight near the selected capsule.
- A soft green reflection on the lower edge.
- Optional subtle light refraction or gradient variation.

### Optional animated reflection
If it can be implemented efficiently, allow a very soft reflection to travel slowly along a portion of the outer border.

- Use a long cycle of approximately 6–10 seconds.
- Keep opacity low.
- Avoid a continuously moving bright dot or full neon ring.
- Do not let the reflection compete with the Start Focus card's perimeter-light animation.

The bar must still look polished when all animations are disabled.

## 6. Inactive navigation items

Inactive destinations must remain visually clear and equally accessible.

- Use muted sage-gray icons.
- Use muted but readable labels.
- Maintain consistent icon sizes and stroke weights.
- Keep all four items centered within their own slots.
- Preserve the same touch-target size regardless of selection.
- Do not add individual glow effects to inactive items.
- Do not shift inactive icons or labels when the selected capsule moves.

## 7. Pressed state and interaction

On press:
- Apply subtle scale feedback around `0.97–0.99`.
- Add a restrained glass tint or ripple.
- Restore smoothly on release.
- Keep the selection capsule within its slot.

Use the existing navigation controller and destination routes. Re-selecting the current destination must follow the app's established navigation behavior.

All visual overlays must be non-interactive. Taps should be handled by the actual navigation items.

## 8. Layout and system insets

- Anchor the bar at the bottom of the app content.
- Respect Android system navigation and gesture insets.
- Keep appropriate horizontal screen margins.
- Prevent the bar from overlapping important content.
- Preserve bottom content padding so the final list item can scroll above it.
- Support narrow devices and increased font scaling.
- Reuse the existing Nudgey bottom navigation component rather than adding another bar.

## 9. Jetpack Compose implementation

Inspect the existing implementation before making changes.

Reuse the existing theme, navigation routes, icons, and typography.

Recommended implementation:
- A `Box` or custom layout for the outer container.
- Equal-width navigation slots.
- One animated selection capsule positioned behind the active item.
- Separate icon and label composables.
- Layered drawing for glass borders and reflections.
- A restrained shadow and optional background blur.
- Compose animations scoped to the navigation component.

Use `Canvas` or drawing modifiers for custom highlights only where needed. Avoid expensive real-time blur, continuously redrawing the entire screen, or introducing dependencies solely for visual effects.

Keep all drawing layers behind the interactive items.

Respect reduced-motion settings and stop decorative animation when the screen is not visible.

## 10. Acceptance criteria

- [ ] The outer bar has a convincing translucent emerald-glass appearance.
- [ ] The background shows through subtly without reducing text contrast.
- [ ] The container has reflective edges and restrained depth.
- [ ] The selected capsule wraps both icon and label.
- [ ] The capsule fills nearly the full usable bar height.
- [ ] The capsule occupies only the selected item's width.
- [ ] All four navigation slots remain equal in width.
- [ ] Capsule movement is smooth and does not shift the layout.
- [ ] Inactive icons and labels remain readable.
- [ ] The bar does not compete visually with the main Start Focus card.
- [ ] Existing routes and navigation behavior remain unchanged.
- [ ] System insets and accessibility requirements are respected.
- [ ] The project compiles and the result is checked against the reference.

Implement this directly in the existing Nudgey project. Preserve the approved design language and working functionality. The final bar should feel like premium liquid emerald glass, with the selected capsule providing the primary lime glow—not like a generic Material navigation bar with a blur applied.