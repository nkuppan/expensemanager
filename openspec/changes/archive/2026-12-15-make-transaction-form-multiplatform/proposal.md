# Proposal: make-transaction-form-multiplatform

## Why

Phase 3, change 21: the goal of 19b–20b. The user asked on 14 Dec for the transaction screen's
UI from the mockups in shared code. Decided 14–15 Dec: the New / edit transaction form,
feature:transaction converted as a whole, iOS v1 without receipt scan or attachments, the
account/category sheets in core:designsystem (done in 19b), the form as it is in the working
tree (the developer's redesign; the mockups get updated to it), the module's strings in its own
`composeResources`, and the form opening in the iOS smoke app.

What still holds the form on Android (surveyed 15 Dec): 44 `R.string`/`R.plurals` (plus
core:common's `error_save_failed`/`error_delete_failed`), `@StringRes` events, `java.util.UUID`,
`java.math.BigDecimal` in the number pad, `androidx.activity` `BackHandler`, `LocalResources`,
the ML Kit receipt scanner and reader, `rememberImagePickerActions`, the Activity-scoped
`ShareRepository` (in-app review) and `koin-android`'s `androidContext()`. The ViewModel also
needs five repositories iOS has no implementation of: `ImageStorageRepository`,
`FeedbackRepository`, `AnalyticsRepository`, `SharedReceiptRepository`, `BudgetAlertTrigger`.

## What Changes

- **feature:transaction becomes Kotlin Multiplatform** (`naveenapps.plugin.kmp.library` +
  `naveenapps.plugin.kmp.compose`; Android + iosArm64 + iosSimulatorArm64), packages unchanged.
  - `commonMain`: the form (`create/`: screen content, state, actions, events, ViewModel,
    `AddFormJourney`, quick picks, type selection, the receipt chips), the number pad, and
    `search/SearchMatching` (pure).
  - `androidMain`: the list and the recurring screens (the list needs feature:filter and
    core:common's date helpers; moved in a later change), the ML Kit scanner and reader,
    `LocalizedCategoryDisplayNames`, and a thin `TransactionCreateScreen(shareRepository)` that
    wraps the shared screen and asks for the in-app review. `:app`'s call doesn't change.
- **Strings:** all of the module's strings (116 + 1 plural, 16 languages) move to
  `feature/transaction/src/commonMain/composeResources` with their own `Res`; every caller in
  the module, and the three outside it (`HomeScreen`, `BudgetDetailScreen`, the dashboard's
  `labelResId`), read them through `Res`. Arguments become numbered (`%1$s`). The two core:common
  error strings are copied, kept equal by a parity test.
- **Plain Kotlin replacements:** `UUID.randomUUID()` → `Uuid.random()` (same text form);
  `ShowMessage(StringResource)`; the number pad's `BigDecimal` text → a core:foundation helper
  pinned against `BigDecimal` on the JVM; `BackHandler` from core:designsystem;
  `SavedStateHandle` from JetBrains `lifecycle-viewmodel-savedstate`.
- **Receipt scan and attachments are platform edges:** `ReceiptTextReader` stays an interface
  (common), ML Kit behind it on Android; a `rememberReceiptScanner` expect returns `null` on iOS,
  which hides the chip; attachments use 19b's `rememberPlatformImagePicker` (null on iOS: the
  row hides).
- **Koin:** `TransactionFormViewModelModule` (common: the form and number pad ViewModels);
  Android's `TransactionViewModelModule` includes it and keeps the rest.
- **iOS stand-ins** (core:data `iosMain`, in `IosRepositoryModule`) for the five repositories:
  no analytics, no review prompt, no budget alert, no shared receipt, no image storage. Each is
  replaced by the real one in Phase 4.
- **iOS smoke app:** `:shared` gains Compose and `TransactionFormController(onClose)`, a
  `ComposeUIViewController` with the shared theme and form that closes on the navigator's back
  commands; the data tab gets an "Add (shared form)" button that presents it. Save writes a real
  transaction, and the list shows it.
- **Tests:** the module's unit tests move to `androidHostTest` (unchanged); a new
  `TransactionFormRenderTest` (`iosTest`) renders the form; `IosKoinGraphTest` resolves the
  form ViewModel.

## Impact

- User-visible: **none** on Android (same screens, texts and behaviour; no "What's new"). iOS:
  the smoke app opens the shared form.
- Modules: feature:transaction (build, source sets, strings, tests), core:foundation (decimal
  text helper), core:data (`iosMain` stand-ins), core:designsystem (none expected), `:shared`
  (Compose, the controller), `iosApp` (button and sheet), `:app` (`HomeScreen` string imports),
  feature:budget and feature:dashboard (string imports), CLAUDE.md, `gradle/libs.versions.toml`.
- Stored data: untouched. Transaction ids keep the same 36-character form.
- Release size: expected within ±150 KB of the 20b bundle (14,653,727 bytes); strings move from
  Android resources to Compose resource files.

## Rollback

Revert this change's commits on `main`. Nothing is stored or migrated, so a release containing it
can be rolled back without data loss.

## Out of scope

The transaction list and recurring screens in shared code; receipt scanning and attachments on
iOS; real iOS analytics, review, budget alerts and image storage (Phase 4); the real iOS app and
its navigation host; updating the mockups (after this change).
