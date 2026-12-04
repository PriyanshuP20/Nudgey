#!/usr/bin/env bash
# Run one priority tier of Nudgey's instrumented UI tests.
#
# Examples:
#   scripts/ci/run_ui_test_tier.sh --tier p0 --serial <serial>
#   scripts/ci/run_ui_test_tier.sh --tier p2 --serial <serial> --hermetic
#   scripts/ci/run_ui_test_tier.sh --tier p3-adaptive --serial <serial>
#   scripts/ci/run_ui_test_tier.sh --tier p1 --dry-run
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
TIER_DEF="$ROOT/scripts/ci/ui_test_tiers.py"
APP_ID="com.littlebridge.nudgey"
RUNNER_CLASS_ARG="android.testInstrumentationRunnerArguments.class"
RUNNER_ADAPTIVE_ARG="android.testInstrumentationRunnerArguments.adaptive"

TIER="p0"
SERIAL="${NUDGEY_DEVICE_SERIAL:-}"
CLEAR=1
HERMETIC=0
DRY_RUN=0
RERUN=1

usage() {
  cat <<'EOF'
Usage: run_ui_test_tier.sh [options]

Options:
  -t, --tier NAME        p0 | p1 | p2 | p3-core | p3-device | p3-adaptive | all
                         (default: p0)
  -s, --serial SERIAL    adb serial. If omitted, uses a single attached device.
      --no-clear         Skip `pm clear` before the run (default: clear app data).
      --hermetic         Override auth/telemetry with open/none for CI stability.
      --no-rerun         Do not pass Gradle --rerun.
      --dry-run          Print the exact commands without executing them.
  -h, --help             Show this help.

Note: Gradle's --tests option does not work with connectedAndroidTest in this
project. Tiers are applied with -Pandroid.testInstrumentationRunnerArguments.
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    -t|--tier) TIER="${2:?--tier needs a value}"; shift 2 ;;
    -s|--serial) SERIAL="${2:?--serial needs a value}"; shift 2 ;;
    --no-clear) CLEAR=0; shift ;;
    --clear) CLEAR=1; shift ;;
    --hermetic) HERMETIC=1; shift ;;
    --no-rerun) RERUN=0; shift ;;
    --dry-run) DRY_RUN=1; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "Unknown option: $1" >&2; usage >&2; exit 2 ;;
  esac
done

VALID_TIERS="all $(python3 "$TIER_DEF" --names)"
if [[ " $VALID_TIERS " != *" $TIER "* ]]; then
  echo "Unknown tier '$TIER'. Valid tiers: $VALID_TIERS" >&2
  exit 2
fi

if [[ -z "$SERIAL" && "$DRY_RUN" -eq 1 ]]; then
  SERIAL="DRY_RUN_DEVICE"
fi
if [[ -z "$SERIAL" ]]; then
  DEVICES="$(adb devices | awk '$2 == "device" {print $1}')"
  DEVICE_COUNT="$(printf '%s\n' "$DEVICES" | grep -c . || true)"
  if [[ "$DEVICE_COUNT" -eq 1 ]]; then
    SERIAL="$DEVICES"
  elif [[ "$DEVICE_COUNT" -eq 0 ]]; then
    echo "No attached adb device. Pass --serial or start an emulator." >&2
    exit 2
  else
    echo "Multiple devices attached; pass --serial. Devices:" >&2
    printf '  %s\n' $DEVICES >&2
    exit 2
  fi
fi

FILTER=""
ADAPTIVE="no"
if [[ "$TIER" != "all" ]]; then
  FILTER="$(python3 "$TIER_DEF" --filter "$TIER")"
fi
ADAPTIVE="$(python3 "$TIER_DEF" --needs-adaptive "$TIER")"

GRADLE_ARGS=(:app:connectedDebugAndroidTest)
if [[ "$RERUN" -eq 1 ]]; then
  GRADLE_ARGS+=(--rerun)
fi
# AGP 9.5.1's --serial path throws UnsupportedOperationException in
# DeviceProviderInstrumentTestTask.getFilteredDevices(). Scope the device via
# the adb-standard ANDROID_SERIAL env var instead; --serial stays on adb calls.
if [[ -n "$FILTER" ]]; then
  GRADLE_ARGS+=("-P$RUNNER_CLASS_ARG=$FILTER")
fi
if [[ "$ADAPTIVE" == "yes" ]]; then
  GRADLE_ARGS+=("-P$RUNNER_ADAPTIVE_ARG=true")
fi
if [[ "$HERMETIC" -eq 1 ]]; then
  GRADLE_ARGS+=(-Pnudgey.authMode=open -Pnudgey.telemetry=none)
fi

echo "Tier: $TIER"
if [[ -n "$FILTER" ]]; then
  echo "Filter entries: $(printf '%s' "$FILTER" | awk -F, '{print NF}')"
else
  echo "Filter entries: all tests"
fi

if [[ "$CLEAR" -eq 1 ]]; then
  echo "adb -s $SERIAL shell pm clear $APP_ID"
  if [[ "$DRY_RUN" -eq 0 ]]; then
    if ! adb -s "$SERIAL" shell pm clear "$APP_ID" >/dev/null 2>&1; then
      echo "WARN: could not clear app data on $SERIAL (e.g. Secure Folder /" >&2
      echo "      multi-user profile). Continuing with existing app state." >&2
    fi
  fi
fi

printf 'ANDROID_SERIAL=%s ./gradlew' "$SERIAL"
printf ' %q' "${GRADLE_ARGS[@]}"
printf '\n'
if [[ "$DRY_RUN" -eq 0 ]]; then
  cd "$ROOT"
  ANDROID_SERIAL="$SERIAL" ./gradlew "${GRADLE_ARGS[@]}"
fi
