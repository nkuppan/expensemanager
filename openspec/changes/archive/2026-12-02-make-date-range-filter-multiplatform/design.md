# Design: make-date-range-filter-multiplatform

## Context

- `DateRangeFilterRepositoryImpl` (core:data androidMain) holds: the stored filter type and custom
  range (`DateRangeDataStore`, unchanged); an in-memory `isNavigated` flag (moving forward/back
  keeps the moved range until the type is set again); the current range per type; the group type
  for charts; and the display text (`name` from `R.string`, `description` from core:common's
  `toCompleteDate`/`toMonthAndYear`/`toYear`/`toDate`/`toDateAndMonth`).
- Ranges are `[start, end)` in epoch milliseconds of the device's time zone (`atStartOfDayIn`),
  from core:common functions that only use kotlinx-datetime. ALL is `[0, Long.MAX_VALUE]`, CUSTOM
  defaults to `[now, now]`.
- Text users: `DashboardViewModel` ("This month (November 2026)"), `ExportViewModel` (description,
  or "All"), `FilterViewModel` (description, or the name for ALL), `DateFilterView` (name and
  description for every type, from `GetAllDateRangeUseCase`).
- `MoveDateRangeForward/BackwardUseCase` (shared) read `dateRanges` only.

## Goals / Non-Goals

**Goals:** one shared implementation; identical ranges, navigation, group types and text on
Android except the Sunday fix; the date-range use cases on iOS.

**Non-Goals:** iOS text (Phase 3); following the region's first day of the week; using the user's
date format setting in these labels (they keep today's formatters).

## Decisions

### D1. Pin today's behaviour
`LegacyDateRangeFilterRepositoryImpl` (`src/legacyDateRange/kotlin`, compiled into androidHostTest
only) is today's class with `now: () -> Instant` and `timeZone` injected into the range functions
it calls (copied alongside as private functions), nothing else changed. `DateRangeEquivalenceTest`
(Robolectric) compares, for TODAY/THIS_WEEK/THIS_MONTH/THIS_YEAR/ALL/CUSTOM at fixed instants
(every weekday of one week, month and year boundaries, a DST change) in `UTC`, `Asia/Kolkata`,
`America/New_York`, `Europe/Berlin`:
- the ranges and group types (THIS_WEEK on Sundays excepted, checked in D3);
- the text: legacy `name`/`description` against `DateRangeText` for the new model, in `en`, `de`,
  `ar`, `ja`, including stored custom ranges within a month, across months and across years, and
  navigated ranges.

*Alternative:* golden strings. Dates and locales multiply; comparing with the old code is exact.

### D2. Data only, text in the UI layer
```kotlin
data class DateRangeModel(val type: DateRangeType, val dateRanges: List<Long>)   // core:model

interface DateRangeFilterRepository {
    suspend fun getAllDateRanges(): Resource<List<DateRangeModel>>
    fun getDateRangeFilterType(): Flow<DateRangeType>
    fun getDateRangeTimeFrame(): Flow<List<Long>?>
    suspend fun setDateRangeFilterType(dateRangeType: DateRangeType): Resource<Boolean>
    suspend fun getDateRangeModel(dateRangeType: DateRangeType): DateRangeModel
    suspend fun setDateRanges(dateRanges: List<Instant>): Resource<Boolean>
    suspend fun getTransactionGroupType(dateRangeType: DateRangeType): GroupType
}

// core:common (Android)
object DateRangeText {
    fun name(context: Context, type: DateRangeType): String
    fun description(range: DateRangeModel): String   // "" for ALL
}
```
- `DateRangeText.description` is the old `getDateRangeName`, moved verbatim.
- View models that built `UiText`/strings from `name`/`description` call `DateRangeText` (they
  already have a `Context` or build `UiText.StringResource` for the name).
- The six strings (`today`, `this_week`, `this_month`, `this_year`, `custom`, `all_time`) move from
  core:data to core:common in all 16 languages; core:data no longer needs them.

*Alternative:* a platform `DateRangeText` interface inside the shared repository (like export's
`ExportText`): no UI changes, but iOS would need strings now. Rejected 1 Dec.

### D3. The week starts on the most recent Sunday, today included
`startOfWeek = today.minus(today.dayOfWeek.isoDayNumber % 7, DAY)`: Monday–Saturday unchanged,
Sunday now 0 days back. `DateRangesTest` (core:foundation commonTest, JVM and iOS) checks every
weekday of a week, month/year starts, and a DST week in `America/New_York`.
Moving forward/back by a week is unchanged (`plus/minus 1 WEEK`).

### D4. The shared repository
- Same logic, in core:data commonMain, with `clock` and `timeZone` parameters (defaults:
  `Clock.System`, `TimeZone.currentSystemDefault()`); `@Volatile` from `kotlin.concurrent`.
- `GetDateRangeByTypeUseCase` → `getDateRangeModel`; Move use cases unchanged apart from the call.
- Registered in `SharedRepositoryModule`; removed from Android's `RepositoryModule`.

### D5. iOS
`IosKoinGraphTest` adds the newly resolvable use cases to its must-resolve list and a round trip:
set THIS_MONTH, add an expense today, `GetTransactionWithFilterUseCase` returns it; move back one
month, it doesn't. The smoke app is unchanged.

## Risks / Trade-offs

- **Text differs from before** → D1 compares every type and range kind in four locales with the
  old code.
- **Time zone handling changes** → the functions keep `atStartOfDayIn(timeZone)`; D1 covers four
  zones and a DST change; tests inject the zone instead of relying on the machine's.
- **Something else read `name`/`description`** → the field removal fails the compile everywhere it's
  used; the full build in final verification covers all modules.
- **Duplicate string names** (`today`, `custom` also exist in feature:export / feature:filter) →
  same values today; resource merging keeps working; the move doesn't change them.

## Migration Plan

1. Pin: legacy copy, `DateRangeEquivalenceTest` against the current code (green before any change).
2. Ranges to core:foundation with the Sunday fix; `DateRangesTest`.
3. Model, interface, shared repository, Koin; `DateRangeText` and strings; the four UI users;
   the equivalence test switched to the new code.
4. iOS graph list and round trip.
5. Release notes, docs; final verification with a phone test.

**Rollback:** revert the commits; nothing stored changes.

## Found while applying

- The legacy copy compiled against the real interface and model; once `DateRangeModel` lost its
  labels it got its own `LegacyDateRangeModel` and stopped implementing the interface (its logic is
  untouched). Its string resources now come from core:common (the strings moved there).
- A fifth label user, `AnalysisScreenViewModel`, was missed by the first search; the compile caught
  it. It now holds the `DateRangeModel` and the screen builds the label, as Home does.
- `FilterViewModel` keeps the dates only; the screen shows the "All time" name, which needs a
  `Context`. Export only needs the dates (`DateRangeText.description` takes no `Context`).
- core:common now depends on core:model (`DateRangeText` labels `DateRangeModel`).
- `GetTransactionWithFilterUseCase` shares one query and replays its last list for 5 s, so the iOS
  round trip waits for the expected list instead of taking the first one.
- iOS use cases that don't resolve went from 32 to 12 (theme, locale, country, export, averages).
- `checkReleaseNotes` warns until the release workflow bumps `version.properties` to 1.4.35: it
  compares the Play files with the version that's live.
