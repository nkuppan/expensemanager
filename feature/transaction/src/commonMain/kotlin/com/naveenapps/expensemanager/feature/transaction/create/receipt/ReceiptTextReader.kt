package com.naveenapps.expensemanager.feature.transaction.create.receipt

/**
 * Reads the text in a receipt screenshot. Null when the image can't be read. [imageUri] is the
 * image's Uri as a string (`uri.toString()`). Android: ML Kit (MlKitReceiptTextReader); iOS has
 * no reader yet and returns null (OpenSpec change make-transaction-form-multiplatform, design D5).
 */
fun interface ReceiptTextReader {
    suspend fun read(imageUri: String): String?
}
