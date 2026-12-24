plugins {
    // Kotlin Multiplatform: Android + iOS (OpenSpec change make-core-database-multiplatform).
    id("naveenapps.plugin.kmp.library")
    // Room 3 + KSP for every target; schemas exported to core/database/schemas.
    id("naveenapps.plugin.room")
}

// MigrationSqlTest (commonTest) compares with the golden file on the JVM and on the iOS
// simulator, which can't read repository files, so the file is compiled in as a constant
// (design D7).
val migrationSqlGolden = file("src/commonTest/resources/migration-sql.golden.txt")
val generateMigrationSqlGolden by tasks.registering {
    val input = migrationSqlGolden
    val output = layout.buildDirectory.dir("generated/migrationSqlGolden/kotlin")
    inputs.file(input)
    outputs.dir(output)
    doLast {
        val text = input.readText()
        check("\"\"\"" !in text) { "The golden file can't contain triple quotes" }
        val target = output.get().file("com/naveenapps/expensemanager/core/database/MigrationSqlGolden.kt").asFile
        target.parentFile.mkdirs()
        target.writeText(
            "package com.naveenapps.expensemanager.core.database\n\n" +
                "// Generated from migration-sql.golden.txt by :core:database:generateMigrationSqlGolden.\n" +
                "internal const val MIGRATION_SQL_GOLDEN: String = \"\"\"" + text.replace("$", "\${'\$'}") + "\"\"\"\n",
        )
    }
}

// Lint reads the test sources too, including the generated folder, without depending on the task
// that writes it (Gradle's implicit-dependency check fails the build otherwise).
tasks.matching { it.name.startsWith("lint") || it.name.endsWith("LintModel") }.configureEach {
    dependsOn(generateMigrationSqlGolden)
}

// Entities, DAOs, converters and migrations are commonMain; androidMain keeps the Koin module
// (AndroidSQLiteDriver, same file as always) and PendingDatabaseRestore (design D4).
kotlin {
    compilerOptions {
        // expect object ExpenseManagerDatabaseConstructor (Room's @ConstructedBy).
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:foundation"))
            implementation(libs.kotlinx.coroutines.core)
            // SQLiteDriver types are part of core:database's API (core:data uses them).
            api(libs.androidx.sqlite.framework)
            // The shared Koin module (OpenSpec change wire-koin-for-ios).
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
        commonTest {
            kotlin.srcDir(generateMigrationSqlGolden)
            dependencies {
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        getByName("androidMain").dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.android)
        }
        // DateConverterTest: JUnit 4 with java.util.TimeZone (pins the stored date format).
        getByName("androidHostTest").dependencies {
            implementation(libs.junit4)
        }
        // Migration tests on a device: ./gradlew :core:database:connectedAndroidDeviceTest
        getByName("androidDeviceTest").dependencies {
            implementation(libs.room3.testing)
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext)
            implementation(libs.truth)
        }
    }
}

// MigrationSqlRecording: the golden file to write and -PrecordMigrationSql=true to re-record it
// after a deliberate migration change.
tasks.withType<Test>().configureEach {
    systemProperty("migrationSqlGolden", migrationSqlGolden.absolutePath)
    systemProperty("recordMigrationSql", providers.gradleProperty("recordMigrationSql").getOrElse("false"))
}
