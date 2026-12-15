# Proposal: make-date-range-filter-multiplatform

## Why

The period filter (Today, This week, This month, This year, All, Custom) drives most of the app:
the transaction list query (`GetTransactionWithFilterUseCase`), Home's amounts, budgets list and
detail, charts, insights, period comparison, debt activity and export. On iOS 32 use cases don't
resolve today, and almost all of them wait for `DateRangeFilterRepository`, whose implementation
is Android-only because it builds display text:
- `name` ("This month") from `R.string`, `description` ("November 2026", "Nov 01 - November 30,
  2026") from core:common's `java.text` formatters, both stored in `DateRangeModel`;
- the ranges themselves (`getTodayRange`, `getThisWeekRange`, …) are already pure kotlinx-datetime,
  in core:common.

Also, "This week" goes back `isoDayNumber` days to reach Sunday: on a Sunday that's 7 days, so on
Sundays the week shown is the previous Sunday–Saturday and today's transactions are left out.

Decisions 1 Dec:
- shared code returns data: `DateRangeModel` keeps the type and the range; an Android formatter
  builds the same strings for the four UI users; iOS needs no text yet (Phase 3 moves the
  formatter to shared UI);
- the week stays Sunday–Saturday, and on Sundays it starts today (a visible fix, with 1.4.35
  notes).

## What Changes

- **Pinning first.** The current `DateRangeFilterRepositoryImpl` is copied to a test-only
  `src/legacyDateRange/` as `LegacyDateRangeFilterRepositoryImpl` (clock and time zone injected),
  the pattern of changes 12 and 13. Tests compare the new code with it: the ranges and group types
  for every type at fixed instants and time zones, and the display text for every type and custom
  ranges in several locales. The one intended difference, "This week" on a Sunday, is asserted
  separately.
- **Ranges in core:foundation.** `getTodayRange`, `getThisWeekRange`, `getThisMonthRange`,
  `getThisYearRange` move from core:common to core:foundation (commonMain) with `now` and
  `timeZone` parameters; the week starts on the most recent Sunday, today included.
- **Shared repository.** `DateRangeFilterRepositoryImpl` moves to core:data commonMain without
  `Context`; it returns `DateRangeModel(type, dateRanges)`. The interface drops
  `getDateRangeFilterRangeName` (text) and renames `getDateRangeFilterTypeString` to
  `getDateRangeModel`. Stored values (filter type, custom range) are unchanged. The repository
  joins `SharedRepositoryModule`.
- **Android text.** `DateRangeText` (core:common) builds `name` and `description` exactly as the
  repository did (same strings, same formatters); the six strings move from core:data's resources
  to core:common's (16 languages). Dashboard, Export, Filter and the date filter sheet use it.
- **iOS.** `IosKoinGraphTest`'s must-resolve list gains the date-range use cases and what's built
  on them (transaction query, amounts, budgets list and detail, charts, insights, period
  comparison, debt activity, export transactions). Averages still need `CalendarWeeksRepository`
  (change 16).
- **Release notes 1.4.35:** "This week" includes today on Sundays (16 `strings.xml`,
  `WhatsNewReleases.kt`, 17 Play files).
- **Docs:** CLAUDE.md and the roadmap.

**User-visible impact:** on Sundays, "This week" now covers the current Sunday to Saturday
(before: the previous week). Everything else (ranges, labels, navigation, stored filter) is
unchanged.

## Capabilities

### New Capabilities
- `date-range-filter`: what each period covers, how it moves forward and back, what's stored, and
  that the text is built by the platform's UI.

### Modified Capabilities
None.

## Impact

- **core:foundation:** the range functions and their tests.
- **core:common:** range functions removed; `DateRangeText` and the six strings added.
- **core:model:** `DateRangeModel` without `name`/`description`.
- **core:repository:** `DateRangeFilterRepository` interface.
- **core:domain:** the date-range use cases use `getDateRangeModel`.
- **core:data:** the repository to commonMain, `SharedRepositoryModule`, the six strings removed,
  `src/legacyDateRange/` (test-only), tests.
- **feature:dashboard, feature:export, feature:filter:** use `DateRangeText`; previews/tests that
  build `DateRangeModel`.
- **shared:** `IosKoinGraphTest` list.
- **Release notes** (feature:dashboard, app Play files); CLAUDE.md; roadmap.

**Rollback:** revert the commits. Nothing stored changes, so a release with this change can be
rolled back without data loss.
