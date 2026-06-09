# Project Overview

This is an Android-first offline life point counter for 2-player card duels.

# Core Constraints

* Kotlin + Jetpack Compose.
* Android-first.
* Offline-only.
* No network permission.
* No analytics.
* No ads.
* No background workers, services, alarms, or sync.
* Dark theme only.
* True black background by default.
* No images, shadows, blur, gradients, or continuous animations.
* No copyrighted/trademarked card game assets, logos, art, fonts, or official branding.
* Use neutral naming.

# Architecture

* UI layer: Compose screens and components only.
* Presentation layer: ViewModel and UI state/events.
* Domain layer: pure Kotlin rules, calculator, history, export.
* Data layer: repositories and Preferences DataStore.
* Prefer state down, events up.
* Keep composables as stateless as practical.

# Testing

* Domain logic must be unit-tested before UI is expanded.
* Calculator/parser must have exhaustive unit tests when implemented.
* Undo/redo and LP rules must be unit-tested.
* UI tests only for critical flows.

# Power/Battery Rules

* No background work.
* No continuous animations.
* No unnecessary recomposition.
* No writes on every keypress.
* Persist only on committed actions or lifecycle checkpoints.
* No live timers unless explicitly implemented later with low-frequency updates.

# Definition of Done

* Project builds.
* App launches to the Compose duel counter screen.
* No network permission exists in AndroidManifest.xml.
* AGENTS.md exists.
* Build/test command has been run or attempted.
* Report exact commands run and results.
