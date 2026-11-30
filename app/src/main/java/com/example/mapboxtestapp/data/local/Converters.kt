package com.example.mapboxtestapp.data.local

import androidx.room.TypeConverter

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
