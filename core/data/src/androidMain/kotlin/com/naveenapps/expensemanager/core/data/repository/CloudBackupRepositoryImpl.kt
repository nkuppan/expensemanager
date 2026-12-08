package com.naveenapps.expensemanager.core.data.repository

import android.content.Context
import android.net.ConnectivityManager
import androidx.core.net.toUri
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.naveenapps.expensemanager.core.data.repository.drive.DriveAppDataClient
import com.naveenapps.expensemanager.core.data.repository.drive.DriveBackup
import com.naveenapps.expensemanager.core.data.repository.drive.DriveException
import com.naveenapps.expensemanager.core.data.repository.drive.KeystorePassphraseStore
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.BackupException
import com.naveenapps.expensemanager.core.repository.BackupRepository
import com.naveenapps.expensemanager.core.repository.CloudAutoBackupResult
import com.naveenapps.expensemanager.core.repository.CloudAutoBackupState
import com.naveenapps.expensemanager.core.repository.CloudBackup
import com.naveenapps.expensemanager.core.repository.CloudBackupException
import com.naveenapps.expensemanager.core.repository.CloudBackupException.Reason
import com.naveenapps.expensemanager.core.repository.CloudBackupRepository
import java.io.File
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.time.Instant
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Google Drive backups. The bytes come from [BackupRepository] (so the format is the one every
 * other backup uses, always with a passphrase) and travel through a temporary file in the cache
 * folder, which is deleted straight after. Only the access token is kept, in memory.
 */
