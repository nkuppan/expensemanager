package com.naveenapps.expensemanager.core.database

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.naveenapps.expensemanager.core.database.dao.AccountDao
import com.naveenapps.expensemanager.core.database.dao.BudgetDao
import com.naveenapps.expensemanager.core.database.dao.CategoryDao
import com.naveenapps.expensemanager.core.database.dao.DebtDao
import com.naveenapps.expensemanager.core.database.dao.ExchangeRateDao
import com.naveenapps.expensemanager.core.database.dao.ExchangeRateSnapshotDao
import com.naveenapps.expensemanager.core.database.dao.RecurringTransactionDao
import com.naveenapps.expensemanager.core.database.dao.StaticExchangeRateDao
import com.naveenapps.expensemanager.core.database.dao.TransactionDao
import com.naveenapps.expensemanager.core.database.entity.AccountEntity
import com.naveenapps.expensemanager.core.database.entity.BudgetAccountEntity
import com.naveenapps.expensemanager.core.database.entity.BudgetCategoryEntity
import com.naveenapps.expensemanager.core.database.entity.BudgetEntity
import com.naveenapps.expensemanager.core.database.entity.CategoryEntity
import com.naveenapps.expensemanager.core.database.entity.DebtEntryEntity
import com.naveenapps.expensemanager.core.database.entity.DebtPersonEntity
import com.naveenapps.expensemanager.core.database.entity.ExchangeRateEntity
import com.naveenapps.expensemanager.core.database.entity.ExchangeRateSnapshotEntity
import com.naveenapps.expensemanager.core.database.entity.RecurringTransactionEntity
import com.naveenapps.expensemanager.core.database.entity.StaticExchangeRateEntity
import com.naveenapps.expensemanager.core.database.entity.TransactionAttachmentEntity
import com.naveenapps.expensemanager.core.database.entity.TransactionEntity
import com.naveenapps.expensemanager.core.database.utils.AccountTypeConverter
import com.naveenapps.expensemanager.core.database.utils.CategoryTypeConverter
import com.naveenapps.expensemanager.core.database.utils.DateConverter
import com.naveenapps.expensemanager.core.database.utils.ExchangeRateSourceConverter
import com.naveenapps.expensemanager.core.database.utils.TransactionTypeConverter

/**
 * The Room database for this app
 * The database file, in the app's databases folder. Never rename it: existing installs would lose their data.
 * The schema version. Bump it only together with a new hand-written migration and its test (see
 * DatabaseMigrations.kt). An open database is always at this version, so backup compares with it.
 */

const val DATABASE_NAME = "expense_manager_database.db"
const val DATABASE_VERSION = 14

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        AccountEntity::class,
        BudgetEntity::class,
        BudgetCategoryEntity::class,
        BudgetAccountEntity::class,
        TransactionAttachmentEntity::class,
        RecurringTransactionEntity::class,
        ExchangeRateEntity::class,
        ExchangeRateSnapshotEntity::class,
        StaticExchangeRateEntity::class,
        DebtPersonEntity::class,
        DebtEntryEntity::class,
    ],
    version = DATABASE_VERSION,
    exportSchema = true,
)
@ColumnTypeConverters(
    DateConverter::class,
    TransactionTypeConverter::class,
    CategoryTypeConverter::class,
    AccountTypeConverter::class,
    ExchangeRateSourceConverter::class,
)
@ConstructedBy(ExpenseManagerDatabaseConstructor::class)
abstract class ExpenseManagerDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao

    abstract fun transactionDao(): TransactionDao

    abstract fun accountDao(): AccountDao

    abstract fun budgetDao(): BudgetDao

    abstract fun recurringTransactionDao(): RecurringTransactionDao

    abstract fun exchangeRateDao(): ExchangeRateDao

    abstract fun exchangeRateSnapshotDao(): ExchangeRateSnapshotDao

    abstract fun staticExchangeRateDao(): StaticExchangeRateDao

    abstract fun debtDao(): DebtDao
}

/**
 * Creates the generated database class without reflection, on every platform. Room's compiler
 * writes the `actual object` for each target (OpenSpec change make-core-database-multiplatform,
 * design D4).
 */
@Suppress("KotlinNoActualForExpect")
expect object ExpenseManagerDatabaseConstructor : RoomDatabaseConstructor<ExpenseManagerDatabase> {
    override fun initialize(): ExpenseManagerDatabase
}
