# Proposal: make-category-multiplatform

## Why
Budget, analysis and dashboard all depend on feature:category; with account and filter already multiplatform, category is next so those can follow.

## What changes
- KMP module: create, list, details and selection screens, state, view models and strings in `commonMain`; previews in `androidMain`.
- The spending chart and the category transaction list (Vico chart, core:common helpers) stay in `androidMain`; the Koin module is split into `CategorySharedViewModelModule` (common) and `CategoryViewModelModule` (androidMain, includes it and adds the list view model).
- `CategoryCreateState.nameResId` becomes `defaultKey`; save/delete failures are a `CategoryCreateError` enum the screen turns into text; `Uuid` replaces `UUID`.
- Android-only seams: `rememberShortMessage()` (Toast) and `formatPercent()` (NumberFormat); the image picker is `rememberPlatformImagePicker`.
- core:designsystem's `categoryName(defaultKey, name)` becomes public.
- No change to behaviour on Android.
