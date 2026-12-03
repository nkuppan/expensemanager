# Design: make-designsystem-resources-multiplatform

## Context

- core:designsystem is an Android library (58 Kotlin files): `naveenapps.plugin.android.library`
  + compose; resources in `src/main/res`: `values*/strings.xml` (45 strings, English + 15
  languages), `drawable/` (55 vector XMLs: 44 category/account icons, 6 empty-state illustrations
  and a few UI icons), `font/` (six Roboto files nothing references).
- The app's font is Inter (`inter_variable.ttf`), shipped by `com.naveenapps:designsystem:1.0.7`.
  Its `NaveenAppsTheme` provides a Material `Typography` built on Inter (fixed sizes, line heights,
  letter spacing, `tnum` on some styles) and a `SideEffect` that colours the status and navigation
  bars from the colour scheme and sets their light/dark icons. `ExpenseManagerTheme` wraps it and
  replaces colours and shapes; `emMaterialTypography` derives from the library's typography. The
  library is an `api` dependency and leaks material3, icons-extended, navigation-compose,
  runtime-livedata and others to every module that uses core:designsystem.
- Stored icon names (`CategoryEntity.iconName`, `AccountEntity.iconName`): the default data writes
  plain names (`flight`); the icon picker writes `resources.getResourceName(id)`, a qualified name
  (`<resource package>:drawable/flight`). `Context.getDrawable(iconName)` resolves both through
  `getIdentifier`, falling back to `account_balance`. The widget (`iconResForName`) matches plain
  names only, so picked icons show a wallet there.
