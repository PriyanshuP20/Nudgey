# Read Me First — Build Unscroll Without Guesswork

## Product baseline
- Platform: native Android
- UI: Kotlin + Jetpack Compose + Material 3
- Architecture: MVVM, unidirectional state, clean boundaries
- Persistence: Room for sessions; DataStore for preferences
- Backend/account: none in MVP
- Target audience: students and young professionals
- Core loop: daily mission → focus session → replacement activity → progress
- Permissions: reminders and Usage Access are optional and requested contextually
- App blocking: not a P0 feature; defer until implementation and Play policy review

## Order of implementation
1. Confirm the baseline decisions in the Decision Log.
2. Build project/theme/CI.
3. Implement timer/domain rules and tests before timer UI.
4. Add Room/DataStore and migrations.
5. Implement onboarding, Today, session, completion, and replacement activities.
6. Add progress, settings, export/delete, reminders.
7. Add optional Usage Access insights only after the core app is stable.
8. Run the test plan and device matrix.
9. Complete store/legal/policy values and release gate.

## Do not invent these
Application ID, signing credentials, privacy policy URL, support email, publisher/legal identity, subscription product IDs, analytics vendor, final target SDK, and store screenshots from a real build must come from the app owner.

## Documents map
- BRD: why to build and business acceptance.
- PRD: user stories, functional requirements, product rules.
- UX/UI: screen-by-screen contracts, copy, tokens, interaction behavior.
- TDD: architecture, data model, permissions, privacy, failure handling.
- Implementation plan: build sequence and task backlog.
- Test plan: acceptance and regression tests.
- Launch plan: validation, marketing, metrics, store listing draft.
- Asset guide: icon/screenshots/store requirements.
- Examples: code patterns and export JSON contract.
- Decision log: fixed assumptions and owner-supplied release inputs.

## Definition of complete
Do not call MVP complete until all P0 test cases pass, data export/delete works, core features work offline, timer behavior is verified across lifecycle changes, accessibility is reviewed, privacy disclosures match the binary, and no critical/high defect remains.
