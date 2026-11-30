# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build the debug APK
./gradlew assembleDebug

# Install debug build on a connected device/emulator
./gradlew installDebug

# Build the release bundle (what CI runs)
./gradlew --no-configuration-cache bundleRelease

# Run all unit tests across every module
./gradlew test

# Run unit tests for a single module (e.g. core:data)
./gradlew :core:data:testDebugUnitTest

# Run a single test class/method within a module
./gradlew :core:data:testDebugUnitTest --tests "com.naveenapps.expensemanager.core.data.repository.CategoryRepositoryImplTest"
./gradlew :core:data:testDebugUnitTest --tests "*.CategoryRepositoryImplTest.someTestMethod"

# Run instrumented tests (needed for Room migration tests, which live in core/database/src/androidDeviceTest)
./gradlew :core:database:connectedAndroidDeviceTest

# Unit test coverage (Jacoco) — per module, this is the task CI runs (`unit-test` job)
./gradlew debugCoverage
# Aggregated report across all modules, defined in the root build.gradle.kts
./gradlew allDebugCoverage

# Lint / format (Spotless + ktlint, applied to every .kt/.kts/.xml file)
./gradlew spotlessCheck
./gradlew spotlessApply

# Kotlin Multiplatform modules (core:foundation, core:model, core:repository, core:domain, core:datastore, core:database, core:settings, core:data, :shared):
# tests on the JVM and the iOS simulator (needs a Mac with Xcode). This is what CI's `shared-ios` job runs;
# the KMP modules have no debugCoverage task.
./gradlew :core:foundation:allTests :core:model:allTests :core:repository:allTests :core:domain:allTests :core:datastore:allTests :core:database:allTests :core:settings:allTests :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64

