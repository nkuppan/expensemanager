package com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding

import com.naveenapps.expensemanager.core.model.Account
import com.naveenapps.expensemanager.core.model.AccountType
import com.naveenapps.expensemanager.core.model.Category
import com.naveenapps.expensemanager.core.model.CategoryType
import com.naveenapps.expensemanager.core.model.StoredIcon
import kotlin.time.Clock

// The categories and accounts every new install starts with, moved unchanged from the Android
// PreloadDatabaseInitializer (OpenSpec change wire-koin-for-ios, design D5). Ids, names, icons,
// colours and default keys must not change: existing data and migrations refer to them.

val BASE_CATEGORY_LIST = listOf(
    Category(
        id = "1",
        name = "Clothing",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "apparel",
            backgroundColor = "#F44336",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "clothing",
    ),
    Category(
        id = "2",
        name = "Entertainment",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "sports_esports",
            backgroundColor = "#E91E63",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "entertainment",
    ),
    Category(
        id = "3",
        name = "Food",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "restaurant",
            backgroundColor = "#9C27B0",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "food",
    ),
    Category(
        id = "4",
        name = "Health",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "home_health",
            backgroundColor = "#673AB7",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "health",
    ),
    Category(
        id = "5",
        name = "Leisure",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "flights_and_hotels",
            backgroundColor = "#3F51B5",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "leisure",
    ),
    Category(
        id = "6",
        name = "Shopping",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "shopping_cart",
            backgroundColor = "#2196F3",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "shopping",
    ),
    Category(
        id = "7",
        name = "Transportation",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "travel",
            backgroundColor = "#03A9F4",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "transportation",
    ),
    Category(
        id = "8",
        name = "Utilities",
        type = CategoryType.EXPENSE,
        storedIcon = StoredIcon(
            name = "other_admission",
            backgroundColor = "#00BCD4",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "utilities",
    ),
    Category(
        id = "9",
        name = "Salary",
        type = CategoryType.INCOME,
        storedIcon = StoredIcon(
            name = "savings",
            backgroundColor = "#4CAF50",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "salary",
    ),
    Category(
        id = "10",
        name = "Gift",
        type = CategoryType.INCOME,
        storedIcon = StoredIcon(
            name = "featured_seasonal_and_gifts",
            backgroundColor = "#E65100",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "gift",
    ),
    Category(
        id = "11",
        name = "Coupons",
        type = CategoryType.INCOME,
        storedIcon = StoredIcon(
            name = "redeem",
            backgroundColor = "#3E2723",
        ),
        createdOn = Clock.System.now(),
        updatedOn = Clock.System.now(),
        defaultKey = "coupons",
    ),
)

/** The accounts a new install starts with; PreloadDefaultDataUseCase gives them the display currency. */
val BASE_ACCOUNT_LIST = listOf(
    Account(
        "1",
        "Cash",
        AccountType.REGULAR,
        storedIcon = StoredIcon(
            name = "savings",
            backgroundColor = "#4CAF50",
        ),
        Clock.System.now(),
        Clock.System.now(),
        currencyCode = "",
    ),
    Account(
        "2",
        "Card-xxx",
        AccountType.CREDIT,
        storedIcon = StoredIcon(
            name = "credit_card",
            backgroundColor = "#4CAF50",
        ),
        Clock.System.now(),
        Clock.System.now(),
        currencyCode = "",
    ),
    Account(
        "3",
        "Bank Account",
        AccountType.REGULAR,
        storedIcon = StoredIcon(
            name = "account_balance",
            backgroundColor = "#4CAF50",
        ),
        Clock.System.now(),
        Clock.System.now(),
        currencyCode = "",
    ),
)
