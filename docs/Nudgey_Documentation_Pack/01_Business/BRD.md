# Business Requirements Document (BRD)
## Unscroll — Digital wellbeing through small daily behavior changes
**Version:** 1.0 | **Status:** Baseline for MVP | **Date:** 27 October 2026

## 1. Executive summary
Unscroll is an Android-first digital-wellbeing application that helps people reduce intentional unwanted scrolling through a short daily focus session, practical replacement activities, gentle interventions, and credible progress reporting. The MVP targets students and young professionals who lose time to short-form social content. The product is not a medical or mental-health treatment and must not claim to diagnose or cure addiction.

## 2. Business problem
People often open social apps automatically and spend longer than intended. Built-in screen-time tools can show usage or apply limits, but a user may still need help turning awareness into a repeatable alternative behavior. The product hypothesis is that a low-friction daily mission plus a concrete replacement activity and trustworthy feedback will improve repeat engagement more than a dashboard alone.

## 3. Vision and positioning
**Vision:** Help people be more intentional with their attention.
**Positioning:** A calm daily companion for reclaiming time from unwanted scrolling.
**Brand promise:** Less mindless scrolling. More life outside your screen.
**Product principle:** Support agency; never shame, punish, or exaggerate results.

## 4. Business objectives
1. Validate a repeatable daily behavior loop with a closed beta.
2. Build trust through privacy-first defaults and transparent permission explanations.
3. Establish measurable retention before investing heavily in acquisition.
4. Test a sustainable freemium model without interruptive ads during focus.
5. Create a maintainable Android foundation that can support later premium features.

## 5. Target segments
### Primary: students and exam-preparation learners
Need: protect study blocks and avoid short-form content during planned work.
Triggers: beginning a study session, scheduled study hours, exam preparation.
### Secondary: early-career professionals
Need: reduce distraction during work breaks and after work.
Triggers: starting work, returning from lunch, bedtime wind-down.
### Not the MVP target
Clinical treatment, parental surveillance, employer monitoring, cross-device enforcement, and enterprise fleet management.

## 6. Market assumptions and validation
Market size figures should not be used as revenue forecasts. Broad smartphone usage is not equivalent to addressable demand. Validate with interviews, landing-page conversion, beta activation, cohort retention, and willingness-to-pay tests. Record sources and retrieval dates for any external market figures before investor or public use.

## 7. Value proposition
- A daily action rather than a wall of analytics.
- A replacement activity rather than only a block screen.
- Progress based on clearly labeled measurements, not inflated “time saved.”
- Gentle recovery after missed days.
- Android-first, lightweight, and useful without creating an account.

## 8. Scope
### MVP includes
- Local-first onboarding and goal selection.
- Daily mission and editable focus duration.
- Focus timer with pause, resume, complete, and cancel.
- Curated replacement activity suggestions.
- Session history, streak, weekly summary, and basic progress.
- Optional Usage Access-based usage measurement, only after clear disclosure and explicit opt-in.
- Optional app interruption/blocking experiment behind a feature flag; MVP must remain useful if unavailable.
- Local notifications/reminders.
- Settings, privacy controls, export/delete local data, and help.
- Basic analytics only with consent and data minimization.
### Excluded from MVP
- Social feed, public leaderboards, friend tracking.
- AI coaching or cloud-generated personal recommendations.
- Account requirement, cloud sync, web dashboard.
- Medical claims or diagnostic scoring.
- VPN-based blocking, root access, device-admin enforcement.
- Paid subscription until core retention and value are validated.

## 9. Business requirements
| ID | Requirement | Priority | Acceptance |
|---|---|---|---|
| BR-01 | User can begin without account creation | Must | Fresh install reaches home after onboarding |
| BR-02 | User can start a focus session in <= 2 taps from home | Must | Usability test confirms |
| BR-03 | Every session offers at least one alternative action | Must | Curated list shown |
| BR-04 | Progress uses transparent definitions | Must | Labels explain measured vs estimated values |
| BR-05 | Usage monitoring is opt-in and explained before system settings | Must | No usage data read before consent/permission |
| BR-06 | App remains functional without Usage Access | Must | Timer and manually logged sessions work |
| BR-07 | User can clear local data | Must | Confirmation and successful deletion |
| BR-08 | Reminders are optional and configurable | Must | No notifications before user opts in |
| BR-09 | No ads during an active focus session | Must | QA verifies no ad SDK/surface in session flow |
| BR-10 | MVP is accessible and localized-ready | Should | TalkBack, scalable text, string resources |
| BR-11 | Subscription can be added later without data model rewrite | Should | Entitlements isolated behind interface |

## 10. Success metrics
North-star metric: **Weekly users completing at least three intentional focus sessions**.
Activation: first session completed within 24 hours of onboarding.
Retention: D1, D7, D30 cohort retention.
Behavior: sessions started/completed, voluntary early exits, repeated mission usage.
Trust: permission opt-in rate, permission revocations, deletion requests, crash-free users.
Business: trial start, paid conversion, refund rate, net revenue per active user once monetization launches.
Suggested beta targets (hypotheses, not guarantees): onboarding completion >=70%; first-session completion >=60% of installs; D1 >=35%; D7 >=15%; D30 >=8%. Revisit after 2-3 cohorts; avoid optimizing for vanity installs.

## 11. Risks and mitigations
| Risk | Impact | Mitigation |
|---|---|---|
| Users churn after novelty wears off | High | Interview churned users; vary missions; keep daily loop useful |
| Android OEM background restrictions | Medium | Avoid relying on background timer accuracy; test OEMs; use foreground service only where justified |
| Usage Access permission distrust | High | Optional, explain purpose, process locally, never collect app content |
| Blocking features unreliable | High | Separate feature; manual focus remains functional |
| Overstated reclaimed-time claims | High | Baseline-based calculation, uncertainty labels, no causal claims |
| Competitors copy features | Medium | Focus on daily behavior loop, calm UX, transparent insights |
| Subscription resistance | Medium | Keep useful free tier; validate price and value before launch |

## 12. Constraints and dependencies
- Android OS permissions and Play policy determine usage-monitoring and app-interruption capabilities.
- Exact app package, signing, privacy policy URL, support email, legal entity, and store listing copy must be supplied by the publisher before release.
- No backend is required for MVP. Firebase/analytics are optional and off until configured with consent.
- Third-party SDK versions must be pinned and checked for current policy/security status at implementation time.

## 13. Stakeholders and RACI
Product owner: scope, prioritization, acceptance.
Android engineer: architecture, implementation, tests, release build.
UX/design: visual system, flows, accessibility.
QA: test execution, device matrix, release recommendation.
Privacy/release owner: disclosures, privacy policy, Play Console forms.
For a solo developer, one person may hold multiple roles; each gate still must be checked.

## 14. Release gate
Release only when P0 tests pass, no unresolved critical/high security or data-loss issue exists, privacy disclosures match actual behavior, permission flows are verified on supported Android versions, crash reporting is understood, and store assets/policy forms are complete.
