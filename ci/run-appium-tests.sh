#!/usr/bin/env bash
set -euo pipefail
: "${PLATFORM:?PLATFORM is required}"
: "${APP_PATH:?APP_PATH is required}"
: "${APPIUM_DRIVER_TIMEOUT:?APPIUM_DRIVER_TIMEOUT is required}"
: "${APPIUM_DRIVER_URL:?APPIUM_DRIVER_URL is required}"
APPIUM_DRIVER_URL="${APPIUM_DRIVER_URL%/}"

if [[ "$APPIUM_DRIVER_URL" =~ ^http://(127\.0\.0\.1|localhost):([0-9]+)$ ]]; then
  appium --port "${BASH_REMATCH[2]}" --log appium.log --log-level info &
  APPIUM_PID=$!
  trap 'kill $APPIUM_PID 2>/dev/null || true' EXIT
fi

for i in {1..30}; do
  if curl -sf "$APPIUM_DRIVER_URL/status" > /dev/null; then
    echo "Appium is up"
    break
  fi
  sleep 2
done

if ! curl -sf "$APPIUM_DRIVER_URL/status" > /dev/null; then
  echo "Appium failed to start: $APPIUM_DRIVER_URL" >&2
  exit 1
fi

if [ "$PLATFORM" = "android" ]; then
  adb wait-for-device
  until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
  sleep 20
  adb shell settings put global hide_error_dialogs 1
elif [ "$PLATFORM" = "ios" ]; then
  if [ -n "${SIM_UDID:-}" ]; then
    xcrun simctl boot "$SIM_UDID" || true
    xcrun simctl bootstatus "$SIM_UDID" -b
    sleep 10
  else
    echo "SIM_UDID is not set, skipping simulator warm-up"
  fi
fi


mvn -B test \
  -Dplatform="$PLATFORM" \
  -Dapp.path="$APP_PATH" \
  -Dsim.udid="${SIM_UDID:-}" \
  -Dappium.url="$APPIUM_DRIVER_URL" \
  -Dappium.driver.timeout="$APPIUM_DRIVER_TIMEOUT"