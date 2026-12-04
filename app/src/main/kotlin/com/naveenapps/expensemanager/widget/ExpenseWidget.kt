// Glance widgets can't read the Compose theme, so the widget keeps its own colours and sizes.
@file:Suppress("HardcodedColor", "HardcodedTextStyle", "HardcodedShape", "RawMaterialUsage")

package com.naveenapps.expensemanager.widget

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.naveenapps.expensemanager.QuickAdd
import com.naveenapps.expensemanager.R
import com.naveenapps.expensemanager.core.common.utils.localizedCategoryName
import com.naveenapps.expensemanager.core.designsystem.icons.emIconName
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetCurrencyUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.currency.GetFormattedAmountUseCase
import com.naveenapps.expensemanager.core.domain.usecase.settings.filter.daterange.GetDateRangeUseCase
import com.naveenapps.expensemanager.core.domain.usecase.transaction.GetTransactionWithFilterUseCase
import com.naveenapps.expensemanager.core.model.TransactionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.koin.core.context.GlobalContext

internal fun fixedColor(color: Color): ColorProvider = androidx.glance.color.ColorProvider(day = color, night = color)

data class ExpenseWidgetData(
    val income: Double,
    val expenses: Double,
    val balanceStr: String,
    val incomeStr: String,
    val expensesStr: String,
    val changePercent: Double,
    val recentTransactions: List<WidgetTransaction>,
)

data class WidgetTransaction(
    val name: String,
    val iconName: String,
    val iconBgColor: String,
    val amountStr: String,
    val isIncome: Boolean,
)

/** Follows the system light/dark theme (the widget used to be dark only). */
private fun dayNight(day: Color, night: Color): ColorProvider = androidx.glance.color.ColorProvider(day = day, night = night)

object WidgetColors {
    val Background = dayNight(Color(0xFFF5F6FB), Color(0xFF1A1F3C))
    val Surface = dayNight(Color(0xFFE8EAF3), Color(0xFF252B50))
    val Track = dayNight(Color(0xFFDDE0EC), Color(0xFF2A2F50))
    val Divider = dayNight(Color(0x331A1F3C), Color(0x33FFFFFF))
    val Text = dayNight(Color(0xFF1A1F3C), Color.White)
    val TextDim = dayNight(Color(0x991A1F3C), Color(0x99FFFFFF))
    val Green = dayNight(Color(0xFF1B7F5C), Color(0xFF5DCAA5))
    val Red = dayNight(Color(0xFFB8492A), Color(0xFFF0997B))
    val Purple = dayNight(Color(0xFF544BC2), Color(0xFF7F77DD))
    val GreenBg = dayNight(Color(0x261B7F5C), Color(0x265DCAA5))
    val RedBg = dayNight(Color(0x26B8492A), Color(0x26F0997B))
    val PurpleBg = dayNight(Color(0x26544BC2), Color(0x267F77DD))

    // Brand accent (website dark theme) for the quick-add button; works on both backgrounds.
    val Accent = fixedColor(Color(0xFF22C97A))
    val OnAccent = fixedColor(Color(0xFF062014))

    // Category icons sit on their own coloured chip.
    val OnIcon = fixedColor(Color.White)
}

/**
 * The widget's drawable for a stored icon name: the same name rule as the app (emIconName: plain
 * or qualified), then the icons generated from core:designsystem (generateWidgetIcons).
 */
