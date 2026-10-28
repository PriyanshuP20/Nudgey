# Nudgey — Notifications Screen Specification

## Objective

Implement a production-ready Notifications screen in Jetpack Compose that adapts to the user's actual notification permission and notification history.

Support four states(All states are present in the assest image)Dark Green Notification UI States:

1. Permission denied or not granted + notifications exist.
2. Permission denied or not granted + no notifications exist.
3. Permission granted + notifications exist.
4. Permission granted + no notifications exist.

Use the supplied Nudgey notification UI reference as the visual source of truth. Preserve the established dark emerald background, lime highlights, rounded cards, subtle botanical illustrations, Manrope headings, Inter body typography, and existing bottom navigation.

Do not build four separate screens. Implement one Notifications destination with a shared header and state-driven content.

## 1. Shared screen structure

### Header
- Title: `Notifications`
- Optional overflow menu for notification settings or clearing history.
- Use the existing Nudgey header and icon styling.
- Keep the header consistent across all four states.

### Category filters

When notifications are available, show:
- All
- Reminders
- Updates
- Tips

Use a bright lime pill for the selected category and dark emerald outlined pills for inactive categories.

The selected category must filter the notification list correctly. Update the result count or empty state when a category has no matching items.

### Bottom navigation

Reuse Nudgey's existing bottom navigation component and routes. Highlight Notifications as selected, using the approved icon-and-label selection bubble.

Do not create a separate navigation bar for this screen.

## 2. State A — Permission not granted, notifications present

### Layout

Show a dismissible permission banner immediately below the header.

Banner content:
- Bell icon.
- Heading: `Turn on notifications`
- Description: `Get reminders, nudges, and activity suggestions.`
- Primary button: `Enable`
- Optional dismiss icon.

Below the banner, show the existing notification history grouped by date, for example:
- Today
- Yesterday
- Earlier

Use the same notification card styling as the permission-granted state.

### Behavior

- Tapping Enable must initiate the appropriate Android notification-permission flow.
- If permission is granted, update the screen state and remove the permission banner.
- If permission is denied, keep the existing notifications visible.
- Dismissing the banner hides it for the current screen or according to the product's chosen persistence policy; it must not grant permission or delete notifications.
- Opening a notification follows its configured action.
- The banner must not obscure the list or consume excessive vertical space.

**Important:** The banner is an in-app permission prompt, not an Android system notification.

## 3. State B — Permission not granted, no notifications present

### Empty-state illustration

Show a centered bell illustration with a soft emerald glow and restrained botanical accents.

### Copy

Heading: `Stay in the loop`

Description:

`Turn on notifications to get reminders, mindful nudges, activity suggestions and important updates.`

### Benefit card

Show three concise benefits:

1. **Get mindful reminders**
   Take breaks at the right time.

2. **Personalized suggestions**
   Discover activities you'll love.

3. **Track your progress**
   Stay consistent and build better habits.

Use the appropriate bell, leaf, and progress icons.

### Actions

Primary button: `Enable notifications`

Secondary text action: `Maybe later`

### Behavior

- Enable notifications initiates the platform permission flow.
- Maybe later dismisses the prompt without changing permission.
- If permission is granted, reevaluate the state and display the appropriate content.
- If no notifications exist, do not show a blank list.
- If permission was previously denied permanently, explain how to enable it in Android Settings instead of repeatedly requesting a permission that the OS will not show again.

Do not imply that notification permission is required to use Nudgey's core focus or activity features.

## 4. State C — Permission granted, notifications present

### Category filters

Show the shared All, Reminders, Updates, and Tips filters.

### Grouped notification feed

Group notification cards by date:
- Today
- Yesterday
- Earlier, when needed.

Each notification should support:
- Category or type.
- Title.
- Short description.
- Timestamp.
- Read/unread state.
- Optional icon or thumbnail.
- Optional action button.
- Optional overflow menu.

Use the supplied reference for the visual layout and density.

### Notification examples

**Mindful reminder**

Title: `Time for a mindful break`

