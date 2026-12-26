package com.naveenapps.expensemanager.core.datastore

import com.naveenapps.expensemanager.core.datastore.di.deviceLocalDirectory
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/** The device-local settings stay out of iCloud backup; the main settings don't (OpenSpec change add-ios-app). */
class BackupExclusionTest {

    @Test
    fun theDeviceLocalFolderIsExcludedFromBackup() {
        val settingsFolder = newTempDataStorePath().substringBeforeLast('/')
        val deviceLocal = deviceLocalDirectory(settingsFolder)
        val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        createDataStore(fileName = DeviceLocalDataStore.FILE_NAME, directory = deviceLocal, scope = scope, excludeFromBackup = true)
        createDataStore(fileName = "settings", directory = settingsFolder, scope = scope)
        scope.cancel()

        assertTrue(isExcludedFromBackup(deviceLocal))
        assertFalse(isExcludedFromBackup(settingsFolder))
    }
}
