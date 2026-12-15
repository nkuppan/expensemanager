package com.naveenapps.expensemanager.core.data.repository.backup

import java.io.File
import java.nio.file.Files
import org.junit.Test

/**
 * Records the backup fixtures in `src/commonTest/resources/backup-fixtures/` with the pinned
 * previous implementation (OpenSpec change make-backup-format-multiplatform, design D1):
 * `./gradlew :core:data:testAndroidHostTest -PrecordBackupFixtures=true`. Does nothing without
 * the flag. The fixtures are what users' existing backups look like, so they're recorded once and
 * only re-recorded on purpose.
 */
class BackupFixtureRecording {

    @Test
    fun recordWhenAsked() {
        if (System.getProperty("recordBackupFixtures") != "true") return
        val target = File(requireNotNull(System.getProperty("backupFixturesDir")) { "Run through Gradle" }).apply { mkdirs() }

        val filesDir = Files.createTempDirectory("backup-fixture-files").toFile()
        BackupFixtureData.images.forEach { (path, bytes) ->
            File(filesDir, path).apply { parentFile?.mkdirs() }.writeBytes(bytes)
        }
        val archive = LegacyBackupArchive.write(BackupFixtureData.database, filesDir)

        File(target, BackupFixtureData.BUILT_IN_KEY).writeBytes(LegacyBackupCipher.encrypt(archive, BUILT_IN_PASSWORD))
        File(target, BackupFixtureData.PASSPHRASE_PROTECTED).writeBytes(LegacyBackupCipher.encryptWithPassphrase(archive, BackupFixtureData.PASSPHRASE))
        File(target, BackupFixtureData.FORMAT_1_BUILT_IN_KEY).writeBytes(LegacyBackupCipher.encrypt(BackupFixtureData.database, BUILT_IN_PASSWORD))
        File(target, BackupFixtureData.PLAIN_SQLITE).writeBytes(BackupFixtureData.database)
        println("Recorded backup fixtures to $target")
    }

    private companion object {
        // The built-in password BackupRepositoryImpl has always used.
        const val BUILT_IN_PASSWORD = "YOUR_SECRET_PASSWORD"
    }
}
