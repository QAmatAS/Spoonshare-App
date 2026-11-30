package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.NotificationSettings

object NotificationPolicy {
    const val COOLDOWN_MS = 30_000L

    fun isQuietHour(hourOfDay: Int, settings: NotificationSettings): Boolean {
        val start = settings.quietStartHour
        val end = settings.quietEndHour
        if (start == end) return false

        return if (start < end) {
            hourOfDay in start until end
        } else {
            hourOfDay >= start || hourOfDay < end
        }
    }

    fun maxToPost(
        settings: NotificationSettings,
        notifiedToday: Int,
        lastNotifiedAt: Long,
        now: Long,
        hourOfDay: Int,
        candidateCount: Int,
    ): Int {
        if (candidateCount <= 0) return 0
        if (isQuietHour(hourOfDay, settings)) return 0

        val remaining = settings.dailyCap - notifiedToday
        if (remaining <= 0) return 0

        if (lastNotifiedAt > 0 && now - lastNotifiedAt < COOLDOWN_MS) return 0

        return minOf(candidateCount, remaining)
    }
}
