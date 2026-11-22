package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.local.Converters
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Covers the DTO -> Room -> UI path used by the feed cache.
 */
class ListingEntityMapperTest {

    private val json = """
        {
            "food_id": "food_cache01",
            "contributor_id": "usr_3c1d9e2b",
            "created_at": "2026-11-22T04:21:58.277Z",
            "updated_at": "2026-11-22T05:00:00.000Z",
            "verification_status": "rejected",
            "verification_details": {
              "verified_by_admin_id": "adm_001",
              "verified_at": "2026-11-22T05:15:00.000Z",
              "rejection_reason": "Foto tidak jelas"
            },
            "food_details": {
              "title": "Kotak Nasi Uduk",
              "description": "Sisa acara kantor.",
              "category": "Makanan Berat",
              "dietary_tags": ["Halal"],
              "quantity_portions": 4,
              "quantity_unit": "kotak",
              "expiry_timestamp": "2026-11-23T16:00:00.000Z",
              "photo_urls": ["/uploads/foods/Image_food_cache01.jpg"]
            },
            "location": {
              "location_name": "Kantin Kampus",
              "address_text": "Jl. Veteran, Malang",
              "coordinates": { "latitude": -7.9526, "longitude": 112.6144 },
              "pickup_notes": "Tanya satpam.",
              "external_map_url": "https://maps.google.com/?q=-7.9526,112.6144"
            },
            "status": "available",
            "contributor": {
              "user_id": "usr_3c1d9e2b",
              "display_name": "Budi",
              "avatar_url": "",
              "phone": "+628111222333"
            }
        }
    """.trimIndent()

    private fun dto(): FoodListingDto = Gson().fromJson(json, FoodListingDto::class.java)

    @Test
    fun `maps dto to a room row without losing api fields`() {
        val entity = requireNotNull(dto().toEntity(cachedAt = 42L))

        assertEquals("food_cache01", entity.foodId)
        assertEquals(4, entity.quantityPortions)
        assertEquals("kotak", entity.quantityUnit)
        assertTrue(entity.photoUrls.single().startsWith("/uploads/"))
        assertEquals("rejected", entity.verificationStatus)
        assertEquals("Foto tidak jelas", entity.rejectionReason)
        assertEquals("+628111222333", entity.contributorPhone)
        assertEquals(42L, entity.cachedAt)
    }

    @Test
    fun `room row renders unit, contact and verification in the ui model`() {
        val item = requireNotNull(dto().toEntity()).toFoodItem()

        assertEquals("4 kotak", item.portionText)
        assertEquals("+628111222333", item.whatsappNumber)
        assertEquals("Budi", item.contributorName)
        assertEquals("rejected", item.verificationStatus)
        assertEquals("Foto tidak jelas", item.rejectionReason)
        // Relative upload path is resolved against BuildConfig.API_BASE_URL.
        assertTrue(item.imageUrl!!.endsWith("/uploads/foods/Image_food_cache01.jpg"))
        assertTrue(item.statusTags.map { it.text }.contains("Ditolak"))
    }

    @Test
    fun `millisecond expiry timestamps are parsed in wib`() {
        val item = requireNotNull(dto().toFoodItem())

        assertEquals("Batas konsumsi: 23 Nov 2026, 23.00 WIB", item.expiryText)
    }

    @Test
    fun `feed item without a contributor block has no whatsapp number`() {
        val feedOnly = json.replace(
            Regex(""",\s*"contributor":\s*\{[^}]*\}"""),
            "",
        )

        val item = requireNotNull(
            Gson().fromJson(feedOnly, FoodListingDto::class.java).toFoodItem()
        )

        assertEquals("", item.whatsappNumber)
        assertNull(item.contributorName)
    }

    @Test
    fun `string list converter round-trips tags`() {
        val converters = Converters()
        val tags = listOf("Halal", "Vegetarian", "Pedas")

        assertEquals(tags, converters.toStringList(converters.fromStringList(tags)))
        assertTrue(converters.toStringList(converters.fromStringList(null)).isEmpty())
    }
}
