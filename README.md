# Shizuku AutoConnect

A small Android companion app for Shizuku. It provides a connection-status dashboard and shortcuts to Shizuku, Wireless Debugging, and Developer Options.

## Build

Open this repository in Android Studio or use GitHub Actions. The workflow builds a debug APK on pushes and pull requests.

- Android Studio: open the repository, allow Gradle sync, then run the app.
- Command line: `gradle assembleDebug` with JDK 17 and Android SDK installed.
- APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## What automatic connection means

The app checks Shizuku's binder status whenever it resumes and can detect whether the service is available. It cannot silently start Shizuku on a non-rooted device: Android requires the user to start the service through Shizuku's Wireless debugging/ADB pairing flow. Rooted devices can start Shizuku through Shizuku's own root mode.

## Package

`com.shizuku.autoconnect`
