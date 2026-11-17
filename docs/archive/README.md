# Documentation Archive

This directory keeps **historical records** for traceability. Nothing here is a current source of
truth. Archived documents may contain stale paths, old API shapes, old device names, or claims that
were true only at the time of writing.

**Current status:** [`../STATUS.md`](../STATUS.md)  
**Current documentation index:** [`../README.md`](../README.md)

## What is archived

| Path | Original purpose | Why archived |
|---|---|---|
| `product/Status_Report.md` | Task-by-task status report from the foundation phase | Superseded by `STATUS.md`; backend/theming statuses are outdated |
| `product/PRODUCTION_AUDIT.md` | Historical production-readiness audit | Explicitly a 2026-10 snapshot; many findings are fixed |
| `audits/bundled_content_inventory_2026-11-02.md` | Inventory of bundled and hardcoded content | Completed inventory |
| `audits/feature_workflow_review_2026-11-04.md` | Feature/workflow audit that seeded the open backlog | Completed review; live backlog is [`../tasks/BACKLOG.md`](../tasks/BACKLOG.md) |
| `tasks/task_1` … `task_8`, `task_10` … `task_13` | Completed implementation/planning records | Their work is delivered or superseded |
| `tasks/fixes/fixes_1.md` | Follow-up fix tracker from the foundation phase | Completed or re-triaged in current backlog/status |
| `api/FIREBASE_MCP_NOTIFICATIONS.md` | Historical Firebase MCP push verification | Verification was device- and environment-specific; production test route is now dev-only |

## Rules

- Do not edit archived documents to “fix” history. Add a new current document instead.
- If an archived document contains a contract that is still needed, copy it into the current docs
  (for example, the full backend contract remains under `tasks/task_8/api_inventory.md` and is
  linked from the current API status page).
- Prefer `docs/STATUS.md` for current behavior, `docs/api/CURRENT_API_STATUS.md` for live API state,
  and [`../tasks/BACKLOG.md`](../tasks/BACKLOG.md) for open work.
