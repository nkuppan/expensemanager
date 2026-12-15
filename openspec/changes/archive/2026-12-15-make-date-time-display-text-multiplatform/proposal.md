# Proposal: make-date-time-display-text-multiplatform

## Why

Phase 3, change 20a (decided 14 Dec: 20 splits into 20a, the date and time text, and 20b, the
navigation interface). Goal behind it: the add/edit transaction form in shared code (change 21).

Every date and time people read (screens, CSV/PDF export) follows Settings → Date format / Time
format through `toDisplayDate()`, `toDisplayTime()`, `dayKeyToDisplayDate()`, `displayTimeOf()` and
`isDisplay24Hour()` in core:common's `DateTimeDisplay.kt`. core:common is Android-only
(`SimpleDateFormat`, `Context`, Android's `DateFormat.is24HourFormat`), so no shared screen can show
a date: the form's date and time fields and `TransactionItem` (the last design-system component
held back by this, see change 19b) can't move.

Decided 14 Dec: **platform formatters.** The rules move to shared code in core:settings (where the
format setting already lives); each platform formats with its own formatter (Android
`SimpleDateFormat` as today, iOS `NSDateFormatter`), so month names and AM/PM come from the OS in
every language.

## What Changes

- **core:settings `commonMain`, package `…core.settings.display`:** `DateTimeDisplaySettings`
  (current formats as a `StateFlow`, `isLoaded`, `set()` for tests and previews, `bind()` that
  takes the formats `Flow`, a scope and a "system uses 24-hour clock" function), and the display
  functions with today's names and parameters: `Instant.toDisplayDate`, `LocalDate.toDisplayDate`,
  `String.dayKeyToDisplayDate`, `Instant.toDisplayTime`, `displayTimeOf`, `isDisplay24Hour`.
- **One platform hook:** `internal expect fun formatDateTime(epochMillis, pattern, localeTag?, timeZoneId?)`
  (`localeTag` null = the current language, numeric patterns pass `"en-US"` as today's `Locale.US`;
  `timeZoneId` null = the device's zone, which the app always uses; tests pass `"UTC"`), plus
  `expect fun systemUses24HourClock()` for iOS's default (Android passes its own from `Context`
  at `bind()`, as today).
  - Android `actual`: today's `ThreadSafeDateFormat` logic (per-thread `SimpleDateFormat`, the
    device zone, `Locale.getDefault()` or `Locale.US`).
  - iOS `actual`: `NSDateFormatter` with the same pattern, `NSLocale.currentLocale` or `en_US_POSIX`,
    the system time zone; a new formatter per call (not thread-safe to share).
- **core:common keeps its API:** its `DateTimeDisplay.kt` functions and `DateTimeDisplaySettings`
  forward to core:settings (one line each), so no caller changes. `Date.toDisplayDate` (takes
  `java.util.Date`) stays Android-only.
- **`TransactionItem` moves to core:designsystem `commonMain`:** `dayKeyToDisplayDate` from
  core:settings, and `getColorValue` replaced by `parseColorIntOr(black)` (same fallback for an
  empty or unparseable colour). Its preview goes to `androidMain`.
- **Tests:** `DateTimeDisplayContractTest` (core:settings `commonTest`, JVM and iOS simulator)
  pins each format's output in English and a 24-hour/12-hour case; core:common's existing
  `DateTimeDisplayTest` (all formats, Arabic month names with Western digits, system 24-hour)
  stays unchanged and must pass, proving Android's text is unchanged.

## Impact

- User-visible: **none** on Android (same formatter, same patterns, same locales).
- Modules: core:settings (sources, iOS `actual`, tests), core:common (`DateTimeDisplay.kt` becomes
  forwarding), core:designsystem (`TransactionItem` to `commonMain`, `getColorValue` replacement,
  depends on core:settings), CLAUDE.md (locale-sensitive code section).
- iOS: dates and times in the user's formats; the language is the device's (in-app language
  switching on iOS is a later change).
- Stored data: untouched. Day keys and stored formats keep using core:foundation's fixed formats.
- Release size: expected within ±50 KB of the 19b bundle (14,654,599 bytes).

## Rollback

Revert this change's commits on `main`. Nothing stored changes, so a release containing it can be
rolled back without data loss.

## Out of scope

Navigation (20b). In-app language switching on iOS. `DateRangeText` (period labels in core:common;
moves with the date filter's screen). The form itself (21).
