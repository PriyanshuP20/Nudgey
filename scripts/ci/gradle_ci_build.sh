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
    --task|--build-type|--signing|--version-name|--version-code)
      [[ $# -ge 2 ]] || usage
      case "$1" in
        --task) TASK="$2" ;;
        --build-type) BUILD_TYPE="$2" ;;
        --signing) SIGNING="$2" ;;
        --version-name) VERSION_NAME="$2" ;;
        --version-code) VERSION_CODE="$2" ;;
      esac
      shift 2
      ;;
    --print) PRINT_ONLY="true"; shift ;;
    -h|--help) usage ;;
    *) echo "Unknown argument: $1" >&2; usage ;;
  esac
done

[[ "$TASK" =~ ^(bundleRelease|assembleRelease|assembleDebug)$ ]] || usage
[[ "$BUILD_TYPE" =~ ^(release|debug)$ ]] || usage
[[ "$SIGNING" =~ ^(signed|unsigned)$ ]] || usage
if [[ ! "$VERSION_NAME" =~ ^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$ ]]; then
  echo "Invalid version name: $VERSION_NAME" >&2
  exit 2
fi
MAJOR="${BASH_REMATCH[1]}"
MINOR="${BASH_REMATCH[2]}"
PATCH="${BASH_REMATCH[3]}"
if [[ "$MINOR" -gt 999 || "$PATCH" -gt 999 ]]; then
  echo "Version minor and patch must be between 0 and 999: $VERSION_NAME" >&2
  exit 2
fi
if [[ ${#MAJOR} -gt 4 || "$MAJOR" -gt 2100 ]]; then
  echo "Version major must be between 0 and 2100: $VERSION_NAME" >&2
  exit 2
fi
[[ "$VERSION_CODE" =~ ^[1-9][0-9]*$ ]] || {
  echo "Invalid version code: $VERSION_CODE" >&2
  exit 2
}
if [[ "$VERSION_CODE" -gt 2100000000 ]]; then
  echo "Version code exceeds the Android maximum: $VERSION_CODE" >&2
  exit 2
fi
EXPECTED_CODE=$((10#$MAJOR * 1000000 + 10#$MINOR * 1000 + 10#$PATCH))
if [[ "$VERSION_CODE" -ne "$EXPECTED_CODE" ]]; then
  echo "Version code $VERSION_CODE does not match $VERSION_NAME (expected $EXPECTED_CODE)" >&2
  exit 2
fi
if [[ "$TASK" == "bundleRelease" && "$SIGNING" != "signed" ]]; then
  echo "bundleRelease is only allowed for signed builds" >&2
  exit 2
fi
if [[ "$TASK" == "assembleDebug" && "$BUILD_TYPE" != "debug" ]]; then
  echo "assembleDebug requires --build-type debug" >&2
  exit 2
fi
if [[ "$TASK" != "assembleDebug" && "$BUILD_TYPE" != "release" ]]; then
  echo "$TASK requires --build-type release" >&2
  exit 2
fi

COMMAND=(
  ./gradlew
  ":app:${TASK}"
  "-Pnudgey.ci.signing=${SIGNING}"
  "-Pnudgey.ci.buildType=${BUILD_TYPE}"
  "-Pnudgey.versionName=${VERSION_NAME}"
  "-Pnudgey.versionCode=${VERSION_CODE}"
  --no-build-cache
  --stacktrace
)

if [[ "$PRINT_ONLY" == "true" ]]; then
  printf '%q ' "${COMMAND[@]}"
  printf '\n'
  exit 0
fi

exec "${COMMAND[@]}"
