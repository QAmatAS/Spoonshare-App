package com.example.mapboxtestapp.data.local

import android.net.Uri

/**
 * Copies picked photos into durable app storage and deletes them once the upload (or the
 * listing) is done. An interface keeps the sync engine testable without an Android context.
 */
interface PhotoStore {

    /** @return absolute paths of the stored photos, in the given order. */
    fun importPhotos(uris: List<Uri>, foodId: String): List<String>

    fun delete(paths: List<String>)
}