Description: `You've been scrolling for a while. Try a short walk?`

Actions: `Start now` and `Not now`.

Start now opens the associated activity or focus flow. Not now dismisses the suggestion or marks it handled according to the notification model.

**Activity suggestion**

Title: `Listen to music`

Description: `A quick way to reset your mood.`

Tapping the card opens the relevant activity details.

**Streak milestone**

Title: `Streak milestone`

Description: `You're 3 days in a row! Keep it going.`

Tapping the card opens the relevant Progress or Streak destination.

**Weekly summary**

Title: `Weekly summary`

Description: `You completed 5 activities this week. Great job!`

Tapping the card opens the relevant Progress screen.

**Evening reminder**

Title: `Evening journaling`

Description: `Reflect on your day with a short journaling session.`

Tapping the card opens the relevant activity details.

These are example content records. Production titles, descriptions, timestamps, and metrics must come from actual notification data.

### Actionability

Each notification must define whether it is actionable and what destination it opens.

- Actionable cards should show a clear affordance or action button.
- Informational cards should not pretend to be actionable.
- Use the existing navigation system to open the intended destination.
- Preserve notification history when opening a destination.
- Mark notifications read when the user opens them, if that is the product's chosen read-state behavior.

### Overflow menu

Support relevant actions such as:
- Mark as read.
- Delete notification.
- Clear all notifications, with confirmation if appropriate.

Only display actions that are actually implemented.

## 5. State D — Permission granted, no notifications present

### Empty-state illustration

Use the approved Nudgey botanical theme. The reference's mailbox/check illustration is a suitable visual direction.

Keep the illustration decorative and non-interactive.

### Copy

Heading: `All caught up!`

Description:

`You're doing great. We'll notify you about reminders, new activities, and important updates when there's something new.`

Do not imply that future notifications are guaranteed to arrive at a particular time.

### Recommended action card

Heading: `Explore something new`

Description: `Try an activity to keep the good momentum.`

Display a few activity recommendations, such as:
- Go for a walk.
- Listen to music.
- Journal.

Tapping a recommendation opens the corresponding activity details.

The card should lead users somewhere meaningful rather than leaving them at an empty screen.

### Behavior

- Show this state only when the applicable notification feed is empty.
- If notifications exist but none match the selected category, show a category-specific empty state instead of the global All caught up state.
- Newly received notifications should replace the empty state when the feed updates.
- Avoid repeatedly replaying an entrance animation whenever the screen recomposes.

## 6. Permission handling

Use Android's actual notification permission state as the source of truth.

For Android 13 and later, request `POST_NOTIFICATIONS` at the appropriate point in the user journey.

Requirements:
- Check the current permission before showing permission-dependent UI.
- Request permission only in response to a clear user action.
- Handle granted, denied, and settings-required cases.
- Recheck permission when the app resumes from Android Settings.
- Use the platform permission APIs and the project's existing permission abstractions.
- Do not assume that dismissing an in-app banner changes system permission.
- Do not repeatedly prompt users after a permanent denial.
- Respect Android versions where notification permission is not runtime-requested in the same way.

When permission is denied, users should still be able to access existing in-app notification history if the app has any.

If the app does not yet support a local notification-history store, implement the appropriate repository first rather than fabricating notification records.

## 7. Notification data model

Use a shared notification model rather than hardcoding each card in the composable.

Each record should support:
- Stable notification ID.
- Type or category.
- Title.
- Description.
- Creation timestamp.
- Read/unread status.
- Optional image or icon reference.
- Optional action type and action payload.
- Optional dismissal or deletion status.

Suggested categories:
- Reminder
- Update
- Tip

Use an explicit action model or sealed type for destinations such as:
- Activity details
- Focus session
- Progress overview
- Streak details
- No action

Do not navigate using arbitrary strings from untrusted notification payloads. Validate action types and destination IDs before navigation.

Keep notification history separate from the Android system notification tray. The in-app screen should display the app's own persisted notification records, not attempt to read the device's notification tray.

