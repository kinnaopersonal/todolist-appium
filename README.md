# todolist-appium [![Appium tests on Android](https://github.com/kinnaopersonal/todolist-appium/actions/workflows/appium-android.yml/badge.svg)](https://github.com/kinnaopersonal/todolist-appium/actions/workflows/appium-android.yml) [![Appium tests on iOS](https://github.com/kinnaopersonal/todolist-appium/actions/workflows/appium-ios.yml/badge.svg)](https://github.com/kinnaopersonal/todolist-appium/actions/workflows/appium-ios.yml)

End-to-end UI tests for the **[Flutter ToDo List app](https://github.com/kinnaopersonal/todolist)**, written in **Java + TestNG + Appium**.
The same test code runs on **Android (emulator)** and **iOS (simulator)**, both locally and on GitHub Actions.

- [How it works](#how-it-works)
- [Project layout](#project-layout)
- [Running locally](#running-locally)
- [Configuration reference](#configuration-reference)
- [Test credentials](#test-credentials)
- [Running in CI (GitHub Actions)](#running-in-ci-github-actions)

## How it works

1. The Flutter app is built into an Android `.apk` or an iOS simulator `.app`.
2. An emulator / simulator is started.
3. An Appium server is started and listens on `http://127.0.0.1:4723`.
4. `mvn test` runs the TestNG tests, which connect to Appium and drive the app.

`BaseTest` creates an `AndroidDriver` (UiAutomator2) or an `IOSDriver` (XCUITest) depending on the `platform` setting.
All settings are resolved by `Config` in this order:

```
-Dkey=value   →   environment variable   →   local.properties   →   default
```

Because of this, the same code works on a laptop (defaults + `local.properties`) and in CI (environment variables passed by the workflow).

## Project layout

```
.github/workflows/
  appium-reusable.yml   # all shared CI logic (build app, start emulator/simulator, run tests)
  appium-android.yml    # triggers the reusable workflow with platform=android
  appium-ios.yml        # triggers the reusable workflow with platform=ios
ci/
  run-appium-tests.sh   # starts Appium, waits for it, runs mvn test (used by CI)
src/test/java/tests/
  helpers/Congig.java   # settings lookup (system props, env vars, local.properties)
  BaseTest.java         # driver creation, screenshot on failure
  ...Test.java          # test classes
src/test/resources/
  testng.xml            # TestNG suite
local.properties        # YOUR local credentials (git-ignored, never committed)
pom.xml
```

## Running locally

### Prerequisites

| Tool | Notes |
| --- | --- |
| JDK 17 | `java -version` |
| Maven | `mvn -v` |
| Node.js 20+ | needed for Appium |
| Flutter SDK | to build the app |
| Appium 2 | `npm install -g appium` |
| Android: Android Studio + an AVD | and `adb` on your `PATH` |
| iOS (macOS only): Xcode + a simulator | |

Install the Appium drivers you need:

```bash
appium driver install uiautomator2   # Android
appium driver install xcuitest       # iOS
```

### 1. Build the app

In the **app** repository:

```bash
flutter pub get
flutter build apk --debug                  # Android
flutter build ios --simulator --debug      # iOS simulator
```

Outputs:

- Android: `build/app/outputs/flutter-apk/app-debug.apk`
- iOS: `build/ios/iphonesimulator/Runner.app`

### 2. Start a device

- **Android:** start an emulator from Android Studio (or `emulator -avd <name>`). Check it with `adb devices`.
- **iOS:** boot a simulator from Xcode, or `xcrun simctl boot <UDID>`.

### 3. Start Appium

In a separate terminal:

```bash
appium
```

### 4. Provide test credentials

Create `local.properties` in the repo root (see [Test credentials](#test-credentials)).

### 5. Run the tests

Tell the tests where the app repository is (the default is `../todolist`):

```bash
# Android
mvn test -Dplatform=android -Dapp.repo.dir=/path/to/app-repo

# iOS
mvn test -Dplatform=ios -Dapp.repo.dir=/path/to/app-repo
```

Optional: set it once in your shell profile (`~/.zshrc`) and drop the flag:

```bash
export APP_REPO_DIR=/path/to/app-repo
mvn test -Dplatform=ios
```

If several Android devices are connected, pick one with `-Dandroid.udid=emulator-5554`.
To use a specific iOS simulator, pass `-Dios.device.name="iPhone 17 Pro"` (the name must match `xcrun simctl list devices`).

To point at an already built app directly, use `-Dapp.path=/full/path/to/app-debug.apk` (or `Runner.app`).

## Configuration reference

| System property | Env variable | Default | Description |
| --- | --- | --- | --- |
| `platform` | `PLATFORM` | `android` | `android` or `ios` |
| `appium.url` | `APPIUM_URL` | `http://127.0.0.1:4723` | Appium server URL |
| `app.path` | `APP_PATH` | derived from `app.repo.dir` | Path to `.apk` / `.app` |
| `app.repo.dir` | `APP_REPO_DIR` | `../todolist` | Location of the app repo (used to build the default `app.path`) |
| `android.device.name` | `ANDROID_DEVICE_NAME` | `Android Emulator` | Android device name |
| `android.udid` | `ANDROID_UDID` | _unset_ | Needed only with multiple connected devices |
| `ios.device.name` | `IOS_DEVICE_NAME` | `iPhone Simulator` | iOS simulator name |
| `sim.udid` | `SIM_UDID` | _unset_ | Simulator UDID (set automatically in CI) |
| `ios.platform.version` | `IOS_PLATFORM_VERSION` | _unset_ | iOS version, if you need to pin it |
| `demo.user.password` | `DEMO_USER_PASSWORD` | _required for login tests_ | Demo user password |

Empty values are treated as "not set".

## Test credentials

The login test needs an existing test user. Credentials are **never hardcoded**.

**Locally** — create `local.properties` in the repo root:

```properties
demo.user.password=my_secret_password
```
Password for the demo user can be taken from the [app repo](https://github.com/kinnaopersonal/todolist#pre-defined-user).

This file is listed in `.gitignore`. Before committing, make sure `git status` does not show it.

**In CI** — the password comes from the GitHub Actions secret `DEMO_USER_PASSWORD`.

## Running in CI (GitHub Actions)

### Workflows

| File | Purpose |
| --- | --- |
| `appium-android.yml` | Runs the Android tests (Ubuntu runner + Android emulator) |
| `appium-ios.yml` | Runs the iOS tests (macOS runner + iOS simulator) |
| `appium-reusable.yml` | Shared logic, called by both files above with `platform: android` or `ios` |

Android and iOS are deliberately **separate workflows**, so a failure or a lack of free macOS runners in one platform does not mark the other one as failed, and each can be re-run independently.

### Triggers

Both workflows run:

- on a **schedule** (weekly cron, UTC), and
- **manually** via *Actions → select workflow → Run workflow* (`workflow_dispatch`).

Scheduled workflows run only from the default branch. In public repositories GitHub disables schedules after 60 days without repository activity; re-enable them in the *Actions* tab if that happens.

### What a run does

1. Checks out this repository (the commit that triggered the run) and the app repository (`main`).
2. Sets up Java 17, Flutter and Node 20.
3. Builds the app:
   - Android: `flutter build apk --debug`
   - iOS: `flutter build ios --simulator --debug`
4. Prepares the device:
   - Android: enables KVM and starts an emulator via `reactivecircus/android-emulator-runner`.
   - iOS: boots an iPhone simulator with `xcrun simctl` and waits for `bootstatus`.
5. Installs Appium and the platform driver (`uiautomator2` or `xcuitest`).
6. Runs `ci/run-appium-tests.sh`, which starts Appium, waits until `/status` responds, and runs `mvn test` with the right `-D` options (`platform`, `app.path`, `sim.udid`, `appium.url`).
7. Uploads `appium.log`, Surefire reports and failure screenshots as artifacts (`appium-reports-android` / `appium-reports-ios`).

### Secrets and variables

Set these in *Settings → Secrets and variables → Actions*:

| Name | Type | Used for |
| --- | --- | --- |
| `DEMO_USER_PASSWORD` | Secret | Password of the demo user |

The caller workflows pass secrets to the reusable workflow with `secrets: inherit`, and the reusable workflow exposes them to the job as environment variables, which `Config` reads.

### Artifacts

After a run, open the run page and download the artifacts at the bottom. On failures, look at:

- `target/screenshots/` — screenshot taken when a test fails
- `target/surefire-reports/` — TestNG / Surefire reports
