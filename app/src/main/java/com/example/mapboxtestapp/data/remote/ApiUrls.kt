package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.BuildConfig

/**
 * Resolves a media path returned by the backend into the absolute URL Coil can load.
 *
 * The API returns relative upload paths such as `/uploads/food/abc.jpg`, which have to be
 * served by the same host as the API itself:
 * `<apiBaseUrl><path>` (for example `http://192.168.1.106:3000/uploads/food/abc.jpg`).
 *
 * Values that already carry a scheme (absolute URLs, `data:`/`content:`/`file:` URIs) are
 * returned unchanged, so switching the backend to a CDN does not break the UI.
 *
 * @param path Raw `photo_urls` entry, relative or absolute; may be `null` or blank.
 * @return Absolute URL to load, or `null` when there is nothing to load.
 */
fun resolveApiUrl(path: String?): String? {
    val raw = path?.trim().orEmpty()
    if (raw.isEmpty()) return null

    // Already absolute (http/https/CDN), or an in-app / data URI: leave untouched.
    if (raw.contains("://") ||
        raw.startsWith("data:") ||
        raw.startsWith("content:") ||
        raw.startsWith("file:")
    ) {
        return raw
    }

    // Protocol-relative URL such as `//cdn.example.com/a.jpg`.
    if (raw.startsWith("//")) return "https:$raw"

    // Relative path: join it to the API base without producing a double slash.
    val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')
    return "$baseUrl/${raw.trimStart('/')}"
}
