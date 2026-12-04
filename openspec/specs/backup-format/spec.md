# backup-format Specification

## Purpose

The backup file format (plain, built-in key and passphrase layouts, the zip archive with the database and images) is implemented once in shared Kotlin so Android and iOS read and write the same files, and every backup made by earlier versions keeps restoring.

## Requirements

### Requirement: Backup layouts are stable
A backup file SHALL be one of three layouts: a plain SQLite database; the built-in-key layout
`[int32 nonceSize][nonce][AES-128-GCM ciphertext ‖ tag]` (key from PBKDF2-HMAC-SHA1, 65,536
iterations, salt = nonce); or the passphrase layout `["EMB2"][salt][int32 nonceSize][nonce][AES-256-GCM
ciphertext ‖ tag]` (key from PBKDF2-HMAC-SHA256, 120,000 iterations). New backups SHALL use the
built-in-key or the passphrase layout, with a 12-byte nonce.

#### Scenario: Backups made by earlier versions decode
- **WHEN** `BackupFormatTest` decodes the fixtures recorded with the previous Android implementation (built-in key, passphrase with non-ASCII characters, format 1, plain SQLite)
- **THEN** each decodes to the database and images listed in `fixtures.txt`, on the Android host and on the iOS simulator

#### Scenario: Older versions read new backups
- **WHEN** a JVM test decodes backups written by the shared code with the previous implementation (`LegacyBackupCipher`, `LegacyBackupArchive`)
- **THEN** both layouts decode to the same database and images

#### Scenario: Android's own crypto providers agree
- **WHEN** `BackupCompatibilityTest` runs on an Android device
- **THEN** the previous and the shared implementation decrypt each other's files for the built-in key and for a non-ASCII passphrase

### Requirement: Backup payload
The decrypted payload SHALL be either a zip with the entry `database.sqlite3` and image entries
`files/<category_images|account_images|transaction_attachments>/<file name>` (format 2), or the
bare database (format 1). A zip entry outside those names SHALL make the backup invalid.

#### Scenario: Path traversal is rejected
- **WHEN** a backup's zip contains `files/../evil` or `files/category_images/sub/x`
- **THEN** decoding fails with `INVALID_FILE`

#### Scenario: A zip without the database is rejected
- **WHEN** a backup's zip has no `database.sqlite3` entry
- **THEN** decoding fails with `INVALID_FILE`

### Requirement: Decoding errors are specific
Decoding SHALL fail with `PASSPHRASE_REQUIRED` for a passphrase backup without a passphrase,
`WRONG_PASSPHRASE` for a wrong passphrase, and `INVALID_FILE` for a tampered, truncated or foreign
file, or one whose payload isn't a SQLite database.

#### Scenario: Wrong and missing passphrase
- **WHEN** a passphrase backup is decoded without a passphrase, and then with a wrong one
- **THEN** the errors are `PASSPHRASE_REQUIRED` and `WRONG_PASSPHRASE`

#### Scenario: Tampered or foreign file
- **WHEN** one byte of a built-in-key backup is flipped, or random bytes are decoded
- **THEN** decoding fails with `INVALID_FILE`

### Requirement: The backup format is shared code
Encoding and decoding backups SHALL be implemented once in core:data's `commonMain`, with only
raw deflate/inflate provided per platform. Reading and writing files, the database snapshot and
staging a restore are platform code.

#### Scenario: Same tests on both platforms
- **WHEN** `./gradlew :core:data:allTests` runs on a Mac
- **THEN** `BackupFormatTest` passes on the Android host and on `iosSimulatorArm64`
