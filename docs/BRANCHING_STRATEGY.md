# Branching, Versioning & Release Flow

**Updated:** 21 November 2026
**Applies to:** `PriyanshuP20/Nudgey`

This is the single source of truth for how branches are created, merged, versioned, and
released. Follow it for every change and every Play Store upload.

## 1. Branch model

```text
feature/<name> ──PR──► development ──PR──► release/X.Y.Z ──after release──► main
                          ▲                      │
                          └──── back-merge ──────┘
```

| Branch | Role | Created from | Merges into | Direct commits? |
|---|---|---|---|---|
| `main` | Production mirror — latest signed release; live once the rollout completes | — | — | **No.** Release branch only |
| `release/X.Y.Z` | One branch per store release; owns `versionCode` / `versionName` | **The previous release branch** (never `main` or `development`) | `main` after release; back to `development` | Version bump only |
| `development` | Integration branch for everything not yet shipped | `release/1.0.0` (initial) | `release/X.Y.Z` via PR | Yes, through merged PRs |
| `feature/<name>` | Short-lived work | `development` | `development` via PR | Yes |
| `hotfix/<name>` | Urgent fix for the current live release | current `release/X.Y.Z` | `release/X.Y.Z` + `development` | Yes |

### Non-negotiable rules

1. **Never merge `development` into `main`.** `main` only receives a release branch, after that
   release has been uploaded to Play and the release owner signs off.
2. **Never cut a release branch from `main` or `development`.** A new release branch is always
   created from the **previous release branch**. This keeps the release PR diff limited to exactly
   the changes that are not yet on the Play Store.
3. **Never open feature PRs against a release branch or `main`.** Features go to `development` first.
4. **If a commit lands on `main` outside this flow** (e.g. a legal/site fix), merge `main` into
   `development` the same day so it is not lost from the next release.
5. **`versionCode` always increases**, for every Play upload, including hotfixes on the same
   release branch. Play rejects re-used codes.
6. **Tag after the release is live**, not before: `vX.Y.Z` on the release branch commit.

## 2. Current state (21 Nov 2026)

| Branch | Commit | Meaning |
|---|---|---|
| `release/1.0.0-v2` | `788a4bb` | **Live on Play**, `versionCode=3`, tag `v1.0.0` |
| `release/1.0.0` | `788a4bb` | Aligned with the current release branch on 21 Nov 2026 |
| `main` | `788a4bb` | Production mirror for the live 1.0.0 build |
| `development` | `788a4bb` | Integration branch; carries the same version metadata after the back-merge |
| `feature/app-improvements-ui-smoothing` | `788a4bb` | Active branch for app improvements and UI smoothing |
| `feature/immersive-forest` | `d0cf63b` | Merged into `development`; safe to delete |
| `feature/ocean-theme-enhancement` | `b336bcb` | Merged via PR #1; safe to delete |
| `origin/fixes/2026-11-04` | `ea45a52` | Fully merged; safe to delete |

All release-line branches currently point at `788a4bb`. **`v1.0.0` is tagged on that commit** and pushed.

A second cut of an already-used version name gets a suffix, e.g. `release/1.0.0-v2`. The suffix is a branch label only; `versionCode` still increases monotonically (1 → 2 → 3).

## 3. Daily development flow

```bash
git switch development
git pull --ff-only
git switch -c feature/<short-name>

# work, commit, push
git push -u origin feature/<short-name>
```

Open a PR with **base: `development`**, **compare: `feature/<short-name>`**. Merge only when CI is
green. Delete the feature branch after merge.

Before a release, every intended feature branch must already be merged into `development`.

## 4. Release flow

### Step 1 — Freeze scope

```bash
git fetch --all --prune
git switch development
git pull --ff-only

# Exactly what is not on Play yet:
git log --oneline release/<current-live>..development
git diff --stat release/<current-live>..development
```

Review every commit in that list. If something is missing, merge it into `development` first.
If something should not ship, revert it before cutting the release branch.

### Step 2 — Cut the new release branch from the previous release

```bash
git switch release/1.2.0     # previous release, NOT main
git pull --ff-only
git switch -c release/1.3.0      # new version
```

### Step 3 — Bump the version on the release branch only

Edit `gradle.properties`:

```properties
nudgey.versionCode=1002001
nudgey.versionName=1.3.0
```

```bash
git commit -am "chore(release): set version 1.3.0 (code 1002001)"
git push -u origin release/1.3.0
```

