# UX / UI Specification
## Unscroll Design System and Screen Contract
**Version:** 1.0 | **Date:** 27 October 2026

## 1. Experience principles
1. Calm, not guilt-inducing.
2. One primary action per screen.
3. Explain system permissions at the moment of need.
4. Celebrate attempts and progress, not perfection.
5. Avoid addictive mechanics: no public leaderboards, punitive streak loss, random rewards, or infinite content.
6. Respect Android navigation and accessibility.

## 2. Brand
Name: Unscroll.
Tagline: Less mindless scrolling. More life outside your screen.
Tone: supportive, concise, non-clinical.
Logo direction: a simple leaf/forward-motion mark; avoid implying medical certification.
Visual metaphor: reclaiming attention, gentle growth, breathing room.

## 3. Design tokens
- Primary: #62D96B (bright leaf green)
- Primary dark: #1E9B50
- Background light: #F7F9F7
- Surface light: #FFFFFF
- Text primary: #14211A
- Text secondary: #66736B
- Dark background: #0B1511
- Dark surface: #14231B
- Border: #DCE5DE
- Warning: #E6A23C
- Error: #D94A4A
- Success: #37B86A
- Radius: 12dp small, 20dp card, 28dp hero
- Spacing scale: 4, 8, 12, 16, 20, 24, 32dp
- Minimum touch target: 48x48dp
- Type: platform system font; headline 28sp semibold, title 20sp semibold, body 16sp, caption 12sp; support font scaling.
- Motion: 150–250ms; honor system reduced motion; no flashing or confetti by default.

## 4. Component contracts
- PrimaryButton: full-width, 52dp high, green fill, dark text, disabled/loading states.
- SecondaryButton: tonal or outlined, 48dp high.
- MissionCard: title, short description, duration, start CTA; accessible reading order.
- ProgressRing: value, label, semantic percentage; never color-only.
- SessionTimer: large time text, status, pause/resume and end actions.
- ActivityOption: icon, title, estimated effort, selected state.
- PermissionExplainer: purpose, data use, benefits, “Continue to settings”, “Not now”.
- EmptyState: explains why empty and offers next action.
- ErrorState: human-readable issue and retry/fallback.
- Snackbar: brief non-critical feedback.

## 5. Screen specifications
### S01 Splash
Purpose: brand recognition and app initialization.
Elements: logo, wordmark, tagline, subtle leaf motion optional.
Behavior: never block longer than necessary; route to onboarding or Today.
States: loading, initialization error with retry.
### S02 Onboarding welcome
Headline: “Take back a little of your time.”
Body: “Small breaks from scrolling can make room for what matters to you.”
CTA: Get started; secondary Skip setup.
No permission prompt.
### S03 Choose goal
Options: Study, Work, Sleep, Family & friends, General.
Single-select; default General; Continue.
### S04 Set routine
Duration chips: 5, 10, 15, 25, 45 minutes. Default 10.
Optional reminder time; default off.
CTA: Build my routine.
### S05 Today / Home
Greeting, one daily mission, “Start a session”, quick action cards (Focus session, Replacement activities, Progress, Goals).
Progress strip: completed sessions this week, active days, focus minutes.
Empty first-run: welcoming prompt, no fake stats.
### S06 Focus session
Mission label, countdown, progress ring, Pause/Resume, End session.
Optional “I need a different activity” action.
Background behavior: timer persists; do not require screen to remain on. Keep-awake only if user explicitly opts in; default screen may dim.
### S07 Session complete
Headline: “You made space for something else.”
Show completed duration and selected activity. Optional one-tap reflection: calmer / same / distracted / skip.
CTA: Done; secondary choose next mission.
Never show a shame message on early exit.
### S08 Replacement activity picker
Categories: Move, Read, Reset, Connect, Create.
Examples: stretch for 2 minutes, read 2 pages, drink water away from phone, tidy one surface, message a friend intentionally.
No medical claims. User can dismiss.
### S09 Progress
Tabs Day / Week / Month; session count, completion rate, focus time, active days.
Usage-derived insights only if enabled; label data window and limitations.
### S10 Usage permission explanation
Explain Android Usage Access in plain language. State exactly what the app reads, why, where it is processed, and how to revoke it. Buttons: Continue to settings; Not now.
### S11 App interruption screen (experimental)
Only shown after a user-configured app is opened and the chosen implementation is approved for Play policy. Message: “You planned a pause. What would you like to do?” Actions: Start a short pause, Continue to app, Edit plan. “Continue to app” must be available. Never trap user.
### S12 Settings
Goal, session duration, reminder, appearance, usage insights permission status, privacy/export/delete, help, version.
### S13 Export/delete confirmation
Explain export file contents and destination. Delete requires explicit confirmation, then returns to empty state.
### S14 Empty / error states
No sessions: “Your first session will show up here.”
Permission denied: explain manual session still works.
Reminder unavailable: explain OS restrictions.
Storage failure: preserve data where possible, show retry.

## 6. Interaction rules
- Back from active session asks whether to continue in background or end session only if necessary; never silently discard.
- Repeated taps on Start cannot create duplicate sessions.
- A session completion screen can only be recorded once.
- “Open anyway” never triggers a negative score or punitive copy.
- Permission denial does not block the core app.
- Avoid notification prompts on first launch; ask after user configures a reminder.
- Charts have textual summaries and are accessible to TalkBack.

## 7. Screen flow
Launch → Onboarding (first run) → Choose goal → Routine → Today → Focus Session → Completion → Today.
Today → Replacement picker → Today.
Today → Progress → Session detail.
Today → Settings → Permission explainer → system settings → return to Settings with re-check.
Settings → Export / Delete confirmation.

## 8. UI mockups
Open `mockups/unscroll_prototype.html` in a browser for a clickable static prototype of core screens.
SVG screen wireframes are in `mockups/svg/`; PNG overview is included if available. Wireframes communicate layout and copy, not final Android pixel-perfect rendering. Implement with Material 3 and validate on target devices.