- 22 files outside the module use `core.designsystem.R.drawable` (empty-state illustrations in
  features; the widget's icon table). Feature strings are their own; only drawables cross over.
- The design-system lint checks run on features and `:app` only; they don't apply to
  core:designsystem itself.

## Goals / Non-Goals

**Goals:** the build convention for Compose Multiplatform; every design-system resource readable
from commonMain; Android pixels, strings and stored data unchanged (except the widget fix).

**Non-Goals:** moving components or the theme to commonMain (next change); other modules' strings;
an iOS screen; changing any token, component or translation.

## Decisions

### D1. Compose Multiplatform 1.12.2 through a convention plugin
`org.jetbrains.compose` 1.12.2: built on Jetpack Compose 1.12.1, which is what the app's BOM
2026.09.00 resolves to, so Android's Compose doesn't move (1.13.0, the latest, would pull Compose
1.13 under the BOM). CMP and the BOM are upgraded together from now on. The Compose compiler stays
the Kotlin plugin at 2.4.21. New `naveenapps.plugin.kmp.compose`, applied after
`naveenapps.plugin.kmp.library`: Compose compiler plugin, `org.jetbrains.compose`,
`compose.resources { publicResClass = true; packageOfResClass = "<namespace>.resources";
generateResClass = always }`, `components-resources` and `runtime` in commonMain.
`KmpLibraryConfigPlugin` turns `androidResources` on when `src/commonMain/composeResources` exists
(AGP's KMP plugin needs it to package them). On Android, Compose Multiplatform artifacts resolve to
the androidx ones, so the app keeps one Compose; the BOM stays the source of androidx versions, and
a version clash shows in `assembleDebug`.

*Alternatives:* the plugin in each module's build file (repeats settings 20 times in Phase 3);
JetBrains' `compose` BOM only, without the Gradle plugin (no resource generation).

### D2. core:designsystem becomes the multiplatform module
`naveenapps.plugin.kmp.library` + `naveenapps.plugin.kmp.compose` + `naveenapps.plugin.di`; the
namespace stays `com.naveenapps.expensemanager.core.designsystem`. Kotlin `src/main/kotlin` →
`src/androidMain/kotlin` (unchanged code), the manifest to `src/androidMain`, tests to
`src/androidHostTest`, screenshots stay in `src/test/screenshots` → `src/androidHostTest/screenshots`
(paths updated in the tests). Roborazzi's system properties and the 2 GB heap move to the
`testAndroidHostTest` task. Android-only dependencies (androidx Compose BOM, Accompanist, Vico,
Coil, icons-extended, core:common, core:model) go to `androidMain`.

*Alternative:* a separate `core:resources` module (decided against 3 Dec: one more module to
retire when the components move).

### D3. Resources in `commonMain/composeResources`
- Strings: `values*/strings.xml` copied as they are (same names, same qualifiers: `values-ar` …
  `values-zh`), except `error_save_failed` and `error_delete_failed`: feature view models send them
  as `@StringRes Int` through event types shared with the features' own strings, so they move to
  core:common's `res` with every translation (decided 3 Dec) instead of changing five features'
  events now. Compose resources unescape `\'` and format `%1$s` like Android; `StringResourcesTest`
  pins it.
- Drawables: the 55 vector XMLs, same file names (`drawable/`). Inter: `font/inter_variable.ttf`.
- Roboto: deleted.
- Code: `stringResource(R.string.x)` → `stringResource(Res.string.x)`,
  `painterResource(R.drawable.x)` → `painterResource(Res.drawable.x)` (both
  `org.jetbrains.compose.resources`), in the module and the 22 outside files. Lint: the
  design-system checks don't flag `org.jetbrains.compose.resources` (not Material).
- Language switch: on Android, Compose resources read the locale from the composition's
  `Configuration`, which `AppCompatDelegate.setApplicationLocales` updates; the phone test checks a
  live switch.

*Alternatives:* keep Android `R` until the components move (then the next change does both at
once, which this split avoids); copying strings into a Kotlin table (loses translators' files).

### D4. The theme library inlined
- `EmFont.kt` (androidMain now, commonMain next change): `interFamily()` builds the `FontFamily`
  from `Res.font.inter_variable` with the weights and variation settings the library used, and
  `naveenAppsTypography()` the same `Typography` values (read from the 1.0.7 artifact). It's
  `@Composable` because Compose resources load fonts in composition.
- `SystemBarsEffect(isDarkTheme, colorScheme)` (androidMain): the library's status/navigation bar
  colours and light-icon flags, same calls.
- `ExpenseManagerTheme` uses `BaseTheme` (androidMain) instead of `NaveenAppsTheme`. The library's
  outer colour scheme only reaches the system bars (the app's own `MaterialTheme` replaces it), so
  `BaseTheme` keeps just its `surface` (light white, dark `#1A1D23`) and Material's default
  `surfaceContainer`, as the library had them.
- The dependency is removed. What it exported, at the versions the app resolved with it (read from
  the 1.4.35 debug APK), is declared where it's used: core:designsystem `api` material3 1.4.0,
  foundation, animation, ui-util (BOM 1.12.1) and icons-extended 1.7.8 (pinned; not in the BOM);
  `androidx.navigation:navigation-compose` 2.9.7 in core:navigation (`api`, it's in its API) and
  `:app` (the catalog's unused 2.10.2 would have upgraded it); `runtime-tracing` in `:app`. Unused
  ones are dropped: runtime-livedata, material3-window-size-class, metrics-performance.
- Screenshot tests verify the result is pixel-identical; a difference is fixed in code, never
  re-recorded.

*Alternative:* port the library to KMP and publish 1.1.0 (decided against 3 Dec).

### D5. Icon names resolve in shared code
`fun emIconFor(storedName: String): DrawableResource` (commonMain): takes the part after the last
`/` (so `flight` and `<pkg>:drawable/flight` both give `flight`), looks it up in
`Res.allDrawableResources`, falls back to `Res.drawable.account_balance`. The picker's list becomes
`List<DrawableResource>` and it reports the plain name (`DrawableResource` key). `Context.getDrawable`
is deleted.
- Stored data: existing rows are untouched and keep resolving. New picks are plain names, which
  older versions resolve through `getIdentifier` too, so rolling back loses nothing.

*Alternatives:* keep writing the qualified name (needs the Android resource package in shared
code, and iOS would write an Android string); migrate existing rows to plain names (a data
migration for no gain, since reading both is one line).

### D6. Widget icons generated from the same files
`:app` registers `generateWidgetIcons` (Copy): `core/designsystem/src/commonMain/composeResources/
drawable/*.xml` → `build/generated/widgetIcons/res/drawable/`, added as a generated res source
folder of the main source set. `iconResForName(name)` uses the same rule as D5 (part after the last
`/`), then a `when` over the app's own `R.drawable` for all 49 picker icons (which include every
default-data icon; before, 35 were mapped and the rest showed a wallet). One generated name exists
elsewhere: core:notification's `account_balance_wallet`, byte-identical, so the app's copy
overriding it changes nothing (checked 3 Dec). `WidgetIconsTest` (app, JVM) checks every icon of the
picker and the default data maps to a drawable other than the wallet fallback.

*Alternative:* a hand-kept copy with a test (decided against 3 Dec); drawing Compose resources to
bitmaps for Glance (more code, more memory in the widget process).

## Risks / Trade-offs

- **Compose resources don't load in Robolectric host tests** → the screenshot tests and the new
  tests run there first (group 2/4 verify); if needed, the tests install the Android context for
  the resource reader before composing.
- **Typography copied from bytecode differs slightly** → `ComponentGalleryScreenshotTest` and
  `TokenGalleryScreenshotTest` verify pixel equality; differences are fixed in code.
- **CMP pulls a different androidx Compose than the BOM** → CMP 1.12.2 matches BOM 2026.09.00
  (Compose 1.12.1); the catalog comment ties the two, and the screenshots check nothing moved.
- **A leaked dependency is missing somewhere** → compile errors in `assembleDebug`; each is
  declared in the module that uses it.
- **A translation reads differently through Compose resources** → `StringResourcesTest` compares
  every string in every language with what Android's resources return.
- **A stored icon name doesn't resolve** → `EmIconNamesTest` covers the default data, every picker
  icon in both forms and unknown names.

## Migration Plan

1. Build convention (D1).
2. Module conversion without resource changes (D2); screenshots identical.
3. Theme inlined (D4); screenshots identical.
4. Resources moved and references switched; icon names (D3, D5).
5. Widget icons (D6); What's new.
6. Docs; final verification with a phone test.

**Rollback:** revert the commits; stored data stays readable by both versions (D5).

## Found while applying (3 Dec, groups 4–7)

- Compose Multiplatform's vector parser rejects Android resource references: 49 drawables used
  `android:fillColor="@android:color/black"` and the screenshot tests failed with "Invalid color
  value". They now use `#FF000000` (the same colour; every user tints them anyway).
- Compose resources don't unescape `\'`: `StringResourcesTest` read "can\'t". The 4 escaped
  apostrophes in the composeResources strings are now plain (these files aren't compiled by aapt).
- `no_account_available` holds `\\n` in all 16 languages, as the Android strings did (a literal
  backslash-n); left as is, listed as a follow-up in the roadmap.
- Release bundle: 14 561 717 bytes, about 160 KB more than the 14 399 396 baseline instead of ~1 MB
  less. The six Roboto fonts are gone (Inter is the only font, 875 KB in composeResources) and R8
  strips the generated countries constant; the rest is likely Coil 3 (change 17), the Compose
  resources runtime and the composeResources assets (~1.0 MB) next to the widget's Android copy of
  the icons. The baseline's build wasn't recorded; accepted on 3 Dec without a file-by-file
  comparison.
- A colour-parsing crash seen in Crashlytics (3 Dec) was set aside; not reproduced locally.
