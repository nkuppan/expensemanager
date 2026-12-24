# Proposal: move-remaining-designsystem-components-to-common

## Why

Phase 3, step 3 (change 19b, planned on 4 Dec as the follow-up to
`move-designsystem-components-to-common`). Goal behind it: the add/edit transaction form as
shared Compose Multiplatform UI for the iOS core v1 (asked 14 Dec).

The form can't move while the pieces it is built from are Android-only. Of what it uses from
core:designsystem, these are still in `androidMain`: the date and time pickers, the attachment
tiles, viewer and picker sheet, `ObserveAsEvents`, `BackHandler`, `IconAndBackgroundView`,
`IconOrCustomImage` and `Category.displayName()`. Its Select Account and Select Category sheets
live in feature:account and feature:category, which are Android-only and read Android `R`
strings.

Decided 14 Dec (architecture questions):
- **Prerequisites first, one change each:** this change (19b), then shared navigation and
  date/time display text, then the form (see "Path to the shared transaction form").
- **feature:transaction becomes a KMP module as a whole**, when its turn comes; the form and
  number pad go to `commonMain`, the list and recurring screens stay in `androidMain` until theirs.
- **iOS v1 form has no receipt scan and no attachments.** Android keeps both unchanged.
- **The single-select account and category sheets and their rows move into core:designsystem**
  as shared components; feature:account and feature:category stay Android-only for now.

## What Changes

- **Moved to `commonMain`, package and API unchanged** (core:designsystem):
  - `ui/components/`: `AppDatePickerDialog`, `AppTimePickerDialog`, `MonthPicker`, `YearPicker`,
    `IconAndBackgroundView`, `IconOrCustomImage`, `MultiSelectionSheet`, `NavigationButton`,
    `PagerIndicator`.
  - `components/`: `AttachmentPickerScreen`, `AttachmentThumbnail`, `AttachmentViewer`,
    `PhotoOptionsScreen`, `IconAndColorComponent`, `ColorSelectionScreen`,
    `IconSelectionScreen` + `IconSelectionViewModel` + `CommonViewModelModule`,
    `ItemListDragAndDropState`, `SelectedItemView`, `AmountSummaryView`.
  - `ui/utils/`: `CategoryDisplayName` (`Category.displayName()` and friends), `CommonStyles`.
  - `utils/`: `ObserveAsEvents` (lifecycle KMP) and `BackHandler` (Compose Multiplatform's back
    handling; same signature).
- **New shared components** in core:designsystem package `…designsystem.selection`, moved from
  the features with the same behaviour: `AccountItem`, `AccountItemDefaults`,
  `AccountSelectionScreen` (feature:account) and `CategoryItem`, `CategoryItemDefaults`,
  `CategorySelectionScreen` (feature:category). Their 8 call sites change imports only. The
  features' ViewModels and the multi-select screens (`MultipleAccountSelection`,
  `MultipleCategoriesSelectionScreen`, which use `Toast`) stay where they are.
- **Strings to `composeResources`, all 16 languages:** the 11 built-in category names
  (`category_food`, …) for `Category.displayName()`, and `select_account`, `search_accounts`,
  `available_limit`, `select_category`, `search_categories` for the moved sheets. core:common
  keeps its copies of the category names for non-Compose code (notifications, export, widget);
  a parity test keeps both copies identical.
- **core:common helpers replaced by shared ones**, pinned against the old ones on the JVM:
  `toExactStartOfTheDayInstant` (date picker), `toMonth`/`toYearInt` of "now" (month and year
  pickers), `Int.toColorString` and `String.toColor` (colour picker).
- **Image picking is a platform hook:** `rememberImagePickerActions` becomes `expect`; the
  Android `actual` is today's code; the iOS `actual` reports "not available", and shared UI
  hides the add-attachment and photo options when it is.
- **Stay in `androidMain`:** `TransactionItem` (needs the display-date text, next change),
  `PieChartView` (Vico; decided with Home's move), `UiText` (`Context`), `ThemeUtils`
  (`android.graphics.Color`, legacy colour resources), `shouldUseDarkTheme`
  (`AppCompatDelegate`), `String.toColor` callers in features (they keep the Android extension),
  `EmColorOfResource`, `EmPreviews`, previews, `SystemBarsEffect.android`.
- **iOS render test** grows: `ComponentGallery` gains the date picker, time picker, account and
  category sheets and an attachment strip, so `DesignSystemGalleryRenderTest` covers them.

## Impact

- User-visible: **none**. Same components, same strings, same behaviour on Android; the
  screenshot tests must pass without re-recording (except the gallery, which gains sections and
  is re-recorded on purpose in group 6). No "What's new" notes.
- Modules: core:designsystem (sources, build file, resources, tests); core:foundation (date and
  colour helpers + tests); feature:account and feature:category (selection files removed, DI
  unchanged); call sites in feature:account, feature:budget, feature:category, feature:dashboard,
  feature:debt, feature:export, feature:transaction (imports only); `gradle/libs.versions.toml`
  (JetBrains lifecycle and Koin Compose ViewModel for `commonMain`); CLAUDE.md (design system
  rule 8).
- iOS: these components compile and render for iosArm64 and iosSimulatorArm64. No iOS screen
  uses them yet.
- Stored data: untouched. Picked icons and colours are stored exactly as today (colour string
  format pinned by the equivalence test).
- Release size: expected within ±50 KB of the 1.4.38 bundle.

## Rollback

Revert this change's commits on `main`. Nothing is stored or migrated, so a release containing it
can be rolled back without data loss.

## Path to the shared transaction form (for context; each is its own proposal)

1. **19b (this change):** the remaining design-system pieces and the single-select sheets.
2. **20: shared navigation and display text.** core:navigation to KMP (`AppComposeNavigator`,
   `ExpenseManagerScreens` in `commonMain`; how routes and `NavController` cross is that
   proposal's question) and the date/time display text (`toDisplayDate`, `toDisplayTime`,
   `dayKeyToDisplayDate`, `isDisplay24Hour`, driven by Settings → Date/Time format) as shared
   code, so `TransactionItem` and the form can show dates on iOS. May split into 20a/20b.
3. **21: the transaction form.** feature:transaction becomes a KMP module; the form, its
   ViewModel and the number pad move to `commonMain` (`java.util.UUID` → `kotlin.uuid.Uuid`,
   strings to `composeResources`); receipt scanning and attachments sit behind platform hooks
   that iOS v1 leaves off; the list and recurring screens stay in `androidMain`. Ends with the
   form opening in the iOS smoke app.

## Out of scope

Navigation, date/time display text, `TransactionItem`, `PieChartView`, the multi-select account
and category screens, any feature screen, the iOS image picker and receipt scanner.
