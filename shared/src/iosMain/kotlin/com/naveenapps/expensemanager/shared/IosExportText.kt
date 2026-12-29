package com.naveenapps.expensemanager.shared

import com.naveenapps.expensemanager.core.data.repository.export.ExportLabel
import com.naveenapps.expensemanager.core.data.repository.export.ExportText
import com.naveenapps.expensemanager.core.data.repository.export.ExportTextSource
import com.naveenapps.expensemanager.core.designsystem.ui.utils.defaultCategoryNames
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.settings.display.toDisplayDate
import com.naveenapps.expensemanager.core.settings.display.toDisplayTime
import com.naveenapps.expensemanager.feature.export.resources.Res
import com.naveenapps.expensemanager.feature.export.resources.export_label_account_type
import com.naveenapps.expensemanager.feature.export.resources.export_label_amount
import com.naveenapps.expensemanager.feature.export.resources.export_label_category
import com.naveenapps.expensemanager.feature.export.resources.export_label_category_type
import com.naveenapps.expensemanager.feature.export.resources.export_label_date
import com.naveenapps.expensemanager.feature.export.resources.export_label_exported_on
import com.naveenapps.expensemanager.feature.export.resources.export_label_from_account
import com.naveenapps.expensemanager.feature.export.resources.export_label_net_balance
import com.naveenapps.expensemanager.feature.export.resources.export_label_notes
import com.naveenapps.expensemanager.feature.export.resources.export_label_tags
import com.naveenapps.expensemanager.feature.export.resources.export_label_time
import com.naveenapps.expensemanager.feature.export.resources.export_label_to_account
import com.naveenapps.expensemanager.feature.export.resources.export_label_total_expense
import com.naveenapps.expensemanager.feature.export.resources.export_label_total_income
import com.naveenapps.expensemanager.feature.export.resources.export_label_total_transactions
import com.naveenapps.expensemanager.feature.export.resources.export_label_transaction_type
import kotlin.time.Instant
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSNumberFormatterRoundHalfUp
import platform.Foundation.currentLocale

/**
 * The export's texts on iOS (OpenSpec change add-ios-export), as Android's `AndroidExportText`:
 * the labels (feature:export's copies of core:data's strings), the user's date and time formats,
 * amounts with two decimals in the current locale and no grouping (Android's `%.2f`), enum names
 * capitalised, and built-in categories in the app's language.
 */
internal class IosExportTextSource : ExportTextSource {

    override suspend fun load(): ExportText {
        val labels = ExportLabel.entries.associateWith { getString(resourceOf(it)) }
        val categories = defaultCategoryNames()
        return IosExportText(labels, categories)
    }

    private fun resourceOf(label: ExportLabel): StringResource = when (label) {
        ExportLabel.EXPORTED_ON -> Res.string.export_label_exported_on
        ExportLabel.TOTAL_TRANSACTIONS -> Res.string.export_label_total_transactions
        ExportLabel.TOTAL_INCOME -> Res.string.export_label_total_income
        ExportLabel.TOTAL_EXPENSE -> Res.string.export_label_total_expense
        ExportLabel.NET_BALANCE -> Res.string.export_label_net_balance
        ExportLabel.DATE -> Res.string.export_label_date
        ExportLabel.TIME -> Res.string.export_label_time
        ExportLabel.TRANSACTION_TYPE -> Res.string.export_label_transaction_type
        ExportLabel.CATEGORY -> Res.string.export_label_category
        ExportLabel.CATEGORY_TYPE -> Res.string.export_label_category_type
        ExportLabel.FROM_ACCOUNT -> Res.string.export_label_from_account
        ExportLabel.ACCOUNT_TYPE -> Res.string.export_label_account_type
        ExportLabel.TO_ACCOUNT -> Res.string.export_label_to_account
        ExportLabel.AMOUNT -> Res.string.export_label_amount
        ExportLabel.NOTES -> Res.string.export_label_notes
        ExportLabel.TAGS -> Res.string.export_label_tags
    }
}

private class IosExportText(
    private val labels: Map<ExportLabel, String>,
    private val categoryNames: Map<String, String>,
) : ExportText {

    private val amountFormat = NSNumberFormatter().apply {
        locale = NSLocale.currentLocale
        numberStyle = NSNumberFormatterDecimalStyle
        usesGroupingSeparator = false
        minimumFractionDigits = 2u
        maximumFractionDigits = 2u
        roundingMode = NSNumberFormatterRoundHalfUp
    }

    override fun label(label: ExportLabel): String = labels.getValue(label)

    override fun date(instant: Instant): String = instant.toDisplayDate()

    override fun time(instant: Instant): String = instant.toDisplayTime()

    override fun amount(value: Double): String = amountFormat.stringFromNumber(NSNumber(value)) ?: value.toString()

    override fun enumName(value: Enum<*>): String = value.name.lowercase().replaceFirstChar { it.uppercase() }

    override fun categoryName(category: Category): String = category.defaultKey?.let { categoryNames[it] } ?: category.name
}
