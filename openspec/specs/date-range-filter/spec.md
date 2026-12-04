# date-range-filter Specification

## Purpose

The period filter (Today, This week, This month, This year, All, Custom): which dates each period covers, how moving forward and back works, what's stored, and that the shared model is data only while each platform's UI builds the labels. Shared by Android and iOS.

## Requirements

### Requirement: What each period covers
The filter SHALL give `[start, end)` in epoch milliseconds at the device's time zone: TODAY the
current day; THIS_WEEK the week from the most recent Sunday (today when it's Sunday) for seven days;
THIS_MONTH and THIS_YEAR the current month and year; ALL `[0, Long.MAX_VALUE]`; CUSTOM the stored
range.

#### Scenario: The week on every weekday
- **WHEN** `DateRangesTest` computes THIS_WEEK for each day from Sunday 6 Dec 2026 to Saturday 12 Dec 2026
- **THEN** every result starts on Sunday 6 Dec and ends on Sunday 13 Dec, on the Android host and the iOS simulator

#### Scenario: Unchanged apart from Sundays
- **WHEN** `DateRangeEquivalenceTest` compares the ranges and group types with the previous implementation at fixed instants in four time zones
- **THEN** they are equal, except THIS_WEEK on Sundays

### Requirement: Navigation and storage are unchanged
Moving forward or back SHALL shift the shown range by one period of its type and keep it until the
type is set again; the filter type and the custom range SHALL be stored in the same keys as before.

#### Scenario: Moving back a month
- **WHEN** THIS_MONTH is selected in November 2026 and the range is moved back
- **THEN** the range is October 2026 until another type is selected

### Requirement: The platform's UI builds the text
`DateRangeModel` SHALL hold only the type and the range. On Android, `DateRangeText` SHALL build the
same name and description as before this change.

#### Scenario: Same labels as before
- **WHEN** `DateRangeEquivalenceTest` compares the previous name and description with `DateRangeText` for every type, custom ranges within a month, across months and across years, in `en`, `de`, `ar` and `ja`
- **THEN** they are equal

### Requirement: The date-range use cases run on iOS
The date-range use cases and the use cases built on them SHALL resolve in the iOS graph.

#### Scenario: Filtering on iOS
- **WHEN** `IosKoinGraphTest` sets THIS_MONTH, adds an expense today and queries `GetTransactionWithFilterUseCase`, then moves back a month and queries again
- **THEN** the first query returns the expense and the second doesn't
