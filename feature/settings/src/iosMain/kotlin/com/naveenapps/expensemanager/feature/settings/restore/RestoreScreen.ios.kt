package com.naveenapps.expensemanager.feature.settings.restore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.naveenapps.expensemanager.core.repository.AppRestarter
import org.koin.compose.koinInject
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.darwin.NSObject

/** The Files picker; [onPicked] gets the path of the app's copy of the picked file. */
@Composable
internal actual fun rememberBackupFilePicker(onPicked: (location: String?) -> Unit): () -> Boolean {
    val latest = rememberUpdatedState(onPicked)
    val delegate = remember { BackupPickerDelegate { latest.value(it) } }
    return remember(delegate) {
        {
            // Any file: .aes backups have no registered type, so filtering would hide them.
            val picker = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeItem), asCopy = true)
            picker.delegate = delegate
            picker.allowsMultipleSelection = false
            val top = topViewController()
            top?.presentViewController(picker, animated = true, completion = null)
            top != null
        }
    }
}

@Composable
internal actual fun rememberRestartApp(): () -> Unit {
    val restarter = koinInject<AppRestarter>()
    return remember(restarter) { { restarter.restart() } }
}

private class BackupPickerDelegate(private val onPicked: (String?) -> Unit) :
    NSObject(),
    UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        onPicked((didPickDocumentsAtURLs.firstOrNull() as? NSURL)?.path)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) = onPicked(null)
}

private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (true) top = top.presentedViewController ?: return top
}
