
# Nudgey — Activity Discovery & Mindful Breaks
## Production Implementation Specification for Android / Jetpack Compose

## 1. Objective

Implement the complete **“Try something instead”** feature for Nudgey using the five supplied UI reference images.

Reference assets:

1. `try_something_instead_landing` — Activity discovery landing screen.
2. `try_something_instead_view_all` — Complete activity library.
3. `try_something_instead_task_details_unscrolled_top_content.png` — Activity details, initial scroll position.
4. `try_something_instead_task_details_scrolled_bottom_content.png` — The same activity details screen, scrolled to its lower content.
5. `try_something_instead_task_completed.png` — Activity completion screen.

Treat these images as the visual source of truth. Reproduce their layouts, imagery, colors, typography, card shapes, icon placement, spacing, and overall visual hierarchy as closely as possible.

**Do not redesign the screens, replace the approved imagery, or generate alternative visual assets.** Use the supplied assets wherever they belong in the UI. Reuse the existing Nudgey theme, components, navigation, and architecture.

The objective is a working product feature, not a static mockup.

---

# 2. User journey and navigation

Implement the following journey:

Home → Activity Landing → All Activities → Activity Details → Start Activity → Completion → Home or Another Activity.

The details screen has two scroll positions, not two separate routes.

### Navigation rules

- Home → Landing: Open when the user taps an activity card or the “See all” entry point in the Home screen's “Try something instead” section.
- Landing → All Activities: Open when the user selects the landing screen's “See all” action.
- Landing → Details: Open when the user selects a featured or quick-pick activity.
- All Activities → Details: Open when the user selects an activity card.
- Details → Activity Session: Start the selected activity.
- Activity Session → Completion: Navigate only when the activity is completed or explicitly marked complete according to its completion rules.
- Completion → Home: The “Done” action returns to Home.
- Completion → Landing: “Find another activity” opens the activity discovery landing screen.

Back navigation must return to the previous screen with its relevant state preserved. For example, returning from Details to All Activities should preserve search, filters, favorites, and the previous list scroll position.

Do not create a separate Android Activity for every screen. Use the existing navigation system, preferably the project's current Navigation Compose implementation.

---

# 3. Design system

## Color palette

Use the existing Nudgey design tokens wherever they are already defined. The following values are suggested fallbacks if the equivalent tokens do not exist.

| Token | Color | Usage |
|---|---|---|
| Background | `#03130F` | Main screen background |
| Primary surface | `#071D16` | Cards and panels |
| Elevated surface | `#0B291E` | Interactive cards |
| Emerald border | `#126B43` | Card outlines and separators |
| Primary lime | `#A3F75A` | Primary buttons and highlights |
| Bright lime | `#C5FF70` | Success states and selected controls |
| Primary text | `#F4F8F4` | Headings and primary content |
| Secondary text | `#B8C7BD` | Descriptions and supporting content |
| Muted text | `#84978C` | Metadata and secondary labels |
| Error | `#FF6B75` | Validation and error states |

Use subtle gradients and restrained glows. The dark surfaces should remain legible rather than becoming overly transparent.

## Typography

- **Headings:** Manrope.
- **Body text:** Inter.
- **Buttons:** Inter Medium or Semibold.
- **Metadata:** Inter Regular.

Reuse the font resources and typography definitions already configured in the project. Do not download or introduce duplicate font files if the approved fonts are already available.

## Component styling

- Rounded cards with consistent corner radii.
- Thin emerald borders.
- Soft dark-green surface gradients.
- Bright lime for primary actions and selected states.
- White or muted sage icons.
- High-quality lifestyle photographs with appropriate dark overlays where text sits on top.
- Botanical accents only where they appear in the supplied references.
- Consistent spacing, preferably based on an 8 dp grid.

Avoid excessive shadows, bright neon everywhere, unnecessary gradients, and decorative animation that competes with the activity content.

---

# 4. Screen 1 — Activity Landing

Reference: `try_something_instead_landing`

## Purpose

Help users quickly replace mindless scrolling with a small, appealing real-world activity.

