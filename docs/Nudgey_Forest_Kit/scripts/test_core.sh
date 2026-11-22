#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TEMP=$(mktemp -d);trap 'rm -rf "$TEMP"' EXIT
kotlinc shared/src/commonMain/kotlin/com/nudgey/forest/*.kt tests/CoreChecks.kt -include-runtime -d "$TEMP/checks.jar"
java -jar "$TEMP/checks.jar"
