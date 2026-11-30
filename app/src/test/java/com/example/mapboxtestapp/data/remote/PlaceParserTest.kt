package com.example.mapboxtestapp.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceParserTest {
    private val sample = """
        {"type":"FeatureCollection","features":[
          {"type":"Feature","geometry":{"type":"Point","coordinates":[112.6137,-7.9523]},
           "properties":{"name":"Kantin FMIPA","name_preferred":"Kantin FMIPA UB","full_address":"Jl. Veteran, Malang",
             "coordinates":{"latitude":-7.9553,"longitude":112.6118}}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[112.62,-7.96]},
           "properties":{"name":"Alun-alun","place_formatted":"Klojen, Malang"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[0,95]},"properties":{"name":"OutOfRange"}},
          {"type":"Feature","properties":{"name":"NoGeometry"}},
          {"type":"Feature","geometry":{"type":"Point","coordinates":[112.6,-7.9]},"properties":{}}
        ]}
    """.trimIndent()

    @Test
    fun `valid features become places and invalid ones are dropped`() {
        val places = parsePlaces(sample)

        assertEquals(2, places.size)
    }

    @Test
    fun `preferred name and explicit coordinates win`() {
        val first = parsePlaces(sample).first()

        assertEquals("Kantin FMIPA UB", first.name)
        assertEquals("Jl. Veteran, Malang", first.address)
        assertEquals(-7.9553, first.latitude, 0.0)
        assertEquals(112.6118, first.longitude, 0.0)
    }

    @Test
    fun `geometry and place_formatted are used as fallbacks`() {
        val second = parsePlaces(sample)[1]

        assertEquals("Alun-alun", second.name)
        assertEquals("Klojen, Malang", second.address)
        assertEquals(-7.96, second.latitude, 0.0)
        assertEquals(112.62, second.longitude, 0.0)
    }

    @Test
    fun `blank or malformed json gives an empty list`() {
        assertTrue(parsePlaces("").isEmpty())
        assertTrue(parsePlaces("not json").isEmpty())
        assertTrue(parsePlaces("{}").isEmpty())
        assertTrue(parsePlaces("[1,2]").isEmpty())
    }
}
