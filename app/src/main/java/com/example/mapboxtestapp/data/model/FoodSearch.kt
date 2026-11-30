package com.example.mapboxtestapp.data.model

import java.util.Locale

fun FoodItem.matchesQuery(query: String): Boolean {
    val tokens = query.trim().lowercase(Locale.ROOT)
        .split(' ', '\t', '\n')
        .filter { it.isNotEmpty() }

    if (tokens.isEmpty()) return true

    val haystack = buildString {
        append(title).append(' ')
        append(category).append(' ')
        append(location).append(' ')
        append(address).append(' ')
        append(description).append(' ')
        append(contributorName.orEmpty()).append(' ')
        tags.forEach { append(it.text).append(' ') }
    }.lowercase(Locale.ROOT)

    return tokens.all { haystack.contains(it) }
}
