package com.example.mapboxtestapp.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.repository.FoodRepository
import com.example.mapboxtestapp.ui.components.BottomNavigationBar
import com.example.mapboxtestapp.ui.components.FoodDetailView
import com.example.mapboxtestapp.ui.components.FoodListingList
import com.example.mapboxtestapp.ui.components.HomeBottomSheet
import com.example.mapboxtestapp.ui.components.HomeFloatingActions
import com.example.mapboxtestapp.ui.components.MapBoxView
import com.example.mapboxtestapp.ui.components.TopSearchBar

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onLocationClick: () -> Unit = {},
    onFoodItemClick: (FoodItem) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Explore, 1: Donations, 2: Contribute
    var sheetOffsetFraction by remember { mutableFloatStateOf(0f) } // 0f = expanded, 1f = collapsed
    var selectedFoodItem by remember { mutableStateOf<FoodItem?>(null) }

    val foodList = remember { FoodRepository().getFoodListings() }

    // Intercept back button when a food item detail is opened
    if (selectedFoodItem != null) {
        BackHandler {
            selectedFoodItem = null
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        // LAYER 1: Background Mapbox Map Component
        MapBoxView(
            modifier = Modifier.fillMaxSize(),
            latitude = -7.978,
            longitude = 112.634,
            zoomLevel = 14.0,
        )

        // FLOATING CONTROLS: Top Search Bar (Stacked under the Bottom Sheet layer)
        TopSearchBar(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onProfileClick = onProfileClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        // LAYER 2: Freely Draggable Bottom Sheet Stacked Above Map & Search Bar
        HomeBottomSheet(
            title = if (selectedFoodItem == null) "Makanan tersedia" else "",
            subtitle = if (selectedFoodItem == null) "${foodList.size} listing di sekitar Malang" else "",
            onDragOffsetFractionChanged = { sheetOffsetFraction = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 68.dp),
        ) {
            val item = selectedFoodItem
            if (item != null) {
                FoodDetailView(
                    foodItem = item,
                )
            } else {
                FoodListingList(
                    foodItems = foodList,
                    onItemClick = { food ->
                        selectedFoodItem = food
                        onFoodItemClick(food)
                    },
                )
            }
        }

        // FLOATING CONTROLS: Bottom-Right Action Buttons (filter + my location)
        HomeFloatingActions(
            sheetOffsetFraction = sheetOffsetFraction,
            onFilterClick = onFilterClick,
            onLocationClick = onLocationClick,
            modifier = Modifier.align(Alignment.BottomEnd),
        )

        // LAYER 3: Bottom Navigation Bar Stacked at the Foreground
        BottomNavigationBar(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
