# Mindful Notification Center Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship a premium, truthful notification center with deduplicated delivery, actionable/informational hierarchy, compact grouped cards, and a genuinely enforceable preferences hub.

**Architecture:** Keep the existing SQLDelight history, notification permission controller, category filters, swipe gestures, two-pane layout, and deep-link routing. Add a pure presentation model that partitions filtered history into Needs Attention / Worth Knowing / Earlier, clusters repeated similar notifications without mutating their state, and resolves action labels against permission and destination availability. Fix reminder scheduling with a coalescing/eligibility policy, stale-alarm suppression, and persisted-due cleanup.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Material 3, SQLDelight, WorkManager, AlarmManager, Koin, Kotlin coroutines, Compose UI tests.

**Spec:** `docs/STATUS.md` notifications baseline + the approved conversation scope for the Mindful Notification Center.

## Global Constraints

- Preserve filters, day grouping, swipe-left delete, swipe-right read toggle, per-item menus, read/unread state, permission states, history, deep links, and two-pane tablet behavior.
- Grouping is presentation-only: never delete, merge, retimestamp, reorder individual state, or drop individual actions.
- No second scheduler. Reuse `NotificationHistoryRepository`, `FocusSystemController`, `NotificationDigestScheduler`.
- Preferences must only expose settings the existing delivery path genuinely enforces.
- Preserve every theme, 200% font scale, TalkBack semantics, reduced motion, and floating-nav insets.
- Every behavior change gets a failing test first.
- Do not touch the main checkout's uncommitted Progress work.

## Review Focus

- A repeated completion or process restart must never postpone or duplicate a break reminder.
- A reminder whose completion is stale must not post late.
- A fired or cancelled alarm must never be resurrected after reboot.
- Repeated identical notifications must remain individually inspectable and actionable after grouping.
- Permission/destination loss must never leave a misleading primary action.
- 200% text and TalkBack must still expose every card action.

---

### Task 1: Break-reminder delivery policy

**Files:**
- Create: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/session/BreakReminderPolicy.kt`
- Test: `feature/focus/src/commonTest/kotlin/com/littlebridge/nudgey/feature/focus/session/BreakReminderPolicyTest.kt`
- Modify: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/session/FocusSystemController.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/focus/AndroidFocusSystemController.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/focus/notification/BreakReminderReceiver.kt`
- Modify: `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/FocusViewModel.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/focus/FocusSessionService.kt`
- Test fakes: `feature/focus/src/androidHostTest/.../FocusViewModelTest.kt`, `feature/focus/src/commonTest/.../FocusViewModelFailureTest.kt`, `feature/focus/src/commonTest/.../FocusSessionManagerTest.kt`

**Interfaces:**
- Produces: `BreakReminderPolicy.nextDueAt(nowEpochMillis, requestedDueAt, existingDueAt): Long`
- Produces: `BreakReminderPolicy.isCompletionEligible(nowEpochMillis, completedAtEpochMillis, maxAgeMillis = 2h): Boolean`
- Produces: `FocusSystemController.scheduleBreakReminder(minutes: Int, completedAtEpochMillis: Long = System.currentTimeMillis())`

- [ ] Write policy tests for no-existing, sooner-existing, later-existing, overdue-existing, fresh completion, stale completion, future-skew completion.
- [ ] Run them and watch them fail.
- [ ] Implement the policy.
- [ ] Add due-time extras + persisted schedule checks to `BreakReminderReceiver`; clear the due time when firing; ignore obsolete alarms.
- [ ] Route controller/service/VM scheduling through the policy.
- [ ] Run feature/focus tests and app compile.

### Task 2: Presentation model and action resolver

**Files:**
- Create: `feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationFeedModel.kt`
- Create: `feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationActionResolver.kt`
- Test: `feature/notifications/src/commonTest/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationFeedModelTest.kt`
- Test: `feature/notifications/src/commonTest/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationActionResolverTest.kt`

