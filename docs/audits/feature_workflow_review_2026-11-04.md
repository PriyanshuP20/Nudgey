# Feature & Workflow Review — 2026-11-04

Scope: Nudgey Android app (KMP shared UI, `app/` shell) + `backend/` at HEAD
`433fd41`. Note: `feature/activities/*` had uncommitted WIP at review time and is
excluded from findings; `gradle.properties` also dirty.

Legend: **P0** release blocker · **P1** important · **P2** polish.

---

## 1. Bugs (10)

| ID | P | Bug | Evidence / where | Impact |
|---|---|---|---|---|
| B-01 | P0 | Mission XP/history is **upload-only**: claims go to the backend via sync outbox (`MISSION_CLAIM`), but pull never restores claims/balance; `/rewards/balance` is unused | `SqlDelightMissionStore` enqueues; `SyncCoordinator` pull ignores claims; `NudgeyApi.balance` unused except debug | Reinstall/new device loses all mission XP & history while the server has it |
| B-02 | P1 | Server-only **manual missions with target > 1** cannot progress incrementally: one confirm marks target complete; UI shows 0 until confirmed. Confirmation also requires a *focus session today*, even for unrelated missions (e.g. “read ten pages”) | `MissionCenter.confirmHabit`, `canConfirm = manual && daily.sessionCount > 0` | Server-added missions behave incorrectly; can’t model multi-step manual tasks |
| B-03 | P1 | Quote localization regression: once `/content/quotes` loads, hi/es users see **English** quotes; the bundled localized quote is bypassed | `FocusScreen.FocusQuoteCard`: `copy[tag] ?: copy["en"]`; only en payload exists | Localization broken for a visible Home/Focus element |
| B-04 | P1 | Server announcements are merged with **English copy only** (`copy["en"]`), other locales ignored | `SyncCoordinator.syncAnnouncements` | hi/es users see English notification-center items |
| B-05 | P1 | Activity **share has no link**: `ACTION_SEND` carries subject/text only (“Try … with Nudgey: <short description>”) | `NudgeyApp.shareActivity`; `activity_share_message` | Recipients can’t open/download the app; share is a dead end |
| B-06 | P2 | Quote rotation is frozen across midnight while the app stays open: remembered on `(quotes, language)` only; epoch day read once inside `remember` | `FocusScreen.FocusQuoteCard` | Quote doesn’t change until process restart |
| B-07 | P2 | `/v1/healthz` reports `dbState: ok` when DB is configured but schema is **not migrated** (uses `configured`, not `schemaReady`); only `/readyz` is truthful | `Application.kt` healthz | Misleading uptime checks during migration failures |
| B-08 | P1 | Update gate can trap users: empty `storeUrl` makes “Update now” a no-op (fallback missing); policy fetched once per process (offline start = no gate this session); comparison is versionName-only dotted-int | `UpdateGate.kt`, `BackendUpdatePolicyRepository` | Force dialog with no exit, or unsupported versions bypassing |
| B-09 | P2 | Legacy notification channel `sample_general` is still the **FCM default** and the core notification channel, while focus channels exist | `AndroidManifest` meta-data; `AndroidNotificationService.CHANNEL_ID`; `FocusNotificationContract` | Wrong channel name/importance/user settings for push & generic notifications |
| B-10 | P2 | Notification history is **unbounded** (select-all, no limit/prune) | `SqlDelightNotificationHistoryRepository.observeAll` | DB growth, slower list, memory pressure long-term |

## 2. Fixes (10)