This screen should make discovering an activity feel effortless. It should not require users to browse a large catalog before finding something useful.

## Layout

### A. System status and navigation

- Respect Android system bars and display cutouts.
- Provide a back button returning to Home.
- Provide a favorite shortcut if it appears in the reference.
- Use the existing navigation icon style and touch-target standards.
- Do not reproduce iOS status icons as custom UI. Use Android's real system status bar.

### B. Hero section

Display:

- Title: “Try something instead”.
- Supporting copy: “Small activities. Real change. Find what feels right for you.”
- Approved botanical artwork or background image from the supplied reference.

Use the reference's line breaks and visual emphasis where practical. Keep the hero content readable against the background.

### C. Search

Add a search field with the placeholder:

“Search activities…”

Requirements:
- Accept text input.
- Filter available activities as the query changes.
- Match activity titles, descriptions, and categories.
- Provide a clear-query action when text is present.
- Show a useful empty state if nothing matches.
- Keep search keyboard behavior and system insets correct.

If a filter control appears alongside search, open a filter panel or bottom sheet using the existing design system.

### D. Activity categories

Support the categories shown in the reference:

- All
- Move
- Create
- Unwind
- Learn
- Connect, if included in the supplied design.

Each category should have:
- A consistent icon.
- A concise label.
- A selected and unselected state.

The selected category uses the lime-accented surface. Unselected categories use dark emerald surfaces and muted borders.

Selecting a category updates the visible activities without navigating away from the landing screen.

### E. Featured activity

Display a prominent activity card using the exact approved reference imagery.

Example:
- Title: “Go for a short walk”.
- Description: “Fresh air, a clearer mind, and a quick energy boost.”
- Duration badge: “5 min”.
- Category icon.
- A clear action affordance.

Tapping the card opens the corresponding activity details.

The featured activity should be selected from actual activity data rather than being a hardcoded visual-only card.

### F. Quick picks

Display a horizontally scrollable row of activity cards, such as:
- Listen to music.
- Stretch.
- Journal.

Each card includes:
- Approved image.
- Activity title.
- Duration.
- Short benefit-oriented description.
- Favorite action where shown.

Tapping the card opens the activity details. Tapping the favorite icon toggles the saved state without opening the details screen.

### G. Additional discovery

Keep the “See all” action visible and understandable.

Tapping it opens the complete activity library.

## Landing screen behavior

- Restore the user's previous scroll position when returning from Details.
- Keep the selected category and search state where appropriate.
- Use real activity data for all cards.
- Avoid reloading the entire screen when a favorite changes.
- Support vertical scrolling on smaller devices.

---

# 5. Screen 2 — All Activities

Reference: `try_something_instead_view_all`

## Purpose

Provide a searchable, filterable catalog where users can find an activity matching their available time, interests, and energy level.

## Layout

### A. Header

- Back button.
- Title: “All activities”.
- Supporting subtitle matching the reference.
- Botanical decoration if present in the supplied image.

The header should remain visually consistent with the landing screen.

### B. Search

Reuse the same search component and behavior from the landing screen.

Avoid implementing a separate, inconsistent search system.

### C. Duration filters

Implement the duration filters shown in the reference, for example:

- All
- 5 min
- 10 min
- 15+ min
- 30+ min

The filter behavior must be based on each activity's configured duration.

Use sensible duration matching:
- `All`: no duration restriction.
- `5 min`: activities whose recommended duration is five minutes.
- `10 min`: activities whose recommended duration is ten minutes.
- `15+ min`: activities recommended for at least fifteen minutes.
- `30+ min`: activities recommended for at least thirty minutes.

If the reference uses different labels, preserve those exact labels and align the filtering behavior with them.

Only one duration filter is selected at a time unless the approved UI explicitly supports multi-select.

### D. Category filters

Support the categories in the reference:

- All
- Move
- Create
- Unwind
- Learn
- Connect

Selecting a category updates the list.

Category and duration filters should work together. For example, selecting `Move` and `10 min` should display only activities satisfying both filters.

### E. Activity count and sorting

