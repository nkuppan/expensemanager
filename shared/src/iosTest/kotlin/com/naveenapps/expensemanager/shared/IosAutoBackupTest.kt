package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.data.repository.IosAutoBackupRepository
import com.naveenapps.expensemanager.core.model.AutoBackupResult
import com.naveenapps.expensemanager.core.model.BackupKind
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.runBlocking
import org.koin.mp.KoinPlatform
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory

/**
 * Automatic backups on iOS with the real graph (OpenSpec change add-ios-auto-backup, task 1.3):
 * due or not, the last 7 kept, manual ones never pruned.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAutoBackupTest {
    private lateinit var directory: String

    private class MovableClock(var now: Instant) : Clock {
        override fun now(): Instant = now

        fun advance(by: Duration) {
            now += by
        }
    }

    @BeforeTest
    fun start() {
        directory = NSTemporaryDirectory() + "auto-backup-" + Uuid.random().toString()
        SharedApp.startIn(directory)
    }

    @AfterTest
    fun stop() {
        SharedApp.stop()
        NSFileManager.defaultManager.removeItemAtPath(directory, error = null)
    }

    private fun repository(clock: Clock): IosAutoBackupRepository {
        val koin = KoinPlatform.getKoin()
        return IosAutoBackupRepository(
            dataStore = koin.get(),
            backupRepository = koin.get(),
            dispatchers = koin.get(),
            directory = "$directory/Backups",
            clock = clock,
        )
    }

    @Test
    fun aDailyBackupRunsWhenDueOnly() = runBlocking {
        val clock = MovableClock(Instant.fromEpochMilliseconds(1_767_000_000_000))
        val backups = repository(clock)
        assertEquals(AutoBackupResult.SKIPPED, backups.backupIfDue()) // off

        backups.setEnabled(true)
        assertEquals(AutoBackupResult.SUCCESS, backups.backupIfDue()) // never ran
        clock.advance(2.hours)
        assertEquals(AutoBackupResult.SKIPPED, backups.backupIfDue())
        clock.advance(23.hours)
        assertEquals(AutoBackupResult.SUCCESS, backups.backupIfDue())
        assertEquals(2, backups.getBackups().size)
    }

    @Test
    fun theLastSevenAutomaticBackupsAreKept() = runBlocking {
        val clock = MovableClock(Instant.fromEpochMilliseconds(1_767_000_000_000))
        val backups = repository(clock)
        backups.setEnabled(true)
        assertEquals(AutoBackupResult.SUCCESS, backups.backupNow(BackupKind.MANUAL))
        repeat(9) {
            clock.advance(25.hours)
            assertEquals(AutoBackupResult.SUCCESS, backups.backupIfDue())
        }
        val kept = backups.getBackups()
        assertEquals(7, kept.count { it.kind == BackupKind.AUTO })
        assertEquals(1, kept.count { it.kind == BackupKind.MANUAL })
    }
}
