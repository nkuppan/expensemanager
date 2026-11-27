# Tasks: make-backup-format-multiplatform

## 1. Pin today's format (design D1)

- [x] 1.1 `gradle/libs.versions.toml`: `cryptography-core` and `cryptography-provider-optimal` (0.6.0); check that the resolved Kotlin and coroutines versions don't change (stop and ask if they do)
- [x] 1.2 Copy `BackupCipher.kt` and `BackupArchive.kt` verbatim into `androidHostTest` as `LegacyBackupCipher` / `LegacyBackupArchive` (renamed, `internal`, marked as the pinned reference)
- [x] 1.3 `BackupFixtureRecording` (androidHostTest, only with `-PrecordBackupFixtures=true`): writes `builtin-key.bin`, `passphrase.bin` (passphrase `Pässwörd 🔐 ключ`), `format1-builtin-key.bin`, `plain.sqlite3` and `fixtures.txt` (expected SHA-256 of database and images) into `src/commonTest/resources/backup-fixtures/` with the legacy code
- [x] 1.4 `core/data/build.gradle.kts`: `generateBackupFixtures` turns the fixture files into Base64 constants in a generated commonTest source directory (as change 8's golden SQL); lint tasks depend on it
- [x] 1.5 Verify: `./gradlew :core:data:testAndroidHostTest -PrecordBackupFixtures=true > build-log.txt 2>&1` writes the fixtures; then `./gradlew :core:data:testAndroidHostTest assembleDebug spotlessCheck >> build-log.txt 2>&1` is green; the fixture files are committed with this group

## 2. Shared format on Android (design D2–D6)

- [x] 2.1 `commonMain/…/backup/BackupCipher.kt` on cryptography-kotlin (both layouts, same parameters; big-endian helpers); `SqliteHeader.kt` (`isSqliteDatabase`, `userVersion`)
- [x] 2.2 `ZipCodec` (writer, central-directory reader, CRC-32) and `expect object RawDeflate`; `actual` with `java.util.zip.Deflater/Inflater(nowrap)` in androidMain
- [x] 2.3 `BackupFormat` (`encode`, `decode`, `addPassphrase`, `userVersion`) with today's `BackupException` reasons and the image-entry rule
- [x] 2.4 `BackupRepositoryImpl` uses `BackupFormat`; `BackupArchive` (androidMain) keeps only listing and extracting image files; the old androidMain `BackupCipher` is removed
- [x] 2.5 Tests: `BackupFormatTest` (commonTest: fixtures decode to `fixtures.txt`; round trips per layout; wrong/missing passphrase; tampered; random; no database; path traversal; `userVersion`); JVM cross checks (shared → legacy decode for both keys; `ZipInputStream` reads shared zips; legacy → shared already covered by the fixtures); existing backup tests adapted to the new APIs with the same assertions
- [x] 2.6 `BackupCompatibilityTest` (core:data androidDeviceTest): legacy ↔ shared on the phone for the built-in key and the non-ASCII passphrase; the fixtures decode
- [x] 2.7 Verify: `./gradlew :core:data:testAndroidHostTest assembleDebug spotlessCheck > build-log.txt 2>&1` is green, then `./gradlew :core:data:connectedAndroidDeviceTest >> build-log.txt 2>&1` passes

## 3. iOS (design D3)

- [x] 3.1 `RawDeflate` `actual` in iosMain with zlib (`platform.zlib`, raw deflate, `windowBits = -15`)
- [x] 3.2 Verify: `./gradlew :core:data:allTests > build-log.txt 2>&1`: `BackupFormatTest` passes on `iosSimulatorArm64` (every Android-made fixture decodes on iOS) and on the Android host

## 4. Docs

- [x] 4.1 CLAUDE.md: the backup format (three layouts, shared `BackupFormat`, fixtures that must never be re-recorded except on purpose, where file access lives)
- [x] 4.2 Update `claude/kmp-migration-roadmap.md` (change 12; change 13 next)

## 5. Final verification

- [x] 5.1 Full Android build: `./gradlew assembleDebug test lintDebug spotlessCheck --continue > build-log.txt 2>&1` ends with BUILD SUCCESSFUL
- [x] 5.2 Release build (R8): `./gradlew --no-configuration-cache bundleRelease >> build-log.txt 2>&1` succeeds
- [x] 5.3 iOS: `allTests` for every shared module passes
- [x] 5.4 Smoke test on an Android device: with the previous build, make a backup without and one with a passphrase; install this build over it; restore both (data and images back); make new backups (with and without a passphrase) and restore them; restore an older backup file if you have one (e.g. from before 1.4.30); add a passphrase to an existing backup (protect) and restore it
- [x] 5.5 `openspec validate make-backup-format-multiplatform --strict` passes; then archive the change
