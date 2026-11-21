#!/usr/bin/env bash
# Enumerates animated composables and checks reduced-motion coverage.
set -euo pipefail
cd "$(dirname "$0")/.."

collect() {
  find app/src/main feature core/designsystem -name '*.kt' -not -path '*/build/*' -print0 \
    | xargs -0 grep -lE "$1" 2>/dev/null || true
}

ambient=$(collect 'rememberInfiniteTransition|infiniteRepeatable')
animated=$(collect 'AnimatedVisibility\(|AnimatedContent\(|Crossfade\(|animate[A-Za-z]*AsState\(')
fail=0
ambient_count=0
animated_count=0

while IFS= read -r file; do
  [ -z "$file" ] && continue
  ambient_count=$((ambient_count + 1))
  if ! grep -qE 'rememberReduceMotion|LocalReduceMotion' "$file"; then
    echo "MISSING ambient reduced-motion branch: $file"
    fail=1
  fi
done <<< "$ambient"

while IFS= read -r file; do
  [ -z "$file" ] && continue
  animated_count=$((animated_count + 1))
  if ! grep -qE 'rememberReduceMotion|LocalReduceMotion|motionDuration\(|nudgeyTween\(|nudgeySpring\(' "$file"; then
    echo "MISSING finite-motion helper: $file"
    fail=1
  fi
done <<< "$animated"

echo "Checked $animated_count animated files and $ambient_count infinite ambient files."
if [ "$fail" -ne 0 ]; then
  echo "Reduced-motion audit FAILED."
  exit 1
fi
echo "Reduced-motion audit passed."
