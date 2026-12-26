package com.naveenapps.expensemanager.feature.transaction.create.receipt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlin.uuid.Uuid
import platform.Foundation.NSError
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.writeToFile
import platform.UIKit.UIApplication
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIViewController
import platform.VisionKit.VNDocumentCameraScan
import platform.VisionKit.VNDocumentCameraViewController
import platform.VisionKit.VNDocumentCameraViewControllerDelegateProtocol
import platform.darwin.NSObject

/**
 * Scans a receipt with VisionKit's document camera (OpenSpec change add-ios-receipt-scan): the first
 * page goes to a temporary JPEG and [onScanned] gets its path; [VisionReceiptTextReader] reads it.
 * Null where the device has no document camera (the simulator), so the form hides "Scan".
 */
@Composable
internal actual fun rememberPlatformReceiptScanner(
    onScanned: (String) -> Unit,
    onPreparing: () -> Unit,
    onFailed: () -> Unit,
): (() -> Unit)? {
    if (!VNDocumentCameraViewController.isSupported()) return null
    val scanned = rememberUpdatedState(onScanned)
    val failed = rememberUpdatedState(onFailed)
    val delegate = remember { ScanDelegate(onScanned = { scanned.value(it) }, onFailed = { failed.value() }) }
    return remember(delegate) {
        {
            val camera = VNDocumentCameraViewController()
            camera.delegate = delegate
            topViewController()?.presentViewController(camera, animated = true, completion = null)
        }
    }
}

private class ScanDelegate(
    private val onScanned: (String) -> Unit,
    private val onFailed: () -> Unit,
) : NSObject(),
    VNDocumentCameraViewControllerDelegateProtocol {

    override fun documentCameraViewController(controller: VNDocumentCameraViewController, didFinishWithScan: VNDocumentCameraScan) {
        controller.dismissViewControllerAnimated(true, completion = null)
        if (didFinishWithScan.pageCount == 0uL) return
        val jpeg = UIImageJPEGRepresentation(didFinishWithScan.imageOfPageAtIndex(0u), 0.9)
        val path = NSTemporaryDirectory() + "receipt-${Uuid.random()}.jpg"
        if (jpeg != null && jpeg.writeToFile(path, atomically = true)) onScanned(path) else onFailed()
    }

    override fun documentCameraViewControllerDidCancel(controller: VNDocumentCameraViewController) {
        controller.dismissViewControllerAnimated(true, completion = null)
    }

    override fun documentCameraViewController(controller: VNDocumentCameraViewController, didFailWithError: NSError) {
        controller.dismissViewControllerAnimated(true, completion = null)
        onFailed()
    }
}

private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (true) top = top.presentedViewController ?: return top
}
