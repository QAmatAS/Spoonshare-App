package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Verifies relative `photo_urls` entries are served from the configured API host. */
class ApiUrlsTest {

    private val base = BuildConfig.API_BASE_URL.trimEnd('/')

    @Test
    fun `relative path is joined to the api base url`() {
        assertEquals(
            "$base/uploads/food/abc.jpg",
            resolveApiUrl("/uploads/food/abc.jpg"),
        )
    }

    @Test
    fun `relative path without leading slash is joined to the api base url`() {
        assertEquals(
            "$base/uploads/food/abc.jpg",
            resolveApiUrl("uploads/food/abc.jpg"),
        )
    }

    @Test
    fun `absolute url is returned unchanged`() {
        val url = "https://picsum.photos/seed/food_demo01/800/600"

        assertEquals(url, resolveApiUrl(url))
    }

    @Test
    fun `protocol relative url keeps its host`() {
        assertEquals("https://cdn.example.com/a.jpg", resolveApiUrl("//cdn.example.com/a.jpg"))
    }

    @Test
    fun `blank values resolve to null`() {
        assertNull(resolveApiUrl(null))
        assertNull(resolveApiUrl(""))
        assertNull(resolveApiUrl("   "))
    }
}
