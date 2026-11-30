package com.example.mapboxtestapp.data.remote

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

data class PlaceResult(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
)

internal fun parsePlaces(json: String): List<PlaceResult> {
    if (json.isBlank()) return emptyList()

    val features = runCatching { JsonParser.parseString(json).asJsonObject.getAsJsonArray("features") }
        .getOrNull() ?: return emptyList()

    return features.mapNotNull { feature -> parsePlace(feature) }
}

private fun parsePlace(feature: JsonElement): PlaceResult? {
    val root = feature.takeIf { it.isJsonObject }?.asJsonObject ?: return null
    val properties = root.objectOrNull("properties") ?: return null

    val coordinates = properties.objectOrNull("coordinates")
    val point = root.pointOrNull()
    val latitude = coordinates?.numberOrNull("latitude") ?: point?.second
    val longitude = coordinates?.numberOrNull("longitude") ?: point?.first
    if (latitude == null || longitude == null) return null
    if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null

    val name = properties.stringOrNull("name_preferred")
        ?: properties.stringOrNull("name")
        ?: return null
    val address = properties.stringOrNull("full_address")
        ?: properties.stringOrNull("place_formatted")
        ?: ""

    return PlaceResult(
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
    )
}

private fun JsonObject.objectOrNull(key: String): JsonObject? =
    get(key)?.takeIf { it.isJsonObject }?.asJsonObject

private fun JsonObject.stringOrNull(key: String): String? =
    get(key)?.takeIf { it.isJsonPrimitive }?.asString?.trim()?.takeIf { it.isNotEmpty() }

private fun JsonObject.numberOrNull(key: String): Double? = get(key)?.numberOrNull()

private fun JsonElement.numberOrNull(): Double? =
    takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asDouble

private fun JsonObject.pointOrNull(): Pair<Double, Double>? {
    val array = objectOrNull("geometry")?.getAsJsonArray("coordinates") ?: return null
    if (array.size() < 2) return null
    val longitude = array[0].numberOrNull() ?: return null
    val latitude = array[1].numberOrNull() ?: return null
    return longitude to latitude
}
