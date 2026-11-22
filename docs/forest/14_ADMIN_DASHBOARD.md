# 14 — Admin Dashboard

## Existing platform

`AdminConfigRoutes` + `AdminConfigService` already support draft, preview, publish, history, audit,
revisions, rollback and role checks; the website admin uses them.

## Forest controls still required

- Enable/disable master and world flags.
- Publish growth stage thresholds and minimum eligible session seconds.
- Species enablement/unlock thresholds.
- Ecosystem milestone unlocks.
- Graphics/quality defaults and asset manifest version.
- Historical migration rollout controls.
- Configuration preview and impact warnings (existing trees unaffected).
- Audit/rollback with role authorization and confirmation.

No forest-specific admin keys, validation or UI are present yet. Do not edit personal progression
from admin; only versioned rules/feature controls.