internal fun iconResForName(storedName: String): Int = when (emIconName(storedName)) {
    "account_balance" -> com.naveenapps.expensemanager.R.drawable.account_balance
    "account_balance_wallet" -> com.naveenapps.expensemanager.R.drawable.account_balance_wallet
    "agriculture" -> com.naveenapps.expensemanager.R.drawable.agriculture
    "apartment" -> com.naveenapps.expensemanager.R.drawable.apartment
    "apparel" -> com.naveenapps.expensemanager.R.drawable.apparel
    "car_rental" -> com.naveenapps.expensemanager.R.drawable.car_rental
    "car_repair" -> com.naveenapps.expensemanager.R.drawable.car_repair
    "credit_card" -> com.naveenapps.expensemanager.R.drawable.credit_card
    "devices" -> com.naveenapps.expensemanager.R.drawable.devices
    "dinner_dining" -> com.naveenapps.expensemanager.R.drawable.dinner_dining
    "directions_bike" -> com.naveenapps.expensemanager.R.drawable.directions_bike
    "directions_boat" -> com.naveenapps.expensemanager.R.drawable.directions_boat
    "directions_bus" -> com.naveenapps.expensemanager.R.drawable.directions_bus
    "directions_car" -> com.naveenapps.expensemanager.R.drawable.directions_car
    "diversity" -> com.naveenapps.expensemanager.R.drawable.diversity
    "electric_rickshaw" -> com.naveenapps.expensemanager.R.drawable.electric_rickshaw
    "electric_scooter" -> com.naveenapps.expensemanager.R.drawable.electric_scooter
    "emoji_food_beverage" -> com.naveenapps.expensemanager.R.drawable.emoji_food_beverage
    "featured_seasonal_and_gifts" -> com.naveenapps.expensemanager.R.drawable.featured_seasonal_and_gifts
    "fitness_center" -> com.naveenapps.expensemanager.R.drawable.fitness_center
    "flight" -> com.naveenapps.expensemanager.R.drawable.flight
    "flights_and_hotels" -> com.naveenapps.expensemanager.R.drawable.flights_and_hotels
    "fluid_med" -> com.naveenapps.expensemanager.R.drawable.fluid_med
    "hiking" -> com.naveenapps.expensemanager.R.drawable.hiking
    "home_health" -> com.naveenapps.expensemanager.R.drawable.home_health
    "interactive_space" -> com.naveenapps.expensemanager.R.drawable.interactive_space
    "kayaking" -> com.naveenapps.expensemanager.R.drawable.kayaking
    "laptop_chromebook" -> com.naveenapps.expensemanager.R.drawable.laptop_chromebook
    "liquor" -> com.naveenapps.expensemanager.R.drawable.liquor
    "local_shipping" -> com.naveenapps.expensemanager.R.drawable.local_shipping
    "lunch_dining" -> com.naveenapps.expensemanager.R.drawable.lunch_dining
    "medication" -> com.naveenapps.expensemanager.R.drawable.medication
    "medication_liquid" -> com.naveenapps.expensemanager.R.drawable.medication_liquid
    "other_admission" -> com.naveenapps.expensemanager.R.drawable.other_admission
    "payments" -> com.naveenapps.expensemanager.R.drawable.payments
    "pool" -> com.naveenapps.expensemanager.R.drawable.pool
    "qr_code" -> com.naveenapps.expensemanager.R.drawable.qr_code
    "redeem" -> com.naveenapps.expensemanager.R.drawable.redeem
    "restaurant" -> com.naveenapps.expensemanager.R.drawable.restaurant
    "savings" -> com.naveenapps.expensemanager.R.drawable.savings
    "shopping_cart" -> com.naveenapps.expensemanager.R.drawable.shopping_cart
    "snowmobile" -> com.naveenapps.expensemanager.R.drawable.snowmobile
    "sports_esports" -> com.naveenapps.expensemanager.R.drawable.sports_esports
    "sports_soccer" -> com.naveenapps.expensemanager.R.drawable.sports_soccer
    "sports_tennis" -> com.naveenapps.expensemanager.R.drawable.sports_tennis
    "store" -> com.naveenapps.expensemanager.R.drawable.store
    "train" -> com.naveenapps.expensemanager.R.drawable.train
    "travel" -> com.naveenapps.expensemanager.R.drawable.travel
    else -> com.naveenapps.expensemanager.R.drawable.wallet
}

/**
 * No onUpdate override: GlanceAppWidgetReceiver already holds the broadcast open (goAsync) while
 * it updates the widget, and finishes it itself. A second goAsync()/finish() here crashed with
 * "Broadcast already finished". Fresh data is loaded in [ExpenseWidget.provideGlance] instead,
 * which runs for every update in Glance's own background session.
 */
class ExpenseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ExpenseWidget()
}

private data class WidgetRefreshData(
    val income: Double,
    val expenses: Double,
    val incomeStr: String,
    val expenseStr: String,
    val balanceStr: String,
    val recentStr: String,
)

/** Reads the current totals and recent transactions, or null if the app isn't set up yet. */
private suspend fun loadWidgetData(context: Context): WidgetRefreshData? {
    val koin = runCatching { GlobalContext.get() }.getOrNull() ?: return null

    val getCurrency = koin.get<GetCurrencyUseCase>()
    val getTransactions = koin.get<GetTransactionWithFilterUseCase>()
    val getDateRange = koin.get<GetDateRangeUseCase>()
    val formatAmount = koin.get<GetFormattedAmountUseCase>()

    return combine(
        getCurrency.invoke(),
        getTransactions.invoke(),
        getDateRange.invoke(),
    ) { currency, transactions, _ ->
        val incomeValue = transactions
            ?.filter { it.type == TransactionType.INCOME }
            ?.sumOf { it.amount.amount } ?: 0.0
        val expenseValue = transactions
            ?.filter { it.type == TransactionType.EXPENSE }
            ?.sumOf { it.amount.amount } ?: 0.0

        val incomeStr = formatAmount.invoke(incomeValue, currency).amountString.orEmpty()
        val expenseStr = formatAmount.invoke(expenseValue, currency).amountString.orEmpty()
        val balanceStr = formatAmount.invoke(incomeValue - expenseValue, currency).amountString.orEmpty()

        // Serialize last 3 transactions; \u0001 = field sep, \u0002 = record sep
        val recentStr = (transactions ?: emptyList())
            .sortedByDescending { it.createdOn }
            .take(3)
            .joinToString("\u0002") { tx ->
                val categoryName = context.localizedCategoryName(tx.category.defaultKey, tx.category.name)
                val displayName = tx.notes.ifBlank { categoryName }
                val amtStr = formatAmount.invoke(tx.amount.amount, currency).amountString.orEmpty()
                "$displayName\u0001${tx.category.storedIcon.name}\u0001${tx.category.storedIcon.backgroundColor}\u0001$amtStr\u0001${tx.type == TransactionType.INCOME}"
            }

        WidgetRefreshData(incomeValue, expenseValue, incomeStr, expenseStr, balanceStr, recentStr)
    }.first()
}

private suspend fun saveWidgetData(context: Context, id: GlanceId, data: WidgetRefreshData) {
    updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) { prefs ->
        prefs.toMutablePreferences().also {
            it[ExpenseWidget.PREF_INCOME] = data.income.toString()
            it[ExpenseWidget.PREF_EXPENSE] = data.expenses.toString()
            it[ExpenseWidget.PREF_INCOME_STR] = data.incomeStr
            it[ExpenseWidget.PREF_EXPENSE_STR] = data.expenseStr
            it[ExpenseWidget.PREF_BALANCE_STR] = data.balanceStr
            it[ExpenseWidget.PREF_RECENT_TXN] = data.recentStr
        }
    }
}

/** Reloads the data and redraws every placed widget (app changes, the refresh button). */
internal suspend fun refreshExpenseWidgetData(context: Context) {
    val data = loadWidgetData(context) ?: return
    GlanceAppWidgetManager(context)
        .getGlanceIds(ExpenseWidget::class.java)
        .forEach { id ->
            saveWidgetData(context, id, data)
            ExpenseWidget().update(context, id)
        }
}

/**
 * Keeps placed widgets in step with the data while the app process is alive. The widget used
 * to change only on its 30-minute update period or the refresh button, so a transaction added
 * from the widget's own "+" didn't show up on it. Any change to transactions, the currency or
 * the selected period now re-renders it shortly after.
 */
