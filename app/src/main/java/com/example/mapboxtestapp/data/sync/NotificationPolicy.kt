package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.NotificationSettings

/**
 * Pure anti-spam rules for notification posting.
 *
 * The worker supplies the local hour, date counter, and last-post timestamp; this object
 * has no Android dependencies so the quiet-hours/cap/cooldown logic is unit-testable.
 */
object NotificationPolicy {

    const val COOLDOWN_MS = 30_000L

    /**
     * Quiet hours may wrap midnight (`22 -> 7`). `start == end` means disabled.
     */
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

    /**
     * Number of notifications allowed from the current poll batch.
     *
     * Suppressed items are still committed by the poller, matching the plan: quiet hours
     * and daily cap advance the cursor instead of replaying the backlog later.
     */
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
