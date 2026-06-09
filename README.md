# Duel Calculator

Android-first offline life point counter for 2-player card duels.

## Stack

* Kotlin
* Jetpack Compose
* AndroidX
* Gradle

## Phase Status

MVP release-candidate audit is complete. The app includes the core duel counter, calculator, undo/redo, persistence, settings, and plain-text sharing.

## Build and Run

From the repository root, run:

```powershell
.\gradlew.bat :app:assembleDebug
```

If you open the project in Android Studio, sync Gradle and run the `app` configuration on an emulator or Android device.

## Privacy

The app is offline-only. It has no account system, no analytics, no ads, and no network permission. Match state and settings are stored locally on the device. Plain-text sharing happens only when the user taps Share Log and chooses another app from the Android Sharesheet.

## Brand Notice

This project is not affiliated with, endorsed by, or connected to any official card game brand. It uses neutral naming and does not include official logos, artwork, images, fonts, or other protected assets.
