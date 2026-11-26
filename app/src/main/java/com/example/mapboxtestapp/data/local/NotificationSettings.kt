package com.example.mapboxtestapp.data.local

import android.content.Context

/**
 * User-configurable notification settings.
 *
 * Persisted in SharedPreferences for now (same lightweight approach as [TokenStore]); a
 * DataStore migration can happen later without changing the UI-facing model.
 *
 * @property enabled Master switch from the Profile → Account section.
 * @property radiusKm Nearby radius sent to `GET /api/foods/new`.
 * @property quietStartHour First quiet hour (inclusive), 0–23.
 * @property quietEndHour First non-quiet hour (exclusive), 0–23.
 * @property dailyCap Maximum notification posts per calendar day.
 */
data class NotificationSettings(
    val enabled: Boolean = false,
    val radiusKm: Int = DEFAULT_RADIUS_KM,
    val quietStartHour: Int = DEFAULT_QUIET_START_HOUR,
    val quietEndHour: Int = DEFAULT_QUIET_END_HOUR,
    val dailyCap: Int = DEFAULT_DAILY_CAP,
) {
    companion object {
        const val DEFAULT_RADIUS_KM = 10
        const val DEFAULT_QUIET_START_HOUR = 22
        const val DEFAULT_QUIET_END_HOUR = 7
        const val DEFAULT_DAILY_CAP = 5
    }
}

/**
 * SharedPreferences-backed store for [NotificationSettings] plus the small amount of
 * runtime state the notification policy needs (daily counter and last post time).
 */
class NotificationSettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun settings(): NotificationSettings = NotificationSettings(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        radiusKm = prefs.getInt(KEY_RADIUS_KM, NotificationSettings.DEFAULT_RADIUS_KM),
        quietStartHour = prefs.getInt(
            KEY_QUIET_START,
            NotificationSettings.DEFAULT_QUIET_START_HOUR,
        ),
        quietEndHour = prefs.getInt(
            KEY_QUIET_END,
            NotificationSettings.DEFAULT_QUIET_END_HOUR,
        ),
        dailyCap = prefs.getInt(KEY_DAILY_CAP, NotificationSettings.DEFAULT_DAILY_CAP),
    )

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun setRadiusKm(radiusKm: Int) {
        prefs.edit().putInt(KEY_RADIUS_KM, radiusKm.coerceAtLeast(1)).apply()
    }

    fun setQuietHours(startHour: Int, endHour: Int) {
        prefs.edit()
            .putInt(KEY_QUIET_START, startHour.coerceIn(0, 23))
            .putInt(KEY_QUIET_END, endHour.coerceIn(0, 23))
            .apply()
    }

    fun setDailyCap(cap: Int) {
        prefs.edit().putInt(KEY_DAILY_CAP, cap.coerceAtLeast(1)).apply()
    }

    /** Number of notifications already posted for [dateKey] (`yyyy-MM-dd`). */
    fun notifiedToday(dateKey: String): Int =
        if (prefs.getString(KEY_COUNTER_DATE, null) == dateKey) {
            prefs.getInt(KEY_NOTIFIED_TODAY, 0)
        } else {
            0
        }

    /** Records one posted notification for [dateKey]. */
    fun markNotified(dateKey: String, timestamp: Long) {
        val count = notifiedToday(dateKey) + 1
        prefs.edit()
            .putString(KEY_COUNTER_DATE, dateKey)
            .putInt(KEY_NOTIFIED_TODAY, count)
            .putLong(KEY_LAST_NOTIFIED_AT, timestamp)
            .apply()
    }

    fun lastNotifiedAt(): Long = prefs.getLong(KEY_LAST_NOTIFIED_AT, 0L)

    /** Used on logout: keeps the user's settings but clears the per-session counters. */
    fun clearRuntimeState() {
        prefs.edit()
            .remove(KEY_COUNTER_DATE)
            .remove(KEY_NOTIFIED_TODAY)
            .remove(KEY_LAST_NOTIFIED_AT)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "spoonshare_notifications"
        const val KEY_ENABLED = "enabled"
        const val KEY_RADIUS_KM = "radius_km"
        const val KEY_QUIET_START = "quiet_start"
        const val KEY_QUIET_END = "quiet_end"
        const val KEY_DAILY_CAP = "daily_cap"
        const val KEY_COUNTER_DATE = "counter_date"
        const val KEY_NOTIFIED_TODAY = "notified_today"
        const val KEY_LAST_NOTIFIED_AT = "last_notified_at"
    }
}
