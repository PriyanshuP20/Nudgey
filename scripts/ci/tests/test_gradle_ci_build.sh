#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
BUILD="$ROOT/scripts/ci/gradle_ci_build.sh"

output="$("$BUILD" --task bundleRelease --build-type release --signing signed \
  --version-name 1.1.0 --version-code 1001000 --print)"
[[ "$output" == *":app:bundleRelease"* ]]
[[ "$output" == *"-Pnudgey.ci.signing=signed"* ]]
[[ "$output" == *"-Pnudgey.ci.buildType=release"* ]]
[[ "$output" == *"-Pnudgey.versionName=1.1.0"* ]]
[[ "$output" == *"-Pnudgey.versionCode=1001000"* ]]

output="$("$BUILD" --task assembleRelease --build-type release --signing unsigned \
  --version-name 1.0.0 --version-code 1000000 --print)"
[[ "$output" == *":app:assembleRelease"* ]]
[[ "$output" == *"-Pnudgey.ci.signing=unsigned"* ]]

if "$BUILD" --task assembleDebug --build-type debug --signing invalid \
  --version-name 1.0.0 --version-code 1000000 --print >/dev/null 2>&1; then
  echo "invalid signing mode was accepted" >&2
  exit 1
fi

if "$BUILD" --task assembleDebug --build-type debug --signing unsigned \
  --version-name 1.0.0.0 --version-code 1000000 --print >/dev/null 2>&1; then
  echo "invalid version name was accepted" >&2
  exit 1
fi

echo "gradle_ci_build tests: PASS"