`versionCode` is a manual **+1 counter**, not derived from the version name. The latest accepted
Play code is the floor: bump it by exactly one for every new upload. Never reuse, lower or skip a
code. The distribution workflow enforces this for new publish-eligible tags by comparing against
`origin/main:gradle.properties`; a rerun or rebuild of a tag already merged into `main` reuses its
committed code. For a hotfix on the same release line, cut a new patch `versionName` (e.g. `1.3.1`)
and bump the code again (e.g. `1002002`).

### Step 4 — Raise the release PR

**Base:** `release/1.3.0` ← **Compare:** `development`
**Title:** `release: 1.3.0`

Copy this checklist into the PR body:

```markdown
## Release checklist

- [ ] Release branch was cut from the previous release branch (`release/<prev>`), not `main`/`development`
- [ ] `versionCode` incremented and `versionName` matches the branch
- [ ] `git log --oneline release/<prev>..development` reviewed — every commit is intended for this release
- [ ] `git diff --stat release/<prev>..development` reviewed
- [ ] CI green on `development` and on this PR
- [ ] AAB built from `release/X.Y.Z`; version confirmed
- [ ] Play Console listing, Data Safety, FGS and legal URLs up to date
- [ ] After rollout: tag `vX.Y.Z`
- [ ] After upload sign-off: merge release branch into `main`
- [ ] After rollout: back-merge release branch into `development`
```

### Step 5 — Verify "what is not on Play" before merging

After the release branch exists and before/after the PR merges:

```bash
# Everything that will ship in this release:
git log --oneline release/<prev>..release/<next>
git diff --stat release/<prev>..release/<next>

# Should be empty apart from the version-bump commit:
git log --oneline release/<next>..development
```

The release diff must contain **only** the changes that were deliberately merged into
`development`. Anything unexpected means a merge was missed or a stray commit slipped in.

### Step 6 — Build, upload, roll out

1. Build the signed AAB from `release/X.Y.Z`.
2. Confirm `versionCode` / `versionName` in the artifact.
3. Upload to the Play track (Internal → Closed/Open testing → Production).
4. Complete the release notes and rollout.

### Step 7 — After upload sign-off / live

```bash
# 1. Tag the shipped commit once the rollout is live
git switch release/1.3.0
git tag -a v1.3.0 -m "Nudgey 1.3.0"
git push origin v1.3.0

# 2. Make main the production mirror
git switch main
git pull --ff-only
git merge --no-ff release/1.3.0 -m "release: 1.3.0"
git push origin main

# 3. Back-merge so development carries the version metadata and any release fixes
git switch development
git merge release/1.3.0
git push origin development
```

If the back-merge conflicts on `gradle.properties`, keep the release branch values.

## 5. Hotfix flow

```bash
git switch release/1.0.0
git pull --ff-only
git switch -c hotfix/<name>
# fix + tests
git push -u origin hotfix/<name>
```

PR **base:** current `release/X.Y.Z` ← **compare:** `hotfix/<name>`.
After the fixed build is live:

1. Bump `versionCode` on the release branch.
2. Tag `vX.Y.(Z+1)` (or the agreed hotfix tag).
3. Merge `release/X.Y.Z` into `main`.
4. Merge `release/X.Y.Z` into `development`.

## 6. What "not on Play Store" means

Always compare against the **live release branch**, never against `main`:

```bash
git log --oneline release/<live>..development      # before the release PR
git log --oneline release/<live>..release/<next>   # after the release PR
```

`main` may lag the live release (it is updated only after a release) or contain post-release
legal/site fixes, so it is not a reliable baseline for release scope.

## 7. Play Store baseline

| Play artefact | Source of truth |
|---|---|
| Latest uploaded AAB | `release/X.Y.Z` at the tagged commit |
| What users are running | `main` (after the post-release merge) |
| What is queued for the next release | `development` |
| Change set for the next release | `release/<live>..development` |

## 8. Repository settings (GitHub)

Recommended branch protection:

- Protect `main`, `development`, and `release/*`.
- Require pull requests, one approval, and green CI before merge.
- Disallow direct pushes to protected branches.
- Prefer squash merges for feature PRs; keep merge commits for release PRs so the release
  boundary stays visible in history.

## 9. Quick reference

```bash
# Start work
git switch development && git pull --ff-only
git switch -c feature/my-change

# Integrate work
# PR: feature/my-change → development

# Prepare a release
git switch release/<prev> && git pull --ff-only
git switch -c release/<next>
# bump versionCode/versionName in gradle.properties
git commit -am "chore(release): set version <next> (code <n>)"

# Release PR: development → release/<next>
git log --oneline release/<prev>..development   # review before opening the PR

# After release
git tag -a v<next> -m "Nudgey <next>"
git switch main && git merge --no-ff release/<next>
git switch development && git merge release/<next>
```
