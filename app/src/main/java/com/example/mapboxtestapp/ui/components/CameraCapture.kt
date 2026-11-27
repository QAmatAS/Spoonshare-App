package com.example.mapboxtestapp.ui.components

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Camera shots older than this are removed the next time the camera is opened. */
private const val OLD_SHOT_AGE_MS = 24L * 60 * 60 * 1000

/**
 * Creates an empty photo file in the app cache and returns the `content://` URI the camera app
 * writes the picture to (via the app's [FileProvider], see AndroidManifest.xml and
 * res/xml/file_paths.xml).
 *
 * The camera app needs no permission from this app. The picture is later copied and scaled
 * into app storage like a gallery photo, so the cache file may be cleaned up freely.
 */
internal fun createCameraPhotoUri(context: Context): Uri {
    val directory = File(context.cacheDir, "camera").apply { mkdirs() }

    // Housekeeping: shots from earlier sessions are no longer needed.
    val now = System.currentTimeMillis()
    directory.listFiles()?.forEach { file ->
        if (now - file.lastModified() > OLD_SHOT_AGE_MS) file.delete()
    }

    val file = File.createTempFile("foto_", ".jpg", directory)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
