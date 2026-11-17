
# Nudgey Bottom Navigation Bar — Implementation Specification


## 1. Objective

Build a reusable, production-quality custom bottom navigation bar for the Nudgey Android app using Jetpack Compose.

Use the supplied design reference as the visual source of truth. The navigation bar must use a floating, rounded container with a dark emerald glass-like surface, a thin green border, muted inactive items, and a luminous lime selection bubble.

The most important requirement is the selected-state geometry:

**The active selection bubble must wrap both the icon and its label, fill almost the entire available bar height, and occupy only the horizontal width assigned to the selected navigation item.**

Do not implement a small oval behind only the icon. Do not use a selection indicator that spans the entire navigation bar. Do not make the bubble wider than its navigation item.

## 2. Navigation destinations

Implement four destinations in this order:

1. Home
2. Focus
3. Progress
4. Profile

Use the existing Nudgey navigation routes and icons if they already exist. Do not create duplicate destinations or replace the project's navigation architecture.

Suggested icon semantics:
- Home: house
- Focus: leaf
- Progress: vertical bar chart
- Profile: person outline

Prefer existing vector assets or Material icons where suitable. If custom icons are available in the project, reuse them. Keep icon sizes and stroke weights visually consistent.

Each item consists of:
- An icon.
- A text label.
- An optional notification badge.
- A selected or unselected visual state.

## 3. Visual design system

Use the established Nudgey dark emerald and lime palette.

Suggested color tokens:

- Bar background: `#071A16`
- Bar surface overlay: `#0B211A`
- Bar border: `#168653`
- Active bubble fill: `#103D25`
- Active bubble border: `#8FEA45`
- Active icon: `#B8FF65`
- Active label: `#D7FF72`
- Inactive icon: `#84948C`
- Inactive label: `#A7B4AD`
- Notification badge: `#FF4055`
- Optional subtle glow: low-opacity lime `#A3F75A`

These colors are starting tokens. Prefer the project's existing theme definitions if equivalent values are already available.

### Container appearance

- Use a pill-shaped outer container.
- Use a dark translucent or glass-like surface.
- Add a thin emerald border.
- Keep shadows soft and restrained.
- Use a subtle gradient only if it matches the existing Nudgey theme.
- Do not use bright green as the entire container background.
- Avoid strong blur effects that make the icons or labels difficult to read.

Suggested dimensions:
- Outer corner radius: 32–40 dp, or a fully rounded shape.
- Outer border: approximately 1 dp.
- Horizontal inset: 8–12 dp.
- Vertical inset: 6–8 dp.
- Item content padding: 4–8 dp.
- Icon size: approximately 24 dp.
- Label size: approximately 12–14 sp.
- Minimum interactive target: 48 × 48 dp.

The navigation bar must adapt to the device width rather than using a fixed pixel width.

## 4. Exact selected-state geometry

This is the highest-priority design requirement.

The outer navigation bar is divided into four equal-width item slots. Each slot owns its own full-height selection bubble.

For each item:

- The slot width is the available navigation width divided by four, after accounting for outer horizontal padding.
- The bubble width is the slot width minus the configured horizontal item inset.
- The bubble height is the full inner navigation height minus the configured vertical item inset.
- The bubble is vertically centered inside its slot.
- The icon and label are vertically stacked and centered inside the bubble.
- The bubble must wrap the icon and label together.
- The bubble must not overlap neighboring item slots.
- The bubble must not change the width of the selected slot.
- All four item slots must retain identical widths whether selected or not.

Conceptually:

`outer bar → equal-width slots → one full-height bubble inside the selected slot → centered icon and label`

Do not calculate the bubble width from the text label's intrinsic width. It should be based on the item slot so the layout remains stable when selection changes.

### Example layout

If the bar's inner content width is 360 dp, each item slot is approximately 90 dp wide.

With 5 dp of horizontal inset on each side, the bubble width is approximately 80 dp. The same geometry applies to Home, Focus, Progress, and Profile.

The active bubble should appear almost as tall as the bar's usable interior. Keep a small visible gap between the bubble and the outer border.

### Selection background implementation

Use one of these approaches:

**Preferred approach:** Draw a single selection bubble behind the selected item using a `Box` or `Canvas`, positioned within the selected slot. Animate its horizontal offset when the selected destination changes.

**Alternative:** Give each slot a fixed-width container and render a full-height rounded background only for the selected item. Animate the background's color, scale, or visibility without changing the item's dimensions.

Choose the approach that fits the existing architecture and animation quality. Do not combine competing selection animations that produce flicker or double highlights.

## 5. Selected and unselected states

### Selected state

- Show the full-height rounded lime-accented bubble behind the icon and label.
- Use a subtle dark emerald gradient or translucent green fill.
- Add a thin lime or green border.
- Render the icon in bright lime.
- Render the label in a brighter lime/yellow-green.
- Use medium or semibold label weight.
- Optionally add a restrained glow around the bubble.
- Keep the icon and label fully inside the bubble.
- Do not add a second, smaller oval behind the icon.