| ID | P | Fix | Where |
|---|---|---|---|
| F-01 | P0 | Set Render `APP_ENV=production` (currently `dev`), keep dev-only endpoints closed (`notifications/test`, `sync/outbox-status`) | Render env |
| F-02 | P0 | Add **release signing** (currently no release `signingConfig`; `assembleRelease` is unsigned) + Play App Signing + automated `versionCode`/`versionName` (currently static 1 / 1.0) | `app/build.gradle.kts` |
| F-03 | P1 | Remove/route `println` debug logs (sync, content, auth, push) through a logger; gate by debug | 30+ sites incl. `SyncCoordinator`, `*ContentRepository`, `NudgeyMessagingService` |
| F-04 | P1 | Migrate `sample_general` → real channel (`nudgey_focus_updates`), update FCM meta, preserve user channel settings where possible | manifest + `AndroidNotificationService` + `FocusNotificationFactory` |
| F-05 | P1 | Add notification retention (e.g. keep 90 days / 500 rows) with periodic prune | notification repository + focus DB |
| F-06 | P1 | Add **BOOT_COMPLETED** recovery to re-schedule break/session alarms; alarms currently die on reboot (no boot receiver) | manifest + `AndroidFocusSystemController` |
| F-07 | P1 | Refresh content/policy on **foreground** and send `If-None-Match`/revision checks; fetch `/content/config` once and share it between flags + update gate | content repos, `NudgeyApp`, `ApiFeatureFlagProvider` |
| F-08 | P1 | Manual missions: add per-mission eligibility/step semantics (server flag) or restrict manual missions to target=1; stop requiring an unrelated focus session | `MissionCenter` |
| F-09 | P1 | Harden update gate: fallback Play URL, periodic re-check, semver+versionCode compare, render release notes | `UpdateGate.kt` |
| F-10 | P2 | Fix health semantics: use `schemaReady` in healthz; remove reliance on manual `DB_MIGRATE_ON_START` by restoring a migration job | `Application.kt`, deploy docs |

## 3. Modifications (10)

| ID | P | Change | Why |
|---|---|---|---|
| M-01 | P1 | Make missions **server-authoritative**: pull claims/balance on login/start, hydrate local claims, local engine optimistic with conflict rules | Fixes B-01/B-02, matches task_8 design |
| M-02 | P1 | Copy strategy: prefer server copy when a localized payload exists; otherwise bundled; add hi/es payloads for quotes/missions/announcements | Fixes localization drift (B-03/B-04) and target/copy mismatch (weekly focus copy said “2 hours” while target was 30) |
| M-03 | P1 | One `ContentRepository` for activities/missions/quotes/config with `/bootstrap` revisions, ETags, foreground refresh and one shared cache | Removes duplicate caches/GETs, stale-session content |
| M-04 | P1 | Notification system: channel taxonomy + per-theme notification art at post time + locale-aware announcements; move generic notifications off legacy channel | B-09, theme completeness |
| M-05 | P1 | Prefer **Play In-App Updates** (immediate/flexible) over custom gate, or hybrid: native API + keep server policy as fallback | Store-compliant, better UX |
| M-06 | P1 | Settings: add Legal/Privacy/Support links (currently only pre-login), telemetry consent, data usage, sync diagnostics | Play compliance + transparency |
| M-07 | P1 | Sync: pull mission claims/balance, add exponential backoff/expedited work, surface sync state/errors in Settings, compact outbox | Data integrity + operability |
| M-08 | P2 | Unify content mappers: three duplicated art/category/title maps (activities, home, notifications) → shared registry | Drift risk, dead art fallbacks |
| M-09 | P2 | Remove dead surface (FocusSystemBars, hidden sound/schedule settings) so shipped options all work | Honesty & maintenance |
| M-12 | P2 | Sharing via `nudgey://` + HTTPS App Links for invites | Fixes B-05, adds growth loop |

## 4. Enhancements (10)

| ID | P | Enhancement |
|---|---|---|
| E-01 | P1 | Accessibility audit: 116 `contentDescription = null` sites (verify decorative vs controls), TalkBack flows, font-scale (sp–dp fixed layouts), White-theme contrast |
| E-02 | P1 | Asset/performance: ~35 MB drawables (value-props 5.3 MB, launch art 1.6 MB, auth bg 1.7 MB) → WebP/downscale/dedupe; baseline profile; cold-start budget |
| E-03 | P1 | Theme polish: white/dark notification art variants, light-glass sheen token (currently hardcoded white sheen), `prefers-reduced-motion` equivalent |
| E-04 | P1 | Testing: Compose UI/screenshot tests per theme/locale, repository fakes for content/sync, SQLDelight migration tests, turn CI back on |
| E-05 | P2 | Localization: RTL layout pass, plural review, locale-aware search/sort (Turkish-i), localized server payloads |
| E-06 | P1 | Observability: structured logging, Crashlytics release verification + mapping uploads, backend metrics/alerts, surface request IDs in debug |
| E-07 | P2 | Content UX: pull-to-refresh + “updated” label, offline banner, “what’s new” for content revisions, quote author links |
| E-08 | P2 | Dev tooling: ThemeGallery storybook (deferred), in-app content simulator/flags, cached-payload inspector |
| E-09 | P2 | Notification UX: snooze/quick actions, per-category toggles, permission rationale onboarding |
| E-10 | P2 | Backup: JSON import/restore + scheduled export; document cloud-backup stance |

