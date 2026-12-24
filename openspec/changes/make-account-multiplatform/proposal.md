# Proposal: make-account-multiplatform

## Why
feature:account (list, create/edit, re-order, multi-account selection) blocks feature:export and the iOS app's account screens while it is an Android library.

## What changes
- KMP module: screens, view models and strings in `commonMain`; Toast and previews in `androidMain`.
- State holds meaning instead of Android resources: `AmountTone` for balance colours, `AccountCreateError` for failures. `UUID` becomes `kotlin.uuid.Uuid`, `java.util.Random` becomes `kotlin.random.Random`.
- Photo options follow `rememberPlatformImagePicker()` (hidden where null).
- No change to stored data, analytics or Android behaviour.
