package com.naveenapps.expensemanager.core.data.repository

import java.io.File
import kotlin.test.assertEquals
import org.junit.Test

/** The constant iOS reads is the asset Android reads (add-ios-platform-repositories, design D1). */
class CountriesJsonConstantTest {

    @Test
    fun theConstantEqualsTheAsset() {
        val asset = File("src/androidMain/assets/countries.json").readText()

        assertEquals(asset.length, COUNTRIES_JSON.length)
        assertEquals(asset, COUNTRIES_JSON)
    }
}
