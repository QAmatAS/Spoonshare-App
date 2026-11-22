package com.example.mapboxtestapp.data.model

import java.util.Locale

/**
 * Client-side search used for instant feedback while typing.
 *
 * The server does the same search over title/description once the query is long enough
 * (`FeedSyncer` with `q`); this keeps the UI responsive and works offline over the whole
 * cached feed. Every whitespace-separated token must match somewhere in the listing.
 */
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
