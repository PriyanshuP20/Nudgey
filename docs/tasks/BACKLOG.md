# Nudgey — Prioritized Backlog (selection list)

Source: [`../archive/audits/feature_workflow_review_2026-11-04.md`](../archive/audits/feature_workflow_review_2026-11-04.md)
(HEAD `433fd41`).

Status: open backlog from the 2026-11-04 review. It has **not** been re-triaged line-by-line since
then; verify an ID against the current code before starting. Current shipped state is
[`../STATUS.md`](../STATUS.md). Some items are now partially or fully done — notably production
environment/dev-auth rejection (F-01/H-04), backend-driven content (F-07/M-03 related), and the
2026-11-04 fixes branch, which is merged into `main` as of 2026-11-17. Device verification of those
fixes is still pending.

Effort: XS <2 h · S ≤1 day · M 1–3 days · L 3–5 days · XL >1 week.

Some IDs are the **same work package** seen from different angles (Pairs column).
Pick one per pair to avoid duplicate effort.

---

## A. Bugs (10)

| ID | P | Task | Effort | Area | Pairs with |
|---|---|---|---|---|---|
| B-01 | P0 | Restore mission XP/claims on reinstall/new device (pull balance/claims + hydrate local store) | XL | sync/missions | M-01, X-04 |
| B-02 | P1 | Fix manual missions: multi-step targets + remove “focus session today” gate for unrelated tasks | M | missions | F-08 |
| B-03 | P1 | Quotes: fall back to bundled localized quote when server copy lacks the locale | M | focus/content | M-02 |
| B-04 | P1 | Announcements: locale chain instead of `copy["en"]` only | S | sync/notifications | M-02 |
| B-05 | P1 | Share activities with a working link | S | activities | M-12, X-06 |
| B-06 | P2 | Rotate quotes at midnight while app stays open | S | focus | — |
| B-07 | P2 | `/healthz` should reflect schema readiness (`schemaReady`) | S | backend | F-10 |
| B-08 | P1 | ~~Update gate: fallback Play URL, periodic re-check, semver+versionCode~~ **absorbed by E-12** | M | app shell | F-09, M-05 |
| B-09 | P1 | Migrate legacy `sample_general` channel + FCM default | M | notifications | F-04 |
| B-10 | P2 | Prune notification history | S | data/notifications | F-05 |

## B. Fixes (10)

| ID | P | Task | Effort | Area | Pairs with |
|---|---|---|---|---|---|
| F-01 | P0 | Render env: `APP_ENV=production`, verify secrets (`AUTH_DEV_MODE` off, jobs token set) | XS | ops | H-04 |
| F-02 | P0 | ~~Signed release + Play App Signing + automatic versionCode/versionName~~ **signing + versioning done; 1.0.0 code 3 uploaded. Play App Signing confirmation remains** | M | build/release | H-02 |
| F-03 | P1 | Remove/gate debug `println` logs (sync/content/auth/push) | S | hygiene | — |
| F-04 | P1 | Channel migration implementation (name/importance, preserve user settings) | M | notifications | B-09 |
| F-05 | P1 | Retention policy for notification history (90 d / 500 rows) | S | data | B-10 |
| F-06 | P1 | Boot recovery: reschedule break/session alarms after reboot | M | focus/notifications | — |
| F-07 | P1 | Foreground content/policy refresh + ETag + single config fetch (flags & gate) | M | content/network | — |
| F-08 | P1 | Manual-mission eligibility/steps rules (server-driven capability) | S | missions | B-02 |
| F-09 | P1 | ~~Update-gate hardening details (store fallback, re-check, notes)~~ **absorbed by E-12** | S | app shell | B-08 |
| F-10 | P2 | Health semantics + remove manual `DB_MIGRATE_ON_START` reliance | S | backend/CI | B-07, H-05 |

## C. Modifications (10)

| ID | P | Task | Effort | Area | Pairs with |
|---|---|---|---|---|---|
| M-01 | P0 | Missions server-authoritative (pull claims/balance, optimistic local, conflict rules) | L | missions/sync | B-01, X-04 |
| M-02 | P1 | Copy strategy: server-first with localized payloads, bundled fallback; stop target/copy drift | M | content/i18n | B-03, B-04 |
| M-03 | P1 | Single content repository (activities/missions/quotes/config, `/bootstrap`, ETags) | L | content | F-07 |
| M-04 | P1 | Notification system overhaul (channel taxonomy, themed art, localized announcements) | L | notifications | B-09, F-04 |
| M-05 | P1 | ~~Adopt Play In-App Updates (hybrid with server policy)~~ **absorbed by E-12** | L | app shell | B-08 |
| M-06 | P1 | Settings: Legal/Privacy/Support, telemetry consent, data usage, sync diagnostics | M | settings | H-03 |
| M-07 | P1 | Sync robustness: claims/balance pull, backoff/expedited work, error surfacing, outbox compaction | L | sync | B-01 |
| M-08 | P2 | Unify art/category mappers (activities/home/notifications) | S | content | — |
| M-09 | P2 | Remove dead surface (`FocusSystemBars`, hidden sound/schedule fields) | S | cleanup | — |
| M-12 | P1 | Sharing/deep links: `nudgey://` + HTTPS App Links | S | growth | B-05, X-06 |

## D. Enhancements (12)

