package com.example.mapboxtestapp.data.model

/**
 * Tag model associated with a food listing.
 */
data class FoodTag(
    val text: String,
    val isPrimary: Boolean = true,
)

/**
 * Data model representing a available food item listing.
 */
data class FoodItem(
    val id: String,
    val title: String,
    val portionText: String,
    val category: String,
    val location: String,
    val tags: List<FoodTag> = emptyList(),
    val imageUrl: String? = null,
)
