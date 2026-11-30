package com.example.mapboxtestapp.ui.components

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

private const val OLD_SHOT_AGE_MS = 24L * 60 * 60 * 1000

internal fun createCameraPhotoUri(context: Context): Uri {
    val directory = File(context.cacheDir, "camera").apply { mkdirs() }

    val now = System.currentTimeMillis()
    directory.listFiles()?.forEach { file ->
        if (now - file.lastModified() > OLD_SHOT_AGE_MS) file.delete()
    }

    val file = File.createTempFile("foto_", ".jpg", directory)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
