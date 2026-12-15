# Design: make-backup-format-multiplatform

## Context

- **Three layouts are read today:**
  1. **Plain SQLite** (`SQLite format 3\0`): the oldest unencrypted backups.
  2. **Built-in key:**
     - layout `[int32 BE nonceSize][nonce][ciphertext ‖ 128-bit tag]`;
     - AES-128-GCM, with the key from PBKDF2-HMAC-SHA1 of the fixed password `YOUR_SECRET_PASSWORD`,
       salt = the nonce, 65,536 iterations;
     - compatible with `de.raphaelebner:roomdatabasebackup`, which wrote 12-byte nonces; 12–15
       are accepted on read.
  3. **Passphrase (`EMB2`):**
     - layout `["EMB2"][salt 16][int32 BE nonceSize][nonce][ciphertext ‖ tag]`;
     - AES-256-GCM, with PBKDF2-HMAC-SHA256 at 120,000 iterations.
- **The decrypted payload** is either a zip (format 2: `database.sqlite3` plus
  `files/<category_images|account_images|transaction_attachments>/<name>`) or the bare database
  (format 1).
- **Restore checks:**
  - the SQLite header;
  - `user_version` ≤ `DATABASE_VERSION` and ≥ `OLDEST_RESTORABLE_VERSION`;
  - the required tables, checked by opening the file with Android's `SQLiteDatabase`;
  - then the database is staged and the images extracted under `filesDir`, never overwriting.
- **Writers today:** `java.util.zip.ZipOutputStream`, which deflates and writes sizes after the
  data in a data descriptor, and `javax.crypto`.
- **Readers in older app versions:** `ZipInputStream`. A backup made by this version must
  restore on them.

## Goals / Non-Goals

**Goals:**
- One implementation of the format, used by Android now and by iOS later.
- Every backup any version wrote keeps restoring, proven against fixed files made by today's code.
- Backups this version writes restore on older Android versions and on iOS.

**Non-Goals:**
- A new format version.
- iOS file access, snapshot or restore staging (Phase 4).
- Automatic backup.
- Changes to what a restore accepts.

## Decisions

### D1. Pin the old behaviour before replacing it
- The current `BackupCipher.kt` and `BackupArchive.kt` are copied verbatim into `androidHostTest`
  as `Legacy…`, so they're kept for testing only.
- `BackupFixtureRecording` runs only with `-PrecordBackupFixtures=true`. It writes fixture files
  with the legacy code. It uses a synthetic 4 KB "database" with a valid header and
  `user_version` 13, and two small images.
- The files are committed under `src/commonTest/resources/backup-fixtures/`, with
  `fixtures.txt` listing each file's expected database and image SHA-256s. They change only if
  re-recorded on purpose.
- A Gradle task turns them into Base64 constants in a generated `commonTest` source directory,
  so the simulator can use them; this is change 8's golden-SQL pattern.

*Alternative:* round-trip tests only, as today. They can't show that the new code reads old files.
Rejected.

### D2. cryptography-kotlin for AES-GCM, PBKDF2 and random bytes
- Dependencies: `cryptography-core` and `cryptography-provider-optimal` 0.6.0 in `commonMain`.
  The optimal provider is the JDK provider on Android and CryptoKit (AES-GCM) plus Apple
  CommonCrypto (PBKDF2) on iOS.
- **Built-in key:** `PBKDF2(SHA1, iterations 65 536, output 128 bits, salt = nonce)` over the
  password's UTF-8 bytes. Then `AES.GCM` with a 128-bit tag, the nonce as IV, and output
  ciphertext ‖ tag, the same as JCA.
- **Passphrase:** `PBKDF2(SHA256, 120 000, 256 bits, salt)` and AES-256-GCM.
- Nonces and salts come from `CryptographyRandom`.
- **Big-endian ints and magic bytes** are plain Kotlin instead of `ByteBuffer`.
- **Password bytes:** JCA's `PBKDF2WithHmacSHA1` and `PBKDF2WithHmacSHA256` encode the password as
  UTF-8. The legacy fixtures and the device test (D6) confirm that for a non-ASCII passphrase on
  Android's providers.

*Alternatives:*
- `javax.crypto` on Android plus a Swift CryptoKit wrapper on iOS: two implementations and a Swift
  part. Rejected 29 Nov.
- Android only now: iOS couldn't read any backup. Rejected 29 Nov.

### D3. A minimal shared zip codec
- **Writer:**
  - one local file header per entry, with its CRC-32, compressed and uncompressed sizes
    (no data descriptor);
  - method 8 (deflate);
  - a fixed DOS timestamp of 1980-01-01, so output only depends on the input;
  - then the central directory and its end record.
- **Reader:**
  - finds the end-of-central-directory record and walks the central directory, so the sizes
    from there are used, which also handles `ZipOutputStream`'s data descriptors;
  - supports methods 0 (stored) and 8 (deflate), and checks every CRC-32;
  - rejects ZIP64, encryption, entry counts that don't match, and offsets outside the file.
- **CRC-32:** table-based, in common code.
- **Deflate:** `expect object RawDeflate { deflate(bytes), inflate(bytes, expectedSize) }`. On
  Android, `Deflater(level, nowrap = true)` and `Inflater(nowrap = true)`. On iOS, zlib from
  `platform.zlib` with `windowBits = -15`.
