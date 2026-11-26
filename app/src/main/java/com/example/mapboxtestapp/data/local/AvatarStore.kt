package com.example.mapboxtestapp.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Copies a picked profile photo into app-private storage and downscales it, so the avatar
 * keeps working after the temporary photo-picker URI permission expires.
 *
 * Files live under `filesDir/avatars/avatar_<timestamp>.jpg`. A new pick gets a fresh file
 * name (busting Coil's URL cache) and removes the previous file.
 */
class AvatarStore(context: Context) {

    private val appContext = context.applicationContext

    private val directory = File(appContext.filesDir, AVATAR_DIR).apply { mkdirs() }

    /**
     * Copies [uri] into app storage.
     *
     * @return a `file://` URL suitable for [com.example.mapboxtestapp.data.model.User.avatarUrl].
     * @throws IllegalArgumentException when the image cannot be decoded.
     */
    fun save(uri: Uri): String {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "Foto tidak dapat dibaca. Coba pilih foto lain."
        }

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
        } ?: throw IllegalArgumentException("Foto tidak dapat dibaca. Coba pilih foto lain.")

        val scaled = scaleDown(decoded)
        val destination = File(directory, "avatar_${System.currentTimeMillis()}.jpg")

        FileOutputStream(destination).use { output ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        }

        if (scaled !== decoded) decoded.recycle()

        return "file://${destination.absolutePath}"
    }

    /**
     * Deletes stored avatar files except the one currently referenced.
     *
     * Call after saving, so cancelling an edit never removes the avatar that is still
     * shown in the profile.
     */
    fun cleanup(keepUrl: String?) {
        val keepPath = keepUrl
            ?.takeIf { it.startsWith("file://") }
            ?.let { Uri.parse(it).path }

        directory.listFiles()?.forEach { file ->
            if (keepPath == null || file.absolutePath != keepPath) {
                runCatching { file.delete() }
            }
        }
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

    private companion object {
        const val AVATAR_DIR = "avatars"
        const val MAX_DIMENSION = 512
        const val JPEG_QUALITY = 88
    }
}
