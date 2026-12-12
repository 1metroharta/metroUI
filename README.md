# MetroUI

MetroUI is a custom Android launcher written in Kotlin with Jetpack Compose.

It replaces the home screen, adds a customizable lock screen and a full control center. All visual settings live inside the app.

## Features

- **App icon styles** — original, glass, gradient, mono and neon.
- **Icon shapes and sizes** — squircle, circle, rounded and square; label toggle; 3–6 column grid.
- **Wallpapers** — 8 built-in gradient styles plus the system wallpaper, with dim and blur controls.
- **Home screen** — clock, weather, music, battery, calendar, notes and quick toggle widgets, app pages, recent apps strip and a 4-app dock.
- **Lock screen** — 30 clock styles (glass, neon, gradient, flip, analog and more), app widgets, real notifications, torch, camera shortcut and optional PIN.
- **Control center** — brightness and volume sliders, configurable quick tiles, widgets and a reaction mini-game.
- **Settings** — five sections: Style, Home, Lock, Panel, System. Light, dark and AMOLED themes; 8 accent colors; gesturing and reset.
- **Live system actions** — torch, silent mode, rotation, media keys, brightness and volume work on device.

## Project layout

```
android/    Android app (Gradle project)
site/       static download / landing page
```

## Build the APK

Requirements: JDK 17 and Android SDK 35.

```bash
cd android
./gradlew assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

A ready build is also included at `site/download/metroUI.apk`. The GitHub Actions workflow builds a new APK on every push and publishes it as a release asset on `main`.

For the download site, copy it to `site/download/metroUI.apk`:

```bash
cp android/app/build/outputs/apk/debug/app-debug.apk site/download/metroUI.apk
```

Open `site/index.html` in a browser, or serve the folder:

```bash
cd site && python3 -m http.server 3000
```

## Install

1. Copy the APK to an Android 8.0+ phone.
2. Allow installs from unknown sources for the file manager or browser.
3. Install MetroUI.
4. Press Home and pick MetroUI as the default launcher.

## Permissions

- **Notification access** (optional) — shows real notifications on the lock screen. Enable in system settings.
- **Display over other apps** (optional) — needed for the "lock on screen off" overlay.
- **Change system settings** (optional) — needed for the rotation tile.
- **Query installed apps** — required to show the app drawer on Android 11+.

The launcher works without optional permissions. In that case the lock screen opens from the lock button, and the rotation tile opens the system permission screen.

## Notes and limits

- Weather and step widgets are visual demos. They need a data source to become live.
- Wi-Fi, Bluetooth, hotspot, NFC and cast tiles open the Android system panels. Android does not let a normal app toggle them silently.
- The lock-on-screen-off mode depends on the overlay permission and on manufacturer background limits.
- The download APK is debug-signed for manual installation, not a Play Store build.
- Music buttons send standard media key events to the current audio session.

## License

Private project by 1metroharta.
