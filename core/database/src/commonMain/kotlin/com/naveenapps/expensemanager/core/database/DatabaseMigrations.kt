package com.naveenapps.expensemanager.core.database

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `account` ADD COLUMN `sequence` INTEGER NOT NULL DEFAULT 0")
    }
}

internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `budget_new` (" +
                "`id` TEXT NOT NULL, " +
                "`selected_month` TEXT NOT NULL, " +
                "`amount` REAL NOT NULL, " +
                "`all_accounts_selected` INTEGER NOT NULL, " +
                "`all_categories_selected` INTEGER NOT NULL, " +
                "`created_on` INTEGER NOT NULL, " +
                "`updated_on` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        connection.execSQL(
            "INSERT INTO `budget_new` " +
                "(`id`, `selected_month`, `amount`, `all_accounts_selected`, `all_categories_selected`, `created_on`, `updated_on`) " +
                "SELECT `id`, `selected_month`, `amount`, `all_accounts_selected`, `all_categories_selected`, `created_on`, `updated_on` " +
                "FROM `budget`",
        )
        connection.execSQL("DROP TABLE `budget`")
        connection.execSQL("ALTER TABLE `budget_new` RENAME TO `budget`")
    }
}

/**
 * Adds a nullable `default_category_key` column used to mark which rows are the app's
 * built-in seeded categories (as opposed to user-created ones), so their display name can be
 * localized via string resources instead of the raw stored `name`.
 *
 * For existing installs, the 11 categories seeded by `BASE_CATEGORY_LIST` (core:domain)
 * always got the deterministic ids "1".."11" on first launch (that list is only ever inserted into
 * an empty table). We backfill the key for those ids, but only when `name` still matches the
 * original seeded English name — if a user has since renamed one of these categories, we leave
 * `default_category_key` null so their custom name is preserved instead of being overwritten by a
 * translation the user never asked for.
 */
internal val MIGRATION_4_5 = object : Migration(4, 5) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `category` ADD COLUMN `default_category_key` TEXT DEFAULT NULL")

        val defaults = listOf(
            Triple("1", "Clothing", "clothing"),
            Triple("2", "Entertainment", "entertainment"),
            Triple("3", "Food", "food"),
            Triple("4", "Health", "health"),
            Triple("5", "Leisure", "leisure"),
            Triple("6", "Shopping", "shopping"),
            Triple("7", "Transportation", "transportation"),
            Triple("8", "Utilities", "utilities"),
            Triple("9", "Salary", "salary"),
            Triple("10", "Gift", "gift"),
            Triple("11", "Coupons", "coupons"),
        )

        defaults.forEach { (id, originalName, key) ->
            // SQLiteConnection has no execSQL with arguments: bind them on a prepared statement.
            connection.prepare(
                "UPDATE `category` SET `default_category_key` = ? " +
                    "WHERE `id` = ? AND `name` = ?",
            ).use { statement ->
                statement.bindText(1, key)
                statement.bindText(2, id)
                statement.bindText(3, originalName)
                statement.step()
            }
        }
    }
}

/**
 * Adds a `period_type` column to `budget` so a budget can cover either a single month or an
 * entire year (see `core.model.BudgetPeriod`). `BudgetPeriod.MONTHLY` is ordinal 0, matching the
 * column's `DEFAULT 0`, so every budget that existed before this migration — all of which were
 * implicitly monthly — is correctly backfilled without needing a separate UPDATE statement.
 */
internal val MIGRATION_5_6 = object : Migration(5, 6) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `budget` ADD COLUMN `period_type` INTEGER NOT NULL DEFAULT 0")
    }
}

/**
 * Adds a nullable `custom_image_path` column to both `category` and `account`, holding the
 * absolute path to a user-picked/captured photo copied into app-private storage (see
 * `ImageStorageRepository`). Defaults to NULL for every existing row, which correctly means "no
 * custom photo — keep showing the icon/color" for every row that existed before this migration.
 *
 * Both columns are added in this single migration (rather than one migration per table) because
 * this app version has not been published yet — no installed build has ever run with only the
 * `category` column present, so there's no real-world database to preserve a separate step for.
 */
internal val MIGRATION_6_7 = object : Migration(6, 7) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `category` ADD COLUMN `custom_image_path` TEXT DEFAULT NULL")
        connection.execSQL("ALTER TABLE `account` ADD COLUMN `custom_image_path` TEXT DEFAULT NULL")
    }
}

