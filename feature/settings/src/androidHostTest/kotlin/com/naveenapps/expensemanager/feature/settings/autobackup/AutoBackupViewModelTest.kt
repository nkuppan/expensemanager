package com.naveenapps.expensemanager.feature.settings.autobackup

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.naveenapps.expensemanager.core.model.AutoBackupFrequency
import com.naveenapps.expensemanager.core.model.AutoBackupResult
import com.naveenapps.expensemanager.core.model.AutoBackupSettings
import com.naveenapps.expensemanager.core.model.BackupFile
import com.naveenapps.expensemanager.core.model.BackupKind
import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.navigation.AppComposeNavigator
import com.naveenapps.expensemanager.core.navigation.ExpenseManagerScreens
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupRepository
import com.naveenapps.expensemanager.core.repository.AutoBackupScheduler
import com.naveenapps.expensemanager.core.repository.CloudAutoBackupState
import com.naveenapps.expensemanager.core.repository.CloudBackup
import com.naveenapps.expensemanager.core.repository.CloudBackupRepository
import com.naveenapps.expensemanager.core.testing.BaseCoroutineTest
import com.naveenapps.expensemanager.feature.settings.resources.Res
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_folder_error
import com.naveenapps.expensemanager.feature.settings.resources.auto_backup_folder_unavailable
import com.naveenapps.expensemanager.feature.settings.resources.backup_success
import com.naveenapps.expensemanager.feature.settings.resources.drive_backup_success
import com.naveenapps.expensemanager.feature.settings.resources.drive_sign_in_failed
import com.naveenapps.expensemanager.feature.settings.resources.share_backup_failed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class AutoBackupViewModelTest : BaseCoroutineTest() {

    private val scheduler: AutoBackupScheduler = mock()
    private val navigator: AppComposeNavigator = mock()
    private val analytics: AnalyticsRepository = mock()
    private val cloud: CloudBackupRepository = mock {
        on { autoBackupState() } doReturn CloudAutoBackupState()
    }

    /** In-memory stand-in so state changes flow back to the ViewModel like the real store. */
    private class FakeAutoBackupRepository(initial: AutoBackupSettings) : AutoBackupRepository {
        val settings = MutableStateFlow(initial)
        val backups = mutableListOf<BackupFile>()
        var folderGranted = true
        var backupResult = AutoBackupResult.SUCCESS
        val backupKinds = mutableListOf<BackupKind>()
        var shareUri: String? = "content://share/1"
        var sharedWith: Pair<BackupFile, String?>? = null

        override fun getSettings(): Flow<AutoBackupSettings> = settings
        override suspend fun setEnabled(enabled: Boolean) = settings.update { it.copy(isEnabled = enabled) }
        override suspend fun setFrequency(frequency: AutoBackupFrequency) = settings.update { it.copy(frequency = frequency) }
        override suspend fun setFolder(treeUri: String): Boolean {
            if (folderGranted) settings.update { it.copy(folderUri = treeUri, folderName = "Backups") }
            return folderGranted
        }
        override suspend fun backupNow(kind: BackupKind): AutoBackupResult {
            backupKinds += kind
            if (backupResult == AutoBackupResult.SUCCESS) {
                backups.add(0, backup("new", kind))
                settings.update { it.copy(lastBackupAt = 2_000L) }
            }
            return backupResult
        }
        override suspend fun getBackups(): List<BackupFile> = backups.toList()
        override suspend fun prepareShare(backup: BackupFile, passphrase: String?): String? {
            sharedWith = backup to passphrase
            return shareUri
        }
        override suspend fun snoozeFailureWarning(untilMillis: Long) = settings.update { it.copy(warningSnoozedUntil = untilMillis) }
        override suspend fun markFailureNotified() = settings.update { it.copy(isFailureNotified = true) }
    }

    private companion object {
        fun backup(name: String, kind: BackupKind = BackupKind.MANUAL) = BackupFile(
            uri = "file:///backups/$name",
            name = name,
            createdAt = 1_000L,
            sizeBytes = 1_500_000L,
            kind = kind,
            isInsideApp = true,
        )
    }

    private fun viewModel(repository: AutoBackupRepository) = AutoBackupViewModel(
        autoBackupRepository = repository,
        autoBackupScheduler = scheduler,
        cloudBackupRepository = cloud,
        appComposeNavigator = navigator,
        analyticsRepository = analytics,
    )

    @Test
    fun `restore opens from the backup screen`() = runTest {
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.processAction(AutoBackupAction.OpenRestore)

        verify(navigator).navigate(ExpenseManagerScreens.RestoreScreen)
    }

    @Test
    fun `lists the backups on open`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings()).apply { backups += backup("a") }
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        assertThat(viewModel.state.value.backups.map { it.name }).containsExactly("a")
    }

    @Test
    fun `back up now works without a folder and refreshes the list`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings())
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.BackupNow)
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.ShowMessage(Res.string.backup_success))
        }
        advanceUntilIdle()

        assertThat(repository.backupKinds).containsExactly(BackupKind.MANUAL)
        assertThat(viewModel.state.value.backups.map { it.name }).containsExactly("new")
        assertThat(viewModel.state.value.isBackingUp).isFalse()
    }

    @Test
    fun `back up now reports an unreachable folder`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings(folderUri = "content://tree/b"))
            .apply { backupResult = AutoBackupResult.FOLDER_UNAVAILABLE }
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.BackupNow)
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.ShowMessage(Res.string.auto_backup_folder_unavailable))
        }
    }

    @Test
    fun `turning on needs no folder and schedules right away`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings(frequency = AutoBackupFrequency.MONTHLY))
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.processAction(AutoBackupAction.ToggleEnabled)
        advanceUntilIdle()

        assertThat(repository.settings.value.isEnabled).isTrue()
        verify(scheduler).schedule(AutoBackupFrequency.MONTHLY, replaceExisting = true)
    }

    @Test
    fun `turning off cancels the schedule`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings(isEnabled = true))
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.processAction(AutoBackupAction.ToggleEnabled)
        advanceUntilIdle()

        assertThat(repository.settings.value.isEnabled).isFalse()
        verify(scheduler).cancel()
    }

    @Test
    fun `changing frequency reschedules while on`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings(isEnabled = true))
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.processAction(AutoBackupAction.SelectFrequency(AutoBackupFrequency.WEEKLY))
        advanceUntilIdle()

        assertThat(repository.settings.value.frequency).isEqualTo(AutoBackupFrequency.WEEKLY)
        verify(scheduler).schedule(AutoBackupFrequency.WEEKLY, replaceExisting = true)
    }

    @Test
    fun `a folder without lasting access shows an error`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings()).apply { folderGranted = false }
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.FolderSelected("content://tree/locked"))
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.ShowMessage(Res.string.auto_backup_folder_error))
        }
        assertThat(repository.settings.value.folderUri).isNull()
    }

    @Test
    fun `sharing asks for an optional passphrase then opens the share sheet`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings())
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        val file = backup("a")

        viewModel.processAction(AutoBackupAction.Share(file))
        assertThat(viewModel.state.value.shareCandidate).isEqualTo(file)

        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.SubmitSharePassphrase(""))
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.ShareFile("content://share/1"))
        }
        assertThat(repository.sharedWith).isEqualTo(file to null)
        assertThat(viewModel.state.value.shareCandidate).isNull()
    }

    @Test
    fun `sharing with a passphrase passes it on and reports failures`() = runTest {
        val repository = FakeAutoBackupRepository(AutoBackupSettings()).apply { shareUri = null }
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        val file = backup("a")

        viewModel.processAction(AutoBackupAction.Share(file))
        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.SubmitSharePassphrase("secret"))
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.ShowMessage(Res.string.share_backup_failed))
        }
        assertThat(repository.sharedWith).isEqualTo(file to "secret")
    }

    @Test
    fun `connecting to drive asks Google for a token, then lists the backups`() = runTest {
        val driveBackup = CloudBackup(id = "1", name = "a.emb", createdAt = 1_000L, sizeBytes = 10L)
        whenever(cloud.list()).thenReturn(Resource.Success(listOf(driveBackup)))
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.ConnectDrive)
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.RequestDriveToken)
            assertThat(viewModel.state.value.drive.isBusy).isTrue()

            viewModel.processAction(AutoBackupAction.DriveTokenReceived("token"))
            advanceUntilIdle()

            verify(cloud).setAccessToken("token")
            assertThat(viewModel.state.value.drive.isConnected).isTrue()
            assertThat(viewModel.state.value.drive.isBusy).isFalse()
            assertThat(viewModel.state.value.drive.backups).containsExactly(driveBackup)
        }
    }

    @Test
    fun `a declined Google dialog leaves drive off and tells the user`() = runTest {
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.ConnectDrive)
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.RequestDriveToken)

            viewModel.processAction(AutoBackupAction.DriveTokenReceived(null))
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.ShowMessage(Res.string.drive_sign_in_failed))
            assertThat(viewModel.state.value.drive.isConnected).isFalse()
            assertThat(viewModel.state.value.drive.isBusy).isFalse()
        }
    }

    @Test
    fun `a drive backup needs a passphrase before anything is requested`() = runTest {
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.processAction(AutoBackupAction.BackupToDrive)
        assertThat(viewModel.state.value.drive.dialog).isEqualTo(DriveDialog.BackupPassphrase)

        viewModel.processAction(AutoBackupAction.SubmitDrivePassphrase(""))
        assertThat(viewModel.state.value.drive.dialog).isEqualTo(DriveDialog.BackupPassphrase)
        assertThat(viewModel.state.value.drive.isBusy).isFalse()
    }

    @Test
    fun `a drive connected before reconnects quietly when the page opens`() = runTest {
        val driveBackup = CloudBackup(id = "1", name = "a.emb", createdAt = 1_000L, sizeBytes = 10L)
        whenever(cloud.isRemembered()).thenReturn(true)
        whenever(cloud.list()).thenReturn(Resource.Success(listOf(driveBackup)))
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.event.test {
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.RequestDriveToken)
            viewModel.processAction(AutoBackupAction.DriveTokenReceived("token"))
            advanceUntilIdle()

            assertThat(viewModel.state.value.drive.backups).containsExactly(driveBackup)
            verify(cloud).setRemembered(true)
        }
    }

    @Test
    fun `a quiet reconnect that fails shows no message`() = runTest {
        whenever(cloud.isRemembered()).thenReturn(true)
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.event.test {
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.RequestDriveToken)
            viewModel.processAction(AutoBackupAction.DriveTokenReceived(null))
            advanceUntilIdle()

            expectNoEvents()
            assertThat(viewModel.state.value.drive.isBusy).isFalse()
        }
    }

    @Test
    fun `turning on automatic drive backup asks for a passphrase, saves it and uploads once`() = runTest {
        whenever(cloud.list()).thenReturn(Resource.Success(emptyList()))
        whenever(cloud.backup("secret")).thenReturn(
            Resource.Success(CloudBackup(id = "1", name = "a.emb", createdAt = 1L, sizeBytes = 1L)),
        )
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.event.test {
            viewModel.processAction(AutoBackupAction.ToggleDriveAuto)
            assertThat(viewModel.state.value.drive.dialog).isEqualTo(DriveDialog.AutoPassphrase)

            viewModel.processAction(AutoBackupAction.SubmitDrivePassphrase("secret"))
            verify(cloud).enableAutoBackup("secret", true)
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.RequestDriveToken)

            viewModel.processAction(AutoBackupAction.DriveTokenReceived("token"))
            advanceUntilIdle()
            verify(cloud).backup("secret")
            assertThat(awaitItem()).isEqualTo(AutoBackupEvent.ShowMessage(Res.string.drive_backup_success))
        }
    }

    @Test
    fun `turning off automatic drive backup forgets the passphrase`() = runTest {
        whenever(cloud.autoBackupState()).thenReturn(CloudAutoBackupState(isEnabled = true))
        val viewModel = viewModel(FakeAutoBackupRepository(AutoBackupSettings()))

        viewModel.processAction(AutoBackupAction.ToggleDriveAuto)

        verify(cloud).disableAutoBackup()
    }
}
