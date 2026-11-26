package com.example.mapboxtestapp.data.local

import android.content.Context

/** Last map/foreground location used by the background notification poller. */
data class CachedNotificationLocation(
    val latitude: Double,
    val longitude: Double,
    val updatedAt: Long,
)

/**
 * Caches the last known map center so [com.example.mapboxtestapp.data.sync.NotificationPollWorker]
 * can query `/api/foods/new` without requiring background location permission.
 */
class NotificationLocationStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(latitude: Double, longitude: Double, updatedAt: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putLong(KEY_LATITUDE, java.lang.Double.doubleToRawLongBits(latitude))
            .putLong(KEY_LONGITUDE, java.lang.Double.doubleToRawLongBits(longitude))
            .putLong(KEY_UPDATED_AT, updatedAt)
            .apply()
    }

    fun location(): CachedNotificationLocation? {
        if (!prefs.contains(KEY_LATITUDE) || !prefs.contains(KEY_LONGITUDE)) return null

        return CachedNotificationLocation(
            latitude = java.lang.Double.longBitsToDouble(prefs.getLong(KEY_LATITUDE, 0L)),
            longitude = java.lang.Double.longBitsToDouble(prefs.getLong(KEY_LONGITUDE, 0L)),
            updatedAt = prefs.getLong(KEY_UPDATED_AT, 0L),
        )
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_LATITUDE)
            .remove(KEY_LONGITUDE)
            .remove(KEY_UPDATED_AT)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "spoonshare_notification_location"
        const val KEY_LATITUDE = "latitude"
        const val KEY_LONGITUDE = "longitude"
        const val KEY_UPDATED_AT = "updated_at"
    }
}
