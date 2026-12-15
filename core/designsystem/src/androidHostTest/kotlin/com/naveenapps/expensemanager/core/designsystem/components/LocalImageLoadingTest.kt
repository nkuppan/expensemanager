package com.naveenapps.expensemanager.core.designsystem.components

import android.graphics.Bitmap
import android.os.Looper
import coil3.ImageLoader
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.ImageResult
import coil3.request.SuccessResult
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode

/**
 * Photos load with Coil 3 from their absolute path as a String, as the composables pass them
 * (OpenSpec change upgrade-to-coil-3, design D2).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LocalImageLoadingTest {

    private val context = RuntimeEnvironment.getApplication()
    private val imageLoader = ImageLoader(context)

    @Test
    fun aPhotoLoadsByItsPath() {
        // Saved photos live in a folder under the app's files; a space in the path must not
        // turn it into a URI.
        val folder = File(context.filesDir, "category images").apply { mkdirs() }
        val photo = File(folder, "photo.png")
        photo.outputStream().use { Bitmap.createBitmap(6, 4, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it) }

        val result = load(photo.absolutePath)

        assertTrue("$result", result is SuccessResult)
        assertEquals(6, (result as SuccessResult).image.width)
        assertEquals(4, result.image.height)
    }

    @Test
    fun aMissingPhotoGivesAnError() {
        val result = load(File(context.filesDir, "account_images/missing.jpg").absolutePath)

        assertTrue("$result", result is ErrorResult)
    }

    /**
     * Runs the request off the main thread and drives Robolectric's main looper until it ends, so
     * Coil's hops to the main thread can't deadlock the test.
     */
    private fun load(path: String): ImageResult {
        val request = ImageRequest.Builder(context).data(path).build()
        val result = CoroutineScope(Dispatchers.IO).async { imageLoader.execute(request) }
        val deadline = System.currentTimeMillis() + 10_000
        while (!result.isCompleted && System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
        assertTrue("image request timed out", result.isCompleted)
        return runBlocking { result.await() }
    }
}
