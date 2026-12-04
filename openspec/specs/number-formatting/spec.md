# number-formatting Specification

## Purpose

How amounts are formatted for display and editing and parsed from text fields on every platform:
one shared set of rules over the platform's own locale symbols (java.text on Android,
NSNumberFormatter on iOS), the current locale on every call, and the number format setting stored
unchanged. Established by change make-core-settings-multiplatform (Phase 2).

## Requirements

### Requirement: One set of formatting rules on every platform
Amounts SHALL be formatted by one shared implementation of the rules (`NumberFormatRepositoryImpl`
in `commonMain`), with only the locale's number symbols provided per platform (`java.text` on
Android, `NSNumberFormatter` on iOS). Display uses at most two decimals; the editing format has
no grouping and no scientific notation.

#### Scenario: Same contract on Android and iOS
- **WHEN** `NumberFormatContractTest` runs through `./gradlew :core:settings:allTests`
- **THEN** it passes on the Android host and on `iosSimulatorArm64`: every value round-trips through the editing format for en-US, de-DE, fr-FR, hi-IN and ar with both settings, `formatForEditing(10_000_000.0)` is `10000000` in en-US, and `12.5` is `12,5` in de-DE

### Requirement: Parsing reads the whole input
Parsing SHALL try the locale's editing format, then a plain `.` decimal, then the locale's
grouped format, accept a result only when the whole string was read, and return null otherwise.

#### Scenario: Localized, dotted and grouped input
- **WHEN** the contract test parses `12,5`, `12.5` and `1.234,5` in de-DE, and `1,234.5` and ` 42 ` in en-US
- **THEN** it reads 12.5, 12.5, 1234.5, 1234.5 and 42.0

#### Scenario: Invalid input
- **WHEN** the contract test parses an empty string, `abc` and `12abc`
- **THEN** each returns null

### Requirement: Formatting follows the current locale
The formatter SHALL use the locale that is current when it's called, not the one at app start.
On Android, that's the app's own language (`AppCompatDelegate.getApplicationLocales()`) when one
is set, otherwise the default locale. On iOS, it's `NSLocale.currentLocale`.

#### Scenario: Locale change takes effect on the next call
- **WHEN** the contract test's locale provider switches from en-US to de-DE between two calls on the same repository
- **THEN** the second call formats `1234.5` as `1.234,5` with grouping, and parses `12,5` as 12.5

#### Scenario: In-app language switch
- **WHEN** the app language is switched to German in Settings without restarting the app
- **THEN** amounts on Home and in transaction forms use German separators right away

### Requirement: Number format setting is stored unchanged
The number format setting SHALL stay in the DataStore file `expense_manager_settings` with the
int key `number_format_type` (the enum's ordinal) on Android, and in a file of the same name
under Application Support/datastore/ on iOS.

#### Scenario: Setting survives the update
- **WHEN** the new build is installed over the previous one with the comma setting on
- **THEN** the setting is still on and amounts show grouping

#### Scenario: Store round trip on both platforms
- **WHEN** `StoreRoundTripTest` saves each `NumberFormatType` and reads it back on a temporary file
- **THEN** it reads the saved value on the Android host and on the iOS simulator, and an empty file reads `WITHOUT_ANY_SEPARATOR`
