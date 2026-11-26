package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.NotificationSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {

    @Test
    fun `quiet hours wrap midnight`() {
        val settings = NotificationSettings(quietStartHour = 22, quietEndHour = 7)

        assertTrue(NotificationPolicy.isQuietHour(23, settings))
        assertTrue(NotificationPolicy.isQuietHour(6, settings))
        assertFalse(NotificationPolicy.isQuietHour(12, settings))
    }

    @Test
    fun `quiet hours can be disabled when start equals end`() {
        val settings = NotificationSettings(quietStartHour = 0, quietEndHour = 0)

        assertFalse(NotificationPolicy.isQuietHour(0, settings))
        assertFalse(NotificationPolicy.isQuietHour(12, settings))
    }

    @Test
    fun `daily cap limits the batch`() {
        val settings = NotificationSettings(dailyCap = 5)

        assertEquals(
            1,
            NotificationPolicy.maxToPost(
                settings = settings,
                notifiedToday = 4,
                lastNotifiedAt = 0,
                now = 1_000_000,
                hourOfDay = 12,
                candidateCount = 3,
            ),
        )
        assertEquals(
            0,
            NotificationPolicy.maxToPost(
                settings = settings,
                notifiedToday = 5,
                lastNotifiedAt = 0,
                now = 1_000_000,
                hourOfDay = 12,
                candidateCount = 3,
            ),
        )
    }

    @Test
    fun `quiet hours and cooldown suppress posting`() {
        val settings = NotificationSettings(quietStartHour = 22, quietEndHour = 7)

        assertEquals(
            0,
            NotificationPolicy.maxToPost(
                settings = settings,
                notifiedToday = 0,
                lastNotifiedAt = 0,
                now = 1_000_000,
                hourOfDay = 23,
                candidateCount = 2,
            ),
        )
        assertEquals(
            0,
            NotificationPolicy.maxToPost(
                settings = settings,
                notifiedToday = 0,
                lastNotifiedAt = 1_000_000 - 10_000,
                now = 1_000_000,
                hourOfDay = 12,
                candidateCount = 2,
            ),
        )
        assertEquals(
            2,
            NotificationPolicy.maxToPost(
                settings = settings,
                notifiedToday = 0,
                lastNotifiedAt = 1_000_000 - 60_000,
                now = 1_000_000,
                hourOfDay = 12,
                candidateCount = 2,
            ),
        )
    }
}
