package com.example.mapboxtestapp.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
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

        val scaled = scaleDown(applyExifRotation(uri, decoded))
        val destination = File(directory, "${sanitize(foodId)}_${index + 1}.jpg")

        FileOutputStream(destination).use { output ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        }

        // `scaled` may be `decoded` itself or a rotated / resized copy; the original is no
        // longer needed once the copy is written.
        if (scaled !== decoded && !decoded.isRecycled) decoded.recycle()

        return destination.absolutePath
    }

    /**
     * Camera apps store a photo "sideways" and only note the turn in the EXIF data. Re-encoding
     * drops that note, so the turn is applied here first. Any problem reading EXIF just keeps
     * the bitmap as decoded.
     */
    private fun applyExifRotation(uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }

        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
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