Show the number of matching activities.

Add a sorting control matching the reference, such as “Most popular”.

Support meaningful sorting options when the data model supports them:
- Most popular.
- Shortest duration.
- Longest duration.
- Recently added.
- Alphabetical.

Do not display sorting options that have no implemented behavior.

### F. Activity grid

Use the same card design and visual language as the supplied image.

Each card should include:
- Lifestyle image.
- Duration badge.
- Category icon and label.
- Activity title.
- Short description.
- Favorite button.

Use a two-column grid on suitable phone widths, with appropriate card proportions and spacing.

On narrow devices or large accessibility font sizes, ensure text remains readable and cards do not become clipped.

### G. Favorites

Favorites must persist across:
- Landing.
- All Activities.
- Details.
- App restarts, where persistence is supported by the existing data layer.

Do not use an icon that changes visually without changing the actual saved state.

### H. Loading, empty, and error states

Implement:
- Loading placeholders if activities load asynchronously.
- Empty results for search and filter combinations.
- A retryable error state if the data source fails.
- A usable offline state if activities are available locally.

Do not fill production UI with fake loading indicators or invented activity counts.

---

# 6. Screen 3 and Screen 4 — Activity Details

References:
- `try_something_instead_task_details_unscrolled_top_content.png`
- `try_something_instead_task_details_scrolled_bottom_content.png`

**These images represent the same screen at different scroll offsets. Implement one vertically scrollable Activity Details screen.**

Do not create two routes, two composables with separate state, or a tab switch to imitate the images.

## A. Top navigation

Display:
- Back button.
- Current activity title where shown.
- Favorite button.
- Share action or overflow menu if included in the reference.

The navigation bar may scroll with the page if that matches the reference. If the reference uses a pinned top bar, preserve that behavior.

## B. Activity instructions

For “Go for a walk”, render the steps shown in the reference:

1. **Put on comfortable shoes**
   “Step outside and get ready.”

2. **Find a safe and pleasant route**
   “It can be your neighborhood, a park, or just around the block.”

3. **Start walking at a relaxed pace**
   “No rush, just enjoy the moment.”

4. **Notice your surroundings**
   “Take in the fresh air, sounds, and sights.”

5. **Keep going for 5 minutes**
   “Focus on how you feel.”

Store these as activity data rather than embedding them directly into the composable.

### Step-list visual design

- Use lime circular step indicators.
- Connect the indicators with a thin vertical emerald or lime line.
- Align each step title and description.
- Keep spacing consistent between rows.
- Use a subtle emphasis for the final step if the reference shows one.
- Ensure descriptions wrap naturally on narrow screens.

The vertical connector should align with the center of each step indicator and should not extend awkwardly beyond the first or last step.

## C. Tips section

Display the reference's tips:

- Try leaving your phone behind.
- Look around and notice small details.
- Walk with a friend if you can.
- Continue for longer if it feels good.

Use a small lightbulb or equivalent approved icon, a clear section heading, and bullet points.

Tips must be data-driven so other activities can have different instructions.

## D. Top and bottom content relationship

The initial scroll position should show the first relevant details. Scrolling down should reveal the lower instructions and tips without replacing the screen.

The Start Activity button should follow the reference's placement and remain usable. If the reference shows a pinned bottom button, implement it as a persistent bottom action area. If it appears at the end of the scroll content, keep it there.

Do not choose between these behaviors based on convenience: inspect the two supplied images and implement the intended layout.

## E. Start Activity behavior

Tapping “Start activity” must begin a real activity session.

- Load the selected activity's configured duration and instructions.
- Persist the start time and session status.
- Prevent duplicate session creation from repeated taps.
- Show the actual running session UI if one exists in the project.
- Otherwise, implement a dedicated, minimal session experience consistent with Nudgey's design system.
- Provide a clear way to finish or cancel the session.
- Do not navigate directly to the completion screen simply because the user pressed Start.

If the user leaves and returns to an in-progress activity, restore its actual state.

## F. Scroll behavior

