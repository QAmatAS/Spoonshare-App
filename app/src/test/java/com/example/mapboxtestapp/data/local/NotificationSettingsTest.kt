package com.example.mapboxtestapp.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Defaults for the notification settings shown in Profile → Account. */
class NotificationSettingsTest {

    @Test
    fun `defaults disable notifications and use safe anti-spam values`() {
        val settings = NotificationSettings()

        assertFalse(settings.enabled)
        assertEquals(10, settings.radiusKm)
        assertEquals(22, settings.quietStartHour)
        assertEquals(7, settings.quietEndHour)
        assertEquals(5, settings.dailyCap)
    }
}
