package com.naveenapps.expensemanager.core.designsystem.ui.utils

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

/**
 * Opens the system share sheet with [items] (text, file URLs) from the top-most screen. On iPad the
 * sheet is a popover, which UIKit refuses to show without an anchor (it raises an exception and the
 * app crashes): it is anchored to the middle of the screen, with no arrow. On iPhone the anchor is
 * ignored. OpenSpec change add-ios-app (iPad support).
 */
fun presentShareSheet(items: List<Any>) {
    val top = topViewController() ?: return
    val sheet = UIActivityViewController(activityItems = items, applicationActivities = null)
    anchorPopoverToCentre(sheet, top)
    top.presentViewController(sheet, animated = true, completion = null)
}

/** Points [controller]'s iPad popover at the centre of [host]'s view, with no arrow. */
@OptIn(ExperimentalForeignApi::class)
fun anchorPopoverToCentre(controller: UIViewController, host: UIViewController) {
    val popover = controller.popoverPresentationController ?: return
    val view = host.view
    popover.sourceView = view
    view.bounds.useContents { popover.sourceRect = CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0) }
    popover.permittedArrowDirections = 0uL
}

/** The view controller on top of every presented one; the place to present a new one from. */
fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return null
    while (true) top = top.presentedViewController ?: return top
}
