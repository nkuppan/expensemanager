package com.naveenapps.expensemanager.feature.transaction.create.receipt

import com.naveenapps.expensemanager.core.domain.usecase.receipt.ReceiptRows
import com.naveenapps.expensemanager.core.domain.usecase.receipt.RecognisedLine
import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGImageGetHeight
import platform.CoreGraphics.CGImageGetWidth
import platform.UIKit.UIImage
import platform.Vision.VNImageRequestHandler
import platform.Vision.VNRecognizeTextRequest
import platform.Vision.VNRecognizedText
import platform.Vision.VNRecognizedTextObservation
import platform.Vision.VNRequestTextRecognitionLevelAccurate

/**
 * On-device text recognition with Apple's Vision framework (OpenSpec change add-ios-receipt-scan):
 * nothing leaves the phone. Each recognised line goes, in pixels with a top-left origin, through the
 * shared [ReceiptRows] as ML Kit's lines do on Android, so the parser sees the same rows. Null when
 * the image can't be read or no text is found.
 */
@OptIn(ExperimentalForeignApi::class)
class VisionReceiptTextReader : ReceiptTextReader {

    override suspend fun read(imageUri: String): String? = withContext(Dispatchers.IO) {
        val image = UIImage.imageWithContentsOfFile(imageUri.removePrefix("file://")) ?: return@withContext null
        val cgImage = image.CGImage ?: return@withContext null
        val width = CGImageGetWidth(cgImage).toDouble()
        val height = CGImageGetHeight(cgImage).toDouble()
        val lines = recognise(VNImageRequestHandler(cgImage, options = emptyMap<Any?, Any>()), width, height)
        lines?.takeIf { it.isNotEmpty() }?.let { ReceiptRows.build(it) }?.takeIf { it.isNotBlank() }
    }

    private suspend fun recognise(handler: VNImageRequestHandler, width: Double, height: Double): List<RecognisedLine>? = suspendCancellableCoroutine { continuation ->
        val request = VNRecognizeTextRequest { request, _ ->
            val observations = request?.results.orEmpty().mapNotNull { it as? VNRecognizedTextObservation }
            continuation.resume(observations.mapNotNull { it.toLine(width, height) })
        }
        request.recognitionLevel = VNRequestTextRecognitionLevelAccurate
        request.usesLanguageCorrection = true
        if (!handler.performRequests(listOf(request), error = null) && continuation.isActive) {
            continuation.resume(null)
        }
    }

    /** Vision's box is normalised with a bottom-left origin; [RecognisedLine] wants pixels from the top left. */
    private fun VNRecognizedTextObservation.toLine(width: Double, height: Double): RecognisedLine? {
        val text = (topCandidates(1u).firstOrNull() as? VNRecognizedText)?.string ?: return null
        return boundingBox.useContents {
            val left = origin.x * width
            val right = (origin.x + size.width) * width
            val top = (1.0 - origin.y - size.height) * height
            val bottom = (1.0 - origin.y) * height
            RecognisedLine(text, left.toInt(), top.toInt(), right.toInt(), bottom.toInt())
        }
    }
}
