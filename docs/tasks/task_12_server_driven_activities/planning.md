# Task 12 — Server-driven Activities ("Try something instead")

Status: **Implemented & device-verified (2026-11-02)** · Depends on live task_9 backend

## Objective

Make the activity catalog backend-driven: the server list is authoritative —
adding/removing an activity in the database changes the app **without a release**.
Filters/sorting keep working on whatever set the server returns, and the app
stays offline-first.

## Ground truth (2026-11-02)

- **Server already ships the full content contract** (task_9, live at
  `https://nudgey.onrender.com`):
  - `GET /v1/bootstrap` → revisions (activities/missions/quotes/reminderTemplates/config)
  - `GET /v1/content/activities?category&energy&durationBand` → `{revision, items[]}`
    with `id, category, energy, bestTime, durationMinutes, popularity, addedOrder,
    art{ref}, copy{ en: {title, shortDescription, whyItHelps, steps[], tips[]} }`
  - ETag (`"activities-<revision>"`), 304 support; DB-backed via
    `content_revisions` + `content_payloads` (revisioned JSON), seeded with the
    same 10 activities as the app.
  - Admin = new payload revision + revision row in Postgres (Supabase Studio /
    SQL). No redeploy needed; service reads per request.
- **App is still fully static**: `ActivityCatalog` object + a *separate*
  hardcoded Home `HomeActivity` list (4 items, different ids!). Filters derive
  from the static catalog. No content cache, no fetch, no repository.

## Decisions

| ID | Decision |
|---|---|
| D-01 | **Server is authority for the list**: membership, order (`addedOrder`/`popularity`), duration/category/energy/bestTime, art ref. Removing a row removes the app tile at next refresh |
| D-02 | **Copy precedence**: existing/bundled ids keep their localized `Res.string` copy (no loss of hi/es); new server-only ids use server `copy[locale] → copy.en` chain. Matches ST-13 |
| D-03 | **Repository contract in `core:domain`** (`ActivityContentRepository` + neutral `RemoteActivity`), implementation in `core:data` (network + DB). Feature modules (activities/home) already depend on `core:domain` |
| D-04 | **Offline-first snapshot rule**: cache holds the last good server payload. No snapshot ever fetched → bundled catalog (existing UX). Snapshot exists (even if **empty**) → authoritative — deletions must stick |
| D-05 | **Cache in SQLDelight** (`FocusDatabase`, new `content_cache` table + `5.sqm` migration) — revision, etag, payload JSON, fetchedAt |
| D-06 | **Refresh** on app start (fire-and-forget) + manual next-launch retry; failure is silent, snapshot/bundled keeps working. No blocking UI |
| D-07 | **Filtering stays client-side** over the cached snapshot (instant, offline), deriving facets from returned items; server filter params remain available for future pagination/AB |
| D-08 | **Feature flag** `Feature.CONTENT_REMOTE` (default ON; OFF ⇒ fetch skipped & bundled catalog used) |
| D-09 | **Art refs are bundled keys** (`activity_walk`, `activity_leaves`, …) resolved through a registry; unknown ref → category icon + generic image. Remote artwork URLs are a later evolution | 
| D-10 | **Home row is not a second catalog**: featured tiles = top 4 by popularity from the same snapshot (bundled fallback). Ids become real catalog ids (`go-for-a-walk`, …) so tiles deep-link correctly |
| D-11 | **Admin workflow documented**: SQL to insert a new `content_payloads` revision + bump `content_revisions`; instant effect, no deploy |

## Phases

1. **P0** — domain model + network DTO + repository interface (core:domain)
2. **P1** — SQLDelight cache table + migration; repository impl (core:data) + DI + flag
3. **P2** — activities feature: `ActivityText` (Bundled/Remote) refactor, assembler (remote ∪ bundled), art registry, detail/session/completion/filters switch to repository
4. **P3** — Home featured row from the shared snapshot (drop the hardcoded list)
5. **P4** — App wiring: refresh on start, inject repository into navigation guard, tests
6. **P5** — Device verification: remote fetch log, offline fallback (airplane mode), removal honored (simulated via empty/test payload impossible without DB creds — covered by unit tests + live endpoint checks), compile/test/lint gates
7. **P6** — Admin doc (`backend` content administration) + status report

## Verification checklist

