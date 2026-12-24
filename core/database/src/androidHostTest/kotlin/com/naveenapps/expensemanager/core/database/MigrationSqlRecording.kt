package com.naveenapps.expensemanager.core.database

import java.io.File
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

/**
 * Re-records `src/commonTest/resources/migration-sql.golden.txt` after a deliberate migration
 * change: `./gradlew :core:database:testAndroidHostTest -PrecordMigrationSql=true`, then run the
 * tests again, since [MigrationSqlTest] compares with the golden file as it was compiled in.
 * Does nothing without the flag.
 */
class MigrationSqlRecording {

    @Test
    fun recordWhenAsked() = runTest {
        if (System.getProperty("recordMigrationSql") != "true") return@runTest
        val golden = File(requireNotNull(System.getProperty("migrationSqlGolden")) { "Run through Gradle" })
        golden.parentFile?.mkdirs()
        golden.writeText(recordAllMigrations())
        println("Recorded ${ALL_MIGRATIONS.size} migrations to $golden")
    }
}