/**
 * Adds the `transaction_attachment` table — one or more receipt/proof-of-payment photos per
 * transaction. Unlike Category/Account's single `custom_image_path` column, a transaction can
 * have any number of attachments, so this is a child table (same one-to-many shape as
 * `budget_category_relation`/`budget_account_relation`) rather than a column, with
 * `ON DELETE CASCADE` so deleting a transaction automatically drops its attachment rows. The
 * actual image files on disk are cleaned up separately by `ImageStorageRepository`, since Room
 * only owns the row, not the file.
 */
internal val MIGRATION_7_8 = object : Migration(7, 8) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `transaction_attachment` (" +
                "`id` TEXT NOT NULL, " +
                "`transaction_id` TEXT NOT NULL, " +
                "`image_path` TEXT NOT NULL, " +
                "`created_on` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`transaction_id`) REFERENCES `transaction`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE)",
        )
    }
}

/**
 * Adds the `recurring_transaction` table (repeating transaction rules). New table only, so every
 * existing row is untouched. Must match RecurringTransactionEntity exactly, indices included,
 * or Room's schema validation fails on open.
 */
internal val MIGRATION_8_9 = object : Migration(8, 9) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `recurring_transaction` (" +
                "`id` TEXT NOT NULL, " +
                "`notes` TEXT NOT NULL, " +
                "`category_id` TEXT NOT NULL, " +
                "`from_account_id` TEXT NOT NULL, " +
                "`to_account_id` TEXT, " +
                "`type` INTEGER NOT NULL, " +
                "`amount` REAL NOT NULL, " +
                "`frequency` TEXT NOT NULL, " +
                "`start_date` INTEGER NOT NULL, " +
                "`next_occurrence` INTEGER NOT NULL, " +
                "`next_due_date` INTEGER NOT NULL, " +
                "`created_on` INTEGER NOT NULL, " +
                "`updated_on` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`from_account_id`) REFERENCES `account`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                "FOREIGN KEY(`to_account_id`) REFERENCES `account`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                "FOREIGN KEY(`category_id`) REFERENCES `category`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)",
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_recurring_transaction_from_account_id` ON `recurring_transaction` (`from_account_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_recurring_transaction_to_account_id` ON `recurring_transaction` (`to_account_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_recurring_transaction_category_id` ON `recurring_transaction` (`category_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_recurring_transaction_next_due_date` ON `recurring_transaction` (`next_due_date`)")
    }
}

/**
 * Adds indices for the columns transaction queries filter, join and sort on. Indices only, so no
 * data changes. Names follow Room's `index_<table>_<column>` convention and must match the
 * @Index declarations on TransactionEntity and TransactionAttachmentEntity.
 */
internal val MIGRATION_9_10 = object : Migration(9, 10) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_created_on` ON `transaction` (`created_on`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_from_account_id` ON `transaction` (`from_account_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_to_account_id` ON `transaction` (`to_account_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_category_id` ON `transaction` (`category_id`)")
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_attachment_transaction_id` " +
                "ON `transaction_attachment` (`transaction_id`)",
        )
    }
}

/**
 * Adds an optional `name` to `budget`. NULL for every existing row, which shows the automatic
 * name ("This month's budget", "October 2026 budget", ...) exactly as before.
 */
internal val MIGRATION_10_11 = object : Migration(10, 11) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `budget` ADD COLUMN `name` TEXT DEFAULT NULL")
    }
}

/**
 * Adds the debt ledger: `debt_person` and `debt_entry` (lent / borrowed / repaid, optionally
 * linked to an account). New tables only, so existing rows are untouched. Must match
 * DebtPersonEntity and DebtEntryEntity exactly, indices included.
 */