### Unselected state

- Show no selection bubble.
- Use muted gray-green icon and label colors.
- Keep the icon and label vertically centered within the same slot geometry as the selected item.
- Preserve the same icon size, label baseline, and item width.
- Do not reduce the item's touch target or shift it horizontally.

### Pressed state

- Apply a brief, subtle press response, such as a slight scale reduction or surface tint.
- Keep the selection bubble within its slot.
- Do not let the pressed effect obscure the selected-state styling.
- Restore the resting state after release or cancellation.

### Disabled state

Disabled destinations are optional. Use this state only if a real product requirement needs it.

- Use reduced contrast without making the label illegible.
- Disable interaction and accessibility click actions.
- Do not use disabled styling as a substitute for loading state.
- Do not show a selected disabled destination unless the product explicitly requires that behavior.

### Notification badge state

Support an optional badge on a navigation item.

- Use a small red circular badge for an unread indicator.
- For a count badge, display a compact number and cap large counts using a conventional format such as `9+`.
- Position the badge near the icon's top-right corner.
- Keep the badge inside the item's allocated width.
- Ensure it does not clip against the outer container.
- Do not shift the icon or label when the badge appears.
- Expose unread state accessibly.

Badges must be driven by actual application state. Do not show sample unread counts in production.

## 6. Selection animation

The selection transition should feel premium, calm, and responsive.

### Recommended transition

When a user selects another destination:

1. Receive the selected route from the navigation state.
2. Move the selection bubble to the new slot.
3. Animate the bubble's horizontal offset with a smooth spring.
4. Update icon and label colors.
5. Apply a subtle scale or glow transition if it remains visually restrained.
6. Update the selected semantics immediately so accessibility services know the active destination.

Suggested animation targets:
- Bubble movement: approximately 220–320 ms.
- Icon and label color: approximately 150–220 ms.
- Optional glow transition: approximately 180–250 ms.
- Press response: approximately 100–160 ms.

Use an appropriate Compose animation API such as `animateDpAsState`, `updateTransition`, or `Animatable`. Avoid creating multiple competing animation loops.

The visual selection must always reflect the actual navigation destination. Do not maintain an independent selection variable that can become inconsistent with the navigation controller.

### Animation behavior rules

- Selecting the current destination should not restart the selection animation unnecessarily.
- Rapidly tapping different items must not leave the bubble between slots or cause flickering.
- The bubble must remain clipped within the outer container.
- The bar must not change its total width or height during transitions.
- When reduced-motion settings are enabled, reduce or remove decorative motion while preserving a clear selected state.

## 7. Layout, safe areas, and scrolling

### Android layout

- Use Compose window insets or the project's existing edge-to-edge strategy.
- Respect gesture navigation and system navigation insets.
- Prevent the bar from overlapping system gesture areas or important content.
- Ensure the app's screen content can scroll behind or above the bar according to the existing design.
- Reserve the appropriate bottom content inset so the final list item or CTA is not hidden behind the bar.
- Keep the bar anchored to the bottom of the application content.
- Do not add a duplicate navigation bar if the project already has a navigation host or scaffold managing one.

### Floating appearance

The reference uses a floating pill-shaped bar. Keep the bar visually separated from the screen edge when the design calls for a floating layout.

- Apply horizontal margins appropriate for the device width.
- Add a restrained shadow or tonal separation.
- Keep the bottom inset consistent with the app's edge-to-edge behavior.
- Avoid hardcoded screen coordinates.
- Support narrow phones and large font settings.

### Background blur

Blur over scrolling content is optional. Implement it only if it is already part of the app's visual system and performs well on supported devices.

If blur is unavailable or too expensive, use an opaque dark emerald surface with a subtle border. The navigation labels and icons must remain readable.

## 8. Interaction and navigation behavior

Each destination must navigate to the corresponding existing route.

- Home → Home destination.
- Focus → Focus destination.
- Progress → Progress destination.
- Profile → Profile destination.

Requirements:

- Use the project's existing navigation controller or routing abstraction.
- Avoid creating duplicate destination instances when users reselect a tab, unless the product explicitly expects that behavior.
- Preserve or restore each tab's navigation state according to the app's established navigation rules.
- Prevent rapid repeated taps from creating duplicate navigation events.
- Do not put navigation logic inside decorative drawing code.
- Keep UI state and navigation side effects separate.

For a conventional top-level navigation model, use appropriate navigation options to avoid building duplicate copies of the same top-level destination on the back stack. Match the behavior to the project's existing navigation implementation.

## 9. Reusable component design

Build a reusable component rather than duplicating navigation UI across screens.

Suggested API:

`NudgeyBottomNavigationBar`