| ID | P | Task | Effort | Area | Pairs with |
|---|---|---|---|---|---|
| E-01 | P1 | Accessibility pass (TalkBack, content descriptions, font scale, contrast) | M | UX | — |
| E-02 | P1 | Asset/performance: WebP/downscale/dedupe (~35 MB), baseline profile, cold start | M | perf | — |
| E-03 | P1 | Theme polish: white/dark notification art, light-glass sheen token, reduced motion | S | theming | M-04 |
| E-04 | P1 | Testing: Compose UI/screenshot per theme+locale, content/sync fakes, migration tests | M | quality | H-05 |
| E-12 | P1 | [Remote config platform: typed flags, kill switches, admin dashboard, updates & maintenance](../tasks/task_15_feature_flags_updates_dashboard/instruction.md) · [plan](../tasks/task_15_feature_flags_updates_dashboard/implementation_plan.md) · [inventory](../tasks/task_15_feature_flags_updates_dashboard/feature_inventory.md) | XL | flags/ops | F-07, B-08/F-09, X-10, M-05 |
| E-05 | P2 | Localization: RTL, plurals, locale-aware search/sort, server hi/es payloads | M | i18n | M-02 |
| E-06 | P1 | Observability: structured logs, release Crashlytics verification, backend metrics/alerts | M | ops | H-07 |
| E-07 | P2 | Content UX: pull-to-refresh, offline/stale badge, “what’s new”, quote links | S | content | — |
| E-08 | P2 | Dev tooling: ThemeGallery, content simulator, payload inspector | M | tooling | — |
| E-09 | P2 | Notification UX: snooze/quick actions, per-category toggles, permission rationale | M | notifications | M-04 |
| E-10 | P2 | Backup/restore: JSON import, scheduled export | M | data | X-05 |
| E-11 | P2 | [Dynamic theme pack download](../tasks/task_14_dynamic_theme_packs/instruction.md) | L | theming/perf | E-02 |

## E. Must-haves (10)

| ID | P | Task | Effort | Area | Pairs with |
|---|---|---|---|---|---|
| H-01 | P0 | Verify Firebase Auth providers (Email/Password + Anonymous) in console | XS | release gate | — |
| H-02 | P0 | ~~Signed reproducible release + Play App Signing + version strategy + CI secret config~~ **signed code 3 AAB uploaded 21 Nov; confirm Play App Signing** | M | release | F-02 |
| H-03 | P0 | Legal/Privacy in-app + Play privacy & data-safety + deletion URL + analytics consent | M | compliance | M-06 |
| H-04 | P0 | Production backend config/secrets audit; close dev-only routes | XS | ops | F-01 |
| H-05 | P0 | CI restored (build/test/lint) + migration job with DB backup | M | release ops | F-10, E-04 |
| H-06 | P0 | Supabase backups/DR + tested export/delete-account E2E | M | data ops | — |
| H-07 | P0 | Release telemetry verification (Crashlytics mapping, no PII/debug logs) | S | release | E-06 |
| H-08 | P1 | Device QA matrix (API 29/33/35 × themes × font scale × RTL) + pre-launch report | M | QA | — |
| H-09 | P1 | Reminder scheduling (or de-scope promises) + Android 13 permission onboarding | L | product | X-01 |
| H-10 | P0 | Security pass: secret storage, DB encryption stance, rate-limit coverage, dependency scan, App Check | M | security | — |

## F. Missing features (10)

| ID | P | Task | Effort | Area | Pairs with |
|---|---|---|---|---|---|
| X-01 | P1 | Focus scheduling & reminders (server windows + local scheduler) | L | product | H-09 |
| X-02 | P2 | Focus sounds (audio assets + settings) or remove enum | M | product | — |
| X-03 | P1 | Onboarding goal selection / “Today” | M | product | — |
| X-04 | P0 | Cross-device mission XP/history restore | XL | data | B-01, M-01 |
| X-05 | P2 | Cloud backup/restore | L | data | E-10 |
| X-06 | P1 | HTTPS App Links + share/invite links | S | growth | B-05, M-12 |
| X-07 | P2 | Music feature | XL | product | — |
| X-08 | P2 | Widgets / quick actions / app shortcuts | L | growth | — |
| X-09 | P2 | Profile name editing | S | product | — |
| X-10 | P1 | Admin content UI/API + localized server payloads | M | ops/content | M-02 |

---

## Priority summary

**P0 — unique work packages (9):**
1. Auth providers verified — **H-01**
2. Production env + secrets — **F-01 / H-04**
3. Play rollout + Play App Signing confirmation — **H-02 (remaining)**
4. Legal + consent + data safety — **H-03 / M-06**
5. CI + migrations + backups hook — **H-05 / F-10 / E-04**
6. Backups/DR + export/delete E2E — **H-06**
7. Release telemetry verification — **H-07 / E-06**
8. Security pass — **H-10**
9. Mission XP restore (server-authoritative claims) — **B-01 / M-01 / X-04**

**Quick wins (≤1 day, high leverage):**
F-01, F-03, F-05, F-09, B-04, B-05/M-12, B-06, B-07, H-01, B-10.

**Suggested bundles:**

- **Launch gate:** H-01, F-01/H-04, F-02/H-02, H-03/M-06, H-05/F-10, H-06, H-07, H-10.
- **Data integrity:** B-01/M-01/X-04, M-07, B-02/F-08.
- **Content & localization:** M-02, B-03, B-04, X-10, E-05, M-03, F-07, M-08.
- **Notifications:** B-09/F-04/M-04, B-10/F-05, F-06, E-03, E-09, X-01/H-09.
- **Store/update:** B-08/F-09/M-05, H-02.
- **Quality/perf:** E-01, E-02, E-04, E-06, H-08.
- **Growth/next:** X-03, X-06, X-08, X-07, X-02, X-09.

Reply with the IDs you want; I’ll sequence them into an execution plan (dependencies noted above).
