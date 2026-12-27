#!/usr/bin/env bash
set -euo pipefail

mkdir -p maestro-artifacts

APK_PATH=$(find app/build/outputs/apk/debug -name "*.apk" | head -n 1)
if [ -z "$APK_PATH" ]; then
  echo "::error::No debug APK found for Maestro E2E."
  exit 1
fi

echo "Installing $APK_PATH..."
adb install -r "$APK_PATH"

# Install Maestro CLI
curl -Ls "https://get.maestro.mobile.dev" | bash
export PATH="$PATH:$HOME/.maestro/bin"
maestro --version

adb logcat -c

for flow in .maestro/01-macro-loupe-filter-and-melt-calc.yaml \
            .maestro/02-sheldon-grade-ladder-and-album-save.yaml \
            .maestro/03-pro-ai-variety-check-and-dealer-pdf.yaml; do
  echo "=== Running Maestro flow: $flow ==="
  maestro test "$flow" --debug-output maestro-artifacts
done

# Collect screenshots
find . -maxdepth 3 -name "*.png" -not -path "./maestro-artifacts/*" -exec cp {} maestro-artifacts/ \; 2>/dev/null || true

# 0-crash logcat gate
CRASHES=$(adb logcat -d *:E | grep -E "FATAL EXCEPTION|AndroidRuntime.*com\.northfield\.mintloupe" || true)
if [ -n "$CRASHES" ]; then
  echo "::error::Crash detected in logcat:"
  echo "$CRASHES"
  exit 1
fi

echo "PASS: All 3 Maestro E2E flows passed with 0 crashes in logcat."
