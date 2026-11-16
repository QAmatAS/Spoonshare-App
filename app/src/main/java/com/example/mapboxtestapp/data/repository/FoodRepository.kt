package com.example.mapboxtestapp.data.repository

import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag

/**
 * Source of the food listings displayed on the Home screen.
 *
 * The entries below are local sample data. Keeping them in this class instead of
 * inside [com.example.mapboxtestapp.ui.screen.HomeScreen] keeps the screen free
 * of hardcoded content and makes it easy to replace this with the backend later
 * (GET /api/foods) without touching the UI.
 */
class FoodRepository {

    fun getFoodListings(): List<FoodItem> = listOf(
        FoodItem(
            id = "1",
            title = "Nasi Kotak Ayam Bakar (5 Porsi)",
            portionText = "5 porsi",
            category = "Makanan Berat",
            location = "Depan Pos Satpam Kompleks Asri",
            tags = listOf(
                FoodTag("Halal", isPrimary = true),
                FoodTag("Bebas Kacang", isPrimary = true),
                FoodTag("Tersedia", isPrimary = false),
            ),
        ),
        FoodItem(
            id = "2",
            title = "Gado-Gado Komplit (3 Porsi)",
            portionText = "3 porsi",
            category = "Sayuran",
            location = "Jl. Merdeka No. 18, Malang",
            tags = listOf(
                FoodTag("Terverifikasi", isPrimary = true),
                FoodTag("Siap ambil", isPrimary = false),
            ),
        ),
        FoodItem(
            id = "3",
            title = "Roti Tawar & Selai (2 Kotak)",
            portionText = "2 kotak",
            category = "Sarapan",
            location = "Depan Masjid Al-Furqan, Malang",
            tags = listOf(
                FoodTag("Tersedia", isPrimary = true),
                FoodTag("Ambil langsung", isPrimary = false),
            ),
        ),
        FoodItem(
            id = "4",
            title = "Apel Hijau (2 Kotak)",
            portionText = "2 kotak",
            category = "Sarapan",
            location = "Depan Masjid Al-Aviv, Malang",
            tags = listOf(
                FoodTag("Tersedia", isPrimary = true),
                FoodTag("Ambil langsung", isPrimary = false),
            ),
        ),
        FoodItem(
            id = "5",
            title = "Pentol HoK (2 Kotak)",
            portionText = "3 Lane",
            category = "Heal",
            location = "Belakang turet, Malang",
            tags = listOf(
                FoodTag("Tersedia", isPrimary = true),
                FoodTag("Ambil langsung", isPrimary = false),
            ),
        ),
    )
}
