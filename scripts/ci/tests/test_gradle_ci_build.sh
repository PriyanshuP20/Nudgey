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
[[ "$output" == *"--no-build-cache"* ]]

output="$("$BUILD" --task assembleRelease --build-type release --signing unsigned \
  --version-name 1.0.0 --version-code 1000000 --print)"
[[ "$output" == *":app:assembleRelease"* ]]
[[ "$output" == *"-Pnudgey.ci.signing=unsigned"* ]]

output="$("$BUILD" --task assembleDebug --build-type debug --signing unsigned \
  --version-name 1.1.0 --version-code 1001000 --print)"
[[ "$output" == *":app:assembleDebug"* ]]
[[ "$output" == *"-Pnudgey.ci.buildType=debug"* ]]

output="$("$BUILD" --task assembleRelease --build-type release --signing unsigned \
  --version-name 1.1.0 --version-code 1001001 --print)"
[[ "$output" == *"-Pnudgey.versionCode=1001001"* ]] || {
  echo "in-range non-encoded version code was rejected" >&2
  exit 1
}

if "$BUILD" --task assembleRelease --build-type release --signing unsigned \
  --version-name 1.0.1000 --version-code 1001000 --print >/dev/null 2>&1; then
  echo "minor/patch above 999 was accepted" >&2
  exit 1
fi

if "$BUILD" --task assembleRelease --build-type release --signing unsigned \
  --version-name 2101.0.0 --version-code 2101000000 --print >/dev/null 2>&1; then
  echo "major above 2100 was accepted" >&2
  exit 1
fi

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

if "$BUILD" --task assembleDebug --build-type release --signing unsigned \
  --version-name 1.0.0 --version-code 1000000 --print >/dev/null 2>&1; then
  echo "assembleDebug with release build type was accepted" >&2
  exit 1
fi

if "$BUILD" --task assembleRelease --build-type debug --signing unsigned \
  --version-name 1.0.0 --version-code 1000000 --print >/dev/null 2>&1; then
  echo "assembleRelease with debug build type was accepted" >&2
  exit 1
fi

if "$BUILD" --task assembleRelease --build-type release --signing unsigned \
  --version-name 1.0.0 --version-code 2100000001 --print >/dev/null 2>&1; then
  echo "version code above the Android maximum was accepted" >&2
  exit 1
fi

set +e
"$BUILD" --task >/dev/null 2>&1
status=$?
set -e
[[ "$status" -eq 2 ]] || {
  echo "trailing --task exited $status, expected 2" >&2
  exit 1
}

echo "gradle_ci_build tests: PASS"