- **Image entries:** `ZipCodec` doesn't decide which names are allowed; `BackupFormat` applies the
  same rule as today's `safeRelativePath`.

*Alternatives:*
- okio's zip file system: it only reads zips. Rejected.
- Uncompressed writes on iOS: bigger files, and the reader needs inflate anyway. Rejected 29 Nov.

### D4. `BackupFormat` holds the rules, platforms hold the files
```kotlin
class BackupContents(val database: ByteArray, val images: Map<String, ByteArray>) // "account_images/x.jpg"
object BackupFormat {
    suspend fun encode(contents: BackupContents, passphrase: String?): ByteArray
    suspend fun decode(bytes: ByteArray, passphrase: String?): BackupContents     // throws BackupException
    suspend fun addPassphrase(bytes: ByteArray, passphrase: String): ByteArray     // protectBackup
    fun userVersion(database: ByteArray): Int
}
```
- `decode` returns the same `BackupException` reasons `BackupRepositoryImpl` produces today:
  `PASSPHRASE_REQUIRED`, `WRONG_PASSPHRASE` and `INVALID_FILE`.
- The version-range check and the required-tables check stay in `BackupRepositoryImpl`, because
  they need `DATABASE_VERSION`/`PendingDatabaseRestore` and Android's `SQLiteDatabase`. iOS gets
  its own checks in Phase 4.
- **`BackupArchive` (androidMain)** keeps only what touches files: listing the three image folders
  under `filesDir`, and extracting without overwriting.
- **`protectBackup`** keeps today's behaviour. It wraps the decrypted payload as-is: a format-1
  database stays format 1, and a format-2 zip stays a zip.

### D5. Old readers must read new backups
- New backups have the same layouts. The zip differs in bytes from what `ZipOutputStream` wrote
  (timestamps, no data descriptors), but follows the zip specification. A JVM test checks that
  `LegacyBackupArchive.read` (`ZipInputStream`) and `LegacyBackupCipher` decode what the shared
  code writes, for both keys.

### D6. One check on a phone
`BackupCompatibilityTest` (core:data `androidDeviceTest`, so the KMP plugin turns on device tests
there) runs on the phone, where Android's crypto providers (Conscrypt/BouncyCastle) are used
instead of the desktop JDK:
- the legacy cipher encrypts and the shared code decrypts, and the other way round;
- for the built-in key and for a passphrase with non-ASCII characters (`Pässwörd 🔐 ключ`);
- and the fixtures decode.

## Risks / Trade-offs

- **CryptoKit rejects a GCM nonce longer than 12 bytes** → every known writer used 12 bytes. Longer
  nonces are still accepted on Android, and on iOS they'd fail as `INVALID_FILE`. This is noted
  in the spec.
- **PBKDF2 password encoding differs on a platform** → the fixtures with a non-ASCII passphrase are
  decoded on the JVM, the phone (D6) and the simulator.
- **A zip quirk from `ZipOutputStream`**, such as data descriptors or extra fields → the reader uses
  the central directory, the fixtures were written by `ZipOutputStream`, and the JVM tests
  cross-read in both directions.
- **Memory:** backups are built in memory, as today. The largest real backups (database plus
  images) are a few MB; the codec copies each entry about once more than `ZipOutputStream` did.
- **cryptography-kotlin needs a newer Kotlin or coroutines** → it's checked when the catalog entry
  is added in group 1. If it does, I'll stop and ask.
- **R8 strips the provider** (the JDK provider is found through `ServiceLoader`) → the library
  says its ServiceLoader use is R8-friendly; the release build in final verification and a backup
  from a release-like build on the phone check it.

## Migration Plan

1. Group 1: the legacy copies, the fixture recording, the fixtures committed, the fixture
   constants, and cryptography-kotlin in the catalog. Android is unchanged and green.
2. Group 2: the shared `BackupCipher`, `ZipCodec`, `RawDeflate` (Android) and `BackupFormat`;
   `BackupRepositoryImpl` uses them; JVM tests and cross checks; the device test.
3. Group 3: iOS `RawDeflate` (zlib); `BackupFormatTest` on the simulator.
4. Docs, then the final verification, with a backup and restore on the phone, including an old
   backup file and a passphrase backup.

**Rollback:** revert the commits. The format is unchanged, so every file stays readable by both
the old and the new code.

## Found while applying

- `java.util.Base64` in `core/data/build.gradle.kts` (the fixture generator) needs an explicit
  import; Gradle's default imports don't include it.
- ktlint rejects a comment at the end of a `when` branch; put it on its own line.
- Robolectric leaves Conscrypt installed as the first JCA provider, and cryptography-kotlin's JDK
  provider then fails on AES-GCM. JVM crypto tests call `prepareCryptoForTest()` (expect/actual,
  a no-op on iOS) before using the cipher.
- `BackupCompatibilityTest` (androidDeviceTest) needs a connected device; `connectedAndroidDeviceTest`
  fails with "No connected devices" otherwise.
- Every fixture recorded by the old Android code decoded on the iOS simulator on the first run, so
  the shared format matched byte for byte without changes.
- `bundleRelease` passed R8 without new keep rules: cryptography-kotlin's Android provider ships its
  own consumer rules.
