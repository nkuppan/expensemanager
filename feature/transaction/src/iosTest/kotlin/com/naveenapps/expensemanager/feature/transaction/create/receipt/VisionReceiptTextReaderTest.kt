package com.naveenapps.expensemanager.feature.transaction.create.receipt

import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.test.runTest
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.writeToFile
import platform.UIKit.NSFontAttributeName
import platform.UIKit.UIColor
import platform.UIKit.UIFont
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIRectFill
import platform.UIKit.drawAtPoint

/**
 * Vision (OpenSpec change add-ios-receipt-scan): a drawn receipt is read, and its label and amount,
 * printed apart in two columns, come back on one row (ReceiptRows). Where Vision can't run (some
 * simulators) the reader returns null and the check is skipped.
 */
@OptIn(ExperimentalForeignApi::class)
class VisionReceiptTextReaderTest {

    private fun receipt(): String {
        val format = UIGraphicsImageRendererFormat.defaultFormat().apply { scale = 1.0 }
        val image = UIGraphicsImageRenderer(size = CGSizeMake(800.0, 400.0), format = format).imageWithActions { _ ->
            UIColor.whiteColor.setFill()
            UIRectFill(CGRectMake(0.0, 0.0, 800.0, 400.0))
            val font = mapOf<Any?, Any?>(NSFontAttributeName to UIFont.systemFontOfSize(40.0))
            (("CORNER CAFE") as NSString).drawAtPoint(platform.CoreGraphics.CGPointMake(40.0, 40.0), withAttributes = font)
            (("Grand Total") as NSString).drawAtPoint(platform.CoreGraphics.CGPointMake(40.0, 250.0), withAttributes = font)
            (("106.05") as NSString).drawAtPoint(platform.CoreGraphics.CGPointMake(600.0, 250.0), withAttributes = font)
        }
        val path = NSTemporaryDirectory() + "receipt-test-${Uuid.random()}.png"
        assertTrue(UIImagePNGRepresentation(image)!!.writeToFile(path, atomically = true))
        return path
    }

    @Test
    fun aDrawnReceiptIsReadWithItsTotalOnOneRow() = runTest {
        val path = receipt()
        try {
            // Vision's text recognition doesn't run on every simulator (no Neural Engine model); the
            // check then happens on a device (task 3.3), and here only when it ran.
            val text = VisionReceiptTextReader().read(path)
            if (text == null) {
                println("VISION_TEXT_UNAVAILABLE_ON_THIS_SIMULATOR")
                return@runTest
            }
            val totalRow = text.lines().firstOrNull { it.contains("Total", ignoreCase = true) }
            assertTrue(totalRow != null && totalRow.contains("106.05"), text)
        } finally {
            NSFileManager.defaultManager.removeItemAtPath(path, null)
        }
    }

    @Test
    fun aMissingImageReadsNothing() = runTest {
        assertNull(VisionReceiptTextReader().read(NSTemporaryDirectory() + "none.jpg"))
    }
}
