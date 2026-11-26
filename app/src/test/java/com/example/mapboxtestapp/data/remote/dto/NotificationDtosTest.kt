package com.example.mapboxtestapp.data.remote.dto

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

/** Defensive parsing for `GET /api/foods/new` item shapes. */
class NotificationDtosTest {

    @Test
    fun `parses server cursor and preview items`() {
        val json = """
            {
              "server_time": "2026-11-26T10:44:41.296Z",
              "count": 1,
              "items": [
                {
                  "food_id": "food_new",
                  "contributor_id": "usr_01",
                  "title": "Nasi Kotak",
                  "category": "Makanan Berat",
                  "location_name": "Kantin",
                  "distance_km": 1.2,
                  "photo_url": "/uploads/foods/a.jpg",
                  "verification_status": "approved",
                  "status": "available"
                }
              ]
            }
        """.trimIndent()

        val parsed = Gson().fromJson(json, NewListingsResponse::class.java)

        assertEquals("2026-11-26T10:44:41.296Z", parsed.serverTime)
        assertEquals(1, parsed.count)
        val item = parsed.items!!.single()
        assertEquals("food_new", item.foodId)
        assertEquals("Nasi Kotak", item.title)
        assertEquals("Kantin", item.locationName)
        assertEquals(1.2, item.distanceKm!!, 0.001)
    }

    @Test
    fun `parses a full listing-shaped item`() {
        val json = """
            {
              "server_time": "2026-11-26T10:44:41.296Z",
              "items": [
                {
                  "food_id": "food_full",
                  "verification_status": "approved",
                  "status": "available",
                  "food_details": { "title": "Roti", "category": "Bakery" },
                  "location": { "location_name": "Lowokwaru" }
                }
              ]
            }
        """.trimIndent()

        val item = Gson().fromJson(json, NewListingsResponse::class.java).items!!.single()

        assertEquals("food_full", item.foodId)
        assertEquals("Roti", item.foodDetails?.title)
        assertEquals("Lowokwaru", item.location?.locationName)
    }
}