- Use a single `LazyColumn` or another appropriate Compose scrolling container.
- Avoid nesting multiple vertically scrollable containers unnecessarily.
- Keep activity details in a stable state holder.
- Preserve the scroll offset when returning from another route if expected.
- Ensure the last content item can scroll above any pinned bottom action.
- Avoid content being hidden behind system bars or a bottom button.

---

# 7. Activity Session — Functional behavior

The supplied references do not establish a separate full session screen in sufficient detail, so implement this step using the existing Nudgey focus/session patterns rather than inventing a new visual language.

A session should include:
- Current activity title.
- Instructions or a concise reminder.
- Elapsed or remaining time where applicable.
- Pause/resume if supported.
- Finish or cancel action.
- Appropriate progress indication.

### Timing rules

For timed activities:
- Use a monotonic time source for elapsed duration during the running session.
- Persist the session start time and state.
- Derive elapsed time from timestamps rather than relying on a UI timer to increment perfectly.
- Update the UI at an appropriate interval.
- Handle app backgrounding and returning.
- Prevent duplicate completion events.

For untimed activities, use explicit completion by the user or the configured activity completion rule.

Do not automatically mark an activity complete merely because its screen has been open for a particular duration unless the product explicitly defines that behavior.

### Pause and resume

If pause/resume is supported:
- Pausing must stop active elapsed-time accumulation.
- Resuming must continue from the correct remaining duration.
- Paused sessions must remain distinguishable from completed sessions.
- Leaving the screen must not silently reset the timer.

### Cancellation

If the user cancels:
- Confirm only if there is meaningful progress to lose.
- Preserve or discard the session according to the product's session policy.
- Never count an incomplete activity as completed.

---

# 8. Screen 5 — Activity Completion

Reference: `try_something_instead_task_completed.png`

## Purpose

Celebrate the user's choice to take a mindful break and encourage another positive action without creating guilt or pressure.

## Layout

### A. Success animation

Display a central success symbol consistent with the reference.

The success area can include:
- A lime circular outline.
- A checkmark.
- Soft green glow.
- Subtle drifting leaf particles, if the supplied image includes them.

Do not cover the primary heading or activity statistics with decorative effects.

### B. Completion copy

Use the reference wording:

**“Great job!”**

**“You took a mindful pause”**

“A small step, a big difference. Keep choosing activities that make you feel good.”

Keep the text centered and maintain the established typography hierarchy.

### C. Completion metrics

Show the relevant activity results in the reference layout:
- Time spent, such as `5 min`.
- Mood outcome, if the user has provided mood data.
- Streak, if the product tracks and calculates it.

Important data rules:
- Record the actual session duration.
- Do not claim that mood improved unless the user provided a mood check-in or the product has a clearly defined, user-reported basis for the result.
- Do not invent or increment a streak unless the activity qualifies under the actual streak rules.
- Avoid showing misleading statistics if the data is unavailable.

If no mood check-in exists, use a neutral metric such as “Activity completed” or omit the mood metric according to the approved design.

### D. Primary and secondary actions

**Done**
- Return to Home.
- Preserve the updated activity history and progress.
- Prevent the same completion from being recorded twice.

**Find another activity**
- Open the Activity Landing screen.
- Preserve favorites and relevant discovery preferences.
- Do not automatically start another activity.

## Completion rules

When a session is completed:
1. Verify that the session is eligible for completion.
2. Mark it completed exactly once.
3. Persist completion time and actual duration.
4. Update the activity history.
5. Recalculate applicable progress and streak metrics.
6. Navigate to the completion screen.
7. Prevent duplicate reward or progress updates if the user reopens the screen.

Do not update the user's progress merely when the completion screen is rendered. Update it when the session transitions to the completed state.

---

# 9. Animation specification

Animations should reinforce the Nudgey brand: calm, natural, premium, and responsive.

Use Compose animation APIs and the project's existing motion tokens. The timings below are starting targets, not reasons to introduce animation complexity.

## A. Navigation transitions

