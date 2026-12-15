package com.naveenapps.expensemanager.core.designsystem.icons

import com.naveenapps.expensemanager.core.designsystem.resources.Res
import com.naveenapps.expensemanager.core.designsystem.resources.account_balance
import com.naveenapps.expensemanager.core.designsystem.resources.allDrawableResources
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.BASE_ACCOUNT_LIST
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.BASE_CATEGORY_LIST
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Stored icon names resolve on every platform, in both forms users' databases hold (OpenSpec
 * change make-designsystem-resources-multiplatform, design D5). Runs on the JVM and the iOS
 * simulator.
 */
@OptIn(ExperimentalResourceApi::class)
class EmIconNamesTest {

    private val storedNames: List<String> =
        BASE_CATEGORY_LIST.map { it.storedIcon.name } + BASE_ACCOUNT_LIST.map { it.storedIcon.name } + emPickerIconNames

    @Test
    fun everyDefaultAndPickerIconExists() {
        storedNames.forEach { name ->
            assertNotNull(Res.allDrawableResources[name], "no drawable named $name")
        }
    }

    @Test
    fun plainNamesResolveToTheirDrawable() {
        storedNames.forEach { name ->
            assertEquals(Res.allDrawableResources[name], emIconFor(name), name)
        }
    }

    @Test
    fun qualifiedNamesFromThePickerResolveToo() {
        storedNames.forEach { name ->
            val qualified = "com.naveenapps.expensemanager:drawable/$name"
            assertEquals(name, emIconName(qualified))
            assertEquals(Res.allDrawableResources[name], emIconFor(qualified), qualified)
        }
    }

    @Test
    fun anUnknownNameShowsAccountBalance() {
        assertEquals(Res.drawable.account_balance, emIconFor("no_such_icon"))
        assertEquals(Res.drawable.account_balance, emIconFor(""))
    }

    @Test
    fun thePickerOffersFortyNineDistinctIcons() {
        assertEquals(49, emPickerIconNames.size)
        assertTrue(emPickerIconNames.toSet().size == emPickerIconNames.size)
    }
}
