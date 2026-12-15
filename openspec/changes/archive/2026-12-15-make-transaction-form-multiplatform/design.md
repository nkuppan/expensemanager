# Design: make-transaction-form-multiplatform

## Context

feature:transaction is an Android library: 31 files, ~5,900 lines; 9 unit-test classes; 116
strings + 1 plural in 16 languages. The form (`create/`, 1,105-line ViewModel, 796-line screen
in the developer's redesign) and the number pad are what change 21 is for. The list screen uses
feature:filter's `FilterView` and core:common's date helpers; the recurring screens share 24
strings with the form. Outside the module: `:app` (`HomeScreen`: the four screens and
`TransactionR` strings), feature:budget (`getTransactionItem`, strings), feature:dashboard
(`getTransactionItem`, `labelResId`), feature:debt and feature:analysis (`NumberPadDialogView`,
`getTransactionItem`).

## Decisions

D1, D2 and D6 decided 15 Dec (the recommended options); the rest follow from 14–15 Dec.

### D1. Whole module KMP, form shared, list and recurring on Android (decided 15 Dec)
`commonMain`: the form, number pad, quick picks, type selection, receipt chips,
`SearchMatching`. `androidMain`: list, recurring list and edit, receipt scanner/reader,
`LocalizedCategoryDisplayNames`, the Android screen wrapper. Packages unchanged, so the other
modules' imports don't change.
- *Recurring edit in common too*: it's the form's twin (same pieces, 24 shared strings) and only
  uses core:common's display date helpers, which 20a made shared. Adds ~800 lines and its
  ViewModel to this change; a smaller follow-up otherwise.
- *Everything in common*: needs feature:filter shared first.

### D2. All strings to `composeResources` (decided 15 Dec)
One copy: `feature/transaction/src/commonMain/composeResources/values*/strings.xml`, generated
`Res` in `com.naveenapps.expensemanager.feature.transaction.resources` (public, as
core:designsystem's). The Android `res` folder goes. Callers use `stringResource(Res.string.x)`
or `getString(...)`; `labelResId: Int` becomes `label: StringResource` (dashboard and recurring
list). `%s`/`%d` become `%1$s`/`%1$d` (Compose resources only format numbered arguments). The
two core:common error strings are copied; `TransactionStringsParityTest` (androidHostTest)
checks they match core:common's in every language.
- *Move only the 44 the form uses, duplicate the 24 shared with Android screens*: lost on
  drift; would need a parity test for 24 strings × 16 languages.
- `StringResourcesTest`-style count test pins 117 entries and a formatted string.

### D3. Events carry `StringResource`
`TransactionCreateEvent.ShowMessage(message: StringResource)`; the screen shows
`getString(message)` in the snackbar. Same for the recurring edit and list events (androidMain,
but they read the same `Res`).

### D4. Plain Kotlin replacements
- `Uuid.random().toString()`: 36 lowercase hex characters with dashes, the same form
  `UUID.randomUUID().toString()` writes; ids already stored are read as strings.
- Number pad (found 15 Dec: three JVM calls, not one): `String.format("%.2f", result)` (current
  locale), `BigDecimal.valueOf(d).stripTrailingZeros().toPlainString()` and `Math.toRadians`.
  They become `expect` functions in `numberpad/DecimalText.kt`; Android's `actual`s are the very
  same calls, so its keypad is unchanged bit for bit. iOS: `NSNumberFormatter` (current locale,
  2 decimals, half up, no grouping), `plainDecimalText(toString())` (common code) and
  `x / 180.0 * PI`. `DecimalTextEquivalenceTest` (androidHostTest) checks `plainDecimalText`
  against `BigDecimal` over edge values and 40,000 random numbers; `PlainDecimalTextTest`
  (commonTest) runs on both platforms. `java.lang.Double.parseDouble` → `String.toDouble()`
  (the same call on the JVM).
  - *One core:foundation helper used on Android too*: lost; the expect keeps Android identical
    by construction, and `%.2f` is locale-dependent anyway.
- `SavedStateHandle`: JetBrains `lifecycle-viewmodel-savedstate` 2.11.0 (catalog,
  `composeMultiplatformLifecycle`); Koin's `viewModel { }` supplies it on both platforms. On iOS
  it's empty: the form opens as "new transaction".
- `BackHandler`: core:designsystem's (19b). `LocalResources` → `getString`.

### D5. Android-only pieces at the edge
- `TransactionCreateScreen(shareRepository: ShareRepository, viewModel = koinViewModel())`
  stays in `androidMain`, same signature; it handles `RequestReview` and calls the shared
  `TransactionCreateRoute(onRequestReview, viewModel)`, which picks the scanner and image picker
  itself.
- `expect fun rememberPlatformReceiptScanner(...): (() -> Unit)?`: Android today's
  `rememberReceiptScanner`; iOS `null`. The route passes `canScanReceipt && scanner != null` and
  `canAttach = picker != null` (new state field) to the content, which hides the chip and the
  attachments section.
- Attachments: `rememberPlatformImagePicker` (19b); `null` on iOS hides the attachment row.
- `ReceiptTextReader` (interface) moves to common; `MlKitReceiptTextReader` stays Android.

### D6. iOS stand-ins for five repositories (decided 15 Dec)
In core:data `iosMain`, registered in `IosRepositoryModule`, each a few lines and documented as a
Phase 4 placeholder:
- `IosAnalyticsRepository`: drops every event.
- `IosFeedbackRepository`: in-memory; never asks for a review; counts and flags kept for the
  session only.
- `IosBudgetAlertTrigger`: does nothing (no notifications on iOS yet).
- `IosSharedReceiptRepository`: always empty.
- `IosImageStorageRepository`: `createImageCaptureUri`/`save*` fail with
  `UnsupportedOperationException` (unreachable: the iOS UI hides attachments), `delete*` no-op.
- *Optional constructor parameters on the ViewModel*: lost; puts platform gaps into shared
  logic.
- *Real implementations now*: Phase 4 work (FeedbackRepository alone has 30 functions over
  DataStore, Firebase and install time).

### D7. Koin
`TransactionFormViewModelModule` (commonMain): `TransactionCreateViewModel`,
`NumberPadViewModel`, using `get()` only. Android's `TransactionViewModelModule` includes it and
keeps `ReceiptTextReader`, `CategoryDisplayNames` and the other ViewModels; iOS binds
`ReceiptTextReader` to a reader that returns null. `AndroidKoinGraphTest` and `IosKoinGraphTest`
resolve the form ViewModel.

### D8. The iOS smoke app shows the form (decided 15 Dec)
`:shared` applies `naveenapps.plugin.kmp.compose`, adds feature:transaction, core:navigation and
core:designsystem to `iosMain`, and exposes
`fun TransactionFormController(onClose: () -> Unit): UIViewController` — a
`ComposeUIViewController` with `ExpenseManagerTheme` and `TransactionCreateRoute`; a
`LaunchedEffect` collects `AppComposeNavigator.navigationCommands` and calls `onClose` on
`NavigateUp`/`PopBackStack` (all the form emits on save, delete and close). `iosApp`'s data tab
presents it in a sheet through a `UIViewControllerRepresentable` and reloads the list on close.
Koin: `iosDataModules` + `NavigationModule` + `TransactionFormViewModelModule`.
- Risk: the static framework grows (Compose + Skiko, ~25 MB) → smoke app only, accepted.

### D9. Build
feature:transaction: `naveenapps.plugin.kmp.library` + `naveenapps.plugin.kmp.compose`,
replacing the four Android feature plugins (`naveenapps.plugin.di` adds Koin for Android only, so
Koin is declared in `commonMain` instead, as core:designsystem does). `commonMain`: core:model, core:domain, core:repository,
core:navigation, core:designsystem, core:settings, core:foundation, lifecycle viewmodel +
savedstate, Koin compose viewmodel. `androidMain`: core:common, feature:filter, ML Kit, Play
services, koin-android. The convention plugins stay; nothing hardcodes SDK versions.

### D10. Lint keeps covering the module
An Android feature got `lintChecks(:lint-rules)` and its baseline from
`naveenapps.plugin.android.feature`; the KMP build file adds both itself. Root `lintDebug` runs
only modules that have that task, and AGP's KMP plugin names its lint tasks differently, so group
1 listed the module's tasks (15 Dec): only `lintAnalyzeAndroidHostTest`, no lint of the main
sources. So the module applies `com.android.lint` (AGP's lint for non-Android-library modules,
which adds `lint`) and registers `lintDebug` → `lint`, so the root `lintDebug` and CI's
design-system job still cover it.

## Risks

- A string's text changes on Android → the strings are moved, not retyped (script, as 19b);
  count test plus a check that every Android key exists in `Res` with the same English text.
- Snackbar text or plural differs → `TransactionCreateViewModelTest` keeps its assertions on the
  event's resource; phone test.
- `Uuid` text differs from `UUID` → `UuidFormatTest` (commonTest): 36 chars, lowercase, dashes
  at 8/13/18/23, version 4.
- R8 drops a Compose resource → `bundleRelease` and the phone test on the release build.
- Room or Koin breaks on iOS when the form saves → `IosKoinGraphTest` and the smoke app save.

## Migration and rollback

No data migration. Rollback: revert this change's commits.
