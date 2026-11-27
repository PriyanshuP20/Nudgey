#!/usr/bin/env bash
# Build one Android distribution variant with the CI-only signing/version properties.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT"

usage() {
  cat >&2 <<'EOF'
Usage: gradle_ci_build.sh --task <bundleRelease|assembleRelease|assembleDebug> \
  --build-type <release|debug> --signing <signed|unsigned> \
  --version-name <MAJOR.MINOR.PATCH> --version-code <positive integer> [--print]
EOF
  exit 2
}

TASK=""
BUILD_TYPE=""
SIGNING=""
VERSION_NAME=""
VERSION_CODE=""
PRINT_ONLY="false"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --task) TASK="${2:-}"; shift 2 ;;
    --build-type) BUILD_TYPE="${2:-}"; shift 2 ;;
    --signing) SIGNING="${2:-}"; shift 2 ;;
    --version-name) VERSION_NAME="${2:-}"; shift 2 ;;
    --version-code) VERSION_CODE="${2:-}"; shift 2 ;;
    --print) PRINT_ONLY="true"; shift ;;
    -h|--help) usage ;;
    *) echo "Unknown argument: $1" >&2; usage ;;
  esac
done

[[ "$TASK" =~ ^(bundleRelease|assembleRelease|assembleDebug)$ ]] || usage
[[ "$BUILD_TYPE" =~ ^(release|debug)$ ]] || usage
[[ "$SIGNING" =~ ^(signed|unsigned)$ ]] || usage
[[ "$VERSION_NAME" =~ ^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$ ]] || {
  echo "Invalid version name: $VERSION_NAME" >&2
  exit 2
}
[[ "$VERSION_CODE" =~ ^[1-9][0-9]*$ ]] || {
  echo "Invalid version code: $VERSION_CODE" >&2
  exit 2
}
if [[ "$TASK" == "bundleRelease" && "$SIGNING" != "signed" ]]; then
  echo "bundleRelease is only allowed for signed builds" >&2
  exit 2
fi

COMMAND=(
  ./gradlew
  ":app:${TASK}"
  "-Pnudgey.ci.signing=${SIGNING}"
  "-Pnudgey.ci.buildType=${BUILD_TYPE}"
  "-Pnudgey.versionName=${VERSION_NAME}"
  "-Pnudgey.versionCode=${VERSION_CODE}"
  --stacktrace
)

if [[ "$PRINT_ONLY" == "true" ]]; then
  printf '%q ' "${COMMAND[@]}"
  printf '\n'
  exit 0
fi

exec "${COMMAND[@]}"
