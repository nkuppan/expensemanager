package com.naveenapps.expensemanager.core.designsystem.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.writeToFile
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * The photo library (PHPicker: no library permission needed) and the camera on iOS (OpenSpec change
 * add-ios-photos, reversing the 14 Dec "no photos in v1"). The picked image is written to a
 * temporary file and [onImagePicked] gets its path; the image storage repository then keeps a
 * downscaled copy. Without a camera (the simulator), "camera" opens the library.
 */
@Composable
actual fun rememberPlatformImagePicker(
    createCaptureUri: () -> String,
    onImagePicked: (String) -> Unit,
): ImagePickerActions? {
    val latest = rememberUpdatedState(onImagePicked)
    val delegate = remember { PickerDelegate { path -> latest.value(path) } }
    return remember(delegate) {
        ImagePickerActions(
            onCaptureRequested = {
                if (UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)) {
                    val camera = UIImagePickerController().apply {
                        sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                        setDelegate(delegate)
                    }
                    topViewController()?.presentViewController(camera, animated = true, completion = null)
                } else {
                    delegate.openLibrary()
                }
            },
            onGalleryRequested = { delegate.openLibrary() },
        )
    }
}

@OptIn(ExperimentalForeignApi::class)
private class PickerDelegate(private val onPicked: (String) -> Unit) :
    NSObject(),
    PHPickerViewControllerDelegateProtocol,
    UIImagePickerControllerDelegateProtocol,
    UINavigationControllerDelegateProtocol {

    fun openLibrary() {
        val configuration = PHPickerConfiguration().apply {
            filter = PHPickerFilter.imagesFilter
            selectionLimit = 1
        }
        val picker = PHPickerViewController(configuration = configuration)
        picker.delegate = this
        topViewController()?.presentViewController(picker, animated = true, completion = null)
    }

    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val result = didFinishPicking.firstOrNull() as? PHPickerResult ?: return
        result.itemProvider.loadDataRepresentationForTypeIdentifier("public.image") { data, _ ->
            val image = data?.let { UIImage.imageWithData(it) } ?: return@loadDataRepresentationForTypeIdentifier
            deliver(image)
        }
    }

    override fun imagePickerController(picker: UIImagePickerController, didFinishPickingMediaWithInfo: Map<Any?, *>) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage ?: return
        deliver(image)
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, completion = null)
    }

    /** As JPEG in the temporary folder (HEIC and others become JPEG), then to the screen. */
    private fun deliver(image: UIImage) {
        val data: NSData = UIImageJPEGRepresentation(image, 0.95) ?: return
        val path = NSTemporaryDirectory() + "picked-${Uuid.random()}.jpg"
        if (!data.writeToFile(path, atomically = true)) return
        dispatch_async(dispatch_get_main_queue()) { onPicked(path) }
    }
}

private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (true) top = top.presentedViewController ?: return top
}
