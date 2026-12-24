package com.naveenapps.expensemanager.appshell

import com.naveenapps.expensemanager.appshell.resources.Res
import com.naveenapps.expensemanager.appshell.resources.home_tab_analysis
import com.naveenapps.expensemanager.appshell.resources.home_tab_categories
import com.naveenapps.expensemanager.appshell.resources.home_tab_home
import com.naveenapps.expensemanager.appshell.resources.home_tab_transactions
import com.naveenapps.expensemanager.appshell.resources.ic_category
import com.naveenapps.expensemanager.appshell.resources.ic_chart
import com.naveenapps.expensemanager.appshell.resources.ic_home
import com.naveenapps.expensemanager.appshell.resources.ic_transfer
import com.naveenapps.expensemanager.core.model.LandingPage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class HomeScreenBottomBarItems(
    val label: StringResource,
    val icon: DrawableResource,
) {
    Home(Res.string.home_tab_home, Res.drawable.ic_home),
    Analysis(Res.string.home_tab_analysis, Res.drawable.ic_chart),
    Transaction(Res.string.home_tab_transactions, Res.drawable.ic_transfer),
    Category(Res.string.home_tab_categories, Res.drawable.ic_category),
}

/** The tab for Settings → Defaults → "Open the app on". */
fun LandingPage.toBottomBarItem(): HomeScreenBottomBarItems = when (this) {
    LandingPage.HOME -> HomeScreenBottomBarItems.Home
    LandingPage.ANALYSIS -> HomeScreenBottomBarItems.Analysis
    LandingPage.TRANSACTIONS -> HomeScreenBottomBarItems.Transaction
    LandingPage.CATEGORIES -> HomeScreenBottomBarItems.Category
}
