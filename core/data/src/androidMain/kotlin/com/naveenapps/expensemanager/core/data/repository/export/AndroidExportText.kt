package com.naveenapps.expensemanager.core.data.repository.export

import android.content.Context
import com.naveenapps.expensemanager.core.common.utils.localizedCategoryName
import com.naveenapps.expensemanager.core.common.utils.toCapitalize
import com.naveenapps.expensemanager.core.common.utils.toDisplayDate
import com.naveenapps.expensemanager.core.common.utils.toDisplayTime
import com.naveenapps.expensemanager.core.data.R
import com.naveenapps.expensemanager.core.model.Category
import kotlin.time.Instant

/** The same strings and formats the Android exporters used before the report was shared. */
internal class AndroidExportText(private val context: Context) : ExportText {

    override fun label(label: ExportLabel): String = context.getString(
        when (label) {
            ExportLabel.EXPORTED_ON -> R.string.exported_on
            ExportLabel.TOTAL_TRANSACTIONS -> R.string.total_transactions
            ExportLabel.TOTAL_INCOME -> R.string.total_income
            ExportLabel.TOTAL_EXPENSE -> R.string.total_expense
            ExportLabel.NET_BALANCE -> R.string.net_balance
            ExportLabel.DATE -> R.string.date
            ExportLabel.TIME -> R.string.time
            ExportLabel.TRANSACTION_TYPE -> R.string.transaction_type
            ExportLabel.CATEGORY -> R.string.category
            ExportLabel.CATEGORY_TYPE -> R.string.category_type
            ExportLabel.FROM_ACCOUNT -> R.string.from_account
            ExportLabel.ACCOUNT_TYPE -> R.string.account_type
            ExportLabel.TO_ACCOUNT -> R.string.to_account
            ExportLabel.AMOUNT -> R.string.amount
            ExportLabel.CURRENCY -> R.string.currency
            ExportLabel.RECEIVED_AMOUNT -> R.string.received_amount
            ExportLabel.RECEIVED_CURRENCY -> R.string.received_currency
            ExportLabel.EXCHANGE_RATE -> R.string.exchange_rate
            ExportLabel.NOTES -> R.string.notes
        },
    )

    // The user's formats (Settings → Date format / Time format), as on screen.
    override fun date(instant: Instant): String = instant.toDisplayDate()

    override fun time(instant: Instant): String = instant.toDisplayTime()

    override fun amount(value: Double): String = value.toTrimAmount()

    override fun enumName(value: Enum<*>): String = value.toCapitalize()

    override fun categoryName(category: Category): String = context.localizedCategoryName(category.defaultKey, category.name)
}
