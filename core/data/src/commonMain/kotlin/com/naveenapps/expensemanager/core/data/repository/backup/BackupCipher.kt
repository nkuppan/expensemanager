package com.naveenapps.expensemanager.core.data.repository.backup

import dev.whyoleg.cryptography.BinarySize.Companion.bits
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.algorithms.PBKDF2
import dev.whyoleg.cryptography.algorithms.SHA1
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.operations.IvAuthenticatedCipher
import dev.whyoleg.cryptography.random.CryptographyRandom

/**
 * The backup encryption on every platform (OpenSpec change make-backup-format-multiplatform,
 * design D2), through cryptography-kotlin: javax.crypto on Android, CryptoKit and CommonCrypto on
 * iOS. Byte-compatible with the previous Android implementation (pinned in the tests as
 * LegacyBackupCipher, and by the recorded fixtures).
 *
 * Built-in key: AES-128-GCM, key from PBKDF2-HMAC-SHA1 (65 536 iterations, salt = nonce), the
 * layout of de.raphaelebner:roomdatabasebackup's `customEncryptPassword`:
 * [int32 nonceSize][nonce][ciphertext + 128-bit tag]. The password ships in the app, so it only
 * obfuscates.
 *
 * Passphrase: AES-256-GCM, key from PBKDF2-HMAC-SHA256 (120 000 iterations, its own random salt),
 * behind a magic prefix that can't collide with the built-in layout (which starts 0x0000000C):
 * ["EMB2"][salt 16][int32 nonceSize][nonce][ciphertext + 128-bit tag].
 */
@OptIn(DelicateCryptographyApi::class)
internal object BackupCipher {
    private const val NONCE_SIZE = 12
    private val ACCEPTED_NONCE_SIZES = 12..15
    private const val KEY_ITERATIONS = 65_536
    private const val KEY_BITS = 128

    private val PASSPHRASE_MAGIC = "EMB2".encodeToByteArray()
    private const val PASSPHRASE_SALT_SIZE = 16
    private const val PASSPHRASE_ITERATIONS = 120_000
    private const val PASSPHRASE_KEY_BITS = 256

    private val provider get() = CryptographyProvider.Default

    suspend fun encrypt(plain: ByteArray, password: String): ByteArray {
        val nonce = CryptographyRandom.nextBytes(NONCE_SIZE)
        val encrypted = cipher(key(password, nonce)).encryptWithIv(nonce, plain)
        return nonce.size.toBigEndianBytes() + nonce + encrypted
    }

    /** Throws (IllegalArgumentException, or the provider's error for a wrong key or tampered data) if [data] isn't ours. */
    suspend fun decrypt(data: ByteArray, password: String): ByteArray {
        val (nonce, encrypted) = nonceAndCiphertext(data, offset = 0)
        return cipher(key(password, nonce)).decryptWithIv(nonce, encrypted)
    }

    fun isPassphraseProtected(data: ByteArray): Boolean = data.size > PASSPHRASE_MAGIC.size && data.startsWith(PASSPHRASE_MAGIC)

    suspend fun encryptWithPassphrase(plain: ByteArray, passphrase: String): ByteArray {
        val salt = CryptographyRandom.nextBytes(PASSPHRASE_SALT_SIZE)
        val nonce = CryptographyRandom.nextBytes(NONCE_SIZE)
        val encrypted = cipher(passphraseKey(passphrase, salt)).encryptWithIv(nonce, plain)
        return PASSPHRASE_MAGIC + salt + nonce.size.toBigEndianBytes() + nonce + encrypted
    }

    /** Throws for a wrong passphrase or a tampered file (the provider's error), or IllegalArgumentException for a malformed one. */
    suspend fun decryptWithPassphrase(data: ByteArray, passphrase: String): ByteArray {
        require(isPassphraseProtected(data)) { "Not a passphrase-protected backup" }
        require(data.size > PASSPHRASE_MAGIC.size + PASSPHRASE_SALT_SIZE + 4) { "Backup is too short" }
        val salt = data.copyOfRange(PASSPHRASE_MAGIC.size, PASSPHRASE_MAGIC.size + PASSPHRASE_SALT_SIZE)
        val (nonce, encrypted) = nonceAndCiphertext(data, offset = PASSPHRASE_MAGIC.size + PASSPHRASE_SALT_SIZE)
        return cipher(passphraseKey(passphrase, salt)).decryptWithIv(nonce, encrypted)
    }

    /** [int32 nonceSize][nonce][rest] starting at [offset], as the previous implementation read it. */
    private fun nonceAndCiphertext(data: ByteArray, offset: Int): Pair<ByteArray, ByteArray> {
        require(data.size - offset > 4) { "Backup is too short" }
        val nonceSize = data.int32BigEndian(offset)
        val nonceStart = offset + 4
        require(nonceSize in ACCEPTED_NONCE_SIZES && data.size - nonceStart > nonceSize) { "Bad nonce size" }
        val nonce = data.copyOfRange(nonceStart, nonceStart + nonceSize)
        return nonce to data.copyOfRange(nonceStart + nonceSize, data.size)
    }

    // PBKDF2 over the password's UTF-8 bytes, as javax.crypto's PBKDF2WithHmacSHA1/SHA256 do.
    private suspend fun key(password: String, salt: ByteArray): ByteArray = provider.get(PBKDF2)
        .secretDerivation(digest = SHA1, iterations = KEY_ITERATIONS, outputSize = KEY_BITS.bits, salt = salt)
        .deriveSecretToByteArray(password.encodeToByteArray())

    private suspend fun passphraseKey(passphrase: String, salt: ByteArray): ByteArray = provider.get(PBKDF2)
        .secretDerivation(digest = SHA256, iterations = PASSPHRASE_ITERATIONS, outputSize = PASSPHRASE_KEY_BITS.bits, salt = salt)
        .deriveSecretToByteArray(passphrase.encodeToByteArray())

    private suspend fun cipher(key: ByteArray): IvAuthenticatedCipher = provider.get(AES.GCM)
        .keyDecoder()
        .decodeFromByteArray(AES.Key.Format.RAW, key)
        .cipher(tagSize = 128.bits)
}