# iOS smoke app (XcodeGen; `brew install xcodegen` once). The .xcodeproj is generated, not committed.
cd iosApp && xcodegen
xcodebuild -project ExpenseManagerSmoke.xcodeproj -scheme ExpenseManagerSmoke -destination 'generic/platform=iOS Simulator' build
```

Room schema changes are hand-written migrations (see "Database" below) validated by instrumented tests under `core/database/src/androidDeviceTest/.../database/Migration<N>To<N+1>Test.kt` — these require `connectedAndroidDeviceTest`, not the plain `test` task.

## Git hooks

`.githooks/pre-push` runs `./gradlew spotlessApply` before every push. If it reformats files, it commits them as "Apply spotless formatting" and stops the push; run `git push` again. Files with uncommitted changes are formatted but not committed. Gradle sets `core.hooksPath` to `.githooks` on sync (not on CI). Skip once with `SKIP_SPOTLESS_HOOK=1 git push`.

## Architecture

This is a multi-module Clean Architecture Android app (single-Activity, 100% Kotlin/Compose). The module graph enforces a strict one-way dependency direction; when adding code, respect these boundaries rather than reaching "up" a layer:

- **`app`** — application entry point, single Activity (`MainActivity`), Koin bootstrap, the root Compose `NavHost`, app-lock/biometric gating, in-app update check.
- **`core:foundation`** — Kotlin Multiplatform (Android + iOS), pure Kotlin only: `AppCoroutineDispatchers`, stored/matched date keys and period bounds (`DateKeys.kt`), date/time edit and scheduling helpers (`InstantTime.kt`). Package `com.naveenapps.expensemanager.core.foundation`. No Android, no `java.*`; `core:common` re-exports it with `api`.
- **`core:model`** — plain domain models shared everywhere. Kotlin Multiplatform (Android + iOS): sources in `src/commonMain`, no Android, no `java.*`. Includes the debt ledger's milli-unit maths (`toMilli`/`milliToDouble` in `Debt.kt`), pure Kotlin and pinned against `BigDecimal` by `MilliAmountsEquivalenceTest`.
- **`core:repository`** — repository *interfaces* only (e.g. `CategoryRepository`, `SettingsRepository`, `FeedbackRepository`), plus the analytics helpers (`AnalyticsEvents`, `AnalyticsHelpers`, `AnalyticsPrivacy`). Kotlin Multiplatform (Android + iOS): sources in `src/commonMain`. Feature and domain code depends on these, never on `core:data` directly.
- **`core:domain`** — use cases (one class per operation, `operator fun invoke()`), grouped by feature under `usecase/<feature>/`, each with a matching `di/<Feature>UseCaseModule.kt`. Kotlin Multiplatform (Android + iOS): sources in `src/commonMain`, no `core:common`. Tests that must also run on iOS (receipt parsing, recurring schedules, debt ledger, budget status) live in `src/commonTest` (`kotlin.test`; no commas in backtick test names, Kotlin/Native rejects them); Mockito/Truth tests in `src/androidHostTest`.
- **`shared`** — Kotlin Multiplatform umbrella module: builds the one static iOS framework, `Shared`, that the iOS app links. It holds only Swift entry points that delegate to the shared modules (e.g. `ReceiptReader.read(text)`), taking and returning plain values (strings, numbers, lists, epoch millis; no default arguments, no `Instant` or model enums). No business logic, and no Android module depends on it.
- **`iosApp/`** — throwaway SwiftUI smoke app (one screen that runs the shared receipt parser), generated by XcodeGen from `iosApp/project.yml`; its pre-build step runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode`. Phase 3 replaces it with the real iOS app.
- **`core:data`** — repository *implementations*, Koin DI module definitions (`di/KoinRepositoryModule.kt`, `di/KoinActivityModule.kt`), mappers between Room entities and domain models (`mappers/*Mappers.kt`). Kotlin Multiplatform: repositories that only use the database, the settings stores and other shared modules (accounts, budgets, categories, currency, debts, recurring, reminder time, settings, transactions), the mappers and DTOs are `src/commonMain`; everything that needs Android (Firebase, `Context`, resources and `countries.json` in `src/androidMain/res`/`assets`, files, share, images, locale and theme, backup, export) and the Koin modules are `src/androidMain`. A new repository goes in `commonMain` unless it needs an Android API; then put the API behind an interface first or keep it in `androidMain`. Tests: Robolectric/JVM in `src/androidHostTest`, `RepositoryRoundTripTest` on a real iOS database in `src/iosTest`.
- **`core:database`** — Room 3 database, DAOs, entities, and all schema migrations (`DatabaseMigrations.kt`, `exportSchema = true`). Kotlin Multiplatform: everything Room is in `src/commonMain` (shared with iOS); `src/androidMain` holds the Koin module and `PendingDatabaseRestore`, `src/iosMain` the iOS database (`createExpenseManagerDatabase`).
- **`core:datastore`** — Jetpack DataStore Preferences wrappers, one class per concern (e.g. `FeedbackDataStore`, `ThemeDataStore`), all backed by a single shared `DataStore<Preferences>` instance. Kotlin Multiplatform: the store classes are in `src/commonMain` (shared with iOS); `src/androidMain` only holds the Koin module with the `Context.preferencesDataStore` delegates (files `files/datastore/expense_manager_app_data_store.preferences_pb` and the never-backed-up `expense_manager_device_local.preferences_pb`; keep their names, they're in the backup rules), and `src/iosMain` creates the files under Application Support/datastore/ (`createDataStore`). Never rename a preference key or change its type: stored settings must keep reading. JSON in a preference (the insight history) uses kotlinx.serialization.
- **`core:navigation`** — the navigation abstraction described below (`AppComposeNavigator`, `ExpenseManagerScreens`).
- **`core:designsystem`** — shared Compose components/theme (`SettingRow`, `AppCardView`, `DeleteDialogItem`, `SettingsSection`, etc.) used by every feature module instead of hand-rolled UI.
- **`core:common`**, **`core:testing`**, **`core:notification`** — Android-only utilities/extensions (resources, `Context` helpers, display formatters, the Koin dispatcher module), test fixtures (`FakeConstants.kt`) and notification scheduling respectively.
- **`core:settings`** — number formatting for amounts (`NumberFormatRepository`: display, editing, parsing) and its setting (`NumberFormatType`, DataStore file `expense_manager_settings`, key `number_format_type`). Kotlin Multiplatform: the rules (`NumberFormatRepositoryImpl`), the setting and its store are `src/commonMain`; only the locale's symbols are platform code, behind `LocaleNumberFormats` (`java.text` in `src/androidMain`, `NSNumberFormatter` in `src/iosMain`, where `createNumberFormatRepository()` builds it). The formatter reads the current locale on every call (`currentLocaleNumberFormats()`), so amounts follow an in-app language switch; never capture a `Locale` once in a singleton. `NumberFormatContractTest` (`commonTest`) pins the behaviour on the JVM and the iOS simulator; add cases there.
- **`feature:*`** (account, analysis, budget, category, country, currency, dashboard, export, filter, language, onboarding, reminder, settings, theme, transaction, about) — one module per user-facing feature. Each follows the same internal shape: `<Screen>.kt` (Compose), `<Screen>ViewModel.kt`, `<Screen>State.kt`, `<Screen>Action.kt`, optionally `<Screen>Event.kt`, and `di/<Feature>ViewModelModule.kt`.

Module wiring for a new feature module always applies the same convention plugins (defined in `build-logic/convention`): `naveenapps.plugin.android.feature`, `naveenapps.plugin.kotlin.basic`, `naveenapps.plugin.compose`, `naveenapps.plugin.di`. Other convention plugin ids: `naveenapps.plugin.android.library`, `naveenapps.plugin.android.app`, `naveenapps.plugin.room` (Room 3 + KSP and the schema directory; in a multiplatform module, apply it after `naveenapps.plugin.kmp.library`: it runs Room for Android and both iOS targets, links `-lsqlite3` and gives the device tests the schemas), and `naveenapps.plugin.kmp.library` for Kotlin Multiplatform modules (Android target through AGP 9's `com.android.kotlin.multiplatform.library`, plus `iosArm64` and `iosSimulatorArm64`; common tests run with `./gradlew :<module>:allTests` on a Mac, and `./gradlew test` runs their Android host tests; a module with `src/androidDeviceTest` gets instrumented tests, run with `connectedAndroidDeviceTest`). `MIN_SDK`/`TARGET_SDK`/`COMPILE_SDK` are defined once in `AndroidConfigExt.kt` and applied everywhere via these plugins — don't hardcode SDK versions in a module's own `build.gradle.kts`.

### Dependency injection (Koin)

DI is Koin, organized **per layer and per feature**, never one giant module:

- Each feature module exposes `di/<Feature>ViewModelModule.kt`; all of them are aggregated into one `ViewModelModule` in `app/.../di/ViewModelModule.kt` via `includes(...)`.
- Core layers each expose their own module (`RepositoryModule`, `UseCaseModule`, `DatabaseModule`, `DatastoreModule`, `NavigationModule`, `NotificationModule`, `AppModule`, `ActivityModule`).
- Koin itself is started from a Jetpack **App Startup** `Initializer` (`app/.../initializer/KoinInitializer.kt`), not from `Application.onCreate()`.
- Most repositories are app-scoped singletons (`single<XxxRepository> { XxxRepositoryImpl(...) }` in `KoinRepositoryModule.kt`). Anything that genuinely needs an `Activity` (sharing, in-app review/update, biometric-adjacent flows) is registered in `KoinActivityModule.kt` using `activityScope { scoped<XxxRepository> { ... } }` and reached from Compose via `ActivityComponentProvider` (see `MainActivity`'s `AndroidScopeComponent` implementation). Don't add Activity-dependent logic to an app-scoped singleton — it won't have a live `Activity` reference.

### Navigation (Compose Navigation, single-Activity)

There is exactly one `NavHost`, created once in `MainScreen.kt` and populated by `HomePageNavHostContainer` / `expenseManagerNavigation()` in `app/.../ui/HomeScreen.kt`. Routes are type-safe: `ExpenseManagerScreens` is a sealed class of `@Serializable` `data object`/`data class` routes (in `core:navigation`), matched with `composable<ExpenseManagerScreens.Xxx> { ... }` — there is no string-based route table to keep in sync.

ViewModels never touch `NavController` directly. They depend on the abstract `AppComposeNavigator` (`navigate(route)`, `popBackStack()`, `navigateBackWithResult(...)`, etc.), which emits `NavigationCommand`s onto a `SharedFlow`. A single `LaunchedEffect` in `MainScreen` (`composeNavigator.handleNavigationCommands(navHostController)`) is the only place that actually calls into `NavController`. This keeps navigation testable and keeps feature modules decoupled from `core:navigation`'s Android Navigation dependency specifics.

Two distinct navigation patterns coexist, and it matters which one a given screen should use:
- **Multi-page (back-stack) navigation** — the default. Every screen except Home (account/category/budget/transaction create-edit screens, Settings, Export, etc.) is its own `composable<Route>` destination, pushed/popped via `AppComposeNavigator`. Each gets its own back-stack entry, system back button, and (if edited) `SavedStateHandle`-based args.
- **Single-page tab navigation** — `ExpenseManagerScreens.Home` is *one* back-stack entry. Inside it, `HomeScreen()` (in `app/.../ui/HomeScreen.kt`) owns a `HomeViewModel`-held `HomeScreenBottomBarItems` enum and switches between `DashboardScreen`/`AnalysisScreen`/`TransactionListScreen`/`CategoryTransactionTabScreen` via a plain `when` over local state — no new back-stack entry is created when switching bottom-nav tabs, and the custom `BackHandler` returns to the Home tab before falling through to `activity.finish()`. Use this pattern for tabs that should feel like siblings of one screen, not the stack pattern for anything that should be independently back-navigable.

### MVI-flavored MVVM (used by every screen, no exceptions)

Every screen follows the same State/Action/ViewModel triad:
- `<Screen>State.kt` — an immutable `data class` (often `@Stable`) holding everything the Composable needs to render; no logic.
- `<Screen>Action.kt` — a `sealed class` of user intents (`data object`s for no-arg actions, `data class`es for parameterized ones), e.g. `ShowDeleteDialog`, `SelectAccount(val account: Account)`.
- `<Screen>ViewModel.kt` — holds `MutableStateFlow<State>` privately, exposes it as `val state = _state.asStateFlow()`, and has a single public entry point `fun processAction(action: Action)` that `when`-matches every action to a private handler function. State is only ever changed via `_state.update { it.copy(...) }`.
- One-off, non-persistent effects (navigation is the exception — that goes through `AppComposeNavigator` directly; this is for things like "trigger the Play Store rate flow" or "show a snackbar") use a `Channel<Event>` + `receiveAsFlow()`, consumed in the Composable via `ObserveAsEvents(viewModel.event) { ... }` (see `SettingsScreen`/`SettingEvent` for the canonical example).
- Composables are split into a public entry point (`fun XScreen(viewModel: XViewModel = koinViewModel())`) that collects state and wires `viewModel::processAction`, and a private, stateless `XScreenContent(state, onAction)` that does the actual rendering and is what gets previewed/tested. Keep new screens split the same way rather than mixing ViewModel access into the rendering composable.

When a screen needs an Activity-scoped dependency (e.g. `ShareRepository`, `BackupRepository`), it's passed as a constructor parameter to the public composable, sourced from `ActivityComponentProvider` at the `NavGraphBuilder.expenseManagerNavigation()` call site — not injected into the ViewModel via `koinViewModel()`, since Activity-scoped instances aren't visible in the app-level Koin graph ViewModels are resolved from.

### Database

Room 3 (`androidx.room3`, Kotlin Multiplatform) with each platform's own SQLite through a driver: `AndroidSQLiteDriver` (the framework SQLite) on Android, `NativeSQLiteDriver` (the system SQLite) on iOS. Both build through the one shared `RoomDatabase.Builder.configure(driver)` in `DatabaseBuilder.kt` (driver, `Dispatchers.IO`, `ALL_MIGRATIONS`); only the file location differs (Android: `Context.getDatabasePath`; iOS: `<Application Support>/databases/`). `ExpenseManagerDatabase` carries `@ConstructedBy(ExpenseManagerDatabaseConstructor::class)`; Room's compiler writes the `actual object` for every target. The file and version are the constants `DATABASE_NAME` and `DATABASE_VERSION` in `ExpenseManagerDatabase.kt`. Room 3 names: `@ColumnTypeConverter(s)` (not `@TypeConverter`), `@Relation(parentColumns = [...], entityColumns = [...])`, `suspend fun migrate`, `suspend clearAllTables()`. Hand-written migrations in `core/database/src/commonMain/.../DatabaseMigrations.kt` (never destructive/auto migrations), `exportSchema = true`, schemas in `core/database/schemas`. Every schema change needs:
- a new `MIGRATION_N_N+1` that overrides `suspend fun migrate(connection: SQLiteConnection)` (`connection.execSQL`; bound values through `prepare` + `bindText`/`bindLong` + `step`; never `SupportSQLiteDatabase`), added to `ALL_MIGRATIONS`;
- `DATABASE_VERSION` bumped, and `latestVersion` in `MigrationFullChainTest` with it (pinned on purpose);
- an index for every foreign-key column (`indices = [Index(value = ["<column>"])]`, the migration using Room's `createSql` from the new schema JSON). Room's compiler reports no warnings for core:database; treat a new one as something to fix, not to ignore;
- an instrumented test `core/database/src/androidDeviceTest/.../Migration<N>To<N+1>Test.kt` with the driver-based `MigrationTestHelper` (`file`, `AndroidSQLiteDriver()`, `ExpenseManagerDatabase::class`). Its `createDatabase`/`runMigrationsAndValidate` are `suspend`, so each test is `fun …() = runBlocking<Unit> { … }`. Delete `TEST_DB` in `@Before` (the helper reuses the file), read through `connection.query(...)` (`BufferedCursor.kt`, Cursor-style calls), and set `PRAGMA foreign_keys = ON` when it tests cascades. See `Migration4To5Test.kt` for the pattern: schema-shape assertions, backfill assertions, and an "other tables untouched" assertion;
- the pinned SQL re-recorded deliberately: `MigrationSqlTest` (`commonTest`, runs on the JVM and the iOS simulator) compares every statement the migrations run with `src/commonTest/resources/migration-sql.golden.txt`, compiled in as a constant by `generateMigrationSqlGolden`. Re-record with `./gradlew :core:database:testAndroidHostTest -PrecordMigrationSql=true`, run the tests again, and review the diff of the golden file.

The migration tests run on Android only: a new iOS install starts at the current version, and the golden test covers the migrations' SQL on iOS. `DatabaseRoundTripTest` (`iosTest`) checks a real file on the simulator. Any module whose iOS binaries link core:database (tests included, and later the `:shared` framework) needs `linkerOpts("-lsqlite3")`: `naveenapps.plugin.room` adds it for core:database, core:data adds it in its build file. No code outside core:database touches `openHelper` or SupportSQLite on the Room database (Room 3 has none): use `useReaderConnection`/`useWriterConnection` (see `BackupRepositoryImpl.snapshotDatabase`). `PendingDatabaseRestore` (Android) validates a staged backup file with Android's own `SQLiteDatabase` before Room opens it.


### Backups — the file format is shared and pinned

Backup files have three layouts, all of which every version must keep restoring: a plain SQLite database (the oldest), the built-in key (AES-128-GCM, PBKDF2-HMAC-SHA1 with the fixed password, salt = nonce: `[int32 nonceSize][nonce][ciphertext+tag]`), and a user passphrase (`"EMB2"` + salt, AES-256-GCM, PBKDF2-HMAC-SHA256, 120 000 iterations). Inside is a zip of `database.sqlite3` and `files/<category_images|account_images|transaction_attachments>/<name>` (format 2), or the bare database (format 1). The format lives in core:data `commonMain/…/backup/`: `BackupFormat` (`encode`/`decode`/`addPassphrase`/`userVersion`, the `BackupException` reasons and the zip-slip rule), `BackupCipher` (cryptography-kotlin: javax.crypto on Android, CryptoKit/CommonCrypto on iOS), `ZipCodec` (with `RawDeflate`: java.util.zip on Android, zlib on iOS). Files, the database snapshot, restore staging (`PendingDatabaseRestore`) and logging are platform code (`BackupRepositoryImpl`, `BackupArchive` on Android).
- `src/commonTest/resources/backup-fixtures/` are backups recorded with the previous implementation (`src/legacyBackup/…/Legacy*`, pinned; never edit them). `BackupFormatTest` must decode them on the JVM and the iOS simulator. Re-record (`./gradlew :core:data:testAndroidHostTest -PrecordBackupFixtures=true`) only on purpose, never to make a failing test pass.
- Any change to the format must still decode every fixture, keep `BackupLegacyCompatibilityTest` (older app versions read new backups) and the device test `BackupCompatibilityTest` (`./gradlew :core:data:connectedAndroidDeviceTest`) green.
- Crypto tests on the JVM call `prepareCryptoForTest()` first: Robolectric leaves Conscrypt installed JVM-wide, which breaks javax.crypto in plain tests.
### Export — the report and the PDF layout are shared, Android output is pinned

CSV and PDF exports render one report. core:data `commonMain/…/export/`: `ExportReportBuilder` makes an `ExportReport` (title, the five summary rows, the ten columns, one `ExportRow` per transaction with its signed amount) from the transactions and the platform's `ExportText` (labels, dates, times, amounts, enum and category names — on Android `AndroidExportText`: `R.string`, core:common's date helpers, `%.2f` in the current locale). `CsvWriter` writes it exactly as opencsv did (every field quoted, `""`, `\n`, UTF-8, no BOM; `toCsvSafeText` on the free-text columns). `PdfLayout` lays it out on A4 landscape pages as drawing steps (`PdfOp` text/rect/line, top-left origin) measured by a platform `PdfTextMeasurer`; `AndroidPdfRenderer` draws them on `PdfDocument`, `IosPdfRenderer` with CoreGraphics/CoreText (no UIKit). File handling (picked URI, cache `exports` folder, FileProvider) is Android code in `BaseExportStrategy`.
- `src/legacyExport/…/Legacy*ExportStrategy` are the previous exporters, pinned (only a `Clock` was injected); never edit them. `CsvLegacyEquivalenceTest` (same CSV bytes in several locales) and the device test `PdfLegacyEquivalenceTest` (same PDF pixels, `./gradlew :core:data:connectedAndroidDeviceTest`) must stay green; a deliberate change to the output (columns, amount format, layout) removes or updates them in the same change, with release notes.
- Keep `PdfLayout`'s numbers and the order of its float arithmetic as they are unless the PDF is meant to change; the pixel test catches even sub-point shifts.
- Export test transactions live in `src/exportTestData/` (compiled into `commonTest` and the device tests, which don't see `commonTest`).

### Locale-sensitive code — read before touching `DateUtils.kt` or anything persisted as text

The app supports switching its display language at runtime (`AppCompatDelegate.setApplicationLocales`, wired in `feature:language` + `LocaleRepositoryImpl`), which means `Locale.getDefault()` is no longer stable across the app's lifetime. `core/common/.../utils/DateUtils.kt` distinguishes two kinds of formatters and documents this at the top of the file: formatters used only for one-way **display** text may follow `Locale.getDefault()`; formatters for values that get **persisted and later parsed back or used as matching keys** (e.g. `Budget.selectedMonth`) must be pinned to a fixed `Locale` (`Locale.ENGLISH`/`Locale.US`), or a locale switch can make previously-saved data unparseable. Full dates and times that people read (screens, notifications, CSV/PDF exports) follow Settings → Date format / Time format: use `toDisplayDate()` / `toDisplayTime()` / `displayTimeOf()` / `String.dayKeyToDisplayDate()` from `core/common/.../utils/DateTimeDisplay.kt`, and `isDisplay24Hour()` for time pickers. The setting (`DateFormatType` / `TimeFormatType`, stored by name in `expense_manager_settings`, keys `date_format_type` / `time_format_type`; never rename an entry) is in core:settings; `DateTimeDisplaySettings.bind` (AppInitializer) keeps it current and the splash screen waits for it. Never use these for keys or anything parsed back: day keys stay `dd/MM/yyyy` (`toDayKey`, `toCompleteDateWithDate`), and `TransactionUiItem.date` is a day key that `TransactionItem` formats for display. View models that build date text ahead of drawing should combine `DateTimeDisplaySettings.current`. The export equivalence tests pin the legacy output with `LONG_MONTH_DAY_YEAR` + `TWENTY_FOUR_HOUR`. The same display-vs-storage-key split applies to category names: built-in categories carry a `titleResId` (resolved via `stringResource` for display) alongside the original English `name` (the immutable stored/matching value); only categories with a null `titleResId` are user-created/renamed and safe to treat as arbitrary free text.

## Release notes ("What's new") — keep them current

Every release that changes something users notice gets "What's new" notes, written as soon as the previous version ships:

- The version in `version.properties` is the one live on Play. The **next** release is that version + 1 patch (the "Release to Beta" workflow bumps it). After a release goes out, add the notes for the next version while making the first user-visible change for it.
- Add a `whats_new_<x_y_z>` string-array to `feature/dashboard/src/main/res/values*/strings.xml` in all 16 languages, newest array first, and put a `WhatsNewRelease(version = "x.y.z", releasedOn = …)` entry at the top of `feature/dashboard/.../notifications/WhatsNewReleases.kt`. The bell then shows a dot for everyone who updates.
- Use the same lines, prefixed with "• ", in `app/src/main/play/release-notes/<locale>/default.txt` (17 folders, en-US and en-IN share English; Play's limit is 500 characters per language).
- Keep it to 3–5 short, user-facing highlights (features and visible fixes, not refactors). Update the list as more big changes land before the release.
- `./gradlew checkReleaseNotes` (also run by `bumpVersion` in CI) warns when the version has no notes or the Play notes don't match.

## GitHub releases — the APK comes from Play

Every release tag gets an APK on its GitHub release, for people who don't use Play. "Play Store - Release to Beta" calls `.github/workflows/github_release_attach_apk.yml` after creating the tag: `.github/scripts/download_universal_apk.py` downloads the universal APK that Play generated from the uploaded bundle (Play Developer API `generatedapks`, service account `GOOGLE_PLAY_SERVICE_ACCOUNT_BASE64`) and attaches it as `expense-manager-<version>.apk` with a `.sha256`. Don't build that APK in CI with the upload key instead: Play signs installs with the app signing key, so a CI-signed APK couldn't update a Play install or be updated by one. Run the workflow by hand (version input) to attach or replace the APK of an existing release. The app must never download or install updates itself (Play policy); GitHub installs get no in-app update prompt, which `MainActivity` handles quietly.

## Design system — features never use Material directly

Plan and rationale: the "Expense Manager — Design System Plan" doc (Claude project). All 5 phases are done: every feature module and `:app` use only `Em*` components (exceptions: `ExperimentalMaterial3Api` opt-ins and the Glance widget, which suppresses the design-system lint checks). The four lint checks are **errors**, and CI's `design-system` job runs `:lint-rules:test`, `lintDebug` and the screenshot verify.

Components (package `core.designsystem.em`): `EmText`/`EmAmountText`, `EmSectionHeader`, `EmCard`/`EmGroupedList`/`emGroupedItems`, `EmListItem`/`EmSettingItem`/`EmIconTile`/`EmDivider`, `EmButton`/`EmIconButton`, `EmTopBar`/`EmScaffold`, `EmBottomSheet`/`EmConfirm`/`EmSelectionSheet`/`EmSelectableItem`, `EmEmptyState`, `EmIcon`, `EmChip`/`EmChipRow`/`EmSegmented`, `EmTextField`, `EmSwitch`/`EmCheckbox`/`EmRadio`, `EmLoading`/`EmProgress`, `EmFab` (Add only), `EmBottomActionBar` (form Save), `EmFitText`, `EmPreviews` (use instead of the library's AppPreviewsLightAndDarkMode), `emColorOf` (legacy colour-resource bridge), and `EmSnackbarHostState`/`EmSnackbarResult`/`EmSnackbarDuration` type aliases. Pick-one-of-few = a row with `EmSettingTrailing.Value` opening `EmSelectionSheet`, not a dropdown. Fields: `EmTextField` (`selectAllOnFocus` for pre-filled values), `EmAmountField` (decimal), `EmPickerField` (read-only, opens a picker), `EmSearchField` + `EmNoSearchResults`. `EmSegmented` is the animated pill (index or generic `options/selected/label` form); `EmModalSheet` is the bare sheet for pickers that lay out their own lists. Light-theme primary/income is #0B7A46 (AA contrast); the brand #0F9D5B is only for decoration. All are shown in `gallery/ComponentGallery.kt`. The old `AppCardView`, `SettingRow`, `SettingsSection`, `DashboardWidgetTitle`, `DeleteDialogItem`, `EmptyItem` and `ExpenseManagerTopAppBar` are deleted; their replacements are `EmCard` (`position = EmCardPosition.of(index, items)` for grouped lists, `selected` for pickers), `EmSettingItem`, `EmSection`, `EmSectionHeader(onViewAllClick)`, `EmDeleteConfirm`, `EmEmptyState` (keeps the "EmptyItem" test tag) and `EmTopBar`. Also: `EmTabs`, `EmNavigationBar`/`EmNavigationBarItem`, `EmOverflowMenu`/`EmMenuItem`, `EmText(role = EmTextRole.Code)` for monospace.

1. **Tokens come from `EmTheme`** (`core/designsystem/.../theme`): `EmTheme.colors` (Material scheme + income/expense/transfer/debt/warning/budget*), `EmTheme.type` (roles: display, screenTitle, sectionTitle, itemTitle, body, supporting, label, overline, amountLarge/Medium/Small), `EmTheme.spacing` (xxs 2, xs 4, sm 8, md 12, lg 16, xl 24, xxl 32, xxxl 48), `EmTheme.shapes` (xs 4, sm 8, md 12, lg 16, xl 28, pill, sheet), `EmTheme.icons` (sm 16, md 20, lg 24, tile 40, hero 72), `EmTheme.elevation`, `EmTheme.motion`, `EmTheme.alpha`.
2. **Features and `:app` use `Em*` components from `core:designsystem` only.** No `androidx.compose.material3.*` or `com.naveenapps.designsystem.*` imports outside `core:designsystem` (allowed: `foundation.layout`, `Modifier`, state APIs, `Icons`, `ExperimentalMaterial3Api`). If a component is missing, add it to `core:designsystem` with light+dark previews; never a local copy in the feature.
3. **No raw style values in features:** no `.sp`, `FontWeight`, `Color(0x…)`, `Color.White/Black`, `colorResource`, `RoundedCornerShape`/`CircleShape`, ad-hoc `.copy(alpha = …)`; spacing through `EmTheme.spacing`. Exception: the Glance widget (`app/.../widget`), which can't read Compose themes.
4. **One pattern per job:** destructive confirm = bottom sheet; form save = sticky bottom action bar (FAB only for "Add"); one section header; one empty state.
4b. **Text scale (keep screens consistent):**
   - Full-screen list rows (transactions, accounts, categories, budgets, debts, recurring): title `ItemTitle` (16 Medium), secondary `Supporting` (12), amount `EmAmountText` (Medium, 16).
   - Compact rows inside Home cards (accounts strip, category legend, upcoming): title `Body` (14), amount `EmAmountText(size = Small)` (14).
   - Card figures: one `EmAmountText(size = Large)` (28) for a card's main number; `Medium` (16) for figures in tiles. Never 22 or 14 for an amount.
   - Section headers only via `EmSectionHeader` (11 sp caps); its "View all" / "Add new" action uses the same style. Empty states only via `EmEmptyState` (title 16 Medium).
5. Enforced by `:lint-rules` (`RawMaterialUsage`, `HardcodedTextStyle`, `HardcodedColor`, `HardcodedShape`), all errors. Never add design-system entries to a `lint-baseline.xml`; fix the code instead.
6. Screenshot tests (Roborazzi, `core:designsystem`): `./gradlew :core:designsystem:testDebugUnitTest -Proborazzi.test.record=true` to record, `-Proborazzi.test.verify=true` to check. Re-record and commit the images when a token or component changes on purpose.

## Kotlin Multiplatform readiness — keep shared layers platform-neutral

An iOS app is being built with Kotlin Multiplatform + Compose Multiplatform on the branch `feature/kmp-migration`, one OpenSpec change at a time (`openspec/`: `config.yaml` holds the rules, `specs/` the current behaviour, `changes/` the change in progress). Plan and progress: the "KMP migration roadmap" doc (Claude project). New code must not add work to that migration:

- **Kotlin Multiplatform modules** (`core:foundation`, `core:model`, `core:repository`, `core:domain`, `core:datastore`, `core:database`, `core:settings`, `core:data`, `shared`) depend only on other multiplatform modules and on libraries that publish iOS artifacts, never on `core:common` or another Android-only module. Their `commonMain` can't use `java.*`/`android.*` at all (the iOS compile fails).
- **`core:model`, `core:repository`, `core:domain` use no JVM/Android APIs**: no `java.*`, `javax.*`, `android.*`, `androidx.*` (except the Compose `@Stable`/`@Immutable` annotations, `androidx.annotation`, `androidx.collection`), Gson, `org.json` or Firebase. Allowed: Kotlin stdlib, kotlinx (coroutines, serialization, datetime), Koin. Enforced by the iOS compile of these multiplatform modules, which also catches JVM calls that need no import (`System.currentTimeMillis()`, `javaClass`, `Class<*>`, `Math.*`, `KotlinNullPointerException`); there is no lint check for it any more. CI's `shared-ios` job (macOS) compiles and tests these modules for iOS and runs their JVM tests; the Linux jobs skip Apple targets.
- **Platform types cross layer boundaries as plain values**: a Uri as its `toString()`, a file as its absolute path `String`. Convert back only in Android-only code (`core:data`, composables, `MainActivity`).
- **Shared code returns meaning, not presentation**: colours as enums (`AmountTone`, `BudgetStatus`, mapped by `emColorOf(...)`), dates as `LocalDate`/`Instant` (e.g. the chart's bucket dates, labelled in feature:analysis with `chartLabel`). No `R.*` resources or display formatting in `core:domain`.
- **Dates and times** are `kotlin.time.Instant` (a moment) and `kotlinx.datetime.LocalDate`/`TimeZone` (calendar maths) everywhere, Room entities included. Don't add `java.util.Date` or `Calendar`, and `java.time` only to build localized display text in UI code. Helpers: `DateKeys.kt` (stored/matching keys: `toMonthAndYearKey`, `toYearKey`, `toDayKey`, `toLocalDateIn`; the local-as-UTC conversion `fromLocalToUTCTimeStamp`/`fromUTCToLocalTimeStamp`) and `InstantTime.kt` (form edits and scheduling: `withDateOf`, `withTime`, `hourAndMinute`, `nextTimeOfDay`, `nextWeekdayAt`) in `core:foundation`; `InstantDisplay.kt` in `core/common/.../utils` for on-screen text (same names as the old `Date` formatters, same output). Compare dates with `toEpochMilliseconds()` when one side came from the database: `Clock.System.now()` can carry sub-millisecond precision the database drops. Stored values must stay bit-identical to what `DateConverter` writes (local wall-clock time stored as if UTC; `DateConverterTest` pins it): never swap it for a plain epoch-millis converter, or every saved date shifts by the user's UTC offset.
- **New IDs** use `kotlin.uuid.Uuid`. **JSON** is kotlinx.serialization only (`@Serializable` types; the shared `Json` from `KoinAppModule` ignores unknown keys). Gson is gone; don't add it or any other reflection-based JSON library back.
- **Anything needing `Context`, Firebase, Play services or ML Kit** sits behind an interface in `core:repository` with the implementation in `core:data` (or an Activity-scoped one, as above).
- **Room**: Room 3 in `commonMain`. DAO functions are `suspend` or return `Flow` (Room 3 allows nothing else); migrations run raw SQL on `SQLiteConnection` only.

## Analytics — never send money data

Users' money is private. No analytics event parameter or user property may carry anything about money:

- No amounts, totals, balances, prices, budget values, thresholds or percentages of a budget.
- Not even whether an amount was entered or found (no `has_amount` / `found_amount` style flags, no "amount" in field lists).
- No free text either: notes, payee names, account / category names, search text.

Allowed: counts and buckets of things (transactions, accounts, categories), choices (type, period, setting values), timings, booleans about features (reminder on, has a budget), error class names.

`AnalyticsPrivacy` (core:repository) drops any parameter or user property whose name looks like money, as a safety net. Don't work around it by renaming; if it blocks something, the data shouldn't be sent. Keep `claude/analytics-tracking-plan.md` in the Expense Manager project in step when events change.
