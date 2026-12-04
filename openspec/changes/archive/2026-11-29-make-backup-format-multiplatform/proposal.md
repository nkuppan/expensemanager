# Proposal: make-backup-format-multiplatform

## Why

Decision 27 Nov: backups are cross-platform. A backup made on Android must restore on iOS and the
other way round, and every backup Android users already made must still restore.

The backup format is already platform-neutral (AES-GCM, PBKDF2, a zip), but the code that reads
and writes it is Android-only:
- `BackupCipher` uses `javax.crypto` and `java.nio.ByteBuffer`;
- `BackupArchive` uses `java.util.zip` and `java.io.File`;
- `BackupRepositoryImpl` uses `Context`, `Uri` and `android.util.Log`.

Today's tests only round-trip through that same code. Nothing pins the bytes old versions wrote,
so a rewrite could quietly stop reading existing backups.

Decisions 29 Nov:
- cryptography-kotlin for the encryption;
- a small shared zip codec;
- the file format kept exactly as it is;
- iOS gets the format and tests now, and its backup screens and restore flow in Phase 4.

## What Changes

- **Pinning first.**
  - Today's `BackupCipher` and `BackupArchive` are copied unchanged into `androidHostTest` as
    `LegacyBackupCipher` and `LegacyBackupArchive`, kept as the reference implementation.
  - A recording test uses them to write fixed backup files (fixtures) into
    `src/commonTest/resources/backup-fixtures/`:
    - a format-2 zip (database plus images) with the built-in key;
    - the same with a passphrase that has non-ASCII characters;
    - a format-1 bare database with the built-in key;
    - a plain `.sqlite3` file.
  - The fixtures are compiled into `commonTest` as constants, the same way change 8 did with the
    golden SQL, so the iOS simulator can read them.
- **Shared backup format in `core:data` `commonMain`:**
  - `BackupCipher` on cryptography-kotlin (`cryptography-core` + `cryptography-provider-optimal`;
    the JDK provider on Android, CryptoKit and CommonCrypto on iOS). Same layouts, key
    derivations and parameters.
  - `ZipCodec`: a minimal zip reader and writer with deflate, CRC-32 and the central directory.
    Compression is per platform: `java.util.zip.Deflater`/`Inflater` on Android, zlib on iOS.
  - `BackupFormat`: `encode(contents, passphrase)` and `decode(bytes, passphrase)`. It detects the
    layout (plain SQLite, `EMB2` passphrase, built-in key), unwraps format 1 and 2, checks the
    SQLite header, reads `user_version`, and keeps the zip-slip rules for image entries.
- **Android wiring:** `BackupRepositoryImpl` uses `BackupFormat`. File access (filesDir images,
  content URIs, the database snapshot, `PendingDatabaseRestore`, logging) stays in
  `androidMain`, with the same restore checks and `BackupException` reasons.
- **Tests:**
  - **`BackupFormatTest`** (`commonTest`, JVM and simulator): every fixture decodes to the
    expected database and images. The test also covers round trips for each layout, a wrong
    passphrase, a missing passphrase, a tampered file, random bytes, an archive without a
    database, path-traversal entries, and a "newer version" database.
  - **JVM only:** new backups decode with the legacy code, and zips written by the shared codec
    read back with `java.util.zip`, so older app versions can restore backups made by this one.
  - **On a phone (`androidDeviceTest`):** the same old-vs-new check with Android's own crypto
    providers, including the non-ASCII passphrase.
- **Docs:** CLAUDE.md (the backup format and its fixtures) and the roadmap.

**User-visible impact:** none. Backups and restores behave exactly as before, and files from
every earlier version restore.

## Capabilities

### New Capabilities
- `backup-format`: the backup file layouts, which platforms read and write them, and what a
  restore accepts.

### Modified Capabilities
None.

## Impact

- **core/data:**
  - `commonMain/…/backup/` (`BackupCipher`, `ZipCodec`, `BackupFormat`, header helpers);
  - `androidMain` (`BackupRepositoryImpl`, the file helpers left of `BackupArchive`, the
    `java.util.zip` deflate);
  - `iosMain` (zlib deflate);
  - tests in `commonTest`, `androidHostTest` (legacy copies, cross checks, fixture recording)
    and `androidDeviceTest` (new);
  - the build file (cryptography-kotlin, the fixture-constant task).
- **gradle/libs.versions.toml:** cryptography-kotlin.
- **Docs:** CLAUDE.md and the roadmap.
- **Not in scope:**
  - iOS backup/restore screens, file picker, snapshot and restore staging (Phase 4);
  - automatic backup (`AutoBackupRepositoryImpl`, `AutoBackupFiles`), which stays Android;
  - a logger interface, since all logging stays in `androidMain`;
  - export (change 13).

**Rollback:** revert the change's commits on `feature/kmp-migration`. The format is unchanged, so
backups made with this change restore on builds without it.
