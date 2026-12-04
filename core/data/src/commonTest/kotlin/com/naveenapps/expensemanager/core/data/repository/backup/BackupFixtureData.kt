package com.naveenapps.expensemanager.core.data.repository.backup

/**
 * What the recorded backup fixtures contain (OpenSpec change make-backup-format-multiplatform,
 * design D1). Deterministic, so the tests on every platform rebuild the expected bytes instead of
 * trusting a hash. Changing anything here means re-recording the fixtures on purpose.
 */
internal object BackupFixtureData {

    /** The passphrase of `passphrase.bin`: non-ASCII on purpose (UTF-8 bytes into PBKDF2). */
    const val PASSPHRASE = "Pässwörd 🔐 ключ"

    /** The schema version written into the fixture database's header. */
    const val USER_VERSION = 13

    /** A 4 KB "database": the SQLite header, `user_version` [USER_VERSION] at offset 60, then a pattern. */
    val database: ByteArray = ByteArray(4096) { (it % 251).toByte() }.also { bytes ->
        "SQLite format 3\u0000".encodeToByteArray().copyInto(bytes)
        bytes[60] = (USER_VERSION ushr 24).toByte()
        bytes[61] = (USER_VERSION ushr 16).toByte()
        bytes[62] = (USER_VERSION ushr 8).toByte()
        bytes[63] = USER_VERSION.toByte()
    }

    /** Images as their path under the app's files folder, like the backup's `files/` entries. */
    val images: Map<String, ByteArray> = mapOf(
        "category_images/food.png" to ByteArray(200) { (it * 7).toByte() },
        "transaction_attachments/receipt.jpg" to ByteArray(300) { (255 - it % 256).toByte() },
    )

    /** The fixture files and what each holds. */
    const val BUILT_IN_KEY = "builtin-key.bin" // format 2 (zip), built-in key
    const val PASSPHRASE_PROTECTED = "passphrase.bin" // format 2 (zip), EMB2 with [PASSPHRASE]
    const val FORMAT_1_BUILT_IN_KEY = "format1-builtin-key.bin" // bare database, built-in key
    const val PLAIN_SQLITE = "plain.sqlite3" // the oldest, unencrypted backups
}
