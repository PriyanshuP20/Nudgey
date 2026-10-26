# Decision Log, Glossary, and Open Items

## 1. Baseline decisions
| Decision | Baseline | Reason |
|---|---|---|
| Platform | Android native | Focused MVP and platform usage APIs |
| Architecture | MVVM + clean boundaries | Testability and maintainability |
| UI | Jetpack Compose + Material 3 | Native modern UI |
| Data | Room + DataStore | Local-first, offline core |
| Account | None in MVP | Reduce friction and sensitive data |
| Backend | None in MVP | Minimize cost and privacy risk |
| Usage insight | Optional | Core app remains useful without it |
| Blocking | Experimental / later | Platform and Play policy risk |
| Monetization | Free beta; test premium later | Validate retention first |
| Ads | None in focus flow | Aligns with product promise |

## 2. Required owner-supplied release values
These are environment-specific and cannot responsibly be invented:
- Final applicationId and signing configuration.
- Support email and privacy policy URL.
- Developer/publisher legal details and Play Console account.
- Final app icon/store screenshots generated from actual build.
- Final targetSdk and dependency versions validated at release.
- Subscription product IDs and tax/payment setup if monetization launches.
- Analytics/crash SDK decision and consent/privacy wording if any SDK is added.

## 3. Glossary
- **Focus session:** A timed intentional interval chosen by the user.
- **Replacement activity:** A small alternative action intended to occupy the moment otherwise spent scrolling.
- **Usage Access:** Android special access that permits querying aggregate app-usage statistics.
- **App interruption:** A user-configured pause when a distracting app is opened; not guaranteed to prevent all use.
- **Reclaimed time:** An estimate derived from a documented baseline comparison; not the same as timer duration.
- **D1/D7/D30 retention:** Share of an acquisition cohort that returns on day 1/7/30 under the chosen analytics definition.
- **Local-first:** Core data remains on device unless the user explicitly exports or enables a clearly disclosed network feature.

## 4. Explicit assumptions
- Initial language is English; Hindi-ready architecture.
- Initial launch is India-first.
- Target audience is students and early-career professionals.
- Initial product is free; paid features are gated until validated.
- Core timer and manually recorded progress do not require Usage Access.
- The UI prototype is a specification aid, not production code.
- Where policy or API behavior can change, verify official Android and Google Play documentation immediately before release.

## 5. External references to verify at implementation/release
- Android UsageStatsManager documentation: https://developer.android.com/reference/android/app/usage/UsageStatsManager
- Android permissions overview: https://developer.android.com/guide/topics/permissions/overview
- Android notifications: https://developer.android.com/develop/ui/views/notifications/notification-permission
- Android background work: https://developer.android.com/develop/background-work
- Google Play policy center: https://support.google.com/googleplay/android-developer/
- Google Play Data Safety: https://support.google.com/googleplay/android-developer/answer/10787469
- Jetpack Compose: https://developer.android.com/compose
These references are listed as canonical documentation entry points; confirm current details before release.
