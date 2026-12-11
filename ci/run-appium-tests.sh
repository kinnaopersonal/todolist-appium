#!/usr/bin/env bash
set -euo pipefail
: "${PLATFORM:?PLATFORM is required}"
: "${APP_PATH:?APP_PATH is required}"

appium --log appium.log --log-level info &
APPIUM_PID=$!
trap 'kill $APPIUM_PID 2>/dev/null || true' EXIT

for i in {1..30}; do
  if curl -sf http://127.0.0.1:4723/status > /dev/null; then
    echo "Appium is up"; break
  fi
  sleep 2
done

if [ "$PLATFORM" = "android" ]; then
  adb wait-for-device
  until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
  sleep 20
fi

mvn -B test \
  -Dplatform="$PLATFORM" \
  -Dapp.path="$APP_PATH" \
  -Dsim.udid="${SIM_UDID:-}" \
  -Dappium.url="http://127.0.0.1:4723"