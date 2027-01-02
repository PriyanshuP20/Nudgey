# Contributing to Nudgey

Thanks for helping keep Nudgey calm, focused, and maintainable.

## Definition of Done

A change is not done until it satisfies all of these:

- **No dead strings.** Every added or kept string/plural/string resource has a live caller in the
  app. When a UI flow is removed, delete its strings from `core/localization` in the same change.
  Keep `values`, `values-es`, and `values-hi` at full key parity.
- **No duplicate assets.** Reuse shared artwork from `core/designsystem` (`ThemeAssetSlot`,
  `ThemeAssets`, `SharedForestArt`) instead of copying byte-identical images into feature modules.
  New image assets must be compressed, named for their semantic slot, and checked for duplicates
  before merging.
- **No new 2000-line files.** Do not add a Kotlin source file longer than 2,000 lines. Split new
  screens into focused composables/files. Existing files over the limit are grandfathered: when
  touching one, shrink it — never grow it further.

Alongside those three rules, every change should:

- Build, lint, and pass the relevant unit/host tests and the CI script contract tests
  (`python3 -m unittest discover -s scripts/ci/tests -q`).
- Ship with tests for new behavior and regression coverage for bug fixes.
- Use `stringResource` / localized resources, theme tokens, and the existing design-system
  components — no hardcoded UI text or colors.
- Include no placeholders, fake data, or stub implementations in production paths.
- Update the docs/README/AGENTS references affected by the change.
- Be scoped to the task: no drive-by rewrites, no deleting other people's uncommitted work.

## Branches and docs

- Keep the branch list small: `main`, `development`, `release/<version>`, and the active
  `hotfix/<version>`. Delete feature/fix/spike branches after merge or abandonment; preserve parked
  work with a tag if it must survive.
- Keep screenshots, design dumps, and historical trackers out of git. Store them in the external
  archive (`~/Nudgey-archive/`) instead of bloating the repository.
