# Proposal: make-designsystem-resources-multiplatform

## Why

Phase 3 starts with core:designsystem. Before its components can move to commonMain, everything
they draw with has to be readable from shared code: today it is Android `R` resources (strings in
16 languages, 55 vector icons and illustrations) and a font that comes from the Android-only
library `com.naveenapps:designsystem`. Decided 3 Dec: two changes (this one: the build convention
and the resources; the next: the components), the library's theme copied into the app and the
library dropped, core:designsystem itself becomes the multiplatform module (its Kotlin stays in
androidMain until the next change), the widget gets its icons from a copy generated at build time,
and the six unused Roboto fonts are deleted.

## What Changes

- **Compose Multiplatform 1.12.2** in the build (built on Jetpack Compose 1.12.1, the version the
  app's Compose BOM 2026.09.00 already uses): plugin `org.jetbrains.compose`, a convention
  plugin `naveenapps.plugin.kmp.compose` (Compose compiler + Compose Multiplatform + resources
  settings), and `naveenapps.plugin.kmp.library` turning Android resources on for modules with
  `composeResources`.
- **core:designsystem becomes a Kotlin Multiplatform module** (Android, iosArm64,
  iosSimulatorArm64). All Kotlin moves `src/main` → `src/androidMain`, tests `src/test` →
  `src/androidHostTest`; the screenshot command becomes `:core:designsystem:testAndroidHostTest`.
- **Resources move to `src/commonMain/composeResources`:** 43 of the 45 strings in 16 languages, the 55
  drawables and Inter (`inter_variable.ttf`). Code reads them through the generated public `Res`
  class (`com.naveenapps.expensemanager.core.designsystem.resources.Res`), inside core:designsystem
  and in the 22 feature and app files that use its drawables today. The other two
  (`error_save_failed`, `error_delete_failed`), which only feature view models send as `@StringRes`,
  move to core:common's Android resources with their translations (decided 3 Dec; they move on
  with the view models in Phase 3).
- **The theme library is dropped:** `NaveenAppsTheme`'s typography (Inter, the same sizes, line
  heights, letter spacing and tabular figures) and its system-bar colouring are copied into
  core:designsystem; dependencies it leaked to other modules are declared where they're used.
- **Category and account icons by name, in shared code:** `emIconFor(name)` (commonMain) finds the
  drawable for a stored icon name, accepting both forms in users' databases: the plain name the
  default data stores (`flight`) and the qualified name the icon picker has stored until now
  (`<package>:drawable/flight`). Unknown names show `account_balance`, as today. From now on the
  picker stores the plain name.
- **Widget icons:** a Gradle task in `:app` copies the drawables from `composeResources` into a
  generated Android res folder; the widget uses the same name rule, so it now shows icons picked in
  the app instead of falling back to the wallet.
- **Deleted:** the six Roboto `.ttf` files (about 1 MB, never referenced).
- **Tests:** `EmIconNamesTest` (every icon of the default data and the picker, both name forms,
  unknown names), `StringResourcesTest` (every language has every string; apostrophes and `%1$s`
  come out as on Android), `WidgetIconsTest` (every icon has a widget drawable); the screenshot
  tests stay pixel-identical.

**User-visible impact:** one fix. The home-screen widget shows the icon picked for a category
instead of a wallet ("What's new" for 1.4.36). Everything else looks and reads the same, in every
language. New icon picks are stored as plain names, which every older version also reads.

## Capabilities

### New Capabilities
- `design-system-resources`: where the design system's strings, icons and font live, how stored
  icon names resolve on every platform, and how the widget gets the same icons.

### Modified Capabilities
None.

## Impact

- **Build:** `gradle/libs.versions.toml`, build-logic (`KmpComposeConfigPlugin`,
  `KmpLibraryConfigPlugin`), `.github/workflows/build.yml` (design-system job's screenshot task).
- **core:designsystem:** build file, source sets, resources, theme, icon lookup, picker, tests.
- **feature:** account, analysis, budget, category, dashboard, debt, filter, transaction (drawable
  references); feature:dashboard "What's new".
- **app:** the widget, its generated icon folder, Play release notes, any leaked dependency.
- **Docs:** CLAUDE.md (module list, design system section, screenshot command), roadmap.
- **Not in scope:** moving components to commonMain (next change); strings of other modules;
  `core:common` resources; iOS screens.

**Rollback:** revert this change's commits on main. Stored data stays readable both ways: older
versions read the plain icon names this version writes (`getIdentifier` accepts them), and this
version reads both forms, so a release with this change can be rolled back without data loss.