| Transition | Recommended behavior | Duration |
|---|---|---:|
| Home → Landing | Fade in with a small upward movement | 220–300 ms |
| Landing → All Activities | Slide horizontally with a subtle fade | 220–300 ms |
| Landing/List → Details | Horizontal navigation transition | 220–300 ms |
| Details → Previous screen | Reverse the forward transition | 200–260 ms |
| Details → Session | Fade with a slight scale or vertical movement | 220–300 ms |
| Session → Completion | Gentle fade and upward reveal | 250–350 ms |

Use the project's existing navigation transition conventions if they are already established.

Do not animate every card independently during screen navigation. Excessive staggered transitions will make the interface feel slow.

## B. Landing hero

On first entry:
- Fade the title and supporting text into view.
- Apply a subtle upward reveal to the hero content.
- Keep the background image static or use an extremely slow, restrained movement if it already exists as an approved animated asset.
- Do not continuously animate the entire background.

The hero should not replay its full entrance animation every time the user returns from Details.

## C. Category chips

On category selection:
- Update the selected fill and text colors smoothly.
- Use a short color transition of approximately 150–200 ms.
- Optionally apply a subtle scale response around `0.98–1.0`.
- Avoid changing the width of the entire category row.
- Preserve the selected state when the UI recomposes.

## D. Activity cards

On press:
- Apply a restrained press indication.
- Release smoothly when the interaction ends.
- Navigate only after a valid click.
- Keep favorite-button interactions independent from card clicks.

Avoid large bouncing cards, excessive parallax, or repeated glow pulses.

## E. Search and filtering

- Update the visible list without abrupt layout replacement.
- Use a subtle crossfade or item placement animation when appropriate.
- Debounce expensive search operations if needed.
- Avoid delaying simple local filtering unnecessarily.
- Do not animate the entire screen on every keystroke.

## F. Activity step list

The steps should be immediately readable.

If the reference calls for a progressive reveal, animate the initial appearance once with a short, restrained stagger. Otherwise, render the steps normally.

During an active session, a step may change to a completed visual state only when its completion condition is satisfied. Do not animate steps as though they were completed automatically if the activity does not support step tracking.

## G. Start Activity button

- Show pressed-state feedback.
- Prevent duplicate submission.
- Show a temporary loading state only if starting the session genuinely requires asynchronous work.
- Transition into the session UI after successful session creation.
- Restore the button appropriately if the start action fails.

## H. Completion animation

This is the emotional highlight of the journey.

Suggested sequence:
1. Fade in the dark green background and success content.
2. Scale the checkmark container gently from approximately `0.85` to `1.0`.
3. Draw or reveal the checkmark using a short stroke animation, if practical.
4. Fade in the heading and supporting copy.
5. Reveal the metrics card.
6. Reveal the action buttons.

Suggested timings:
- Checkmark container: 350–450 ms.
- Checkmark reveal: 250–350 ms.
- Heading and subtitle: 200–300 ms.
- Metrics: 250–350 ms.
- Buttons: 200–300 ms.

Use short delays between major groups only if they improve readability. Avoid making the user wait for a long cinematic sequence before the Done button becomes available.

Leaf particles are optional:
- Use only the approved design direction.
- Keep particle counts low.
- Use subtle drift and fade-out.
- Avoid blocking content or consuming excessive resources.
- Disable or reduce decorative motion when reduced motion is requested.

The success animation must play once per newly completed session, not every time the completion screen recomposes.

## I. Animation architecture

- Use `AnimatedVisibility`, `AnimatedContent`, `updateTransition`, or other appropriate Compose animation APIs.
- Keep animation state local to the component or screen that owns it.
- Avoid launching unmanaged animation jobs during composition.
- Use stable keys for animated list items.
- Avoid infinite animations when the screen is not visible.
- Respect Android accessibility and reduced-motion preferences where practical.

---

# 10. Data model and state management

Use the existing architecture. Do not create a second independent data system for this feature.

Prefer the project's established MVVM and modular boundaries.

A suitable conceptual model is:

### Activity

