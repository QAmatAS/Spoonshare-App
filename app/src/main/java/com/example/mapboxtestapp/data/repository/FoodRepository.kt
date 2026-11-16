package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.model.FoodItem

/**
 * Result wrapper for loading food listings from the backend.
 */
sealed interface FoodListResult {
    data class Success(val listings: List<FoodItem>) : FoodListResult

    data class Error(val message: String) : FoodListResult
}

/**
 * Repository interface for the food listings shown on the Home screen.
 */
interface FoodRepository {
    /** Loads every listing (`GET /api/foods`). */
    suspend fun getFoodListings(): FoodListResult
}
