# Nudgey Documentation Pack

Version 2.0 | 27 October 2026

This pack replaces the former Unscroll documentation package. It is written for the current Nudgey
project and uses only the Nudgey brand, package, and architecture.

## Read in this order

1. [01_PRODUCT/PRODUCT_BRIEF.md](01_PRODUCT/PRODUCT_BRIEF.md) — problem, audience, value, principles
2. [01_PRODUCT/PRD.md](01_PRODUCT/PRD.md) — requirements and implementation status
3. [01_PRODUCT/ROADMAP.md](01_PRODUCT/ROADMAP.md) — delivery phases and next work
4. [02_DESIGN/BRAND_SYSTEM.md](02_DESIGN/BRAND_SYSTEM.md) — colors, type, shape, motion, icon rules
5. [02_DESIGN/UX_UI_SPEC.md](02_DESIGN/UX_UI_SPEC.md) — current and target screen contracts
6. [03_ENGINEERING/ARCHITECTURE.md](03_ENGINEERING/ARCHITECTURE.md) — actual KMP module design
7. [03_ENGINEERING/TECHNICAL_DESIGN.md](03_ENGINEERING/TECHNICAL_DESIGN.md) — target domain and data design
8. [03_ENGINEERING/TEST_PLAN.md](03_ENGINEERING/TEST_PLAN.md) — current coverage and target matrix
9. [03_ENGINEERING/RELEASE_CHECKLIST.md](03_ENGINEERING/RELEASE_CHECKLIST.md) — readiness and store gates
10. [04_REFERENCE/DECISIONS.md](04_REFERENCE/DECISIONS.md) — architecture and product decisions

## Status vocabulary

- **Implemented** — shipped in the current repository and covered by the build.
- **Partial** — scaffolding exists; the user-facing outcome is incomplete.
- **Planned** — specified here but not built.

## Scope boundary

This documentation is implementation-ready where marked Implemented or Partial. Planned items are
product intent, not claims about the current binary. Release-specific values such as signing keys,
privacy-policy URL, support email, publisher identity, and Play Console ownership must be supplied by
the app owner.

## Two sources of truth

- Product behavior and design intent: this pack.
- Build, module, and API behavior: the codebase plus the [repository README](../../README.md) and the
  `.kiro/steering` documents.

When those disagree, treat the code as the current behavior and update the plan rather than describing
unbuilt features as shipped.