@OptIn(FlowPreview::class)
internal fun observeDataForWidget(context: Context, scope: CoroutineScope) {
    val koin = runCatching { GlobalContext.get() }.getOrNull() ?: return
    combine(
        koin.get<GetCurrencyUseCase>().invoke(),
        koin.get<GetTransactionWithFilterUseCase>().invoke(),
        koin.get<GetDateRangeUseCase>().invoke(),
    ) { _, _, _ -> }
        .drop(1) // the current state is already on screen
        .debounce(WIDGET_REFRESH_DEBOUNCE_MS)
        .onEach {
            val hasWidgets = GlanceAppWidgetManager(context).getGlanceIds(ExpenseWidget::class.java).isNotEmpty()
            if (hasWidgets) refreshExpenseWidgetData(context)
        }
        .catch { Log.w("ExpenseWidget", "Widget refresh failed", it) }
        .launchIn(scope)
}

private const val WIDGET_REFRESH_DEBOUNCE_MS = 500L

class RefreshExpenseWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        refreshExpenseWidgetData(context)
    }
}

class ExpenseWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Responsive(
        setOf(
            COMPACT,
            STANDARD,
            EXPANDED,
        ),
    )

    companion object {
        private val COMPACT = DpSize(180.dp, 80.dp)
        private val STANDARD = DpSize(180.dp, 180.dp)
        private val EXPANDED = DpSize(360.dp, 180.dp)

        val PREF_INCOME = stringPreferencesKey("expense_widget_income")
        val PREF_EXPENSE = stringPreferencesKey("expense_widget_expense")
        val PREF_INCOME_STR = stringPreferencesKey("expense_widget_income_str")
        val PREF_EXPENSE_STR = stringPreferencesKey("expense_widget_expense_str")
        val PREF_BALANCE_STR = stringPreferencesKey("expense_widget_balance_str")
        val PREF_RECENT_TXN = stringPreferencesKey("expense_widget_recent_txn")
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Runs for every update (system period, widget placed, update() calls) inside Glance's
        // own background session, so loading here needs no goAsync. If loading fails the last
        // saved figures are shown.
        runCatching { loadWidgetData(context) }
            .onFailure { Log.w("ExpenseWidget", "Widget data load failed", it) }
            .getOrNull()
            ?.let { saveWidgetData(context, id, it) }
        provideContent {
            val prefs = currentState<Preferences>()
            val income = prefs[PREF_INCOME]?.toDoubleOrNull() ?: 0.0
            val expenses = prefs[PREF_EXPENSE]?.toDoubleOrNull() ?: 0.0
            val incomeStr = prefs[PREF_INCOME_STR].orEmpty()
            val expensesStr = prefs[PREF_EXPENSE_STR].orEmpty()
            val balanceStr = prefs[PREF_BALANCE_STR].orEmpty()
            val savingsRate = if (income > 0.0) {
                kotlin.math.round(((income - expenses) / income) * 1000.0) / 10.0
            } else {
                0.0
            }
            val recentTxns = prefs[PREF_RECENT_TXN]
                ?.split("\u0002")
                ?.filter { it.isNotBlank() }
                ?.mapNotNull { record ->
                    val parts = record.split("\u0001")
                    if (parts.size >= 5) {
                        WidgetTransaction(
                            name = parts[0],
                            iconName = parts[1],
                            iconBgColor = parts[2],
                            amountStr = parts[3],
                            isIncome = parts[4].toBoolean(),
                        )
                    } else {
                        null
                    }
                } ?: emptyList()

            val data = ExpenseWidgetData(
                income = income,
                expenses = expenses,
                balanceStr = balanceStr,
                incomeStr = incomeStr,
                expensesStr = expensesStr,
                changePercent = savingsRate,
                recentTransactions = recentTxns,
            )
            val size = LocalSize.current

            GlanceTheme {
                when {
                    size.width >= EXPANDED.width -> ExpandedWidget(data)
                    size.height >= STANDARD.height -> StandardWidget(data)
                    else -> CompactWidget(data)
                }
            }
        }
    }
}

