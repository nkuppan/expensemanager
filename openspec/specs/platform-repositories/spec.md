# platform-repositories Specification

## Purpose

The small platform repositories behind shared use cases: the country list decoded by shared code from the same countries.json on every platform, week counts computed by shared code from each platform's week rules, and device details on iOS.

## Requirements

### Requirement: Countries come from the same file on every platform
The country list SHALL be decoded by shared code from `countries.json`: Android reads its asset,
iOS a constant generated from the same file at build time.

#### Scenario: The constant matches the file
- **WHEN** `CountriesJsonConstantTest` compares the generated constant with `src/androidMain/assets/countries.json`
- **THEN** they are equal

#### Scenario: Countries on iOS
- **WHEN** `IosKoinGraphTest` reads the countries through `GetCountriesUseCase` on the simulator
- **THEN** it gets 245 countries (the file's 246 minus Gambia, which has no currency and is skipped as on Android), and a region guess of "IN" preselects INR

### Requirement: Week counts follow the platform's week rules
The number of weeks in a month and in a year SHALL be computed by shared code from the device's
time zone and the platform's first day of the week and minimal days in the first week, giving the
same numbers as `java.util.Calendar` on Android.

#### Scenario: Same as Calendar
- **WHEN** `WeekCountEquivalenceTest` compares `weeksInMonth` and `weeksInYear` with `GregorianCalendar.getActualMaximum` for every month of 1990–2100 and every pair of first weekday and minimal days
- **THEN** they are equal

#### Scenario: Same as Calendar in real locales
- **WHEN** the Android repository and `Calendar.getInstance(locale)` are compared for en_US, en_GB, de_DE, fr_FR, ar_SA, ja_JP and hi_IN
- **THEN** they are equal

### Requirement: Device properties on iOS
On iOS the device name, brand, OS version and app version SHALL be filled from Foundation and the
system, and the region guess SHALL be the region setting only, with source `locale`.

#### Scenario: Device details on the simulator
- **WHEN** `IosPlatformRepositoriesTest` reads the device properties
- **THEN** the device name, brand and OS version are not empty, and every region guess has a two-letter code and source `locale`

### Requirement: iOS placeholders for Android-only services
Until Phase 4, iOS SHALL bind analytics, feedback, budget alerts, shared receipts and image
storage to placeholders that send nothing, ask for nothing and store nothing on disk, so shared
ViewModels resolve.

#### Scenario: The form's ViewModel resolves on iOS
- **WHEN** `IosKoinGraphTest` runs on the iOS simulator
- **THEN** `TransactionCreateViewModel` resolves