class CloudBackupRepositoryImpl(
    private val context: Context,
    private val backupRepository: BackupRepository,
    private val dispatchers: AppCoroutineDispatchers,
) : CloudBackupRepository {

    @Volatile
    private var accessToken: String? = null

    override fun setAccessToken(token: String?) {
        accessToken = token
        // The user agreed to Drive access in the Backup page, so the next scheduled upload can get a token alone.
        if (token != null) prefs.edit().putBoolean(KEY_NEEDS_SIGN_IN, false).apply()
    }

    private val prefs by lazy { context.getSharedPreferences("cloud_backup", Context.MODE_PRIVATE) }

    override fun isRemembered(): Boolean = prefs.getBoolean(KEY_REMEMBERED, false)

    override fun setRemembered(remembered: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBERED, remembered).apply()
    }

    private val passphraseStore by lazy { KeystorePassphraseStore(context) }

    override fun autoBackupState(): CloudAutoBackupState = CloudAutoBackupState(
        isEnabled = prefs.getBoolean(KEY_AUTO, false) && passphraseStore.read() != null,
        wifiOnly = prefs.getBoolean(KEY_WIFI_ONLY, true),
        lastBackupAt = prefs.getLong(KEY_LAST_AT, 0L).takeIf { it > 0L },
        needsSignIn = prefs.getBoolean(KEY_NEEDS_SIGN_IN, false),
    )

    override fun enableAutoBackup(passphrase: String, wifiOnly: Boolean) {
        if (passphrase.isEmpty()) return
        passphraseStore.save(passphrase)
        prefs.edit()
            .putBoolean(KEY_AUTO, true)
            .putBoolean(KEY_WIFI_ONLY, wifiOnly)
            .putBoolean(KEY_NEEDS_SIGN_IN, false)
            .apply()
    }

    override fun setAutoBackupWifiOnly(wifiOnly: Boolean) {
        prefs.edit().putBoolean(KEY_WIFI_ONLY, wifiOnly).apply()
    }

    override fun disableAutoBackup() {
        passphraseStore.clear()
        prefs.edit().putBoolean(KEY_AUTO, false).putBoolean(KEY_NEEDS_SIGN_IN, false).apply()
    }

    override suspend fun autoBackup(): CloudAutoBackupResult {
        val passphrase = if (prefs.getBoolean(KEY_AUTO, false)) passphraseStore.read() else null
        if (passphrase == null) return CloudAutoBackupResult.NOT_CONFIGURED
        if (prefs.getBoolean(KEY_WIFI_ONLY, true) && isMetered()) return CloudAutoBackupResult.WAITING_FOR_WIFI

        val token = silentAccessToken()
        if (token == null) {
            prefs.edit().putBoolean(KEY_NEEDS_SIGN_IN, true).apply()
            return CloudAutoBackupResult.SIGN_IN_REQUIRED
        }
        accessToken = token
        return when (val result = backup(passphrase)) {
            is Resource.Success -> {
                prefs.edit()
                    .putLong(KEY_LAST_AT, System.currentTimeMillis())
                    .putBoolean(KEY_NEEDS_SIGN_IN, false)
                    .apply()
                prune()
                CloudAutoBackupResult.UPLOADED
            }

            is Resource.Error -> {
                val signIn = (result.exception as? CloudBackupException)?.reason == Reason.SIGN_IN_REQUIRED
                if (signIn) prefs.edit().putBoolean(KEY_NEEDS_SIGN_IN, true).apply()
                if (signIn) CloudAutoBackupResult.SIGN_IN_REQUIRED else CloudAutoBackupResult.FAILED
            }
        }
    }

    /** Keeps the newest [KEEP_IN_DRIVE] files so a daily schedule can't fill the user's Drive. */
    private suspend fun prune() {
        val files = (list() as? Resource.Success)?.data ?: return
        val drive = runCatching { client() }.getOrNull() ?: return
        files.sortedByDescending { it.createdAt }.drop(KEEP_IN_DRIVE).forEach { old ->
            runCatching { drive.delete(old.id) }
        }
    }

    private fun isMetered(): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return manager.isActiveNetworkMetered
    }

    /** A token without any dialog: null when Google needs the user to agree (again) first. */
    private suspend fun silentAccessToken(): String? = suspendCancellableCoroutine { continuation ->
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(CloudBackupRepository.DRIVE_APP_DATA_SCOPE)))
            .build()
        Identity.getAuthorizationClient(context).authorize(request)
            .addOnSuccessListener { result ->
                continuation.resume(if (result.hasResolution()) null else result.accessToken)
            }
            .addOnFailureListener { continuation.resume(null) }
    }

    override suspend fun list(): Resource<List<CloudBackup>> = guarded {
        client().list().map { it.toCloudBackup() }
    }

    override suspend fun backup(passphrase: String): Resource<CloudBackup> = guarded {
        if (passphrase.isEmpty()) throw CloudBackupException(Reason.FAILED)
        val drive = client()
        val file = tempFile()
        try {
            val written = backupRepository.backupData(file.toUri().toString(), passphrase)
            if (written is Resource.Error) throw written.exception
            drive.upload(backupRepository.backupFileName(), file.readBytes()).toCloudBackup()
        } finally {
            file.delete()
        }
    }

    override suspend fun restore(id: String, passphrase: String): Resource<Boolean> {
        val downloaded = guarded { client().download(id) }
        val bytes = (downloaded as? Resource.Success)?.data ?: return downloaded as Resource.Error
        return withContext(dispatchers.io) {
            val file = tempFile()
            try {
                file.writeBytes(bytes)
                // restoreData stages its own copy, so the temp file can go as soon as it returns.
                backupRepository.restoreData(file.toUri().toString(), passphrase)
            } catch (e: IOException) {
                Resource.Error(BackupException(BackupException.Reason.IO, e))
            } finally {
                file.delete()
            }
        }
    }

    private fun client(): DriveAppDataClient = DriveAppDataClient(
        accessToken ?: throw CloudBackupException(Reason.SIGN_IN_REQUIRED),
    )

    private fun tempFile(): File = File.createTempFile("drive-backup", ".tmp", context.cacheDir)

    private suspend fun <T> guarded(block: suspend () -> T): Resource<T> = withContext(dispatchers.io) {
        try {
            Resource.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: BackupException) {
            Resource.Error(e)
        } catch (e: CloudBackupException) {
            Resource.Error(e)
        } catch (e: DriveException) {
            val reason = when {
                e.isUnauthorized -> Reason.SIGN_IN_REQUIRED
                e.isStorageFull -> Reason.STORAGE_FULL
                else -> Reason.FAILED
            }
            Resource.Error(CloudBackupException(reason, e))
        } catch (e: IOException) {
            Resource.Error(CloudBackupException(Reason.NETWORK, e))
        } catch (e: Exception) {
            Resource.Error(CloudBackupException(Reason.FAILED, e))
        }
    }

    private fun DriveBackup.toCloudBackup() = CloudBackup(
        id = id,
        name = name,
        createdAt = runCatching { Instant.parse(createdTime).toEpochMilliseconds() }.getOrDefault(0L),
        sizeBytes = sizeBytes,
    )
}

private const val KEY_REMEMBERED = "remembered"
private const val KEY_AUTO = "auto"
private const val KEY_WIFI_ONLY = "auto_wifi_only"
private const val KEY_LAST_AT = "auto_last_at"
private const val KEY_NEEDS_SIGN_IN = "auto_needs_sign_in"
private const val KEEP_IN_DRIVE = 10
