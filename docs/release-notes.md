# Duel Calculator Release Notes

## App Name

Duel Calculator

## One-Sentence Description

An offline, dark-only life point counter for two-player card duels.

## MVP Features

* Two-player life point counter with default 8000 LP.
* Starting LP presets: 8000, 4000, and 16000.
* Calculator-first changes with ADD, SUBTRACT, and SET modes.
* Arithmetic expressions, percentages, `h`, `%n`, and `k` suffix support.
* Undo and redo.
* Local match persistence.
* Plain-text Share Log through Android Sharesheet.
* Optional keep-screen-awake setting.
* Optional haptics, off by default.

## Privacy Notes

* Works offline.
* No account system.
* No analytics.
* No ads.
* No network permission.
* No data sold.
* No data shared by the app.
* Match history and settings are stored locally on device.
* Android backup is disabled for MVP local-only behavior.
* Export/share is user-initiated and sends plain text only to apps chosen by the user.

## Accessibility Notes

* Large life point digits.
* Text-labeled controls.
* Accessible labels for key controls.
* Selected player and selected mode are not color-only.
* Minimum touch targets are intended to be at least 48dp.

## Battery Notes

* No background workers, services, receivers, sync, timers, polling, analytics, ads, or network.
* Dark-only true black UI.
* No continuous animations.
* Keep screen awake is optional and off by default.
* Haptics are optional and off by default.

## Known Limitations

* Android-first only.
* Single match screen only.
* No tournament mode.
* No saved match list.
* No settings screen; options are inline.
* Plain-text sharing only; no PDF, CSV, or file export.
* Release signing must be configured locally before Play Store upload.

## Before Play Store Upload

* Decide the final application ID before first production upload.
* Configure release signing locally or through Play App Signing.
* Do not commit keystores, passwords, or signing secrets.
* Prepare neutral, non-branded launcher and store listing graphics.
* Run connected Android UI tests on a real device or emulator.

## Play Store Short Description Draft

Offline life point counter for two-player card duels.

## Play Store Full Description Draft

Duel Calculator is a simple offline life point counter for two-player card duels.

Track both players, apply life point changes through a calculator-first input, and use ADD, SUBTRACT, or SET modes for fast duel flow. The calculator supports plain values, arithmetic expressions, percentages, shortcuts for halving or dividing life points, and `k` suffix values.

Features:
* Two-player life point tracking
* 8000, 4000, and 16000 starting LP presets
* Calculator input with arithmetic expressions
* ADD, SUBTRACT, and SET modes
* Undo and redo
* Local match persistence
* Plain-text Share Log
* Dark-only true black interface
* Optional keep-screen-awake
* Optional haptics

Privacy:
The app works offline, has no account system, no analytics, no ads, and no network permission. Match state and settings are stored locally on device. Sharing is user-initiated through the Android Sharesheet.

This app is not affiliated with, endorsed by, or connected to any official card game brand.
