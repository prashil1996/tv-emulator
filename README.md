# TV Streamer

Private Android TV client written in Kotlin. It uses a hardened `WebView` as the media frontend for an existing streaming website, keeps sessions persistent, exposes TV-native navigation shortcuts, and enables ad blocking by default.

## What this app does

- Runs on Android TV 12+
- Opens your private streaming website inside a TV-optimized Android app
- Restricts browsing to one HTTPS domain that you configure
- Keeps cookies and login sessions between launches
- Blocks many ad, tracking, popup, and overlay requests
- Saves favorites and continue-watching progress locally

## Before you start

This project already contains a working Gradle wrapper, so you do not need to install Kotlin manually.

You do need:

- A Mac with Homebrew
- Internet access
- Java 17 or newer
- Android command-line tools
- Android platform tools
- Android SDK packages for Android 35
- Either:
  - an Android TV emulator, or
  - a real Android TV / Google TV device with ADB debugging enabled

## 1. Open Terminal in the project folder

```bash
cd /Users/prashil/Desktop/android-tv-app
```

## 2. Install the required Mac tools

If you do not have Homebrew yet, install it first:

```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

Install the tools this project needs:

```bash
brew install gradle android-commandlinetools android-platform-tools
```

Optional but recommended if you want a full IDE:

```bash
brew install --cask android-studio
```

## 3. Set Android SDK environment variables

Homebrew installs the Android SDK command-line tools under:

```text
/opt/homebrew/share/android-commandlinetools
```

Add these lines to your `~/.zshrc`:

```bash
export ANDROID_SDK_ROOT=/opt/homebrew/share/android-commandlinetools
export ANDROID_HOME=$ANDROID_SDK_ROOT
export PATH=$PATH:$ANDROID_SDK_ROOT/platform-tools
export PATH=$PATH:$ANDROID_SDK_ROOT/emulator
```

Reload your shell:

```bash
source ~/.zshrc
```

Check that the tools are available:

```bash
java -version
sdkmanager --version
adb version
./gradlew -v
```

## 4. Accept Android SDK licenses

Run:

```bash
yes | sdkmanager --licenses
```

## 5. Install the Android SDK packages needed for this app

Install the core build packages:

```bash
sdkmanager \
  "platform-tools" \
  "platforms;android-35" \
  "build-tools;35.0.0"
```

If you want an emulator, also install:

```bash
sdkmanager \
  "emulator" \
  "system-images;android-35;google_apis_playstore_tv;arm64-v8a"
```

If Gradle or Android Studio says it cannot find the SDK, create a `local.properties` file in the project root containing:

```properties
sdk.dir=/opt/homebrew/share/android-commandlinetools
```

## 6. Build the app

From the project root:

```bash
./gradlew assembleDebug
```

If the build succeeds, the APK will be created here:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 7. Run it on a real Android TV device

On the TV device:

1. Enable Developer Options
2. Enable USB debugging or wireless debugging
3. Make sure the TV and Mac can reach each other

Connect with ADB:

```bash
adb connect YOUR_TV_IP:5555
adb devices
```

Install the debug app:

```bash
./gradlew installDebug
```

If `installDebug` cannot find the device, install the APK manually:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 8. Run it in an Android TV emulator

Create an emulator:

```bash
avdmanager create avd -n tv-api35 -k "system-images;android-35;google_apis_playstore_tv;arm64-v8a"
```

Start the emulator:

```bash
emulator -avd tv-api35
```

Wait for it to finish booting, then install the app:

```bash
./gradlew installDebug
```

## 9. First launch inside the app

The app ships with placeholder website values. Before normal use:

1. Open `Settings`
2. Replace all default URLs
3. Set the exact allowed domain for your website
4. Save settings

You must configure:

- `Home URL`
- `Search URL`
- `Movies URL`
- `TV Shows URL`
- `Allowed Domain`

Important:

- The app blocks non-HTTPS navigation
- The app blocks off-domain navigation
- If your website is not using HTTPS, this app will refuse to load it

## 10. Update ad-block filter lists

After the app is configured and connected to the internet:

1. Open `Settings`
2. Go to the ad blocker section
3. Select `Update filters`

The app starts with built-in defaults, but updating filter lists gives better blocking.

## Common commands

Build debug APK:

```bash
./gradlew assembleDebug
```

Install on connected device:

```bash
./gradlew installDebug
```

Clean build outputs:

```bash
./gradlew clean
```

See connected devices:

```bash
adb devices
```

## Troubleshooting

### `sdkmanager: command not found`

Close and reopen Terminal, or run:

```bash
source ~/.zshrc
```

### `Android SDK not found`

Make sure both are true:

- `ANDROID_SDK_ROOT` is set to `/opt/homebrew/share/android-commandlinetools`
- `local.properties` contains `sdk.dir=/opt/homebrew/share/android-commandlinetools`

### `adb` shows `unauthorized`

Accept the debugging prompt on the TV or emulator, then run:

```bash
adb devices
```

### The app opens but your site does not load

Check all of these:

- The site uses `https://`
- The domain in `Allowed Domain` exactly matches your real site
- Your NAS is reachable from the TV device
- Any reverse proxy or certificate setup is working correctly

### Ad blocking is not updating

Check:

- The TV device has internet access
- The filter list URLs in settings are valid
- The site is not being blocked by your own whitelist/domain settings

## Project structure

- `app/src/main/java/com/prashil/tvstreamer/ui`: Compose screens, navigation, theme, and view models
- `app/src/main/java/com/prashil/tvstreamer/data`: DataStore, Room, repositories, entities, and models
- `app/src/main/java/com/prashil/tvstreamer/domain/manager`: WebView, ad-block, and browser management
- `app/src/main/java/com/prashil/tvstreamer/di`: Hilt dependency injection modules
