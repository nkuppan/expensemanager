package com.naveenapps.expensemanager.appshell.analytics

import com.naveenapps.expensemanager.core.model.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

/** The buckets and names iOS sends are Android's (OpenSpec change add-ios-user-properties). */
class UserPropertiesBucketsCommonTest {

    @Test
    fun transactionsAreBucketed() {
        assertEquals(
            listOf("0", "1", "2-5", "2-5", "6-20", "6-20", "21-100", "21-100", "100+", "100+"),
            listOf(0, 1, 2, 5, 6, 20, 21, 100, 101, 5000).map { UserPropertiesTracker.transactionsBucket(it) },
        )
    }

    @Test
    fun accountsAreBucketedAtFive() {
        assertEquals(listOf("0", "1", "2", "3", "4", "5+", "5+", "5+"), (0..7).map { UserPropertiesTracker.accountsBucket(it) })
    }

    @Test
    fun everyThemeModeHasItsName() {
        assertEquals(
            listOf("system", "light", "dark", "battery"),
            ThemeMode.entries.map { UserPropertiesTracker.themeName(it.storedValue) },
        )
        assertEquals("other", UserPropertiesTracker.themeName(42))
    }
}
