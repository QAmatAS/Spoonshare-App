package com.example.mapboxtestapp.ui.screen

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapboxtestapp.data.mapper.parseIsoUtc
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import com.example.mapboxtestapp.data.repository.FoodSyncResult
import com.example.mapboxtestapp.ui.components.BottomNavigationBar
import com.example.mapboxtestapp.ui.components.FoodDetailView
import com.example.mapboxtestapp.ui.components.FoodListingFormBottomSheet
import com.example.mapboxtestapp.ui.components.FoodListingList
import com.example.mapboxtestapp.ui.components.FoodMapPin
import com.example.mapboxtestapp.ui.components.HomeBottomSheet
import com.example.mapboxtestapp.ui.components.HomeFloatingActions
import com.example.mapboxtestapp.ui.components.ListingFormSeed
import com.example.mapboxtestapp.ui.components.MapBoxView
import com.example.mapboxtestapp.ui.components.NgoFormBottomSheet
import com.example.mapboxtestapp.ui.components.OwnerListingCard
import com.example.mapboxtestapp.ui.components.TopSearchBar
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.viewmodel.HomeViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import kotlinx.coroutines.delay

// Fallback camera: Malang, East Java.
private const val INITIAL_LATITUDE = -7.978
private const val INITIAL_LONGITUDE = 112.634
private const val INITIAL_ZOOM = 14.0
private const val FIT_PIN_ZOOM = 13.5
private const val MAX_FIT_ZOOM = 16.0
private const val CAMERA_ANIMATION_MS = 700L

// Wait this long after the last keystroke before re-fitting the camera to the results.
private const val CAMERA_FIT_DEBOUNCE_MS = 250L

// Bottom-sheet switching: a soft vertical drift plus fades, no side-to-side wipe.
private val SHEET_ENTER_SPEC: FiniteAnimationSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)
private val SHEET_SLIDE_SPEC: FiniteAnimationSpec<IntOffset> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)
private val SHEET_SIZE_SPEC: FiniteAnimationSpec<IntSize> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)
private const val SHEET_ENTER_FADE_MS = 240
private const val SHEET_EXIT_FADE_MS = 120
private const val SHEET_EXIT_FADE_DELAY_MS = 200
private const val SHEET_DRIFT_DIVISOR = 20

// Padding (device px) so pins are not hidden behind the search bar or the sheet.
private const val PIN_FIT_TOP_PADDING = 220.0
private const val PIN_FIT_BOTTOM_PADDING = 480.0
private const val PIN_FIT_SIDE_PADDING = 80.0

// Bottom navigation tabs.
private const val TAB_EXPLORE = 0
private const val TAB_DONATIONS = 1
private const val TAB_CONTRIBUTE = 2
private const val TAB_JOIN = 3

private const val DONATIONS_TITLE = "Makanan tersedia"

