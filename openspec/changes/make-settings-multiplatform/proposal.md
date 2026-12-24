# Proposal: make-settings-multiplatform

## Why
Settings is the last big Android-only screen besides onboarding; sharing its view models and main screens gives iOS the same Settings.

## What changes
- KMP module: view models, state/actions/events, Koin module, Settings and Preferences screens and all strings in `commonMain`.
- Android-only: Backup & restore screens (pickers, Google Drive authorization, share sheet, restart) in `androidMain`.
- Events carry `StringResource` instead of `@StringRes Int`; share-app goes through `rememberShareApp()` expect/actual.
- No change to behaviour on Android.