internal val MIGRATION_11_12 = object : Migration(11, 12) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `debt_person` (" +
                "`id` TEXT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`created_on` INTEGER NOT NULL, " +
                "`updated_on` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))",
        )
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `debt_entry` (" +
                "`id` TEXT NOT NULL, " +
                "`person_id` TEXT NOT NULL, " +
                "`kind` TEXT NOT NULL, " +
                "`amount_milli` INTEGER NOT NULL, " +
                "`account_id` TEXT, " +
                "`date` INTEGER NOT NULL, " +
                "`due_date` INTEGER, " +
                "`note` TEXT NOT NULL, " +
                "`created_on` INTEGER NOT NULL, " +
                "`updated_on` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`person_id`) REFERENCES `debt_person`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                "FOREIGN KEY(`account_id`) REFERENCES `account`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL)",
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_debt_entry_person_id` ON `debt_entry` (`person_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_debt_entry_account_id` ON `debt_entry` (`account_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_debt_entry_due_date` ON `debt_entry` (`due_date`)")
    }
}

/**
 * Indexes the foreign-key columns of the two budget link tables (OpenSpec change
 * add-budget-relation-indexes). Index-only, like 9→10: no table is rebuilt and no row changes.
 * Names and SQL are Room's own (`createSql` in schemas/13.json).
 */
internal val MIGRATION_12_13 = object : Migration(12, 13) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_category_relation_budget_id` ON `budget_category_relation` (`budget_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_category_relation_category_id` ON `budget_category_relation` (`category_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_account_relation_budget_id` ON `budget_account_relation` (`budget_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_account_relation_account_id` ON `budget_account_relation` (`account_id`)")
    }
}

/**
 * Adds an optional `original_transaction_id` to `transaction`: the transaction a refund gives
 * back. Every existing row keeps its data and starts with NULL, which reads as "not a refund".
 *
 * SQLite can't add a foreign key with ALTER TABLE, so the table is recreated with the new column
 * and the self-reference (ON DELETE SET NULL, the refund outlives its original), copying every
 * row across. Must match TransactionEntity exactly, indices included.
 */
internal val MIGRATION_13_14 = object : Migration(13, 14) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `transaction_new` (" +
                "`id` TEXT NOT NULL, " +
                "`notes` TEXT NOT NULL, " +
                "`category_id` TEXT NOT NULL, " +
                "`from_account_id` TEXT NOT NULL, " +
                "`type` INTEGER NOT NULL, " +
                "`amount` REAL NOT NULL, " +
                "`image_path` TEXT NOT NULL, " +
                "`created_on` INTEGER NOT NULL, " +
                "`updated_on` INTEGER NOT NULL, " +
                "`to_account_id` TEXT, " +
                "`original_transaction_id` TEXT, " +
                "PRIMARY KEY(`id`), " +
                "FOREIGN KEY(`from_account_id`) REFERENCES `account`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                "FOREIGN KEY(`to_account_id`) REFERENCES `account`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                "FOREIGN KEY(`original_transaction_id`) REFERENCES `transaction`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE SET NULL, " +
                "FOREIGN KEY(`category_id`) REFERENCES `category`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE)",
        )
        connection.execSQL(
            "INSERT INTO `transaction_new` " +
                "(`id`, `notes`, `category_id`, `from_account_id`, `type`, `amount`, `image_path`, " +
                "`created_on`, `updated_on`, `to_account_id`, `original_transaction_id`) " +
                "SELECT `id`, `notes`, `category_id`, `from_account_id`, `type`, `amount`, " +
                "`image_path`, `created_on`, `updated_on`, `to_account_id`, NULL " +
                "FROM `transaction`",
        )
        connection.execSQL("DROP TABLE `transaction`")
        connection.execSQL("ALTER TABLE `transaction_new` RENAME TO `transaction`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_created_on` ON `transaction` (`created_on`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_from_account_id` ON `transaction` (`from_account_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_to_account_id` ON `transaction` (`to_account_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_category_id` ON `transaction` (`category_id`)")
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_transaction_original_transaction_id` " +
                "ON `transaction` (`original_transaction_id`)",
        )
    }
}

/**
 * Every migration, oldest first. The database builder and the migration tests both use this list,
 * so a new migration can't be registered in one place and forgotten in the other.
 */
internal val ALL_MIGRATIONS = arrayOf(
    MIGRATION_1_2,
    MIGRATION_2_3,
    MIGRATION_3_4,
    MIGRATION_4_5,
    MIGRATION_5_6,
    MIGRATION_6_7,
    MIGRATION_7_8,
    MIGRATION_8_9,
    MIGRATION_9_10,
    MIGRATION_10_11,
    MIGRATION_11_12,
    MIGRATION_12_13,
    MIGRATION_13_14,
)
