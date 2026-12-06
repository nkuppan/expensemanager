package com.naveenapps.expensemanager.core.data.repository

import android.content.Context
import androidx.core.net.toUri
import com.naveenapps.expensemanager.core.data.repository.drive.DriveAppDataClient
import com.naveenapps.expensemanager.core.data.repository.drive.DriveBackup
import com.naveenapps.expensemanager.core.data.repository.drive.DriveException
import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.BackupException
import com.naveenapps.expensemanager.core.repository.BackupRepository
import com.naveenapps.expensemanager.core.repository.CloudBackup
import com.naveenapps.expensemanager.core.repository.CloudBackupException
import com.naveenapps.expensemanager.core.repository.CloudBackupException.Reason
import com.naveenapps.expensemanager.core.repository.CloudBackupRepository
import java.io.File
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Instant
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
    }

    private val prefs by lazy { context.getSharedPreferences("cloud_backup", Context.MODE_PRIVATE) }

    override fun isRemembered(): Boolean = prefs.getBoolean(KEY_REMEMBERED, false)

    override fun setRemembered(remembered: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBERED, remembered).apply()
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
