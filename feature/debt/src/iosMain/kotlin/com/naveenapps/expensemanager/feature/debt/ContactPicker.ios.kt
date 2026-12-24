package com.naveenapps.expensemanager.feature.debt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.Contacts.CNContact
import platform.Contacts.CNContactFormatter
import platform.Contacts.CNContactFormatterStyle
import platform.ContactsUI.CNContactPickerDelegateProtocol
import platform.ContactsUI.CNContactPickerViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.darwin.NSObject

/**
 * Apple's contact picker (OpenSpec change add-ios-contact-picker): it runs out of process, so the
 * app needs no Contacts permission and only receives the one contact the user tapped.
 */
@Composable
internal actual fun rememberContactPicker(
    onPicked: (String) -> Unit,
    onNamePicked: (String) -> Unit,
    onUnavailable: () -> Unit,
): (() -> Unit)? {
    val currentOnNamePicked = rememberUpdatedState(onNamePicked)
    // Kept for as long as the screen: UIKit holds its delegate weakly.
    val delegate = remember {
        ContactPickerDelegate { name -> currentOnNamePicked.value(name) }
    }
    return remember(delegate) {
        {
            val picker = CNContactPickerViewController()
            picker.delegate = delegate
            topViewController()?.presentViewController(picker, animated = true, completion = null)
                ?: onUnavailable()
        }
    }
}

private class ContactPickerDelegate(
    private val onName: (String) -> Unit,
) : NSObject(),
    CNContactPickerDelegateProtocol {
    override fun contactPicker(picker: CNContactPickerViewController, didSelectContact: CNContact) {
        val name = CNContactFormatter.stringFromContact(didSelectContact, CNContactFormatterStyle.CNContactFormatterStyleFullName)
        name?.trim()?.takeIf { it.isNotEmpty() }?.let(onName)
    }
}

private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) top = top.presentedViewController
    return top
}