Inputs should include:
- Current selected destination or route.
- Destination list or the fixed four destinations.
- Destination selection callback.
- Optional unread badge state.
- Optional disabled destinations if supported.
- Modifier and inset/layout configuration.

Each destination should have a stable identifier, label, icon, and route.

Keep the implementation split logically into:
- Outer bar container.
- Selection bubble.
- Individual navigation item.
- Optional notification badge.
- Theme tokens and animation configuration.

Reuse existing project theme, typography, icon, and navigation definitions. Avoid introducing new dependencies unless the current project cannot meet the requirement without them.

## 10. Accessibility

- Give each item a clear accessibility label, such as “Home”, “Focus”, “Progress”, or “Profile”.
- Expose the selected state using Compose semantics.
- Ensure every item has at least a 48 × 48 dp touch target.
- Do not rely only on color to indicate selection.
- Preserve adequate contrast for inactive labels.
- Make badges accessible to screen readers.
- Support font scaling without clipping the item labels.
- Test TalkBack navigation and activation.
- Respect reduced-motion preferences where possible.

## 11. Performance and code quality

- Use stable keys for navigation items.
- Avoid unnecessary recomposition of unrelated screen content.
- Keep animations scoped to the navigation component.
- Avoid continuous infinite animations for the selection bubble.
- Avoid heavy real-time blur or particle effects in the navigation bar.
- Do not create or launch unmanaged coroutines during composition.
- Use the project's existing Kotlin and Compose conventions.
- Keep the component easy to test and maintain.

## 12. Acceptance criteria

The implementation is accepted only when all required criteria below pass.

### A. Visual geometry

- [ ] The bar is a rounded, dark emerald container with a thin green border.
- [ ] It contains exactly four destinations: Home, Focus, Progress, and Profile.
- [ ] All item slots have equal widths.
- [ ] The selected bubble fills nearly the full usable height of the bar.
- [ ] The bubble wraps both the selected icon and its label.
- [ ] The bubble width is limited to the selected item's slot, with small consistent side insets.
- [ ] The bubble never stretches across the entire bar.
- [ ] The bubble never appears as a small icon-only oval.
- [ ] The bubble never overlaps neighboring items.
- [ ] Selection changes do not shift the overall bar dimensions or item widths.
- [ ] Inactive items remain centered and aligned with the active item.
- [ ] The implementation matches the supplied reference's visual direction.

### B. Selection and interaction

- [ ] Each item navigates to its correct destination.
- [ ] The selected state reflects the actual current route.
- [ ] Selecting a new destination moves the bubble to the correct slot.
- [ ] Selecting the current destination does not produce unwanted duplicate navigation.
- [ ] Rapid item selection does not cause flickering, incorrect selection, or stuck animations.
- [ ] Pressed-state feedback is visible but restrained.
- [ ] Disabled items, if supported, cannot be activated.
- [ ] Badges, if enabled, display without shifting item geometry.

### C. Animation

- [ ] Bubble movement is smooth and bounded within the bar.
- [ ] Icon and label colors transition smoothly.
- [ ] No layout jumps occur during animation.
- [ ] Reduced-motion behavior remains usable and clear.
- [ ] Animations do not run indefinitely when the bar is idle.

### D. Layout and accessibility

- [ ] The bar respects system insets and gesture navigation.
- [ ] It does not cover important content or the final list item.
- [ ] It works on narrow and wide phone widths.
- [ ] Labels remain readable with increased font scaling.
- [ ] All destinations meet the 48 × 48 dp minimum touch-target requirement.
- [ ] TalkBack announces each destination and its selected state correctly.
- [ ] Inactive states remain legible and are not distinguished only by color.

### E. Engineering quality

- [ ] The component reuses the existing navigation architecture.
- [ ] The selected route is the single source of truth.
- [ ] No duplicate navigation bars are rendered.
- [ ] No unnecessary third-party dependency is introduced.
- [ ] The project compiles successfully.
- [ ] Relevant UI tests or Compose previews cover all four selected destinations.
- [ ] The final implementation is checked against the supplied design reference.

## 13. Required validation scenarios

Test at least the following states:

1. Home selected.
2. Focus selected.
3. Progress selected.
4. Profile selected.
5. Rapid switching between all four destinations.
6. Repeated tap on the currently selected destination.
7. Notification badge visible on Home or Progress.
8. Narrow device width.
9. Large font scale.
10. Gesture navigation and system insets.
11. Reduced-motion mode.
12. Scrolling content behind or above the floating bar.

## 14. Final instruction

Implement the navigation bar in the existing Nudgey project, not as an isolated demo unless the project has not yet been created.

Inspect the current codebase first, reuse the existing theme and routes, implement the component, and validate it against the acceptance criteria. Do not stop after producing a static mockup or preview.

**The defining visual requirement is non-negotiable: the active lime selection bubble must encapsulate the icon and label together, match the bar's usable height, and occupy only the selected destination's own width.**