@Composable
fun CompactWidget(data: ExpenseWidgetData) {
    // Tapping anywhere opens the app. The figures refresh on their own after every change, so the
    // compact size no longer spends its whole surface on a manual refresh.
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetColors.Background)
            .cornerRadius(20.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable(actionStartActivity(openAppIntent(LocalContext.current))),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(38.dp)
                    .background(WidgetColors.PurpleBg)
                    .cornerRadius(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(com.naveenapps.expensemanager.R.drawable.wallet),
                    contentDescription = null,
                    modifier = GlanceModifier.size(20.dp),
                    colorFilter = ColorFilter.tint(WidgetColors.Purple),
                )
            }

            Spacer(modifier = GlanceModifier.width(12.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = widgetString(R.string.widget_net),
                    style = TextStyle(
                        color = WidgetColors.TextDim,
                        fontSize = 10.sp,
                    ),
                )
                Text(
                    text = data.balanceStr,
                    style = TextStyle(
                        color = WidgetColors.Text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }

            Box(
                modifier = GlanceModifier
                    .width(0.5.dp)
                    .height(36.dp)
                    .background(WidgetColors.TextDim),
            ) {}

            Spacer(modifier = GlanceModifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = widgetString(R.string.widget_expenses),
                    style = TextStyle(
                        color = WidgetColors.TextDim,
                        fontSize = 10.sp,
                    ),
                )
                Text(
                    text = data.expensesStr,
                    style = TextStyle(
                        color = WidgetColors.Red,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }

            Spacer(modifier = GlanceModifier.width(12.dp))

            AddExpenseButton(size = 36.dp, iconSize = 20.dp, corner = 12.dp)
        }
    }
}

