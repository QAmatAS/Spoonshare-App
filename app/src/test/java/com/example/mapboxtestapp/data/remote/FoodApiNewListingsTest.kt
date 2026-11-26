package com.example.mapboxtestapp.data.remote

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Contract tests for the notification polling endpoint. */
class FoodApiNewListingsTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `sends lat lng radius and since cursor`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                      "server_time": "2026-11-26T13:12:21.293Z",
                      "count": 1,
                      "items": [
                        {
                          "food_id": "food_1",
                          "title": "Notification Probe",
                          "quantity_portions": 2,
                          "quantity_unit": "kotak",
                          "created_at": "2026-11-26T11:07:46.745Z"
                        }
                      ]
                    }
                    """.trimIndent()
                )
        )

        val response = api().getNewListings(
            latitude = -7.978,
            longitude = 112.634,
            radiusKm = 10.0,
            since = "2026-11-25T00:00:00.000Z",
        )

        val path = server.takeRequest().path.orEmpty()
        assertTrue(path.contains("lat=-7.978"))
        assertTrue(path.contains("lng=112.634"))
        assertTrue(path.contains("radiusKm=10.0"))
        assertTrue(path.contains("since=2026-11-25T00"))

        assertEquals("2026-11-26T13:12:21.293Z", response.serverTime)
        assertEquals(1, response.count)
        assertEquals("food_1", response.items!!.single().foodId)
        assertEquals("Notification Probe", response.items!!.single().title)
        assertEquals("kotak", response.items!!.single().quantityUnit)
    }

    @Test
    fun `http errors are surfaced as HttpException`() {
        server.enqueue(MockResponse().setResponseCode(401))

        assertThrows(HttpException::class.java) {
            runBlocking { api().getNewListings(-7.978, 112.634, 10.0, null) }
        }
    }

    private fun api(): FoodApi = Retrofit.Builder()
        .baseUrl(server.url("/").toString())
        .addConverterFactory(GsonConverterFactory.create(Gson()))
        .build()
        .create(FoodApi::class.java)
}
