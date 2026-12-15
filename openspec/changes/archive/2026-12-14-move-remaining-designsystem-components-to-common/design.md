# Design: move-remaining-designsystem-components-to-common

## Context

After change 19a, core:designsystem's theme, tokens, `Em*` components and galleries are in
`commonMain`. 39 Kotlin files are still in `androidMain`. Their Android dependencies, by file:

| Kind | Files | What ties them to Android |
|---|---|---|
| None (pure Compose) | `AppTimePickerDialog`, `IconAndBackgroundView`, `MultiSelectionSheet`, `NavigationButton`, `PagerIndicator`, `AttachmentPickerScreen`, `PhotoOptionsScreen`, `ItemListDragAndDropState`, `SelectedItemView`, `AmountSummaryView`, `CommonStyles` | nothing |
| Coil 3 (already KMP) | `AttachmentThumbnail`, `AttachmentViewer`, `IconOrCustomImage`, `IconAndColorComponent` | `coil3.compose.AsyncImage`; `IconAndColorComponent` also `core:common`'s `toColorString` |
| core:common helpers | `AppDatePickerDialog` (`toExactStartOfTheDayInstant`), `MonthPicker`/`YearPicker` (`toMonth`, `toYearInt`), `ColorSelectionScreen` (`androidx.core` `toColorInt`) | pure date/colour maths living in an Android module |
| Android resources | `CategoryDisplayName` (`defaultCategoryTitleRes` → core:common `R.string.category_*`) | strings |
| Lifecycle / activity | `ObserveAsEvents` (`repeatOnLifecycle`), `BackHandler` (`OnBackPressedDispatcher`), `IconSelectionScreen`/`IconSelectionViewModel`/`CommonViewModelModule` (androidx `ViewModel`, Koin Android Compose) | androidx artifacts that have multiplatform versions |
| Truly Android | `ImagePickerActions` (activity-result launchers, permissions), `UiText` (`Context`), `ThemeUtils` (`android.graphics.Color`, colour resources), `ComposeTheme.shouldUseDarkTheme` (`AppCompatDelegate`), `UtilExt.toColor`, `EmColorOfResource`, `EmPreviews`, previews, `SystemBarsEffect.android` | platform APIs |
| Waits for display text | `TransactionItem` (`dayKeyToDisplayDate`) | Settings-driven date text, change 20 |
| Waits for its own decision | `PieChartView` (Vico) | chart library choice for iOS Home |

