# Missions Daily Trail Implementation Plan

**Goal:** Replace the Missions landing hierarchy with a compact level header, daily progress, one featured next mission, compact remaining missions, and weekly/special previews, with correct per-mission actions.

**Architecture:** Keep `MissionCenter`, mission definitions, XP, thresholds, persistence and cycles unchanged. Add a pure `MissionActions` resolver for CTA + featured selection, then rebuild the landing UI around it. Full weekly/special/completed boards remain available as in-screen chapters.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Koin, existing Nudgey design system.

## Tasks

1. Add `MissionActions.kt`: action kinds, primary/confirm resolution, featured daily selection, daily XP sum. Add unit tests.
2. Add `error` to `MissionsUiState`; expose refresh failure from `MissionCenter` without changing mission rules.
3. Build landing components: compact `MissionLevelHeader`, `DailyMissionProgress`, `FeaturedMissionCard`, `DailyMissionRow`, `WeeklyMissionPreview`, `SpecialMissionPreview`, `MissionChapterHeader`.
4. Rewire `MissionsScreen`: landing + weekly/special/completed chapters, reward banner, loading/empty/error states, bottom padding.
5. Update `MissionDetailScreen`: resolver-driven bottom CTA, break/app-limits callbacks, inline confirm, pending/failure feedback.
6. Add action callbacks in `NudgeyApp`: start focus, start break, open app limits, open detail.
7. Add localized copy for new labels and empty/complete states.
8. Update instrumentation tests for the new hierarchy; add resolver unit tests.
9. Build, lint, host tests, connected tests, and capture device screenshots at 100% and 200% text.

## Status

Implemented and verified on `feature/missions-daily-trail`: compact level header, daily journey, resolver-driven featured mission, compact remaining rows, weekly/special previews and chapters, correct per-mission CTAs, in-app chapter back handling, preserved scroll, and accessibility/200% fixes.

Verification: 25 missions host tests, 27 app unit tests, 14 targeted connected UI tests, `lintDebug` (0 errors), `assembleDebug`, color guard and localization resource checks all pass on the LM-F100.
