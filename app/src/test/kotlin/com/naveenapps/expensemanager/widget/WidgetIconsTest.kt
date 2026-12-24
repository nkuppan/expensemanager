package com.naveenapps.expensemanager.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.naveenapps.expensemanager.R
import com.naveenapps.expensemanager.core.designsystem.icons.emPickerIconNames
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.BASE_ACCOUNT_LIST
import com.naveenapps.expensemanager.core.domain.usecase.settings.onboarding.BASE_CATEGORY_LIST
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The widget draws every picker and default-data icon from the drawables generated from
 * core:designsystem, for both stored name forms (OpenSpec change
 * make-designsystem-resources-multiplatform, design D6). Before 1.4.36 icons picked in the app
 * showed a wallet on the widget.
 */
@RunWith(RobolectricTestRunner::class)
class WidgetIconsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val names: List<String> =
        (emPickerIconNames + BASE_CATEGORY_LIST.map { it.storedIcon.name } + BASE_ACCOUNT_LIST.map { it.storedIcon.name }).distinct()

    @Test
    fun everyIconHasItsOwnWidgetDrawable() {
        names.forEach { name ->
            assertEquals(name, name, context.resources.getResourceEntryName(iconResForName(name)))
        }
    }

    @Test
    fun namesStoredByTheOldPickerWorkToo() {
        names.forEach { name ->
            val qualified = "com.naveenapps.expensemanager:drawable/$name"
            assertEquals(qualified, name, context.resources.getResourceEntryName(iconResForName(qualified)))
        }
    }

    @Test
    fun anUnknownNameShowsTheWallet() {
        assertEquals(R.drawable.wallet, iconResForName("no_such_icon"))
    }
}
