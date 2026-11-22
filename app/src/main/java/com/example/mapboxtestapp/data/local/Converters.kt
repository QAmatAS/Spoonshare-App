package com.example.mapboxtestapp.data.local

import androidx.room.TypeConverter

/**
 * Room converters for the two list columns on [com.example.mapboxtestapp.data.local.entity.ListingEntity].
 *
 * A unit separator is used instead of JSON so the values stay readable in `adb shell` and
 * do not depend on Gson's defaults.
 */
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>?): String =
        value.orEmpty().joinToString(SEPARATOR)

    @TypeConverter
    fun toStringList(value: String?): List<String> =
        value?.takeIf { it.isNotEmpty() }?.split(SEPARATOR) ?: emptyList()

    private companion object {
        const val SEPARATOR = "\u001F"
    }
}
