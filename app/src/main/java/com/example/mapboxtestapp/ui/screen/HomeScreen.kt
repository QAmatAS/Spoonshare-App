package com.example.mapboxtestapp.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.ui.components.BottomNavigationBar
import com.example.mapboxtestapp.ui.components.FoodDetailView
import com.example.mapboxtestapp.ui.components.FoodListingList
import com.example.mapboxtestapp.ui.components.FoodMapPin
import com.example.mapboxtestapp.ui.components.HomeBottomSheet
import com.example.mapboxtestapp.ui.components.HomeFloatingActions
import com.example.mapboxtestapp.ui.components.MapBoxView
import com.example.mapboxtestapp.ui.components.TopSearchBar
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.viewmodel.HomeViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions

// Fallback camera: Malang, East Java.
private const val INITIAL_LATITUDE = -7.978
private const val INITIAL_LONGITUDE = 112.634
private const val INITIAL_ZOOM = 14.0
private const val FIT_PIN_ZOOM = 13.5
private const val CAMERA_ANIMATION_MS = 700L

// Padding (device px) so pins are not hidden behind the search bar or the sheet.
private const val PIN_FIT_TOP_PADDING = 220.0
private const val PIN_FIT_BOTTOM_PADDING = 480.0
private const val PIN_FIT_SIDE_PADDING = 80.0

/**
 * Home screen: map with a pin per listing plus a draggable list/detail sheet.
 *
 * Listings are loaded from the backend (`GET /api/foods`) through [HomeViewModel].
 *
 * @param viewModel ViewModel exposing the loading state and food listings.
 * @param onProfileClick Callback when the profile avatar is tapped.
 * @param onFilterClick Callback when the filter button is tapped.
 * @param onCompassClick Callback when the compass button is tapped.
 * @param onFoodItemClick Callback when a listing is opened (pin or card).
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    onProfileClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onCompassClick: () -> Unit = {},
    onFoodItemClick: (FoodItem) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Explore, 1: Donations, 2: Contribute
    var sheetOffsetFraction by remember { mutableFloatStateOf(0f) } // 0f = expanded, 1f = collapsed
    var selectedFoodItem by remember { mutableStateOf<FoodItem?>(null) }
    // Start collapsed so the map (and its pins) is visible; the sheet opens on demand.
    var isSheetExpanded by remember { mutableStateOf(false) }

    val foodList = uiState.listings
    // Only listings with coordinates get a map pin.
    val pinnedListings = remember(foodList) {
        foodList.filter { it.latitude != null && it.longitude != null }
    }

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(INITIAL_LONGITUDE, INITIAL_LATITUDE))
            zoom(INITIAL_ZOOM)
            pitch(0.0)
        }
    }

    // Listings arrive asynchronously: fit the camera to all pins once loaded.
    LaunchedEffect(pinnedListings) {
        val points = pinnedListings.mapNotNull { item ->
            val latitude = item.latitude ?: return@mapNotNull null
            val longitude = item.longitude ?: return@mapNotNull null
            Point.fromLngLat(longitude, latitude)
        }
        if (points.isEmpty()) return@LaunchedEffect

        val fitted = runCatching {
            mapViewportState.cameraForCoordinates(
                points,
                CameraOptions.Builder().build(),
                EdgeInsets(
                    PIN_FIT_TOP_PADDING,
                    PIN_FIT_SIDE_PADDING,
                    PIN_FIT_BOTTOM_PADDING,
                    PIN_FIT_SIDE_PADDING,
                ),
            )
        }.getOrNull()
        val cameraOptions = (fitted ?: CameraOptions.Builder()
            .center(points.first())
            .zoom(FIT_PIN_ZOOM)
            .build())
            .toBuilder()
            .bearing(0.0)
            .pitch(0.0)
            .build()

        mapViewportState.easeTo(
            cameraOptions,
            MapAnimationOptions.Builder().duration(CAMERA_ANIMATION_MS).build(),
        )
    }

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
            mapViewportState = mapViewportState,
        ) {
            // LAYER 1b: Food pins. Tapping one opens its detail in the sheet.
            // Hidden while the sheet covers the map so pins cannot float over it.
            if (!isSheetExpanded) {
                pinnedListings.forEach { food ->
                    FoodMapPin(
                        foodItem = food,
                        onClick = {
                            selectedFoodItem = food
                            isSheetExpanded = true
                            onFoodItemClick(food)
                        },
                    )
                }
            }
        }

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
        val errorMessage = uiState.errorMessage
        HomeBottomSheet(
            expanded = isSheetExpanded,
            onExpandedChange = { isSheetExpanded = it },
            title = if (selectedFoodItem == null) "Makanan tersedia" else "",
            subtitle = when {
                selectedFoodItem != null -> ""
                uiState.isLoading -> "Memuat listing…"
                errorMessage != null -> "Gagal memuat listing"
                else -> "${foodList.size} listing di sekitar Malang"
            },
            onDragOffsetFractionChanged = { sheetOffsetFraction = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 68.dp),
        ) {
            val item = selectedFoodItem
            when {
                item != null -> FoodDetailView(
                    foodItem = item,
                )

                uiState.isLoading -> SheetLoadingState()

                errorMessage != null -> SheetErrorState(
                    message = errorMessage,
                    onRetry = viewModel::refresh,
                )

                else -> FoodListingList(
                    foodItems = foodList,
                    onItemClick = { food ->
                        selectedFoodItem = food
                        isSheetExpanded = true
                        onFoodItemClick(food)
                    },
                )
            }
        }

        // FLOATING CONTROLS: Bottom-Right Action Buttons (filter + compass)
        HomeFloatingActions(
            sheetOffsetFraction = sheetOffsetFraction,
            onFilterClick = onFilterClick,
            onCompassClick = {
                // Same behaviour as Mapbox's built-in compass: reset bearing/pitch
                // to north while keeping the current center and zoom.
                val camera = mapViewportState.cameraState
                mapViewportState.easeTo(
                    CameraOptions.Builder()
                        .center(
                            camera?.center
                                ?: Point.fromLngLat(INITIAL_LONGITUDE, INITIAL_LATITUDE)
                        )
                        .zoom(camera?.zoom ?: INITIAL_ZOOM)
                        .bearing(0.0)
                        .pitch(0.0)
                        .build(),
                    MapAnimationOptions.Builder().duration(600L).build(),
                )
                onCompassClick()
            },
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

/** Spinner shown inside the sheet while `GET /api/foods` is in flight. */
@Composable
private fun SheetLoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = PrimaryTeal)
    }
}

/** Error message + retry shown inside the sheet when the request fails. */
@Composable
private fun SheetErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            fontSize = 14.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryTeal,
                contentColor = Color.White,
            ),
        ) {
            Text(text = "Coba lagi", fontSize = 14.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
