package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag

@Composable
fun FoodListingList(
    foodItems: List<FoodItem>,
    modifier: Modifier = Modifier,
    onItemClick: (FoodItem) -> Unit = {},
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(
            items = foodItems,
            key = { _, item -> item.id },
        ) { index, item ->
            FadeSlideIn(
                modifier = Modifier.animateItem(),
                delayMillis = if (index < 6) index * 70 else 0,
                durationMillis = if (index < 6) 420 else 1,
                offsetY = if (index < 6) 18.dp else 0.dp,
            ) {
                FoodItemCard(
                    foodItem = item,
                    onClick = { onItemClick(item) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FoodListingListPreview() {
    FoodListingList(
        foodItems = listOf(
            FoodItem(
                id = "1",
                title = "Nasi Kotak Ayam Bakar (5 Porsi)",
                portionText = "5 porsi",
                category = "Makanan Berat",
                location = "Depan Pos Satpam Kompleks Asri",
                tags = listOf(
                    FoodTag("Halal", isPrimary = true),
                    FoodTag("Tersedia", isPrimary = false),
                ),
            ),
            FoodItem(
                id = "2",
                title = "Gado-Gado Komplit (3 Porsi)",
                portionText = "3 porsi",
                category = "Sayuran",
                location = "Jl. Merdeka No. 18, Malang",
                tags = listOf(FoodTag("Terverifikasi", isPrimary = true)),
            ),
        ),
    )
}