@Composable
fun StandardWidget(data: ExpenseWidgetData) {
    val spentPercent = if (data.income > 0.0) {
        ((data.expenses / data.income) * 100).toInt().coerceIn(0, 100)
    } else {
        0
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetColors.Background)
            .cornerRadius(20.dp)
            .padding(16.dp)
            .clickable(actionStartActivity(openAppIntent(LocalContext.current))),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = widgetString(R.string.widget_net_this_period),
                    style = TextStyle(
                        color = WidgetColors.TextDim,
                        fontSize = 11.sp,
                    ),
                )
                Text(
                    text = data.balanceStr,
                    style = TextStyle(
                        color = WidgetColors.Text,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                SavingsPill(data)
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            AddExpenseButton(size = 34.dp, iconSize = 20.dp, corner = 10.dp)

            Spacer(modifier = GlanceModifier.width(6.dp))

            Box(
                modifier = GlanceModifier
                    .size(34.dp)
                    .background(WidgetColors.PurpleBg)
                    .cornerRadius(10.dp)
                    .clickable(actionRunCallback<RefreshExpenseWidgetAction>()),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(com.naveenapps.expensemanager.R.drawable.ic_sync),
                    contentDescription = widgetString(R.string.widget_refresh),
                    modifier = GlanceModifier.size(18.dp),
                    colorFilter = ColorFilter.tint(WidgetColors.Purple),
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(12.dp))

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            StatPill(
                label = widgetString(R.string.widget_income),
                value = data.incomeStr,
                valueColor = WidgetColors.Green,
                modifier = GlanceModifier.defaultWeight(),
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            StatPill(
                label = widgetString(R.string.widget_expenses),
                value = data.expensesStr,
                valueColor = WidgetColors.Red,
                modifier = GlanceModifier.defaultWeight(),
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        LinearProgressIndicator(
            progress = spentPercent / 100f,
            modifier = GlanceModifier.fillMaxWidth().height(5.dp).cornerRadius(99.dp),
            color = WidgetColors.Red,
            backgroundColor = WidgetColors.Track,
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = widgetString(R.string.widget_income_spent_percent, spentPercent),
                style = TextStyle(color = WidgetColors.TextDim, fontSize = 10.sp),
                modifier = GlanceModifier.defaultWeight(),
            )
            Text(
                text = if (data.expenses > data.income) {
                    widgetString(R.string.widget_spent_more_than_earned)
                } else {
                    widgetString(R.string.widget_amount_saved, data.balanceStr)
                },
                style = TextStyle(color = WidgetColors.TextDim, fontSize = 10.sp),
            )
        }
    }
}

@Composable
private fun widgetString(@StringRes id: Int, vararg args: Any): String = LocalContext.current.getString(id, *args)

/**
 * "x% saved" while income covers spending, "Spent more than earned" once it doesn't, and
 * nothing when there's no income in the period (a 0% figure would be meaningless).
 */
@Composable
private fun SavingsPill(data: ExpenseWidgetData) {
    if (data.income <= 0.0) return
    val overspent = data.expenses > data.income
    Spacer(modifier = GlanceModifier.height(4.dp))
    Row(
        modifier = GlanceModifier
            .background(if (overspent) WidgetColors.RedBg else WidgetColors.GreenBg)
            .cornerRadius(20.dp)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (overspent) {
                widgetString(R.string.widget_spent_more_than_earned)
            } else {
                widgetString(R.string.widget_saved_percent, data.changePercent.toString())
            },
            style = TextStyle(
                color = if (overspent) WidgetColors.Red else WidgetColors.Green,
                fontSize = 10.sp,
            ),
        )
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    valueColor: ColorProvider,
    modifier: GlanceModifier = GlanceModifier,
) {
    Column(
        modifier = modifier
            .background(WidgetColors.Surface)
            .cornerRadius(10.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = TextStyle(color = WidgetColors.TextDim, fontSize = 10.sp),
        )
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

@Composable
fun ExpandedWidget(data: ExpenseWidgetData) {
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetColors.Background)
            .cornerRadius(20.dp)
            .padding(16.dp)
            .clickable(actionStartActivity(openAppIntent(LocalContext.current))),
    ) {
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight(),
        ) {
            Text(
                text = widgetString(R.string.widget_net_this_period),
                style = TextStyle(color = WidgetColors.TextDim, fontSize = 10.sp),
            )
            Text(
                text = data.balanceStr,
                style = TextStyle(
                    color = WidgetColors.Text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            SavingsPill(data)

            Spacer(modifier = GlanceModifier.defaultWeight())

            Row(modifier = GlanceModifier.fillMaxWidth()) {
                MiniStatBox(
                    label = widgetString(R.string.widget_income),
                    value = data.incomeStr,
                    valueColor = WidgetColors.Green,
                    modifier = GlanceModifier.defaultWeight(),
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                MiniStatBox(
                    label = widgetString(R.string.widget_spent),
                    value = data.expensesStr,
                    valueColor = WidgetColors.Red,
                    modifier = GlanceModifier.defaultWeight(),
                )
            }
        }

        Spacer(modifier = GlanceModifier.width(12.dp))
        Box(
            modifier = GlanceModifier
                .width(0.5.dp)
                .fillMaxHeight()
                .background(WidgetColors.Divider),
        ) {}
        Spacer(modifier = GlanceModifier.width(12.dp))

        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight(),
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = widgetString(R.string.widget_recent),
                    style = TextStyle(color = WidgetColors.TextDim, fontSize = 10.sp),
                    modifier = GlanceModifier.defaultWeight(),
                )
                // The buttons stay small visually but each sits in a 48dp tap area, which also
                // provides the spacing (hence no spacer between them and a smaller gap below).
                AddExpenseButton(size = 22.dp, iconSize = 14.dp, corner = 6.dp, touchSize = MIN_TOUCH_TARGET)
                Box(
                    modifier = GlanceModifier
                        .size(MIN_TOUCH_TARGET)
                        .clickable(actionRunCallback<RefreshExpenseWidgetAction>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(22.dp)
                            .background(WidgetColors.PurpleBg)
                            .cornerRadius(6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            provider = ImageProvider(com.naveenapps.expensemanager.R.drawable.ic_sync),
                            contentDescription = widgetString(R.string.widget_refresh),
                            modifier = GlanceModifier.size(13.dp),
                            colorFilter = ColorFilter.tint(WidgetColors.Purple),
                        )
                    }
                }
            }
            Spacer(modifier = GlanceModifier.height(4.dp))

            if (data.recentTransactions.isEmpty()) {
                Text(
                    text = widgetString(R.string.widget_no_transactions),
                    style = TextStyle(color = WidgetColors.TextDim, fontSize = 11.sp),
                )
            } else {
                data.recentTransactions.forEach { tx ->
                    TransactionRow(tx)
                    Spacer(modifier = GlanceModifier.height(7.dp))
                }
            }
        }
    }
}