**Interfaces:**
- Produces: `buildNotificationFeed(notifications, selectedCategory, todayEpochDay): NotificationFeed`
- Produces: `NotificationFeed.sections`, `NotificationFeed.filterCounts`, `NotificationFeed.needsAttentionCount`, `NotificationFeed.worthKnowingCount`
- Produces: `resolveNotificationActions(notification, permissionGranted, actionAvailable): ResolvedNotificationActions`
- Produces: `NotificationPrimaryAction` enum used by UI.

- [ ] Write tests for section partition, filter counts, repeated clustering, mixed read state, day grouping, stable ordering, and no notification loss.
- [ ] Write tests for normal actions, None actions, revoked-permission reminders, and unavailable destinations.
- [ ] Run them and watch them fail.
- [ ] Implement the model and resolver.
- [ ] Run the feature tests.

### Task 3: Compact header, summary, filter counts, sections, and lightweight cards

**Files:**
- Modify: `feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationsScreen.kt`
- Modify: `feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationsViewModel.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`
- Modify: `core/localization/.../values-es/strings.xml`
- Modify: `core/localization/.../values-hi/strings.xml`

- [ ] Header: back, title + unread count, Mark all read, Settings, overflow Clear all.
- [ ] Attention summary card on unread; quiet all-caught-up summary when read-only.
- [ ] Filter chips with counts from unfiltered history.
- [ ] Render Needs Attention / Worth Knowing / Earlier; keep Today/Yesterday/Earlier day labels inside Earlier.
- [ ] Cluster repeated similar items with a count pill and expand/collapse; every item keeps its own actions.
- [ ] Remove category chips, shrink icon/tile, one primary action, subtle overflow, read/unread distinction.
- [ ] Wire resolver + destination availability through cards and detail pane, including stale copy.
- [ ] Preserve tags `notifications_screen`, `notifications_wide`, `notifications_list_pane`, `notifications_detail_pane`, `notification_card_<id>`, `notification_options_<id>`, `notifications_overflow`, `notifications_clear_all`.
- [ ] Compile and run relevant tests.

### Task 4: Notification preferences hub

**Files:**
- Create: `core/notification/src/commonMain/kotlin/com/littlebridge/nudgey/core/notification/NotificationChannelStatusProvider.kt`
- Create: `core/notification/src/androidMain/kotlin/com/littlebridge/nudgey/core/notification/AndroidNotificationChannelStatusProvider.kt`
- Create: `feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationPreferencesScreen.kt`
- Create: `feature/notifications/src/commonMain/kotlin/com/littlebridge/nudgey/feature/notifications/NotificationPreferencesViewModel.kt`
- Modify: `feature/notifications/.../di/NotificationsModule.kt`
- Modify: `core/navigation/.../AppRoute.kt`
- Modify: `core/navigation/.../DefaultDeepLinkResolver.kt`
- Test: `core/navigation/src/commonTest/.../DefaultDeepLinkResolverTest.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/notification/SharedPreferencesNotificationDigestSettings.kt`
- Test: `feature/notifications/src/commonTest/.../NotificationPreferencesViewModelTest.kt`

- [ ] Permission status + request/open-settings.
- [ ] Android channel list + status + open-channel-settings.
- [ ] Digest enable/frequency/category toggles/quiet-hours toggle, persisted and rescheduled through the existing scheduler.
- [ ] Static preview that reflects enabled categories.
- [ ] Route `notification-settings`, gated by the notifications feature flag; `nudgey://notifications/settings` deep link.
- [ ] Wire header settings button.
- [ ] Run tests.

### Task 5: Verification

- [ ] `./gradlew :feature:notifications:testAndroidHostTest`
- [ ] `./gradlew :feature:focus:testAndroidHostTest`
- [ ] `./gradlew :core:domain:testAndroidHostTest`
- [ ] `./gradlew :core:navigation:testAndroidHostTest`
- [ ] `./gradlew :app:testDebugUnitTest`
- [ ] `./gradlew :app:assembleDebug`
- [ ] Targeted connected tests on the physical LM-F100.
- [ ] Install debug APK, verify header/sections/grouping/preferences/deep link/toast states.
- [ ] Capture 100% and 200% screenshots under `build/ui-verification/notifications-mindful-center/<run-id>/`.
- [ ] Independent review of the final diff.
