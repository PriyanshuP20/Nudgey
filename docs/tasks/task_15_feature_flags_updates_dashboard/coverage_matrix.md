# Task 15 — E2E Coverage Matrix

Date: 21 November 2026 · Branch: `release/1.0.0-v2` at `788a4bb` · App `1.0.0` (`versionCode 3`)

## 15-step E2E

Run against **local Postgres 14 + local Ktor + local Next.js dashboard + Firebase test users** on 21 Nov 2026. Production was used only for deployment smoke checks and the intentional admin bootstrap; no production config was published.

| # | Step | Result | Evidence |
|---|---|---|---|
| 1 | Flyway applies V1–V6 on an empty DB | ✅ | `flyway_schema_history` version `6`; local backend log `Successfully applied 6 migrations` |
| 2 | Health/readiness | ✅ | `/v1/readyz` → `{"status":"ready","checks":{"database":"ok","auth":"ok"}}` |
| 3 | Admin authorization | ✅ | admin token → `/v1/admin/me` 200 `roles:["admin"]`; non-admin → `403 E-ADMIN-REQUIRED`; dev-mode refusal covered by backend tests |
| 4 | Dashboard sign-in + overview | ✅ | `/admin` login → overview r2, 16/16 flags, 25 registry keys, 1 admin |
| 5 | Publish a flag through the dashboard | ✅ | toggled `feature.themes=false`, preview 1 change, publish **r3** |
| 6 | Public config + ETag/304 | ✅ | config r3, `ETag: "config-3"`, `If-None-Match` → **304** |
| 7 | Typed parameter | ✅ | set `config.focus.defaultMinutes=30` in the dashboard, publish **r4**; API values contain 30 |
| 8 | Drafts + conflict | ✅ | draft save/list/discard at r9; stale draft and stale publish both **409 E-CONFLICT** |
| 9 | Kill switch round-trip | ✅ | publish r8 `killSwitches:["feature.themes"]`, verify payload, publish r9 with `[]`; engine kill-switch tests green |
| 10 | Rollback creates a new revision | ✅ | rollback r6 → target r4 produced **r7**, ≥ protection removed, history preserved |
| 11 | Force update enforcement | ✅ | publish r5 `minSupportedVersionCode=99`; protected request with `X-App-Version-Code: 2` → **426 E-UNSUPPORTED-VERSION**; config route exempt |
| 12 | Soft update prompt | ✅ | themed sheet verified on LM_F100 in the Phase 4 run; prompt cap/reminder/dismissal covered by `UpdateDecisionTest` + gate logic |
| 13 | Maintenance mode | ✅ | publish r6 enabled; protected request → **503 E-MAINTENANCE**; config exempt; themed blocking screen verified on device in Phase 4 |
| 14 | Maintenance recovery | ✅ | rollback/disable → protected route returns normal (401 unauth, no 503); client retry restores |
| 15 | Audit, CORS, rate limits, Play fallback | ✅/⚠️ | audit rows for publish/rollback/role/draft; CORS preflight returns `Access-Control-Allow-Origin`; 429 after the 30/min admin-write limit; Play fallback opens the Store (real Play flow not exercisable on a sideloaded build) |

## Requirement coverage

| Layer | Status | Evidence / gaps |
|---|---|---|
| Engine (typed params, precedence, kill switches, rollout, cache) | ✅ | `:core:featureflags:testAndroidHostTest` |
| Backend API, roles, publish/rollback, audit, validation, CORS, limits | ✅ | `backend/./gradlew test` — 21 integration tests |
| Dashboard auth, overview, editors, preview/publish, history/rollback | ✅ | `npm run lint`, `npm run build`, Browser E2E on the local stack |
| Android delivery (config cache, headers, FCM ping) | ✅/⚠️ | launch/foreground fetch verified; FCM data-only delivery not sender-testable here — polling is the correctness path |
| Force/soft update | ✅/⚠️ | device force card + soft sheet verified; real Play immediate/flexible flow needs a Play-distributed build |
| Maintenance | ✅ | server 503 + exemptions + device blocking/retry |
| Typed parameter consumption | ✅ | focus defaults, home goal, missions count, sync batch; seeded only when unset |
| Production deploy | ✅ | Backend `788a4bb` live on Render, schema v6, `/v1/readyz` ready; dashboard live at `/admin` |
| Release build | ✅ | `1.0.0` code 3 signed APK/AAB; release APK smoke-tested on SM-X115; AAB uploaded to Play Console |
| Runbook | ✅ | [runbook.md](runbook.md) |

## Known gaps / follow-ups

1. **Real Play in-app update flow** — only the fallback is exercisable while the APK is sideloaded. Validate immediate/flexible on an Internal Testing install.
2. **FCM data-only ping** — Firebase MCP cannot send data-only messages. Polling and launch/foreground refresh are verified; add a device test with a backend publish once a real token is available.
3. **Production config changes** — deliberately untouched. The dashboard is live and the owner account has the admin role, but no flags/policies were published in production during this task.
4. **Production migration permissions** — `nudgey_api` now has `CREATE` on `public` and membership in the table-owning role; future migrations should keep using Flyway and be validated on a staging branch first.
5. **Play Console update policy** — `versionCode 3` (`versionName 1.0.0`) signed and uploaded on 21 Nov 2026; verify the rollout and Play App Signing certificate before promoting beyond the current track.

## Commands

```bash
# local E2E
APP_ENV=dev PORT=8080 DATABASE_URL=postgresql://localhost:55435/nudgey \
  DATABASE_USER=postgres DATABASE_PASSWORD=postgres DB_MIGRATE_ON_START=true \
  FIREBASE_PROJECT_ID=nudgey-littlebridge \
  FIREBASE_WEB_API_KEY=... DASHBOARD_ORIGINS=http://localhost:3000 \
  ./backend/gradlew -p backend run

cd website && NEXT_PUBLIC_API_BASE_URL=http://localhost:8080 npm run dev

# production smoke
curl -s https://nudgey.onrender.com/v1/readyz
curl -s -o /dev/null -w '%{http_code}\n' https://nudgey-littlebridge.web.app/admin/
```
