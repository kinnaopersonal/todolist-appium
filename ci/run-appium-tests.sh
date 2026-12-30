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
fi

cleanup() {
  [ -n "${APPIUM_PID:-}" ] && kill "$APPIUM_PID" 2>/dev/null || true
  [ -n "${EMULATOR_PID:-}" ] && kill "$EMULATOR_PID" 2>/dev/null || true
}
trap cleanup EXIT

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
  DEVICE_UDIDS="${DEVICE_UDIDS:-emulator-5554}"

  if [[ ",$DEVICE_UDIDS," == *",emulator-5556,"* ]]; then
    export ANDROID_AVD_HOME="$HOME/.android/avd"
    mkdir -p "$ANDROID_AVD_HOME"
    echo no | "$ANDROID_HOME/cmdline-tools/latest/bin/avdmanager" create avd --force \
      -n second -k "system-images;android-34;google_apis;x86_64" --device pixel_6
    "$ANDROID_HOME/emulator/emulator" -avd second -port 5556 -no-window -gpu swiftshader_indirect \
      -no-snapshot -noaudio -no-boot-anim -camera-back none -camera-front none > emulator-5556.log 2>&1 &
    EMULATOR_PID=$!
  fi

  for udid in ${DEVICE_UDIDS//,/ }; do
    timeout 600 adb -s "$udid" wait-for-device
    timeout 600 bash -c "until [ \"\$(adb -s $udid shell getprop sys.boot_completed | tr -d '\r')\" = 1 ]; do sleep 2; done"
  done
  sleep 20
  for udid in ${DEVICE_UDIDS//,/ }; do
    adb -s "$udid" shell settings put global hide_error_dialogs 1
    for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
      adb -s "$udid" shell settings put global "$scale" 0
    done
    adb -s "$udid" shell settings put secure spell_checker_enabled 0
  done
elif [ "$PLATFORM" = "ios" ]; then
  : "${DEVICE_UDIDS:=${SIM_UDID:-}}"
  for udid in ${DEVICE_UDIDS//,/ }; do
    xcrun simctl boot "$udid" || true
    xcrun simctl bootstatus "$udid" -b
  done
  sleep 10
fi
export DEVICE_UDIDS

mvn -B test \
  -Dplatform="$PLATFORM" \
  -Dapp.path="$APP_PATH" \
  -Dsim.udid="${SIM_UDID:-}" \
  -Dappium.url="$APPIUM_DRIVER_URL" \
  -Dappium.driver.timeout="$APPIUM_DRIVER_TIMEOUT"