@Composable
private fun MiniStatBox(
    label: String,
    value: String,
    valueColor: ColorProvider,
    modifier: GlanceModifier = GlanceModifier,
) {
    Column(
        modifier = modifier
            .background(WidgetColors.Surface)
            .cornerRadius(8.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = TextStyle(color = WidgetColors.TextDim, fontSize = 9.sp),
        )
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

@Composable
private fun TransactionRow(tx: WidgetTransaction) {
    val iconRes = iconResForName(tx.iconName)
    val bgColor = try {
        Color(tx.iconBgColor.toColorInt())
    } catch (_: Exception) {
        Color(0xFF252B50)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = GlanceModifier
                .size(24.dp)
                .background(bgColor)
                .cornerRadius(7.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(iconRes),
                contentDescription = null,
                modifier = GlanceModifier.size(14.dp),
                colorFilter = ColorFilter.tint(WidgetColors.OnIcon),
            )
        }
        Spacer(modifier = GlanceModifier.width(7.dp))
        Text(
            text = tx.name,
            style = TextStyle(color = WidgetColors.Text, fontSize = 11.sp),
            modifier = GlanceModifier.defaultWeight(),
            maxLines = 1,
        )
        Text(
            text = if (tx.isIncome) "+${tx.amountStr}" else tx.amountStr,
            style = TextStyle(
                color = if (tx.isIncome) WidgetColors.Green else WidgetColors.Red,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

/**
 * Quick add: opens the app straight on the new-transaction keypad (see QuickAdd). Its own
 * clickable wins over the widget's tap-to-open background, as does the refresh button's.
 */
@Composable
private fun AddExpenseButton(
    size: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    corner: androidx.compose.ui.unit.Dp,
    // Tappable area; larger than [size] when the visible button is smaller than 48dp.
    touchSize: androidx.compose.ui.unit.Dp = size,
) {
    val context = LocalContext.current
    Box(
        modifier = GlanceModifier
            .size(touchSize)
            .clickable(actionStartActivity(QuickAdd.widgetIntent(context))),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = GlanceModifier
                .size(size)
                .background(WidgetColors.Accent)
                .cornerRadius(corner),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(com.naveenapps.expensemanager.R.drawable.ic_quick_add),
                contentDescription = context.getString(com.naveenapps.expensemanager.R.string.shortcut_add_expense_short),
                modifier = GlanceModifier.size(iconSize),
                colorFilter = ColorFilter.tint(WidgetColors.OnAccent),
            )
        }
    }
}

private val MIN_TOUCH_TARGET = 48.dp

/** Action of the widget body's "open the app" intent, so MainActivity can count widget use. */
const val ACTION_OPEN_FROM_WIDGET = "com.naveenapps.expensemanager.OPEN_FROM_WIDGET"

/**
 * Tapping the widget body opens the app: an app already running comes to the front where the user
 * left it (SINGLE_TOP delivers this intent to the existing MainActivity instead of stacking or
 * recreating one), otherwise it starts on Home. Its own action lets MainActivity log every tap,
 * which a launcher-style intent wouldn't: Android brings that task forward without delivering it.
 */
private fun openAppIntent(context: Context): Intent = Intent(context, com.naveenapps.expensemanager.MainActivity::class.java)
    .setAction(ACTION_OPEN_FROM_WIDGET)
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