## 8. Animation and interaction

Keep motion restrained and consistent with Nudgey's existing design.

### Permission banner
- Fade and slide into view when relevant.
- Dismiss smoothly when closed or when permission is granted.
- Do not repeatedly animate on every recomposition.

### Category chips
- Transition selected background and text colors over approximately 150–200 ms.
- Keep chip dimensions stable.
- Update filtered content without replacing the entire screen.

### Notification cards
- Use a restrained press indication.
- Animate read/unread changes subtly.
- Avoid large card-bounce effects.
- Preserve list scroll position when an item is opened and the user returns.

### Empty state
- Fade in the illustration and copy.
- A small upward reveal is acceptable.
- Avoid constant pulsing or distracting floating effects.

### Permission flow
- Let Android control the system permission dialog.
- Do not imitate the system dialog with a custom popup.
- Refresh the screen state after the permission result or when the app resumes from Settings.

Respect reduced-motion preferences where practical.

## 9. Architecture and state

Use the existing project architecture, navigation, theme, and state-management conventions.

Suggested UI states:

- Permission not granted + populated feed.
- Permission not granted + empty feed.
- Permission granted + populated feed.
- Permission granted + empty feed.

Also account for:
- Loading.
- Error.
- Category-specific empty results.
- Permission permanently denied.
- Notifications updating while the screen is visible.

Use a ViewModel and repository if consistent with the existing architecture.

Do not maintain a separate manually toggled permission Boolean that can become inconsistent with Android's actual permission state.

Keep filtering, read-state updates, deletion, and action resolution out of the UI composable where possible.

## 10. Acceptance criteria

### Permission denied
- [ ] Populated history shows the permission banner and existing notification cards.
- [ ] Empty history shows the themed permission empty state.
- [ ] Enable starts the correct platform permission flow.
- [ ] Maybe later does not alter system permission.
- [ ] Permanent denial provides a path to Android Settings.
- [ ] Existing app functionality remains usable.

### Permission granted
- [ ] Populated history shows grouped notification cards.
- [ ] All, Reminders, Updates, and Tips filters work.
- [ ] Empty history shows the themed All caught up state.
- [ ] Empty category results show a relevant category-specific message.
- [ ] Actionable notifications navigate to their correct destinations.
- [ ] Informational notifications do not show misleading actions.
- [ ] Read, delete, and clear actions work if exposed.
- [ ] New notification records refresh the feed.

### Visual quality
- [ ] All four states follow the supplied reference.
- [ ] Emerald surfaces, lime highlights, typography, borders, and card radii remain consistent.
- [ ] The bottom navigation matches the existing Nudgey component.
- [ ] Text and icons remain legible on supported phone sizes.
- [ ] System bars and gesture navigation are handled correctly.
- [ ] Animations are smooth and do not replay unnecessarily.

### Engineering
- [ ] Permission state comes from Android.
- [ ] Notification records are data-driven and persisted appropriately.
- [ ] The feed does not rely on hardcoded sample records in production.
- [ ] Navigation actions are validated and functional.
- [ ] State survives screen recreation as expected.
- [ ] Build and relevant tests pass.

## 11. Implementation workflow

1. Inspect the current codebase, permission implementation, navigation, notification data source, and bottom navigation.
2. Reuse existing Nudgey theme tokens and shared components.
3. Implement the notification model and repository integration.
4. Implement the shared header, filters, and notification cards.
5. Build the four permission/feed states.
6. Connect actionable cards to existing destinations.
7. Implement permission refresh and permanent-denial handling.
8. Add empty states, animations, and accessibility.
9. Test all four states with actual permission conditions and representative notification data.
10. Build the project, run tests, and compare the implementation against the supplied reference.

First inspect the existing project and report any missing data sources or routes briefly, then proceed with implementation.

**Final requirement:** The Notifications screen must always present a useful, themed experience regardless of permission status or notification count. Permission prompts should be helpful, notification history should remain accessible where available, and every visible action must have a real, defined behavior.
