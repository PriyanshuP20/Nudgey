# Specs — Spec-Driven Changes

Every non-trivial change (new feature, cross-cutting refactor, new integration) starts as a **spec**
before code. Specs keep work aligned with the steering rules in `.kiro/steering/`.

## Workflow

1. **Create the folder** `.kiro/specs/<feature-slug>/` (copy `_template/`).
2. **Requirements** — `requirements.md`: problem, user stories, acceptance criteria, scope, non-goals.
3. **Design** — `design.md`: module placement, contracts, data, UI, DI, navigation, telemetry, tests.
4. **Tasks** — `tasks.md`: ordered, checkable implementation plan.
5. **Implement** task by task, ticking boxes and updating the spec when reality diverges.
6. **Review** against the *Definition of done* in `../steering/product.md`.

> A spec is a living document. If you change the design during implementation, update `design.md`
> in the same PR.

## Quality bar

- Acceptance criteria are testable (EARS style: *WHEN … THE SYSTEM SHALL …*).
- The design names the exact modules/files touched and the Koin module that gets the binding.
- Every user-visible state has an `ApiState` mapping (`Idle/Loading/Success/Error`).
- Telemetry events are listed with **non-PII** params.
- Tests are listed (which layer, which cases).
- Non-goals are explicit.

## Template

```
.kiro/specs/_template/
├── requirements.md
├── design.md
└── tasks.md
```

## Example

[`notes-feature/`](notes-feature/) is a complete, filled spec for an offline notes feature that uses
the design system, `ApiState`, SQLDelight, Koin, navigation, gated deep links, and telemetry correctly.
