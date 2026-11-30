package com.example.mapboxtestapp.data.local

import android.net.Uri

interface PhotoStore {
    fun importPhotos(uris: List<Uri>, foodId: String): List<String>

    fun delete(paths: List<String>)
}
