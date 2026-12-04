# Design: move-designsystem-components-to-common

## Context

core:designsystem is a KMP module (android, iosArm64, iosSimulatorArm64) since change 18, with
its resources in `commonMain/composeResources` and read through `Res`. Its Kotlin (58 files,
7,177 lines) is all in `androidMain`. Of the files this change moves (`theme/` 6, `em/` 19,
`gallery/` 2), only `BaseTheme.kt` (Activity window, WindowCompat, Build), `EmColorOf.kt`
(`@ColorRes`, `colorResource`) and `EmPreviews.kt` (`Configuration`) import Android APIs. The rest
use Compose foundation/ui/animation/material3, `Icons.*` and `Res`, all of which exist in Compose
Multiplatform 1.12.

## Decisions

### D1. Two changes: theme, tokens, `Em*` and galleries first
19a moves what features build on and what the screenshot tests cover; 19b moves the rest.
- *One change with a group per directory*: lost; 19b's pieces (image picker, Vico, icon picker
  ViewModel) need their own decisions and would hold the theme hostage.
- *Three or more changes*: lost; theme and `Em*` can't be split usefully (every `Em*` reads
  `EmTheme`), and each change costs a release cycle.

### D2. Android-only edges: `expect`/`actual` only where shared code calls them
- System bars: `internal expect fun SystemBarsEffect(isDarkTheme: Boolean, colorScheme:
  ColorScheme)` in `commonMain`; Android `actual` is today's `SideEffect` block moved as is;
  iOS `actual` is empty.
- `emColorOf(@ColorRes Int)` stays in `androidMain/em/EmColorOfResource.kt` (same package);
  the `AmountTone`/`BudgetStatus` overloads move. Kotlin resolves overloads across source sets,
  so callers don't change.
- `@EmPreviews` stays in `androidMain`; `ComponentGalleryPreview`/`TokenGalleryPreview` move to
  `androidMain/gallery/GalleryPreviews.kt` (they become `internal` there; they were `private`).
- Alternatives: *`expect`/`actual` for everything now* (iOS image picker, etc.): lost, that's 19b
  and needs a screen to test. *Move only files with zero Android imports*: lost, `BaseTheme`
  wraps every theme, so nothing could render on iOS.

### D3. Compose Multiplatform libraries in `commonMain`
New catalog entries `compose-mp-foundation`, `compose-mp-ui`, `compose-mp-animation`
(`composeMultiplatform` 1.12.2), `compose-mp-material3` (new version key
`composeMultiplatformMaterial3 = "1.12.0-alpha03"`, the version CMP 1.12.2 lists), and
`compose-mp-material-iconsExtended` (`1.7.3`, its last release), all `api` in core:designsystem
`commonMain` (features see them today through `androidMain` `api`). The `androidMain` `api`
entries for the androidx artifacts stay, so Android's versions are still chosen by the BOM and
the catalog.
- *Per-artifact `expect`/`actual` wrappers*: lost, pointless, CMP already maps to androidx.

### D4. Android pinned to Material 3 1.4.0
`compose-mp-material3` 1.12.0-alpha03's Android variant depends on androidx material3
1.5.0-alpha22, which would lift the Play app from 1.4.0 to an alpha. core:designsystem adds a
dependency constraint `androidx.compose.material3:material3` `strictly(libs.versions.material3)`
(1.4.0) on its Android API configuration; strict constraints travel to every consumer in the
build (features, `:app`). Shared code compiles for Android against 1.4.0, so a 1.5-only API used
in `commonMain` fails the Android compile.
- *Take the alpha on Android*: lost (decided 4 Dec); main ships to Play.
- *Wait for a stable CMP material3*: lost; blocks Phase 3 with no date.
- Risk: JetBrains' Android variant may call 1.5-only APIs at run time → it only re-exports the
  androidx artifact (no code of its own on Android); checked by `:app:dependencyInsight` and the
  phone test.

