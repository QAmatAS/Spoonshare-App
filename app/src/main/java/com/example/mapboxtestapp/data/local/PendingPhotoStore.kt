package com.example.mapboxtestapp.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Copies photos picked for an offline listing into app-private storage and downscales
 * them, so a create can be queued and later uploaded even if the original content URI
 * (gallery/cloud) is no longer readable.
 *
 * Files live under `filesDir/pending_photos/<food_id>_<n>.jpg` and are deleted once the
 * upload succeeds or the listing is deleted.
 */
class PendingPhotoStore(context: Context) : PhotoStore {

    private val appContext = context.applicationContext

    private val directory = File(appContext.filesDir, PENDING_DIR).apply { mkdirs() }

    /**
     * @return absolute paths of the photos that were copied, in the given order.
     * @throws IllegalArgumentException when none of the selected photos could be read.
     */
    override fun importPhotos(uris: List<Uri>, foodId: String): List<String> {
        if (uris.isEmpty()) return emptyList()

        val saved = uris.mapIndexedNotNull { index, uri ->
            runCatching { copyAndDownscale(uri, foodId, index) }.getOrNull()
        }

        require(saved.isNotEmpty()) {
            "Foto tidak dapat dibaca. Coba pilih foto lain."
        }

        return saved
    }

    override fun delete(paths: List<String>) {
        paths.forEach { path -> runCatching { File(path).delete() } }
    }

    private fun copyAndDownscale(uri: Uri, foodId: String, index: Int): String? {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (
            bounds.outWidth / sample > MAX_DIMENSION * 2 ||
            bounds.outHeight / sample > MAX_DIMENSION * 2
        ) {
            sample *= 2
        }

        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(
                stream,
                null,
                BitmapFactory.Options().apply { inSampleSize = sample },
            )
        } ?: return null

        val scaled = scaleDown(decoded)
        val destination = File(directory, "${sanitize(foodId)}_${index + 1}.jpg")

        FileOutputStream(destination).use { output ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        }

        if (scaled !== decoded) decoded.recycle()

        return destination.absolutePath
    }

    private fun scaleDown(bitmap: Bitmap): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest <= MAX_DIMENSION) return bitmap

        val ratio = MAX_DIMENSION.toFloat() / longest
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }

    private fun sanitize(value: String): String =
        value.replace(Regex("[^A-Za-z0-9_-]"), "_")

    private companion object {
        const val PENDING_DIR = "pending_photos"
        const val MAX_DIMENSION = 1600
        const val JPEG_QUALITY = 85
    }
}