/**
 * Home screen: map with a pin per listing plus a draggable list/detail sheet.
 *
 * Listings are loaded from the backend (`GET /api/foods`) through [HomeViewModel].
 * The top search bar filters those already-loaded listings on-device: typing never
 * triggers another API request, it just narrows the pins and the sheet list.
 * The bottom navigation drives the sheet: Explore collapses it to a map-only peek,
 * Donations expands it with the listings.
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
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(TAB_EXPLORE) }
    var sheetOffsetFraction by remember { mutableFloatStateOf(0f) } // 0f = expanded, 1f = collapsed
    var editingListingId by remember { mutableStateOf<String?>(null) }
    // Start collapsed (Explore) so the map and its pins are visible.
    var isSheetExpanded by remember { mutableStateOf(false) }

    val foodList = uiState.listings
    // Search is applied locally over the whole cached feed; the ViewModel also asks the
    // backend for a text search in the background (no new screen-level state).
    val searchQuery = uiState.searchQuery
    val exploreListings = uiState.exploreListings
    val filteredListings = uiState.filteredListings
    val isSearching = uiState.isSearching
    // Resolved from the cache, so a detail refresh (contact/verification) updates live.
    val selectedFoodItem = uiState.selectedFoodItem

    // Pins stay visible for the list/detail sheet; only the full-height Contribute and
    // Join forms cover the map completely.
    val showPins = selectedTab != TAB_CONTRIBUTE && selectedTab != TAB_JOIN

    // Only listings with coordinates get a map pin.
    val pinnedListings = remember(filteredListings) {
        filteredListings.filter { it.latitude != null && it.longitude != null }
    }

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(INITIAL_LONGITUDE, INITIAL_LATITUDE))
            zoom(INITIAL_ZOOM)
            pitch(0.0)
        }
    }

    // The visible pin set changes on load and on every search edit: fit the camera to it.
    LaunchedEffect(pinnedListings) {
        // Debounce so a fast typist doesn't make the camera flap on every keystroke.
        delay(CAMERA_FIT_DEBOUNCE_MS)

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
        val fittedCamera = fitted ?: CameraOptions.Builder()
            .center(points.first())
            .zoom(FIT_PIN_ZOOM)
            .build()
        // A single hit would otherwise zoom in to street level; cap it.
        val cameraOptions = fittedCamera.toBuilder()
            .zoom((fittedCamera.zoom ?: FIT_PIN_ZOOM).coerceAtMost(MAX_FIT_ZOOM))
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
            viewModel.clearSelection()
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
            if (showPins) {
                pinnedListings.forEach { food ->
                    FoodMapPin(
                        foodItem = food,
                        onClick = {
                            viewModel.selectFoodItem(food)
                            isSheetExpanded = true
                            selectedTab = TAB_EXPLORE
                            onFoodItemClick(food)
                        },
                    )
                }
            }
        }

        // FLOATING CONTROLS: Top Search Bar (Stacked under the Bottom Sheet layer)
        TopSearchBar(
            searchQuery = searchQuery,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onProfileClick = onProfileClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        // LAYER 2: Freely Draggable Bottom Sheet Stacked Above Map & Search Bar
        val errorMessage = uiState.errorMessage

        // Ensure form sheets expand when switching to Donations, Contribute or Join tab
        LaunchedEffect(selectedTab) {
            if (selectedTab == TAB_DONATIONS || selectedTab == TAB_CONTRIBUTE || selectedTab == TAB_JOIN) {
                isSheetExpanded = true
            }

            // Owner listings live behind an authenticated endpoint; refresh when opened.
            if (selectedTab == TAB_DONATIONS) {
                viewModel.refreshMyListings()
            }
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { bottomSheetSwitchTransition() },
            contentAlignment = Alignment.BottomCenter,
            label = "BottomSheetSwitchAnimation",
            modifier = Modifier.align(Alignment.BottomCenter),
        ) { targetTab ->
            when (targetTab) {
                TAB_CONTRIBUTE -> {
                    val cameraCenter = mapViewportState.cameraState?.center

                    FoodListingFormBottomSheet(
                        expanded = isSheetExpanded,
                        onExpandedChange = { expanded ->
                            isSheetExpanded = expanded
                            if (!expanded) {
                                selectedTab = TAB_EXPLORE
                            }
                        },
                        latitude = cameraCenter?.latitude() ?: INITIAL_LATITUDE,
                        longitude = cameraCenter?.longitude() ?: INITIAL_LONGITUDE,
                        onSubmit = { draft ->
                            viewModel.createListing(draft) { result ->
                                when (result) {
                                    is FoodSyncResult.Success -> {
                                        // The new listing is already in Room; show it on the map
                                        // and in the list while the upload finishes.
                                        selectedTab = TAB_EXPLORE
                                        isSheetExpanded = true
                                    }

                                    is FoodSyncResult.Error -> Toast.makeText(
                                        context,
                                        result.message,
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .padding(bottom = 68.dp),
                    )
                }

                TAB_JOIN -> {
                    NgoFormBottomSheet(
                        expanded = isSheetExpanded,
                        onExpandedChange = { expanded ->
                            isSheetExpanded = expanded
                            if (!expanded) {
                                selectedTab = TAB_EXPLORE
                            }
                        },
                        onSubmit = { _, _, _, _ ->
                            isSheetExpanded = true
                            selectedTab = TAB_EXPLORE
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .padding(bottom = 68.dp),
                    )
                }

                else -> {
                    val isDonationsTab = targetTab == TAB_DONATIONS
                    HomeBottomSheet(
                        expanded = isSheetExpanded,
                        onExpandedChange = { expanded ->
                            isSheetExpanded = expanded
                        },
                        title = when {
                            selectedFoodItem != null -> ""
                            isDonationsTab -> "Active Listing"
                            else -> DONATIONS_TITLE
                        },
                        subtitle = when {
                            selectedFoodItem != null -> ""
                            isDonationsTab -> "Your shared items"
                            uiState.isLoading -> "Memuat listing…"
                            errorMessage != null && exploreListings.isEmpty() -> "Gagal memuat listing"
                            isSearching -> searchResultSubtitle(filteredListings.size, searchQuery)
                            else -> "${exploreListings.size} listing di sekitar Malang"
                        },
                        onDragOffsetFractionChanged = { sheetOffsetFraction = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 68.dp),
                    ) {
                        AnimatedContent(
                            targetState = Pair(uiState.selectedFoodId, isDonationsTab),
                            transitionSpec = {
                                fadeIn(animationSpec = SHEET_ENTER_SPEC)
                                    .togetherWith(fadeOut(animationSpec = tween(durationMillis = 150)))
                            },
                            label = "HomeBottomSheetContentAnimation",
                        ) { (selectedId, isDonations) ->
                            // Resolve the row from the cache so a detail refresh (contact,
                            // verification) updates the open sheet in place.
                            val detailItem =
                                selectedId?.let { id -> foodList.firstOrNull { it.id == id } }

                            when {
                                detailItem != null -> FoodDetailView(
                                    foodItem = detailItem,
                                )

                                isDonations -> DonationsSheetContent(
                                    listings = uiState.ownedListings,
                                    summary = uiState.ownedCounts,
                                    errorMessage = uiState.myListingsError,
                                    onRefresh = viewModel::refreshMyListings,
                                    onCreateListingClick = {
                                        selectedTab = TAB_CONTRIBUTE
                                        isSheetExpanded = true
                                    },
                                    onOpen = { food ->
                                        viewModel.selectFoodItem(food)
                                        isSheetExpanded = true
                                        onFoodItemClick(food)
                                    },
                                    onSetStatus = { food, status ->
                                        viewModel.setListingStatus(food.id, status) { result ->
                                            toastError(context, result)
                                        }
                                    },
                                    onEdit = { food -> editingListingId = food.id },
                                    onDelete = { food ->
                                        viewModel.removeListing(food.id) { result ->
                                            toastError(context, result)
                                            if (result is FoodSyncResult.Success) {
                                                viewModel.clearSelection()
                                            }
                                        }
                                    },
                                    onRetry = { food -> viewModel.retrySync(food.id) },
                                )

                                uiState.isLoading -> SheetLoadingState()

                                errorMessage != null && exploreListings.isEmpty() -> SheetErrorState(
                                    message = errorMessage,
                                    onRetry = viewModel::refresh,
                                )

                                isSearching && filteredListings.isEmpty() -> SheetEmptySearchState(
                                    query = searchQuery,
                                )

                                else -> FoodListingList(
                                    foodItems = filteredListings,
                                    onItemClick = { food ->
                                        viewModel.selectFoodItem(food)
                                        isSheetExpanded = true
                                        selectedTab = TAB_EXPLORE
                                        onFoodItemClick(food)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // EDIT SHEET: reuses the Contribute form, pre-filled, photos preserved.
        val editingItem = editingListingId?.let { id -> foodList.firstOrNull { it.id == id } }
        if (editingItem != null) {
            FoodListingFormBottomSheet(
                expanded = true,
                onExpandedChange = { expanded ->
                    if (!expanded) editingListingId = null
                },
                latitude = editingItem.latitude ?: INITIAL_LATITUDE,
                longitude = editingItem.longitude ?: INITIAL_LONGITUDE,
                seed = editingItem.toFormSeed(),
                showPhotoPicker = false,
                submitLabel = "Simpan perubahan",
                onSubmit = { draft ->
                    viewModel.editListing(editingItem.id, draft) { result ->
                        if (result is FoodSyncResult.Success) {
                            editingListingId = null
                        } else {
                            toastError(context, result)
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(bottom = 68.dp),
            )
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
            onTabSelected = { tab ->
                when (tab) {
                    // Explore: expand the sheet to display the list of food listings.
                    TAB_EXPLORE -> {
                        selectedTab = TAB_EXPLORE
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    // Donations: show active listing.
                    TAB_DONATIONS -> {
                        selectedTab = TAB_DONATIONS
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    // Contribute: show the food listing form bottom sheet.
                    TAB_CONTRIBUTE -> {
                        selectedTab = TAB_CONTRIBUTE
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    // Join: show the NGO / Volunteer registration form bottom sheet.
                    TAB_JOIN -> {
                        selectedTab = TAB_JOIN
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    else -> Unit
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/** Active Listing Content displayed when the Donations tab is selected */
@Composable
private fun ActiveListingSheetContent(
    onCreateListingClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lightTealContainer = Color(0xFFE6F5F3)
    val darkTealAccent = Color(0xFF0D7C66)
    val cardBorderColor = Color(0xFFE8EEEE)
    val textPrimary = Color(0xFF1E2D2C)
    val textSecondary = Color(0xFF758584)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, cardBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightTealContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberIsometricBoxPainter(tint = darkTealAccent),
                        contentDescription = null,
                        tint = darkTealAccent,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "No active listings yet",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Share an item and make a contribution.",
                    fontSize = 13.sp,
                    color = textSecondary,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onCreateListingClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = darkTealAccent,
                        contentColor = Color.White,
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 20.dp,
                        vertical = 12.dp,
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "+",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "Create a listing",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

/** Shows the queued-write failure message; success is silent (the badge disappears). */
private fun toastError(context: Context, result: FoodSyncResult) {
    if (result is FoodSyncResult.Error) {
        Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
    }
}

/**
 * Pre-fills the edit sheet. Expiry is expressed as remaining hours, minimum 1, so saving
 * only extends it when the owner wants to.
 */
private fun FoodItem.toFormSeed(): ListingFormSeed {
    val remainingHours = expiryTimestamp
        ?.let(::parseIsoUtc)
        ?.let { ((it.time - System.currentTimeMillis()) / 3_600_000L).toInt() }
        ?.coerceAtLeast(1)
        ?: 24

    return ListingFormSeed(
        title = title,
        description = description,
        category = category,
        portions = quantityPortions,
        unit = quantityUnit,
        locationName = location,
        address = address,
        pickupNotes = pickupInstructions,
        expiryHours = remainingHours,
    )
}

/**
 * Donations tab: the signed-in user's listings with their verification summary and the
 * owner actions the backend allows (status, edit, delete, retry).
 */
@Composable
private fun DonationsSheetContent(
    listings: List<FoodItem>,
    summary: OwnedListingsSummary,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onCreateListingClick: () -> Unit,
    onOpen: (FoodItem) -> Unit,
    onSetStatus: (FoodItem, String) -> Unit,
    onEdit: (FoodItem) -> Unit,
    onDelete: (FoodItem) -> Unit,
    onRetry: (FoodItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDelete by remember { mutableStateOf<FoodItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Total ${summary.total} • Menunggu ${summary.pending} • " +
                    "Disetujui ${summary.approved} • Ditolak ${summary.rejected}",
                fontSize = 12.sp,
                color = Color(0xFF758584),
                modifier = Modifier.weight(1f),
            )

            Text(
                text = "Muat ulang",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryTeal,
                modifier = Modifier
                    .clickable { onRefresh() }
                    .padding(6.dp),
            )
        }

        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                color = Color(0xFFB3261E),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (listings.isEmpty()) {
            ActiveListingSheetContent(onCreateListingClick = onCreateListingClick)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(items = listings, key = { it.id }) { item ->
                    OwnerListingCard(
                        foodItem = item,
                        onClick = { onOpen(item) },
                        onSetStatus = { status -> onSetStatus(item, status) },
                        onEdit = { onEdit(item) },
                        onDelete = { pendingDelete = item },
                        onRetry = { onRetry(item) },
                    )
                }
            }
        }
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(text = "Hapus listing?") },
            text = {
                Text(text = "\"${item.title}\" akan dihapus dari daftar dan dari server.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(item)
                        pendingDelete = null
                    },
                ) {
                    Text(text = "Hapus", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(text = "Batal")
                }
            },
        )
    }
}

