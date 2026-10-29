Fix plan
No files were modified. Guardrail: the locked bottom navigation (Home, Missions, Progress, Settings) must remain unchanged unless explicitly approved.
Decisions needed
1. Focus Mode: implement break flow now, or hide break/schedule rows until later? Recommended: implement breaks, sound, screen-awake, and ambient behavior; hide schedule/auto-start/end-on-exit for this release.
2. Premium/Backgrounds/Widgets: hide them until real billing/content/widgets exist, rather than showing close-only dialogs.
3. Activity metrics: keep activity progress separate and label it clearly, or merge it into focus stats/Missions/Progress/Profile. Recommended: separate metrics with explicit labels.
4. Auth/iOS: keep open/on-device auth as supported and mark provider/iOS as demo/shared-only, or implement real backend and iOS shell. Recommended: defer.
5. Privacy backup: disable Android backup or exclude the focus database; current copy says data stays local.
P0 — correctness and trust
FIX-01 — Implement the Focus break flow
Effort: L · Files: FocusViewModel, FocusUiState, FocusScreen, FocusSessionService, focus notifications, FocusModeSettingsScreen, FocusRepositoryImpl
- Add a real break phase after a completed focus session.
- Honor shortBreakMinutes, longBreakIntervalSessions, and autoStartBreak.
- Add pause/resume/skip/end behavior and correct persistence.
- Replace the fixed 10-minute break reminder with the configured break behavior, or remove the reminder if no break session exists.
- Acceptance: configured break lengths work, long breaks occur after the configured number of sessions, backgrounding preserves state, no duplicate completion.
- Tests: break lifecycle, pause/resume, auto-start, long-break cadence.
FIX-02 — Wire Focus environment settings
Effort: M · Files: FocusModeSettingsScreen, FocusViewModel, FocusScreen, platform focus controller
- focusSound: implement playback/stop with session lifecycle, or remove the option.
- screenStayAwake: apply and restore the keep-screen-on flag.
- ambientAnimation: actually enable/disable focus-screen motion.
- endSessionOnAppExit: implement it or hide the toggle.
- Acceptance: each visible setting has an observable effect; no dead toggles.
FIX-03 — Resolve Focus scheduling stubs
Effort: S if hidden, L if implemented · Files: FocusModeSettingsScreen, FocusSettingsViewModel, app scheduling
- Current schedule displays a fixed 9:00 AM and does not schedule anything.
- Either add a time picker + real scheduling/auto-start, or hide autoStartScheduledSession, schedule, and the fixed 9:00 labels.
- Acceptance: no UI claims scheduling when none exists.
FIX-04 — Remove hardcoded Home duration
Effort: S · File: HomeScreen.kt:436,459
- Home says “Take 10 minutes back” and “10 min” while Start Focus uses the configured default.
- Pass the actual default duration into Home and use it in the hero copy/chip, or remove the duration claim.
- Acceptance: changing Focus default duration updates Home and matches the session started.
FIX-05 — Remove or implement informational-only Settings surfaces
Effort: M · Files: SettingsScreen.kt:456-475,715, ProfileScreen.kt:940
- Premium has no purchase/entitlement action.
- Backgrounds, widgets, backup, and privacy are close-only info dialogs.
- Profile “Edit profile” only opens read-only details.
- Recommended: hide unimplemented production rows; keep debug/preview paths clearly labeled; rename “Edit profile” to “Profile details” unless editing is implemented.
- Acceptance: no primary-looking row leads to a dead end.
FIX-06 — Implement local export/delete and reconcile backup privacy
Effort: L · Files: Settings privacy/backup, data repositories, manifest backup rules
- Add export of local focus/activity/notification/preferences data via share/SAF.
- Add confirmed “Delete all local data”.
- Either exclude the focus database from Android backup or disable backup; current privacy copy says data stays on device while allowBackup=true.
- Acceptance: export produces a real file, deletion clears all local stores, backup behavior matches privacy copy.
FIX-07 — Complete notification event coverage
Effort: M · Files: notification history, Focus/Activity completion paths, scheduling
- Production currently writes only focus-completion and activity-completion records.
- Add real weekly-summary, streak-milestone, and evening-reminder generation where product rules exist, or document that the feed only supports event notifications.
- Add scheduled local reminders only if they are real.
- Acceptance: no reference examples are presented as features without a real data source.
P1 — product completeness
FIX-08 — Define activity/focus metric integration
Effort: M · Files: ProfileViewModel, ProgressViewModel, MissionCenter, Home stats
- Activity completions currently do not affect focus stats, Missions XP, Progress, Profile Focus Tree, or Home focus time.
- Decide: merge activity sessions into unified wellbeing metrics, or keep separate and label Progress/Profile as focus-only.
- Acceptance: UI labels and data boundaries are unambiguous.
FIX-09 — Implement onboarding goal and Today, or remove from scope
Effort: L · Files: MainActivity, navigation, new onboarding/Today screens
- Current onboarding is only the value-proposition carousel; no goal selection or Today experience.
- Implement goal persistence and a Today route, or remove those commitments from product docs.
- Acceptance: first-run flow and Home reflect the chosen goal.
FIX-10 — Resolve demo auth identity
Effort: M · Files: StubAuthProvider, AppModules, ProfileScreen, Settings profile
- Provider mode is a demo in-memory account; open mode shows fallback “Priyanshu Patel” demo data.
- Implement a real provider adapter or clearly mark provider mode as demo; remove demo identity from production open mode or make profile details explicitly demo-only.
- Acceptance: no production account UI implies a real backend or user identity that is not persisted.
FIX-11 — Decide feature-flag provider strategy
Effort: S/M · File: AppModules.kt:98-100
- Current runtime provider is InMemoryFeatureFlagProvider; only local overrides work.
- Wire a real remote provider or document that flags are local-only and keep debug overrides out of production.
- Acceptance: flag behavior matches the documented rollout model.
FIX-12 — Complete or clearly defer iOS
Effort: L · Files: iOS target/shell, IosNotificationService, iOS permission bridge
- iOS notifications are a no-op stub; no iOS app shell or notification permission controller exists.
- Add the iOS shell/permission bridge, or explicitly label the repo as Android-first/shared-only.
- Acceptance: platform status is documented and not presented as a runnable iOS app.
FIX-13 — Expand deep-link coverage or document limits
Effort: S/M · File: DefaultDeepLinkResolver.kt:24-26
- Only Home, Settings, and Focus are supported.
- Add Notifications, Missions, Progress, and validated activity-detail links if needed; otherwise document the limited allowlist.
P2 — cleanup and content
FIX-14 — Remove dead demo/network code
Effort: S · Files: HomeViewModel, HomeModule, Post API/repository, sample strings
- HomeViewModel, sendSampleNotification, logDemoEvent, and the Post API flow are not used by the current Home UI.
- Remove them or wire a real purpose.
- Rename the Android notification channel sample_general to a production channel ID.
FIX-15 — Clarify activity catalog and asset limitations
Effort: S/M · Files: ActivityCatalog, Home activity cards, docs
- Catalog has 10 bundled activities versus the reference’s 48.
- Home/activity cards use approved botanical/forest art rather than unavailable standalone lifestyle photos.
- Either expand content or keep docs/UI honest about the catalog and asset fallback.
FIX-16 — Document locked navigation deviation
Effort: S · Docs only
- Notifications is full-screen and the locked bar stays Home/Missions/Progress/Settings.
- Do not add a Notifications tab without explicit approval; document this as a product decision rather than a bug.
FIX-17 — Close verification/documentation gaps
Effort: M
- Add tests for break flow, environment settings, export/delete, notification generation, and auth modes.
- Update README/UX statuses so “implemented” matches actual behavior.
- Run full Android tests/lint, migration checks, and relevant iOS compilation after each phase.
Recommended execution order
1. Confirm decisions above.
2. FIX-04 and FIX-01/02/03: make Focus Mode honest and functional.
3. FIX-05/06: remove dead Settings paths and fix privacy/export.
4. FIX-07/08: complete data and notification behavior.
5. FIX-09–13: product/platform scope decisions.
6. FIX-14–17: cleanup, docs, and final verification.
