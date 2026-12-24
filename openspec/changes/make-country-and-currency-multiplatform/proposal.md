# Proposal: make-country-and-currency-multiplatform

## Why

Phase 3, change 24. After the transaction form (22) the next smallest Android-only features are
the two that pick a country and a currency: `feature:country` (about 470 lines, 5 strings) and
`feature:currency` (about 720 lines, 15 strings, one unit test). Both already sit on shared layers
(core:model, core:domain, core:repository, core:settings, core:designsystem) and neither uses
core:common, so they move without waiting for the app shell. They are used by Settings,
Onboarding and the currency screen, which every iOS flow needs (an amount needs a currency).

What still holds them on Android (surveyed 19 Dec): `R.string` in both modules, `android.content.Context`
in `Country.getCurrencyName(context)`, `org.koin.androidx.compose.koinViewModel` and
`androidx.lifecycle.compose.collectAsStateWithLifecycle` (both have multiplatform equivalents already
used by feature:transaction), `@Preview`/`EmPreviews` previews in the common files, and the
Mockito test in `feature:currency`.

## What Changes

- **feature:country and feature:currency become Kotlin Multiplatform** (`naveenapps.plugin.kmp.library`
  + `naveenapps.plugin.kmp.compose`, Android + iosArm64 + iosSimulatorArm64), packages unchanged,
  with `com.android.lint` and a `lintDebug` task as in feature:transaction so the design-system
  checks keep covering them.
  - `commonMain`: state, actions, events, ViewModels, screens and the Koin modules.
  - `androidMain`: only the `*Previews.kt` files.
- **Strings:** 5 + 15 strings in 16 languages move to each module's `commonMain/composeResources`
  (own `Res`, numbered arguments). `Country.getCurrencyName(context)` becomes a composable
  `Country.currencyName()` reading `Res` (callers: none outside the module), or a plain function that
  takes the resolved format.
- **Plain replacements:** `koinViewModel` from `koin-compose-viewmodel`, `collectAsStateWithLifecycle`
  from the multiplatform lifecycle-compose artifact; `TextFieldValue` and models are already common.
- **Tests:** `CurrencyViewModelTest` moves to `androidHostTest` unchanged; a strings test for each
  module (16 languages, escapes, arguments) like `TransactionStringsTest`; `IosKoinGraphTest` resolves
  both ViewModels.
- **Dependents:** `:app` (`HomeScreen`, `ViewModelModule`) and feature:onboarding keep their imports
  (packages don't change); the iOS smoke app gains no UI in this change.

## Impact

- User-visible: **none** on Android (same screens and texts; no "What's new").
- Modules: feature:country, feature:currency (build, source sets, strings, tests), core:foundation
  none, `:shared` (Koin includes only), CLAUDE.md (two modules move from "Android libraries" to
  multiplatform).
- Stored data: untouched.
- Release size: expected within +-100 KB.

## Rollback

Revert this change's commits on `main`. Nothing is stored or migrated.

## Out of scope

Onboarding and Settings screens (they stay Android until the app shell moves); a real iOS
settings flow; moving `core:common`'s currency formatters.
