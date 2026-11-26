package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.BuildConfig
import com.example.mapboxtestapp.data.remote.dto.FoodListingDto
import com.example.mapboxtestapp.data.remote.dto.FoodListResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the backend food JSON contract is mapped onto the UI model used by
 * the list and the map pin.
 */
class FoodMapperTest {

    private val json = """
        {
            "food_id": "food_demo01",
            "contributor_id": "usr_9842a7f1",
            "created_at": "2026-11-16T02:00:00Z",
            "verification_status": "approved",
            "verification_details": {
              "verified_by_admin_id": "adm_001",
              "verified_at": "2026-11-16T02:15:00Z",
              "rejection_reason": null
            },
            "food_details": {
              "title": "Nasi Kotak Ayam Geprek",
              "description": "Nasi kotak sisa acara kampus, ayam geprek masih hangat. Diambil sendiri di kantin.",
              "category": "Makanan Berat",
              "dietary_tags": ["Halal", "Pedas"],
              "quantity_portions": 8,
              "expiry_timestamp": "2026-11-17T14:00:00Z",
              "photo_urls": ["https://picsum.photos/seed/food_demo01/800/600"]
            },
            "location": {
              "location_name": "Kantin Pusat Universitas Brawijaya",
              "address_text": "Jl. Veteran, Ketawanggede, Kec. Lowokwaru, Kota Malang",
              "coordinates": {
                "latitude": -7.9526,
                "longitude": 112.6144
              },
              "pickup_notes": "Datang ke kantin lantai 1, tanyakan Bu Siti.",
              "external_map_url": "https://maps.google.com/?q=-7.9526,112.6144"
            },
            "status": "available"
        }
    """.trimIndent()

    @Test
    fun `maps backend json to the detail model`() {
        val dto = Gson().fromJson(json, FoodListingDto::class.java)
        val item = requireNotNull(dto.toFoodItem())

        assertEquals("food_demo01", item.id)
        assertEquals("Nasi Kotak Ayam Geprek", item.title)
        assertEquals("8 porsi", item.portionText)
        assertEquals("Makanan Berat", item.category)
        assertEquals("Kantin Pusat Universitas Brawijaya", item.location)
        assertEquals(
            "Jl. Veteran, Ketawanggede, Kec. Lowokwaru, Kota Malang",
            item.address,
        )
        assertEquals("https://picsum.photos/seed/food_demo01/800/600", item.imageUrl)
        assertEquals("Datang ke kantin lantai 1, tanyakan Bu Siti.", item.pickupInstructions)
        assertEquals("https://maps.google.com/?q=-7.9526,112.6144", item.googleMapsUrl)
        assertEquals("Batas konsumsi: 17 Nov 2026, 21.00 WIB", item.expiryText)
    }

    @Test
    fun `exposes coordinates for the map pin`() {
        val item = Gson().fromJson(json, FoodListingDto::class.java).toFoodItem()!!

        assertEquals(-7.9526, item.latitude!!, 0.000001)
        assertEquals(112.6144, item.longitude!!, 0.000001)
        assertEquals("-7.9526, 112.6144", item.coordinates)
    }

    @Test
    fun `maps tags and status`() {
        val item = Gson().fromJson(json, FoodListingDto::class.java).toFoodItem()!!

        val tagTexts = item.tags.map { it.text }
        assertTrue(tagTexts.containsAll(listOf("Halal", "Pedas", "Tersedia")))
        assertTrue(item.statusTags.map { it.text }.containsAll(listOf("Tersedia", "Terverifikasi")))

        assertEquals("Terverifikasi", item.verificationTag?.text)
        assertEquals(
            "Menunggu verifikasi",
            item.copy(verificationStatus = "pending").verificationTag?.text,
        )
        assertEquals(
            "Ditolak",
            item.copy(verificationStatus = "rejected").verificationTag?.text,
        )
    }

    @Test
    fun `relative photo path is resolved against the api base url`() {
        val dto = Gson().fromJson(
            json.replace(
                "https://picsum.photos/seed/food_demo01/800/600",
                "/uploads/food/food_demo01.jpg",
            ),
            FoodListingDto::class.java,
        )

        assertEquals(
            BuildConfig.API_BASE_URL.trimEnd('/') + "/uploads/food/food_demo01.jpg",
            requireNotNull(dto.toFoodItem()).imageUrl,
        )
    }

    @Test
    fun `listing without required fields is dropped instead of crashing`() {
        val dto = Gson().fromJson("""{ "food_id": "food_x" }""", FoodListingDto::class.java)

        assertEquals(null, dto.toFoodItem())
    }

    @Test
    fun `parses the foods endpoint envelope`() {
        val response = Gson().fromJson(
            """{ "count": 1, "data": [ $json ] }""",
            FoodListResponse::class.java,
        )

        assertEquals(1, response.count)
        assertEquals(1, response.data?.size)
        assertEquals(
            "Nasi Kotak Ayam Geprek",
            response.data?.single()?.toFoodItem()?.title,
        )
    }
}
