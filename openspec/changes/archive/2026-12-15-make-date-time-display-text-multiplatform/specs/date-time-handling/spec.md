## MODIFIED Requirements

### Requirement: Display text follows the app language
Dates shown to the user (day and month names, times, ranges) SHALL be formatted in the app's
selected language and the user's Settings → Date format / Time format, through the shared display
functions in core:settings (`…core.settings.display`), which format with the platform's own
formatter (Android `SimpleDateFormat`, iOS `NSDateFormatter`); numeric patterns SHALL use Western
digits in every language. core:common's display functions SHALL give the same text as before.

#### Scenario: Month and year in the budget title
- **WHEN** a budget for a past month is shown with the app in German
- **THEN** the month name is German

#### Scenario: Same text after the move to Instant
- **WHEN** any `Instant` display formatter formats a moment
- **THEN** the text equals what its `java.util.Date` twin gives for the same moment, zone and
  language

#### Scenario: Android text unchanged
- **WHEN** `./gradlew :core:common:testDebugUnitTest` runs `DateTimeDisplayTest` unchanged
- **THEN** every format, Arabic month names with Western digits and the system 24-hour case pass

#### Scenario: Same formats on iOS
- **WHEN** `DateTimeDisplayContractTest` runs with `./gradlew :core:settings:allTests`
- **THEN** every date format and both time formats give the same English text on the JVM and the iOS simulator