- Stable activity ID.
- Title.
- Short description.
- Category.
- Recommended duration.
- Energy level.
- Preferred time, if applicable.
- Image or asset reference.
- Instructions.
- Tips.
- Benefit description.
- Favorite state or a reference to persisted favorite data.
- Sorting metadata, if required.

### Activity session

- Session ID.
- Activity ID.
- Start timestamp.
- End timestamp, if completed.
- Accumulated active duration.
- Current status.
- Current step, if steps are trackable.
- Pause information, if pause/resume is supported.
- Completion result.

### UI state

Maintain the state required by each screen:
- Search query.
- Selected category.
- Selected duration filter.
- Sort order.
- Favorites.
- List loading/error/empty state.
- Current activity ID.
- Activity detail scroll state.
- Current session status.
- Completion navigation state.

Do not put all this state into one giant composable or a single unrelated ViewModel.

### Suggested architecture

Reuse the existing project modules, but maintain clear responsibilities:

- **Presentation:** Compose screens, reusable components, and UI state.
- **Domain:** Activity models, filtering rules, session lifecycle, and completion rules.
- **Data:** Local persistence and any existing repository implementation.

Use repositories and use cases only where consistent with the current architecture. Avoid adding abstraction for its own sake.

Persist user favorites, activity history, and active session state using the existing persistence technology. If Room or another local database is already used, extend it rather than introducing a competing storage layer.

---

# 11. Asset integration

The supplied reference images are visual specifications. They are not replacements for functional controls.

For the actual implementation:

- Reuse the approved original lifestyle images and background assets wherever available.
- Use the supplied screenshots to reproduce the layout and visual treatment.
- Prefer the original image assets over cropping screenshots of the UI.
- Use actual vector icons or approved icon assets for controls.
- Do not use a full screenshot as a background and place invisible click targets on top of it.
- Do not invent new illustrations when an approved asset already exists.
- Keep decorative botanical assets separate from interactive content.

If an image exists only inside a composite reference screenshot, identify whether the original asset is available. If not, use a suitable already-approved project asset and report that limitation rather than silently claiming an exact asset match.

---

# 12. Android implementation requirements

- Use Kotlin and Jetpack Compose.
- Follow the existing Material 3 and design-system conventions where appropriate.
- Respect system bars, gesture navigation, display cutouts, and IME insets.
- Support a range of Android screen sizes.
- Use scrollable content on screens with longer text.
- Keep primary actions accessible above system navigation areas.
- Ensure interactive controls have at least 48 × 48 dp touch targets.
- Support TalkBack labels and selected states.
- Maintain sufficient text contrast.
- Handle process recreation and app backgrounding for active sessions.
- Prevent repeated taps from creating duplicate sessions.
- Preserve state across configuration changes and navigation.
- Avoid introducing new libraries unless the existing stack cannot satisfy a requirement.

Do not hardcode the reference screenshot's device dimensions. Use responsive layouts and adaptive card grids.

---

# 13. Error and edge-case handling

Handle the following situations:

- No activities match the current filters.
- Search returns no results.
- An activity's image is unavailable.
- A favorite update fails to persist.
- The user repeatedly taps Start Activity.
- The app is backgrounded during a timed activity.
- The process is killed and restored.
- A session is cancelled before completion.
- The completion action is triggered twice.
- The user navigates back from completion.
- The activity list changes while the user is viewing Details.
- A saved activity has been removed or is no longer available.
- The device uses a large font scale.
- The screen is too narrow for the normal two-column grid.

Errors should be recoverable where possible. Never silently count a failed or cancelled activity as completed.

---

# 14. Acceptance criteria

## Landing screen

- [ ] Matches the supplied landing reference.
- [ ] Search works.
- [ ] Category selection updates activities.
- [ ] Featured activity opens its details.
- [ ] Quick-pick cards open the correct details.
- [ ] Favorite buttons update actual saved state.
- [ ] “See all” opens the activity library.
- [ ] Back navigation returns to Home.

## All Activities

