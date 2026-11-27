# Agent Instructions

## Pull request reviews

When the user asks to review a pull request or branch, follow
[`docs/reviews/PR_REVIEW_STANDARD.md`](docs/reviews/PR_REVIEW_STANDARD.md). It is the
authoritative review standard for this repository.

- Reviews are read-only: do not modify implementation files, stage, commit or push during a
  review unless the user explicitly asks.
- Inspect the actual diff and surrounding call sites, and verify every finding against the
  codebase.

## Review workflow

- Use `/review` or `/team/review`; both run the read-only `pr-reviewer` agent.
- Use `/team/audit` for a broader read-only audit, `/team/health-check` for repository
  health, and `/team/plan` for a read-only implementation plan.
- The global `engineering-orchestrator` and its specialist subagents are available for
  implementation work.
- Use the repository's existing status documents as sources of truth:
  `docs/STATUS.md`, `PRODUCTION_READINESS_AUDIT.md`, `TEST_COVERAGE_REPORT.md`,
  `RELEASE_READINESS_REPORT.md`, and `docs/features/`.