### D5. Icons from JetBrains `material-icons-extended`
Same `androidx.compose.material.icons.*` packages, so no call site changes. On Android it
resolves to androidx 1.7.3, and Gradle picks the 1.7.8 the app already declares.
- *Generate ImageVectors for the ~140 icons used*: lost; large one-off diff for a frozen
  library that resolves to the same classes.
- *Vector XMLs in `composeResources`*: lost; every `Icons.*` call site would change.
- Risk: icons-extended is large for iOS → Kotlin/Native's dead-code elimination drops unused
  icons from the framework; checked when the iOS app lands (roadmap note).

### D6. iOS render test of the galleries
`core/designsystem/src/iosTest/.../DesignSystemGalleryRenderTest.kt` uses
`runComposeUiTest` (`org.jetbrains.compose.ui:ui-test`, `@OptIn(ExperimentalTestApi::class)`)
to render `TokenGallery` and `ComponentGallery` in `ExpenseManagerTheme(isDarkTheme = false)`
and `(true)`, and asserts known nodes exist (a section header text read through `Res`, the
`EmptyItem` tag). This catches a missing resource, font or a crash in an iOS code path.
- *Compile only*: lost; resources fail at run time, not compile time.
- *Show the gallery in the iOS shell*: lost for now; manual, no CI signal. Can be added in the
  real iOS app.
- Risk: Compose resources in Kotlin/Native tests may need the test resources copied → CMP 1.12
  supports resources in iOS tests; if the run can't find them, fix the test task's resource
  directory, not the code.

### D7. Proof that Android is unchanged
The Roborazzi screenshot tests (`TokenGallery`, `ComponentGallery`, light and dark) must pass
with `-Proborazzi.test.verify=true` and no re-recording; lint and the design-system lint rules
stay green; feature modules compile unchanged.

## Risks

- Lint's design-system checks might treat `commonMain` differently → core:designsystem is
  exempt from them; checked by `lintDebug`.
- `ExperimentalMaterial3Api` opt-ins on APIs that changed between 1.4 and 1.5 → the Android
  compile uses 1.4.0 (D4); the iOS compile uses 1.5-alpha; both run in the verify tasks.
- Screenshots differ because a `commonMain` default differs (e.g. `isSystemInDarkTheme`) → code
  is moved, not rewritten; any difference is a bug to fix, not to re-record.

## Migration and rollback

No data, no stored format. Rollback = revert the commits. Release 1.4.36 or later containing
this change can be rolled back freely.

## Found while applying

- **The Material 3 pin needs a component metadata rule (group 1).** A strict constraint declared
  in core:designsystem alone fails resolution: Gradle won't let a library's strict version beat
  another path's higher request (CMP material3 → `material3-android` → androidx material3
  1.5.0-alpha22). An `exclude` on the commonMain dependency had no effect, because it doesn't
  follow the module's redirect to `material3-android`, and version-catalog dependencies can't
  take an `exclude` anyway ("Minimal dependencies are immutable"). Final form:
  `PinAndroidMaterial3Rule` in `settings.gradle.kts` removes that one dependency from
  `org.jetbrains.compose.material3:material3-android`; the strict constraint stays as a guard.
  `:app:dependencyInsight` on `releaseRuntimeClasspath` selects 1.4.0.
- **iOS compiles against Material 3 1.5-alpha APIs (group 3).** The iOS compile warns that
  `rememberModalBottomSheetState` (used by `EmModalSheet`) is deprecated in favour of
  `rememberBottomSheetState`; Android (1.4.0) has no such warning. Left as is: the replacement
  doesn't exist in 1.4.0, so switching would break the Android compile (D4). Revisit when the pin
  is lifted.
- **Final verification (4 Dec).** Full Android build with lint (954 test results, 0 failures);
  spotless green after reordering one import in the iOS test; `bundleRelease` 14,559,994 bytes
  (1,723 below 1.4.36's 14,561,717); iOS `allTests` and framework link green; phone test in light
  and dark passed.
