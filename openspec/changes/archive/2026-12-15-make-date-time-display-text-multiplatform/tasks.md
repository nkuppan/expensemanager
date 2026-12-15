# Tasks: make-date-time-display-text-multiplatform

## 1. Shared display rules and the platform hook (D1, D2, D3)

- [x] 1.1 core:settings `commonMain` `display/DateTimeDisplay.kt`: `DateTimeDisplaySettings` (`current`, `isLoaded`, `set`, `bind(formats, scope, systemIs24Hour)`), `Instant.toDisplayDate`, `LocalDate.toDisplayDate`, `String.dayKeyToDisplayDate`, `Instant.toDisplayTime`, `displayTimeOf`, `isDisplay24Hour`; `internal expect fun formatDateTime(epochMillis, pattern, localeTag, timeZoneId)`, `expect fun systemUses24HourClock()`
- [x] 1.2 Android `actual`: `ThreadSafeDateFormat` logic moved unchanged; iOS `actual`: `NSDateFormatter` (`en_US_POSIX` or current locale, system zone) and the `"j"` template check
- [x] 1.3 Verify: `./gradlew :core:settings:compileKotlinIosSimulatorArm64 :core:settings:compileAndroidMain assembleDebug spotlessCheck > build-log.txt 2>&1` is green

## 2. core:common forwards; contract test (D4)

- [x] 2.1 core:common `DateTimeDisplay.kt`: functions and `DateTimeDisplaySettings` forward to core:settings; `bind(context, …)` passes Android's `is24HourFormat`; `Date.toDisplayDate` stays
- [x] 2.2 `DateTimeDisplayContractTest` (core:settings `commonTest`): every `DateFormatType` and both time formats for one fixed moment in English and UTC (through `formatDateTime`'s zone), `dayKeyToDisplayDate` with a non-key string, `displayTimeOf(14, 5)`
- [x] 2.3 Verify: `./gradlew :core:common:testDebugUnitTest :core:settings:allTests assembleDebug spotlessCheck > build-log.txt 2>&1` is green; `DateTimeDisplayTest` unchanged and passing

## 3. TransactionItem to commonMain (D5)

- [x] 3.1 core:foundation `String?.parseColorIntOr(default)`, `Int.toArgbHexString()` (what `String.format("#%08X", argb)` gives, for the transfer row's icon colour) and `COLOR_BLACK`, with common tests; `SharedHelpersEquivalenceTest` compares them with `getColorValue` (null, empty, valid, alpha, named, invalid) and `String.format`
- [x] 3.2 Move `TransactionItem` to core:designsystem `commonMain` (core:settings `dayKeyToDisplayDate`, `parseColorIntOr`, `toArgbHexString`); preview to `androidMain/…/TransactionItemPreviews.kt`; core:designsystem `commonMain` depends on core:settings
- [x] 3.3 Verify: `./gradlew :core:designsystem:testAndroidHostTest -Proborazzi.test.verify=true :core:designsystem:compileKotlinIosArm64 :core:designsystem:compileKotlinIosSimulatorArm64 assembleDebug lintDebug spotlessCheck --continue > build-log.txt 2>&1` is green, screenshots unchanged

## 4. Docs

- [x] 4.1 CLAUDE.md "Locale-sensitive code": display text lives in core:settings `display/` (shared), core:common forwards; iOS uses `NSDateFormatter`; `TransactionItem` is shared
- [x] 4.2 Roadmap (project doc): 20a done, 20b next

## 5. Final verification

- [x] 5.1 `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 5.2 `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds; bundle within ±50 KB of 14,654,599 bytes
- [x] 5.3 iOS: `./gradlew :core:settings:allTests :core:designsystem:allTests :core:data:allTests :shared:allTests :shared:linkDebugFrameworkIosSimulatorArm64 >> build-log.txt 2>&1` passes
- [x] 5.4 Phone test, English and one other language, both time formats and two date formats: transaction list and form dates and times, budget and analysis titles, reminder time, a CSV export; change the date format in Settings and see screens update; cold start shows no default-format flash
- [x] 5.5 `openspec validate make-date-time-display-text-multiplatform --strict` passes; then archive the change
