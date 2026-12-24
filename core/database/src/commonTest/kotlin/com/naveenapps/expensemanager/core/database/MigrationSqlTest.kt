package com.naveenapps.expensemanager.core.database

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** The app's list, with a fixed currency for rows from before multi-currency. */
internal val ALL_MIGRATIONS = allMigrations { "USD" }

/**
 * The SQL every migration runs, pinned in `src/commonTest/resources/migration-sql.golden.txt`
 * (OpenSpec changes move-database-to-sqlite-driver, design D2, and make-core-database-multiplatform,
 * design D7). Runs on the JVM and on the iOS simulator; the golden file is compiled in as
 * [MIGRATION_SQL_GOLDEN] by `generateMigrationSqlGolden`, since the simulator can't read it.
 *
 * To re-record after a deliberate change: `./gradlew :core:database:testAndroidHostTest -PrecordMigrationSql=true`
 * (see `MigrationSqlRecording`), then run the tests again.
 */
class MigrationSqlTest {

    @Test
    fun migrationsRunExactlyThePinnedSql() = runTest {
        assertEquals(MIGRATION_SQL_GOLDEN, recordAllMigrations())
    }

    @Test
    fun everyMigrationIsPinned() {
        assertEquals((1 until DATABASE_VERSION).map { it to it + 1 }, ALL_MIGRATIONS.map { it.startVersion to it.endVersion })
    }
}

/** Every migration's recorded SQL, in the golden file's format. */
internal suspend fun recordAllMigrations(): String = buildString {
    ALL_MIGRATIONS.forEach { migration ->
        val recorder = MigrationSqlRecorder()
        migration.migrate(recorder.connection)
        append("=== ${migration.startVersion} -> ${migration.endVersion}\n")
        recorder.statements.forEach { append(it).append("\n;;\n") }
    }
}