/** Painter helper for drawing the isometric box icon */
@Composable
private fun rememberIsometricBoxPainter(tint: Color): VectorPainter {
    val imageVector = remember(tint) {
        ImageVector.Builder(
            name = "IsometricBox",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes("M12 3 L20 7 V17 L12 21 L4 17 V7 Z M12 11 V21 M12 11 L20 7 M12 11 L4 7"),
            stroke = SolidColor(tint),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
    }
    return rememberVectorPainter(imageVector)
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

/**
 * Shown when the client-side search matches none of the already-loaded listings.
 *
 * @param query Search text typed by the user.
 */
@Composable
private fun SheetEmptySearchState(
    query: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Tidak ada listing yang cocok dengan \"${query.trim()}\"",
            fontSize = 14.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Coba kata kunci lain, misalnya nama makanan atau lokasi.",
            fontSize = 12.sp,
            color = Color(0xFF9E9E9E),
            textAlign = TextAlign.Center,
        )
    }
}

/** Subtitle for the sheet header while a search is active, e.g. `2 hasil untuk "ayam"`. */
private fun searchResultSubtitle(count: Int, query: String): String =
    "$count hasil untuk \"${query.trim()}\""

/**
 * Transition used when the selected tab swaps the whole bottom sheet.
 *
 * The new sheet fades in while drifting up slightly on a soft spring; the old sheet stays
 * visible underneath and only fades out after the new one is opaque. [SizeTransform]
 * glides the container between the different sheet heights (peek list vs. 85% form), and
 * [Alignment.BottomCenter] keeps both sheets anchored to the bottom bar while that size
 * animates. This replaces the old side-to-side wipe, which also snapped the sheet height.
 */
private fun bottomSheetSwitchTransition(): ContentTransform {
    val exitFadeSpec = tween<Float>(
        durationMillis = SHEET_EXIT_FADE_MS,
        delayMillis = SHEET_EXIT_FADE_DELAY_MS,
    )
    val drift: (fullHeight: Int) -> Int = { height -> height / SHEET_DRIFT_DIVISOR }

    return ContentTransform(
        // The new sheet fades in on top of the old one, which stays opaque until the
        // fade is done. Unlike a plain cross-fade, the white sheet never goes
        // semi-transparent, so the map does not flash through mid-transition.
        targetContentEnter = fadeIn(animationSpec = tween(SHEET_ENTER_FADE_MS)) +
            slideInVertically(animationSpec = SHEET_SLIDE_SPEC, initialOffsetY = drift),
        initialContentExit = fadeOut(animationSpec = exitFadeSpec),
        targetContentZIndex = 1f,
        sizeTransform = SizeTransform(clip = false) { _, _ -> SHEET_SIZE_SPEC },
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}