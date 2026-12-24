package com.naveenapps.expensemanager.core.designsystem.icons

import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.account_balance
import com.naveenapps.expensemanager.core.designsystem.resources.allDrawableResources
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

/*
 * Category and account icons by their stored name, on every platform (OpenSpec change
 * make-designsystem-resources-multiplatform, design D5).
 *
 * Users' databases hold two forms: the plain name the default data writes ("flight") and the
 * qualified Android resource name the icon picker wrote until 1.4.35
 * ("com.naveenapps.expensemanager:drawable/flight"). Both resolve; the picker now writes the plain
 * name, which every older version also reads.
 */

/** The drawable name in a stored icon name: the part after the last '/'. */
fun emIconName(storedName: String): String = storedName.substringAfterLast('/')

/** The drawable for a stored icon name; `account_balance` when there is none by that name. */
@OptIn(ExperimentalResourceApi::class)
fun emIconFor(storedName: String): DrawableResource = Res.allDrawableResources[emIconName(storedName)] ?: Res.drawable.account_balance

/** The icons the picker offers, by name (the values it stores), in the order it shows them. */
val emPickerIconNames: List<String> = listOf(
    "account_balance",
    "account_balance_wallet",
    "agriculture",
    "apartment",
    "apparel",
    "car_rental",
    "car_repair",
    "credit_card",
    "devices",
    "dinner_dining",
    "directions_bike",
    "directions_boat",
    "directions_bus",
    "directions_car",
    "diversity",
    "electric_rickshaw",
    "electric_scooter",
    "emoji_food_beverage",
    "featured_seasonal_and_gifts",
    "fitness_center",
    "flight",
    "flights_and_hotels",
    "fluid_med",
    "hiking",
    "home_health",
    "interactive_space",
    "kayaking",
    "laptop_chromebook",
    "liquor",
    "local_shipping",
    "lunch_dining",
    "medication",
    "medication_liquid",
    "other_admission",
    "payments",
    "pool",
    "qr_code",
    "redeem",
    "restaurant",
    "savings",
    "shopping_cart",
    "snowmobile",
    "sports_esports",
    "sports_soccer",
    "sports_tennis",
    "store",
    "train",
    "travel",
    "wallet",
)
