# Proposal: make-onboarding-multiplatform

## Why
Onboarding is the last Android-only feature; sharing it gives the iOS app the same first run.

## What changes
- KMP module: the guided flow's view model and pages, Koin module and strings in `commonMain`.
- The old single setup screen (`OnboardingScreen`, `OnboardingViewModel`, state, actions, previews, its 9 strings) and the `USE_GUIDED_ONBOARDING` switch in `:app` are deleted: the guided flow has been the only path (`USE_GUIDED_ONBOARDING = true`). lottie-compose goes with it (its only animation was on that screen).
- Android-only: `OnboardingFlowScreen` (notification permission, widget check) in `androidMain`.
- Seams: `animationsEnabled()` expect/actual; the reminder is re-armed through `ReminderScheduler` (no core:notification).
- No intended change to behaviour on Android.
