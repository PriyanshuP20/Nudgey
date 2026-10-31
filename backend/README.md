# nudgey-backend

Ktor REST API for Nudgey. **Colocated** in the Nudgey repository as `backend/`
(task_8 R-10 override, 2026-10-31) — a separate repo was the original ruling;
the existing Render service is bound to this repo, so the backend ships from
here with a root-level `Dockerfile` (Render `rootDir=""`,
`dockerfilePath="./Dockerfile"`).

This tree is a **standalone Gradle project** — it is not included by the
Android app's root Gradle build (no `include()` in the root
`settings.gradle.kts`), fulfilling R-10's intent: backend build/deploy/tests
stay out of the app's Gradle surface.

## Version pins (match the app's `gradle/libs.versions.toml`)

| Component | Version |
|---|---|
| Kotlin | 2.4.21 |
| Ktor (server) | 3.6.0 (family-aligned with the app's Ktor client) |
| Gradle | 9.6.0 (wrapper) |
| JDK | 21 (Docker: `eclipse-temurin:21`) |

## Local run

```bash
cd backend
./gradlew installDist
PORT=8080 ./build/install/nudgey-backend/bin/nudgey-backend
# → GET http://localhost:8080/v1/healthz
```

## Deployment

- Render service **Nudgey** (free, Oregon): <https://nudgey.onrender.com>
- Auto-deploys from `main` through the repository-root `Dockerfile`.
- Current readiness: `/v1/healthz` → 200; `/v1/readyz` → 503 until task 9
  wires the Supabase pool + Flyway validate.

## Endpoints (placeholder scope)

| Route | Status code | Meaning |
|---|---|---|
| `GET /v1` | 200 | service info |
| `GET /v1/healthz` | 200 | process liveness (no auth) |
| `GET /v1/readyz` | 503 until task 9 | DB readiness — `not_configured` until task 9 wires the Supabase pool + Flyway validate (architecture.md §12) |

## Runbooks & specs

- Backend architecture: `docs/tasks/task_8/architecture.md` (§5 module tree,
  §12 hosting/deployment, §23 V1 baseline DDL comes with task 9)
- API contract: `docs/tasks/task_8/api_inventory.md` (v4)
- Env inventory: `docs/tasks/task_8/requirements_gap.md` R-13