## 5. Must-haves (10)

| ID | Release gate |
|---|---|
| H-01 | **Firebase Auth providers verified** (Email/Password + Anonymous) in console — task_7 outstanding; guest mode depends on Anonymous |
| H-02 | **Signed release** + versionCode strategy + Play App Signing; reproducible builds with Firebase config from secret (currently gitignored + CI disabled) |
| H-03 | In-app **Terms/Privacy** (settings) + Play Console privacy policy, data safety form, account-deletion URL, analytics **consent** (telemetry defaults to Firebase) |
| H-04 | **Production backend config**: `APP_ENV=production`, `AUTH_DEV_MODE` absent/false, `INTERNAL_JOBS_TOKEN` set, dev-only routes closed, secrets rotated/confirmed |
| H-05 | **CI restored**: build/tests/lint + migration job with DB backup; remove manual `DB_MIGRATE_ON_START=true` dependency |
| H-06 | **Backups/DR**: Supabase backup schedule/PITR + documented restore; export & delete-account tested end-to-end |
| H-07 | **Release telemetry**: Crashlytics verified on a signed build, mapping uploaded, no debug prints/PII |
| H-08 | **Device QA matrix**: API 29/33/35, Forest/White/Dark, font scale, RTL, notification permission states + Play pre-launch report |
| H-09 | **Reminder scheduling** (core product promise) or remove related settings/promises; permission onboarding for Android 13+ |
| H-10 | **Security pass**: review local secret storage (session prefs), DB encryption consideration, rate-limit coverage of mutating routes, dependency vulnerability scan, App Check |

## 6. Missing features (10)

| ID | Missing | Notes |
|---|---|---|
| X-01 | Focus **scheduling & reminders** | `FocusSchedule` + server `reminder_templates` (morning/afternoon/evening windows) exist; no scheduler |
| X-02 | Focus **sounds** | `FocusSound` enum (Forest/Rain/Ocean) but zero audio assets; UI hidden |
| X-03 | Onboarding goal selection / “Today” | FIX-09 still open; value props only |
| X-04 | Cross-device **mission XP/history restore** | Server balance/claims exist; app never pulls them |
| X-05 | Cloud **backup/restore** | `allowBackup=false`, JSON export only; no import |
| X-06 | HTTPS **App Links** + share/invite links | Only `nudgey://home|settings|focus`; no share link |
| X-07 | **Music** feature | Slots reserved in content/theme design, nothing implemented |
| X-08 | Widgets / quick actions / app shortcuts | None (focus start, streak, quick break) |
| X-09 | Profile **name editing** & account management | Avatar editable; display name read-only |
| X-10 | **Admin content UI/API** + localized server payloads | SQL-only publishing; en-first payloads |

---

## Top 10 actions (suggested order)

1. H-01 providers, H-02 signing/versioning, F-01 `APP_ENV=production`
2. M-01/B-01 mission claims pull + H-06 data integrity
3. H-03 legal/consent + M-06 settings links
4. H-05 CI + migrations/backups
5. F-02/F-03 release hygiene (signing done, logs removed)
6. B-02/F-08 manual missions
7. B-03/B-04/M-02 localized server copy
8. B-08/F-09 update gate hardening
9. H-09/X-01 reminders (or de-scope), F-06 boot recovery
10. E-01/E-02 accessibility + performance/asset pass
