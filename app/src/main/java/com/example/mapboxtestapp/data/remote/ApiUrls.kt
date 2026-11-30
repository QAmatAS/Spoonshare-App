package com.example.mapboxtestapp.data.remote

import com.example.mapboxtestapp.BuildConfig

fun resolveApiUrl(path: String?): String? {
    val raw = path?.trim().orEmpty()
    if (raw.isEmpty()) return null

    if (raw.contains("://") ||
        raw.startsWith("data:") ||
        raw.startsWith("content:") ||
        raw.startsWith("file:")
    ) {
        return raw
    }

    if (raw.startsWith("//")) return "https:$raw"

    val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')
    return "$baseUrl/${raw.trimStart('/')}"
}