The single-select sheets the form uses live in feature modules: `AccountItem` (145 lines),
`AccountItemDefaults`, `AccountSelectionScreen` (stateless; `R.string.select_account`,
`search_accounts`, `available_limit`) and `CategoryItem`, `CategoryItemDefaults`,
`CategorySelectionScreen` (stateless; `select_category`, `search_categories`; searches by
`Context.localizedCategoryName`). Their callers: up to 8 files in feature:account, budget,
category, dashboard, debt, export, transaction (some only use the multi-select screens, whose
imports don't change).

## Decisions

### D1. Scope: everything the form and the next screens need, nothing tied to an open decision
Move every file in the first five rows of the table and the six selection files; leave
`TransactionItem` (change 20) and `PieChartView` (its own decision) in `androidMain`.
- *Exactly what the form needs, nothing else*: lost; the leftovers (month/year pickers, icon
  and colour pickers, drag-and-drop) are needed by budgets, categories and accounts in core v1
  and have no open questions, so a later change would only repeat this one's review cost.
- *Also move `TransactionItem` by passing formatted dates in*: lost; changes the signature at 8
  call sites to work around something change 20 fixes properly.

### D2. Selection sheets move into core:designsystem as stateless components (decided 14 Dec)
New package `com.naveenapps.expensemanager.core.designsystem.selection`; same function names,
parameters and behaviour. Callers change imports only. The ViewModels
(`AccountSelectionViewModel`, `CategorySelectionViewModel`) and the multi-select screens stay
in the features. `CategorySelectionScreen` searches by `Category.displayName()` text (computed
in composition, then filtered) instead of `Context.localizedCategoryName`; same results,
because both read the same translated strings (D4 parity test).
- *Make feature:account and feature:category KMP*: lost (14 Dec); two more module conversions
  before the form, and their other screens aren't needed yet.
- *Keep them in the features and add `expect`/`actual` per sheet*: lost; duplicates UI.

### D3. Pure helpers move to core:foundation, pinned against core:common
core:foundation gains `Long.toStartOfDayInstant()` (the date picker's UTC-midnight millis → local
midnight `Instant`, same maths as `toExactStartOfTheDayInstant`), `currentMonthNumber()`,
`currentYear()` (from `Clock.System` + `TimeZone.currentSystemDefault()`), `Int.toColorHexString()`
(`#RRGGBB`, upper case, alpha dropped, as `toColorString` writes) and `String.parseColorInt()`
(Android's `Color.parseColor` rules). An `androidHostTest` equivalence test
runs each new helper against the old core:common one over the year's days in 4 time zones and
over every picker colour. core:common's versions stay for its other callers.
- *Make core:common multiplatform*: lost; decided in Phase 1 that it stays Android-only.
- *Copy the helpers into designsystem without tests*: lost; stored colour strings must stay
  byte-identical (they are saved with categories and accounts).

### D4. Category names and sheet strings into `composeResources`, copies kept and pinned
The 11 `category_*` strings and the 5 sheet strings go into core:designsystem's
`composeResources` in all 16 languages, copied from core:common and the features.
`Category.displayName()` maps `defaultKey` → `Res.string.category_*` in `commonMain`. core:common
keeps its `category_*` strings (notifications, CSV/PDF export, the widget and
`localizedCategoryName` read them outside Compose). New `CategoryNamesParityTest`
(core:designsystem `androidHostTest`) asserts, per language, that both copies are identical.
The 5 sheet strings are deleted from the features if nothing else there uses them, otherwise
kept and covered by the same parity test.
- *Read core:common's Android strings from shared code*: impossible on iOS.
- *Move them out of core:common entirely*: lost; core:common's non-Compose callers would need
  Compose resources' suspend `getString`, a larger change for no user benefit.

### D5. Lifecycle-aware helpers use the multiplatform lifecycle and Koin artifacts
`ObserveAsEvents` keeps its code; it compiles against JetBrains'
`org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose` in `commonMain` (on Android it
resolves to androidx lifecycle 2.11.1, the catalog's version). `IconSelectionViewModel` and its
Koin module use `lifecycle-viewmodel` (multiplatform) and `io.insert-koin:koin-compose-viewmodel`.
`BackHandler` keeps its signature and delegates to Compose Multiplatform's back handler in
`commonMain` (on Android that is the activity's `OnBackPressedDispatcher`, as today; on iOS the
edge-swipe back gesture).
- *`expect`/`actual` wrappers for each*: lost; the libraries already are the wrappers.
- Risk: there is no JetBrains lifecycle built on androidx 2.11.1 → use 2.11.0, the version
  CMP 1.12.2 lists; its Android variant asks for androidx 2.11.0 and Gradle selects the
  catalog's higher 2.11.1; checked by `:app:dependencyInsight` on `lifecycle-runtime-compose`.
- Risk: Compose Multiplatform 1.12's back-handler API name or experimental status differs from
  what this design assumes → keep `BackHandler`'s own signature fixed and adapt only its body;
  checked by the iOS compile and the phone test's back presses.

### D6. Image picking is an `expect` hook; iOS reports it unavailable (decided 14 Dec)
`rememberImagePickerActions()` becomes `expect` and returns `ImagePickerActions?`. Android's
`actual` is today's code. iOS's `actual` returns `null`. Shared components that offer "add
photo" (`AttachmentPickerScreen`, `PhotoOptionsScreen`, `IconAndColorComponent`'s photo option)
hide that option when it is `null`. On Android it is never `null`, so nothing changes there.
- *Build the iOS photo picker now*: lost (14 Dec); not in iOS v1.
- *Leave attachment components in `androidMain`*: lost; the form would then need its own
  platform split around them in change 21.

### D7. Proof that Android is unchanged
Roborazzi screenshots verify without re-recording after groups 2–5; the gallery's new sections
are recorded once in group 6 and reviewed as an image diff that only adds sections. Lint
(design-system rules included), `AndroidKoinGraphTest` and the existing unit tests stay green;
the phone test goes through every moved sheet and picker.

## Risks

- A moved component reads `LocalContext` indirectly (e.g. through a helper) → the iOS compile of
  `commonMain` fails; fixed per case by D3/D6, never by moving the file back silently.
- `rememberSaveable` state in the selection sheets behaves differently on iOS → the sheets only
  save a search string; acceptable, checked in the iOS render test.
- Category names drift between the two copies → `CategoryNamesParityTest` fails the build.
- The 45-string baseline in `StringResourcesTest` assumes the two attachment strings in the
  current working tree are committed before this change starts → the count becomes 61.

## Migration and rollback

No stored data or format changes; stored colour strings are pinned by D3's test. Rollback =
revert the commits; a release containing this change can be rolled back without data loss.

## Found while applying

- **Group 1:** no JetBrains lifecycle is built on androidx 2.11.1; 2.11.0 (the version CMP 1.12.2
  lists) is used and Android selects the catalog's 2.11.1 (`:app:dependencyInsight`, 14 Dec).
  The verify run's only failure was `spotlessKotlinCheck` on uncommitted edits to
  `TransactionCreateScreen.kt` that are not part of this change.
- **Group 2:** the colour helpers are `Int`-based and live in core:foundation
  (`Int.toColorHexString()`, `String.parseColorInt()`), not Compose-`Color`-based in
  core:designsystem as D3 first said: `ColorSelectionScreen` and the stored values already work in
  ARGB `Int`s and `#RRGGBB` strings, so callers keep their types and the helpers need no Compose.
- **Group 2, first verify (14 Dec):** 21 of 22 passed; `PickerValuesCommonTest` green on the JVM
  and the iOS simulator. The failure: Android's `Color.parseColor("")` throws
  `StringIndexOutOfBoundsException` (it reads the first character before checking), not
  `IllegalArgumentException`. `parseColorInt("")` keeps `IllegalArgumentException` ("Unknown
  color", like other bad input); both mean "doesn't parse" to every caller, and the test now pins
  each side's exception for the empty string.
- **Group 3:** `IconAndColorComponent` waits for group 4: it opens `IconSelectionScreen` (Koin
  ViewModel, group 4) and reads a legacy core:common colour resource. 18 files moved; 14 of them
  had `@Preview`/`@EmPreviews` functions, which now live next to them in `androidMain`
  (`<File>Previews.kt`, same package), as `GalleryPreviews.kt` did in 19a. Only
  `AttachmentViewerContent` changed visibility (`private` → `internal`) so its preview can reach it.
  The month and year picker previews still call core:common's `toMonth()`/`toYearInt()`; they are
  Android-only code, so that is allowed.

- **Group 3, first verify (14 Dec):** Android green (22 design-system tests, screenshots verified
  without re-recording, lint no new issues); both iOS compiles failed on two JVM/Android-only calls
  that need no import: `String.format` in `ColorSelectionScreen` (the colour code text; now
  `toColorHexString()`, same output, pinned by `SharedHelpersEquivalenceTest`) and
  `DialogProperties(decorFitsSystemWindows = false)` in `AttachmentViewer` (now
  `internal expect fun fullScreenDialogProperties()`: Android's `actual` is the old value, iOS's
  drops that parameter; the viewer already pads with `safeDrawingPadding`).
- **Group 3, preview visibility:** the split first made extracted `private` previews `internal`,
  which clashed with `IconSelectionScreen.kt`'s own `private fun ColorSelectionPreview()` in the
  same package (worked around on 14 Dec by deleting that preview). The extracted previews now keep
  their original visibility, so the two no longer clash and that preview can come back unchanged.
- **Group 4:** D6's hook is a new function, `rememberPlatformImagePicker`, not
  `rememberImagePickerActions` made `expect`: its only callers are three Android feature screens
  (one with uncommitted edits), and a nullable result would have forced edits in all three. The
  Android `actual` delegates to the unchanged function. `AttachmentPickerScreen` is not changed:
  it only opens from the form's add-attachment tile, which change 21 hides on iOS by passing no
  picker. `BackHandler`'s iOS `actual` uses Navigation Event (`navigationevent-compose` 1.1.0, the
  version CMP 1.12.2 lists), added to `iosMain` only so Android's dependencies don't change.
  `IconSelectionScreen.kt` moved as it is in the working tree (its preview deleted on 14 Dec).
- **Group 5:** the selection components' previews use the features' sample data
  (`getRandomAccountUiModel`, `getCategory`, `getRandomCategoryData`), which core:designsystem can't
  depend on, so they stay in the features as `<File>Previews.kt` calling the moved components. All
  5 sheet strings are still used in the features (multi-select screens, account list), so none was
  deleted; `CategoryNamesParityTest` covers them. `available_limit` is `%1$s` in
  `composeResources` (Compose resources only format numbered arguments); the parity test allows
  exactly that difference. Updating `TransactionCreateScreen.kt`'s imports (uncommitted edits in
  the working tree) touched only its import block, which re-sorting also put in the order spotless
  expects.
- **Group 6:** the date and time pickers are `Dialog`s (their own window), so they can't render
  inside the scrolling gallery or its screenshot; `PlatformPiecesRenderTest` (iosTest) renders each
  on its own, and Android keeps them in the phone test (8.4). The gallery's attachment strip always
  shows the add tile: calling `rememberPlatformImagePicker` there would need an Activity result
  registry in the Robolectric screenshot test, so the iOS "no picker" check moved to
  `PlatformPiecesRenderTest` (spec scenario updated). The sample category is stored as
  "Seeded food" with key `food`, a name used nowhere else in the gallery, so the render test can
  tell the translated built-in name from the stored one.

- **Group 6, first verify (14 Dec):** 10 of 12 iOS tests passed (`PlatformPiecesRenderTest` 3/3);
  the two `componentGallery` render tests didn't find "Select Account": section headers are
  Overline text, which `EmText` upper-cases, so the test now matches the headers ignoring case,
  as it already did for "Typography". The components were right; the assertion was wrong.
- **Group 6, second verify (14 Dec):** headers found; "Credit Card" not, because the gallery
  isn't scrollable and the iOS test window is shorter than it, so the sheets near the bottom got
  no height and their lazy lists created no rows. The iOS render test now wraps the gallery in a
  vertical scroll. The re-recorded screenshots showed the same limit on Android at 1.5x font (the
  image hit the 3600dp window and the empty state at the bottom was cut off), so the large-font
  screenshot test runs on a 4200dp-tall device; light and dark still fit 3600dp.
