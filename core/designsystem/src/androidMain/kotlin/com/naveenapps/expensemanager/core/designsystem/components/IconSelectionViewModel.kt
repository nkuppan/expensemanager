package com.naveenapps.expensemanager.core.designsystem.components

import androidx.lifecycle.ViewModel
import com.naveenapps.expensemanager.core.designsystem.icons.emPickerIconNames
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The icons the picker offers, by stored name (design D5 of make-designsystem-resources-multiplatform). */
class IconSelectionViewModel : ViewModel() {

    private val _icons = MutableStateFlow(emPickerIconNames)
    val icons = _icons.asStateFlow()
}
