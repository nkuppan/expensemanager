package com.naveenapps.expensemanager.feature.tag

import org.jetbrains.compose.resources.StringResource

sealed class TagListEvent {

    data class ShowMessage(val message: StringResource) : TagListEvent()
}
