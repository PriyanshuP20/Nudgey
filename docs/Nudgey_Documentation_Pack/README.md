# Nudgey Documentation Pack

Version 4.0 | 21 November 2026

This pack is the product, design, engineering, and release documentation for Nudgey. It replaces the
former Unscroll documentation package.

## Read in this order

1. [../STATUS.md](../STATUS.md) — **current** implementation, backend, test, and release status
2. [01_PRODUCT/PRODUCT_BRIEF.md](01_PRODUCT/PRODUCT_BRIEF.md) — problem, audience, value, principles
3. [01_PRODUCT/PRD.md](01_PRODUCT/PRD.md) — requirements and implementation status
4. [01_PRODUCT/ROADMAP.md](01_PRODUCT/ROADMAP.md) — current baseline and next work
5. [02_DESIGN/BRAND_SYSTEM.md](02_DESIGN/BRAND_SYSTEM.md) — colors, type, shape, motion, icon rules
6. [02_DESIGN/UX_UI_SPEC.md](02_DESIGN/UX_UI_SPEC.md) — current screen contracts and target surfaces
7. [03_ENGINEERING/ARCHITECTURE.md](03_ENGINEERING/ARCHITECTURE.md) — actual KMP module design
8. [03_ENGINEERING/TECHNICAL_DESIGN.md](03_ENGINEERING/TECHNICAL_DESIGN.md) — domain and data design
9. [03_ENGINEERING/TEST_PLAN.md](03_ENGINEERING/TEST_PLAN.md) — current coverage and target matrix
10. [03_ENGINEERING/RELEASE_CHECKLIST.md](03_ENGINEERING/RELEASE_CHECKLIST.md) — readiness and store gates
11. [04_REFERENCE/DECISIONS.md](04_REFERENCE/DECISIONS.md) — architecture and product decisions

Supporting current docs:

- [../AUTH.md](../AUTH.md), [../TELEMETRY.md](../TELEMETRY.md), [../THEMING.md](../THEMING.md)
- [../api/CURRENT_API_STATUS.md](../api/CURRENT_API_STATUS.md)
- [../tasks/BACKLOG.md](../tasks/BACKLOG.md)
- **Planned feature:** [../features/app-limits/README.md](../features/app-limits/README.md) —
  Mindful App Gate product, design, technical and privacy docs (not yet shipped)

## Status vocabulary

- **Implemented** — present in the current repository and buildable.
- **Partial** — scaffolding exists; the user-facing outcome or release step is incomplete.
- **Planned** — specified but not built.
- **Archived** — historical record only.

`../STATUS.md` is the authoritative current summary. Product and release documents must not describe
Planned work as shipped; update statuses when behavior changes.

## Sources of truth

- Product behavior and design intent: this pack.
- Actual build, module, API, and test behavior: the codebase, [../STATUS.md](../STATUS.md), and
  [../api/CURRENT_API_STATUS.md](../api/CURRENT_API_STATUS.md).

When those disagree, treat the code and live checks as current behavior and update the plan rather
than describing unbuilt features as shipped.
