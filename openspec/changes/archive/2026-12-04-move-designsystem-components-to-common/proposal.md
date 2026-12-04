# Proposal: move-designsystem-components-to-common

## Why

Phase 3, step 2. Change 18 made core:designsystem a Kotlin Multiplatform module and moved its
resources to `composeResources`, but every line of Kotlin is still in `androidMain`, so no iOS
screen can use the theme or a single `Em*` component. The theme, the tokens and the `Em*`
components are what every feature screen is built from; they have to be in `commonMain` before
any feature can move.

Decided 4 Dec (architecture questions): two changes. This one (19a) moves the theme, the tokens,
the `Em*` components and the galleries; the next (19b) moves the remaining components (pickers,
icon and colour selection, attachments, the Vico chart, `TransactionItem`, utils). Android-only
edges get a small `expect`/`actual` or stay in `androidMain`; Material icons come from JetBrains'
`material-icons-extended`; the Play app stays on the stable Material 3 1.4.0; and an iOS
simulator test renders the galleries so a missing font, icon or string fails the build.

## What Changes

- **Shared Compose dependencies in core:designsystem `commonMain`** (Compose Multiplatform
  1.12.2): foundation, ui, animation, material3 (`org.jetbrains.compose.material3` 1.12.0-alpha03,
  the version CMP 1.12 ships) and `org.jetbrains.compose.material:material-icons-extended` 1.7.3.
  On Android these resolve to the androidx artifacts the app already uses.
- **Android stays on Material 3 1.4.0.** JetBrains' material3 1.12.0-alpha03 depends on androidx
  material3 1.5.0-alpha22; a strict version constraint keeps every Android classpath on the
  catalog's `material3 = "1.4.0"` (the Compose BOM's). Shared code may only use 1.4 APIs; the
  Android compile enforces it. iOS gets the alpha (it has no release yet).
- **Moved to `commonMain`, package and API unchanged:** `theme/` (`ExpenseManagerTheme`,
  `ExpenseManagerPreviewTheme`, `EmTheme`, tokens, colours, typography, `BaseTheme`), `em/`
  (all `Em*` components, `emColorOf(AmountTone)`, `emColorOf(BudgetStatus)`), `gallery/`
  (`ComponentGallery`, `TokenGallery`).
- **Android-only edges:**
  - System bars: `BaseTheme` calls a new `internal expect fun SystemBarsEffect(isDarkTheme,
    colorScheme)`. The Android `actual` is today's code unchanged (WindowCompat, status and
    navigation bar colours, contrast); the iOS `actual` does nothing for now (the iOS app shell
    owns the status bar until the real iOS app lands).
  - `emColorOf(@ColorRes Int)` (the legacy core:common colour bridge) stays in `androidMain`,
    same package, in its own file; callers don't change.
  - `@EmPreviews` (uses Android's `Configuration.UI_MODE_*`) stays in `androidMain`; the two
    gallery `@EmPreviews` functions move to an `androidMain` file next to it.
- **iOS render test:** `DesignSystemGalleryRenderTest` (iosTest, `runComposeUiTest`) renders
  `TokenGallery` and `ComponentGallery` in `ExpenseManagerTheme`, light and dark, on the iOS
  simulator and finds known texts and test tags in them.
- **Feature modules and `:app` don't change.** Same packages, same function signatures.

## Impact

- User-visible: **none**. Same Material 3, same Compose, same code on Android; the screenshot
  tests must pass without re-recording. No "What's new" notes.
- Modules: core:designsystem (build file, source sets, tests); `gradle/libs.versions.toml`;
  CLAUDE.md (design system rule 7: where components live, the Material 3 pin, icons). No
  feature, `:app`, data or database changes.
- iOS: core:designsystem's theme and components compile and render for iosArm64 and
  iosSimulatorArm64. No iOS screen uses them yet.
- Stored data: untouched.
- Release size: expected within ±50 KB of the 1.4.36 bundle (same Android code; only the
  icons-extended 1.7.3 metadata, which resolves to the 1.7.8 the app already ships).

## Rollback

Revert this change's commits on `main`. Nothing is stored or migrated, so a release containing it
can be rolled back without data loss.

## Out of scope (19b and later)

Pickers (date, time, month, year), `IconSelectionScreen`/`IconSelectionViewModel`,
`ColorSelectionScreen`, attachments and the image picker, `PieChartView` (Vico), `TransactionItem`,
`AmountSummaryView`, `ui/utils`, `utils/` (`shouldUseDarkTheme`, `BackHandler`,
`ObserveAsEvents`). iOS status-bar styling. Moving any feature.
