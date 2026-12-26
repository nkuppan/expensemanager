package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.ContactRepository
import com.naveenapps.expensemanager.core.repository.SharedReceipt
import com.naveenapps.expensemanager.core.repository.SharedReceiptRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// Placeholders for the services Android implements with Firebase, Play, WorkManager and its files,
// so shared ViewModels resolve on iOS (OpenSpec change make-transaction-form-multiplatform, design
// D6). They send nothing, ask for nothing and store nothing on disk. Phase 4 replaces each with the
// real iOS service.

/** No analytics on iOS yet: every event is dropped. */
internal class IosAnalyticsRepository : AnalyticsRepository {
    override fun trackAppOpenEvent() = Unit

    override fun logEvent(eventName: String, params: Map<String, String>) = Unit

    override fun setCurrentScreen(screenName: String) = Unit

    override fun setUserProperties() = Unit

    override fun setUserProperty(name: String, value: String?) = Unit
}

/** Nothing is shared into the app on iOS yet (no share extension). */
internal class IosSharedReceiptRepository : SharedReceiptRepository {
    override fun put(receipt: SharedReceipt) = Unit

    override fun take(): SharedReceipt? = null
}

/**
 * iOS's contact picker hands the name to the screen directly (DebtEntryAction.ContactNamePicked),
 * so there is no contact to read here.
 */
internal class IosContactRepository : ContactRepository {
    override suspend fun displayName(contactUri: String): String? = null
}

/**
 * No cloud backup on iOS in v1 (decided 25 Dec: Files only): Drive is never connected, so the
 * Backup page hides its Drive section (OpenSpec change add-ios-auto-backup).
 */
internal class IosCloudBackupRepository : com.naveenapps.expensemanager.core.repository.CloudBackupRepository {
    override fun setAccessToken(token: String?) = Unit
    override fun isRemembered(): Boolean = false
    override fun setRemembered(remembered: Boolean) = Unit
    override fun autoBackupState() = com.naveenapps.expensemanager.core.repository.CloudAutoBackupState()
    override fun enableAutoBackup(passphrase: String, wifiOnly: Boolean) = Unit
    override fun setAutoBackupWifiOnly(wifiOnly: Boolean) = Unit
    override fun disableAutoBackup() = Unit
    override suspend fun autoBackup() = com.naveenapps.expensemanager.core.repository.CloudAutoBackupResult.NOT_CONFIGURED
    override suspend fun list() = com.naveenapps.expensemanager.core.model.Resource.Error(UnsupportedOperationException("No Drive on iOS"))
    override suspend fun backup(passphrase: String) = com.naveenapps.expensemanager.core.model.Resource.Error(UnsupportedOperationException("No Drive on iOS"))
    override suspend fun restore(id: String, passphrase: String) = com.naveenapps.expensemanager.core.model.Resource.Error(UnsupportedOperationException("No Drive on iOS"))
}
