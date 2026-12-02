# Tasks: make-date-range-filter-multiplatform

## 1. Pin today's behaviour (design D1)

- [x] 1.1 `core/data/src/legacyDateRange/kotlin/…/LegacyDateRangeFilterRepositoryImpl.kt`: today's class with `now`/`timeZone` injected (range functions copied as private), compiled into androidHostTest only
- [x] 1.2 `DateRangeEquivalenceTest` (Robolectric): for now, compares the legacy class with the current `DateRangeFilterRepositoryImpl` (same clock and zone injected into the current one through new optional parameters) for ranges, group types, names and descriptions as in design D1; green before anything else changes
- [x] 1.3 Verify: `./gradlew :core:data:testAndroidHostTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 2. Ranges in core:foundation (design D3)

- [x] 2.1 Move `getTodayRange`, `getThisWeekRange`, `getThisMonthRange`, `getThisYearRange` to core:foundation commonMain with `now` and `timeZone` parameters; THIS_WEEK starts `isoDayNumber % 7` days back; callers updated
- [x] 2.2 `DateRangesTest` (commonTest): every weekday of 6–12 Dec 2026, month and year starts, a DST week in America/New_York; the equivalence test now expects the Sunday difference
- [x] 2.3 Verify: `./gradlew :core:foundation:allTests :core:data:testAndroidHostTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 3. Shared repository, Android text (design D2, D4)

- [x] 3.1 `DateRangeModel(type, dateRanges)`; interface without `getDateRangeFilterRangeName`, `getDateRangeFilterTypeString` → `getDateRangeModel`; use cases updated
- [x] 3.2 `DateRangeFilterRepositoryImpl` to core:data commonMain (no Context; `clock`, `timeZone`); in `SharedRepositoryModule`
- [x] 3.3 core:common `DateRangeText` (name, description moved verbatim); the six strings moved from core:data to core:common in 16 languages
- [x] 3.4 Dashboard, Export, Filter view models and `DateFilterView` use `DateRangeText`; previews and tests that build `DateRangeModel` updated
- [x] 3.5 `DateRangeEquivalenceTest` compares the legacy class with the shared repository + `DateRangeText`
- [x] 3.6 Verify: `./gradlew :app:testDebugUnitTest test assembleDebug lintDebug spotlessCheck > build-log.txt 2>&1` is green

## 4. iOS (design D5)

- [x] 4.1 `IosKoinGraphTest`: date-range use cases and those built on them in the must-resolve list; round trip (THIS_MONTH, expense today, query; move back; query)
- [x] 4.2 Verify: `./gradlew :core:foundation:allTests :core:data:allTests :shared:allTests > build-log.txt 2>&1` is green

## 5. Release notes and docs

- [x] 5.1 `whats_new_1_4_35` in 16 `strings.xml` ("This week" includes today on Sundays), `WhatsNewRelease("1.4.35", …)`, 17 Play `default.txt`; `./gradlew checkReleaseNotes`
- [x] 5.2 CLAUDE.md (date ranges in core:foundation, text via `DateRangeText`); roadmap

## 6. Final verification

- [x] 6.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 6.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds
- [x] 6.3 iOS: `allTests` for every shared module passes
- [x] 6.4 Phone test: Home, the transaction list, Export and the filter sheet show the same period labels as the previous build for Today, This week, This month, This year, All and a custom range, in English and one other language; moving forward and back works; the selected filter survives an update; on a Sunday (or with the phone's date set to one), This week includes today
- [x] 6.5 `openspec validate make-date-range-filter-multiplatform --strict` passes; then archive the change
