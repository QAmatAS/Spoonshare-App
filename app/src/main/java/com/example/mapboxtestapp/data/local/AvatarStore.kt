package com.example.mapboxtestapp.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

class AvatarStore(context: Context) {
    private val appContext = context.applicationContext

    private val directory = File(appContext.filesDir, AVATAR_DIR).apply { mkdirs() }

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
