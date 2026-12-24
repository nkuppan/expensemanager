package com.naveenapps.expensemanager.feature.debt

import com.naveenapps.expensemanager.core.model.DebtEntryKind
import com.naveenapps.expensemanager.feature.debt.resources.Res as DebtRes
import com.naveenapps.expensemanager.feature.debt.resources.debt_account_from
import com.naveenapps.expensemanager.feature.debt.resources.debt_account_into
import com.naveenapps.expensemanager.feature.debt.resources.debt_kind_borrowed
import com.naveenapps.expensemanager.feature.debt.resources.debt_kind_lent
import com.naveenapps.expensemanager.feature.debt.resources.debt_kind_paid
import com.naveenapps.expensemanager.feature.debt.resources.debt_kind_received
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource

/** Short label for an entry kind: "Lent", "Borrowed", "Got back", "Paid back". */
fun DebtEntryKind.labelRes(): StringResource = when (this) {
    DebtEntryKind.LENT -> DebtRes.string.debt_kind_lent
    DebtEntryKind.BORROWED -> DebtRes.string.debt_kind_borrowed
    DebtEntryKind.RECEIVED -> DebtRes.string.debt_kind_received
    DebtEntryKind.PAID -> DebtRes.string.debt_kind_paid
}

/** Where the money went or came from, as the account field's label. */
fun DebtEntryKind.accountLabelRes(): StringResource = when (this) {
    DebtEntryKind.LENT, DebtEntryKind.PAID -> DebtRes.string.debt_account_from
    DebtEntryKind.BORROWED, DebtEntryKind.RECEIVED -> DebtRes.string.debt_account_into
}

/** Whether a person's balance means they owe the user, the user owes them, or it's settled. */
enum class DebtStatus { OWES_YOU, YOU_OWE, SETTLED }

fun debtStatusOf(balanceMilli: Long): DebtStatus = when {
    balanceMilli > 0 -> DebtStatus.OWES_YOU
    balanceMilli < 0 -> DebtStatus.YOU_OWE
    else -> DebtStatus.SETTLED
}

/** True when [dueDate] is before the start of today. */
fun isOverdue(
    dueDate: Instant?,
    now: Instant = Clock.System.now(),
    zone: TimeZone = TimeZone.currentSystemDefault(),
): Boolean {
    dueDate ?: return false
    val startOfToday = now.toLocalDateTime(zone).date.atStartOfDayIn(zone)
    return dueDate < startOfToday
}