- [ ] Matches the supplied catalog reference.
- [ ] Search and duration filters work.
- [ ] Category filters work.
- [ ] Combined filters work correctly.
- [ ] Sorting changes the order of results.
- [ ] Result count matches the filtered data.
- [ ] The grid scrolls smoothly.
- [ ] Empty and error states work.
- [ ] Favorite state stays synchronized with Landing and Details.
- [ ] Returning from Details restores the prior list state.

## Activity Details

- [ ] Both supplied detail images are represented by one screen.
- [ ] The initial and scrolled states show the expected content.
- [ ] Instructions and tips match the selected activity.
- [ ] Scrolling does not recreate the screen.
- [ ] Favorite and share actions work.
- [ ] Start Activity begins a real session.
- [ ] Repeated Start taps cannot create duplicate sessions.
- [ ] The bottom action remains accessible.
- [ ] Back navigation restores the previous discovery state.

## Session behavior

- [ ] Session timing is accurate enough for the configured activity.
- [ ] Pause/resume works if supported.
- [ ] Cancellation does not count as completion.
- [ ] Backgrounding and restoration preserve the correct session state.
- [ ] Completion occurs only when the activity's rules are satisfied.
- [ ] Session data persists correctly.

## Completion

- [ ] Matches the supplied completion reference.
- [ ] Success animation plays once per newly completed session.
- [ ] Actual session duration is displayed.
- [ ] Mood and streak values are truthful and data-driven.
- [ ] Completion updates progress exactly once.
- [ ] Done returns to Home.
- [ ] Find another activity opens Landing.
- [ ] Returning to the screen does not award duplicate progress.

## Design and performance

- [ ] Uses the established Nudgey theme and approved assets.
- [ ] All five reference images are accounted for.
- [ ] No unintended visual redesigns are introduced.
- [ ] Animations are smooth and appropriately restrained.
- [ ] Reduced-motion settings are respected where practical.
- [ ] UI remains usable on narrow screens and large font scales.
- [ ] No important content is obscured by system bars or pinned controls.
- [ ] No unnecessary dependencies are added.

## Engineering

- [ ] The existing navigation and architecture are reused.
- [ ] Screen state and domain logic are separated.
- [ ] Favorites and session state are persisted correctly.
- [ ] Duplicate completion and reward updates are prevented.
- [ ] The project compiles successfully.
- [ ] Relevant unit and UI tests pass.
- [ ] The finished implementation is visually compared against the five supplied references.

---

# 15. Required implementation workflow

Follow this sequence.

### Phase 1 — Inspect

Inspect the current codebase, including:
- Existing navigation.
- Home screen activity section.
- Design tokens and typography.
- Approved images and icons.
- Existing session/timer infrastructure.
- Persistence and repository implementations.
- Existing progress and streak calculations.

Identify reusable components before writing new ones.

### Phase 2 — Plan

Map each reference image to its screen and state. Identify shared components, route transitions, required data, and missing assets.

Report the implementation plan briefly, including any missing assets or product rules that genuinely need clarification.

### Phase 3 — Implement

Build the feature in this order:

1. Activity models and repository integration.
2. Shared activity cards, category chips, duration badges, and search.
3. Landing screen.
4. All Activities screen.
5. Activity Details screen with a single scrollable content structure.
6. Functional activity session lifecycle.
7. Completion screen.
8. Transitions and motion polish.
9. Persistence and restoration.
10. Accessibility and edge cases.

Use the existing architecture instead of rewriting unrelated modules.

### Phase 4 — Validate

Run the available build and tests. Verify the five screens against their reference images at comparable device sizes.

Test the complete journey, including Back navigation, favorites, filters, session interruption, cancellation, and completion.

Fix issues before declaring the feature complete.

### Phase 5 — Report

Summarize:
- Screens and components implemented.
- Navigation changes.
- Data and persistence changes.
- Animations implemented.
- Tests and build results.
- Any missing assets or unfinished requirements.

Do not claim tests passed unless they were actually run.

## Final instruction

Implement this feature directly in the existing Nudgey project. Preserve the approved visual identity and supplied reference designs.

**The five images define one cohesive, working activity journey. The implementation must reproduce their visual language while making search, filtering, favorites, navigation, sessions, and completion genuinely functional.**