- [ ] `GET /v1/content/activities` parsed into repository (revision + 10 items)
- [ ] App cold start online: uses server snapshot; log shows revision/items
- [ ] Airplane mode cold start: bundled catalog identical UX; no crash
- [ ] Filters/sort/search operate on snapshot items (incl. server-only ids)
- [ ] Removing an id from payload (unit fixture) hides it after refresh; empty snapshot does not fall back to bundled
- [ ] Adding a new id (unit fixture) appears with server copy + category icon + fallback art
- [ ] Home featured tiles deep-link to the correct detail screen (catalog ids)
- [ ] Detail/session/completion work for server-only ids (copy chain device→en)
- [ ] Cache survives process death; revision persisted
- [ ] Upgrade install over existing DB does not crash (migration 5)
- [ ] Supported locales still localized for bundled ids (hi/es)
- [ ] Backend unchanged; admin SQL documented

## Admin quick reference (Supabase Studio → SQL)

```sql
-- 1) write the new payload as revision N+1 (kind='activities')
insert into content_payloads(kind, revision, locales, payload)
values ('activities', 2, '["en"]', $$[ ...activities array... ]$$::jsonb);
-- 2) point the live revision at it
update content_revisions set revision = 2 where kind = 'activities';
```

The next app launch fetches revision 2 (ETag changes) and re-renders. No app
release, no backend deploy.

---

## Implementation record (2026-11-02)

| Layer | Files |
|---|---|
| Domain | `core/domain/.../activity/ActivityContentModels.kt` — `RemoteActivity`, `RemoteActivityCopy/Step`, `ActivityContentSnapshot` (revision 0 = no snapshot), `ActivityContentRepository` |
| Network | `NudgeyDtos.kt` content DTOs + `NudgeyApi.contentActivities(category/energy/durationBand)` |
| Cache | `FocusDatabase` table `content_cache` (`Content.sq` + `5.sqm`, schema v6; verified upgrade over existing install without data loss) |
| Repository | `core/data/.../content/ActivityContentRepositoryImpl.kt` — cache→remote lifecycle, `Feature.CONTENT_REMOTE` gate, schema-drift guard, silent failure |
| Activities UI | `ActivityText` (Bundled/Remote + compose/suspend resolvers), `ActivityArtRegistry` (art ref → bundled drawable), `ActivityContentAssembler` (merge + bundled copy precedence), filters/detail/session/completion wired to snapshot; session/completion VMs inject the repository |
| Home | `HomeFeaturedActivities.kt` — featured = top-4 by popularity from the same snapshot; ids are real catalog ids (deep links fixed); bundled seeds remain the pre-fetch/offline fallback |
| App wiring | `NudgeyApp` refreshes content on start; navigation no longer blocks ids missing from the static catalog; debug-only cleartext config for local mock backends |

### Verification evidence

- **Add/remove E2E on device**: a local mock backend (via `adb reverse`) served revision 11 with
  `stretch` removed and `drink-water` added (popularity 120). App log `NudgeyContent: revision=11 items=10`;
  Home led with “Drink a glass of water — 2 min”; Activities list contained it and **no Stretch**.
- **Offline cache**: mock server stopped → relaunch renders the same server-modified catalog (no network).
- **Production restore**: default build → `cache revision=1 items=10` then live `revision=1 items=10`; added item gone.
- **Unit tests**: `ActivityContentAssemblerTest` (bundled fallback, removal sticks, empty snapshot ≠ fallback,
  bundled copy precedence, new-id server copy, en fallback, find semantics) green.
- **Gates**: `assembleDebug`, `compileReleaseKotlin`, all host test suites, UI color lint clean.
- Screenshots: `screenshots/mock_home.png` (added item visible), `mock_activities.png` (removed item absent),
  `offline_home.png` (cache), `prod_home.png` (restored).

### Notes / limits

- Server copy currently ships `en` only; bundled ids keep in-app hi/es strings (D-02). New ids display server copy
  until translations are added to a later payload revision.
- Art is referenced by bundled key (`art.ref`); remote images stay a future contract extension (D-09).
- Admin path is SQL/dashboard (payload revision + `content_revisions` bump); a token-guarded admin endpoint is out of scope.
- `content.serverDriven` config flag exists server-side; client gating uses `Feature.CONTENT_REMOTE`.
