package com.naveenapps.expensemanager.feature.tag

import com.naveenapps.expensemanager.core.model.Tag

sealed class TagListAction {

    data object ClosePage : TagListAction()

    data object AddTag : TagListAction()

    data class RenameTag(val tag: Tag) : TagListAction()

    data class ChangeName(val name: String) : TagListAction()

    data object SaveTag : TagListAction()

    data object DismissEditor : TagListAction()

    data class AskDelete(val tag: Tag) : TagListAction()

    data object ConfirmDelete : TagListAction()

    data object DismissDelete : TagListAction()
}
