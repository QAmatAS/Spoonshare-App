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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapboxtestapp.data.mapper.parseIsoUtc
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.remote.resolveApiUrl
import com.example.mapboxtestapp.data.repository.FoodSyncResult
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.ui.components.ADMIN_NGO_TAB
import com.example.mapboxtestapp.ui.components.AdminDonationsSheetContent
import com.example.mapboxtestapp.ui.components.AdminNgoSheetContent
import com.example.mapboxtestapp.ui.components.BottomNavigationBar
import com.example.mapboxtestapp.ui.components.BrandMark
import com.example.mapboxtestapp.ui.components.DonationsSheetContent
import com.example.mapboxtestapp.ui.components.FoodDetailView
import com.example.mapboxtestapp.ui.components.FoodListingFormBottomSheet
import com.example.mapboxtestapp.ui.components.FoodListingList
import com.example.mapboxtestapp.ui.components.DiscardChangesDialog
import com.example.mapboxtestapp.ui.components.FoodMapPins
import com.example.mapboxtestapp.ui.components.HelpDialog
import com.example.mapboxtestapp.ui.components.HelpTopic
import com.example.mapboxtestapp.ui.components.HelpTopics
import com.example.mapboxtestapp.ui.components.HomeBottomSheet
import com.example.mapboxtestapp.ui.components.HomeFloatingActions
import com.example.mapboxtestapp.ui.components.KtpPreviewDialog
import com.example.mapboxtestapp.ui.components.ListingFormSeed
import com.example.mapboxtestapp.ui.components.MapBoxView
import com.example.mapboxtestapp.ui.components.MapLocationPickOverlay
import com.example.mapboxtestapp.ui.components.NgoFormBottomSheet
import com.example.mapboxtestapp.ui.components.PickedLocation
import com.example.mapboxtestapp.ui.components.SheetEmptySearchState
import com.example.mapboxtestapp.ui.components.SheetErrorState
import com.example.mapboxtestapp.ui.components.SheetLoadingState
import com.example.mapboxtestapp.ui.components.TopSearchBar
import com.example.mapboxtestapp.ui.components.WelcomeGreeting
import com.example.mapboxtestapp.ui.viewmodel.HomeViewModel
import com.example.mapboxtestapp.ui.viewmodel.VolunteerViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sqrt

private const val INITIAL_LATITUDE = -7.9523
private const val INITIAL_LONGITUDE = 112.6137
private const val INITIAL_ZOOM = 15.2
private const val NEARBY_RADIUS_METERS = 3000.0
private const val FIT_PIN_ZOOM = 13.5
private const val MAX_FIT_ZOOM = 16.0
private const val CAMERA_ANIMATION_MS = 700L

private const val PICK_LOCATION_ZOOM = 16.5

private const val OFF_SCREEN_OFFSET_PX = 6000

private const val CAMERA_FIT_DEBOUNCE_MS = 250L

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

private const val PIN_FIT_TOP_PADDING = 220.0
private const val PIN_FIT_BOTTOM_PADDING = 480.0
private const val PIN_FIT_SIDE_PADDING = 80.0

private const val TAB_EXPLORE = 0
private const val TAB_DONATIONS = 1
private const val TAB_CONTRIBUTE = 2
private const val TAB_JOIN = 3

private const val EXPLORE_TITLE = "Jelajah Donasi"

private val BOTTOM_BAR_MIN_HEIGHT = 68.dp

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(),
    volunteerViewModel: VolunteerViewModel = viewModel(),
    onProfileClick: () -> Unit = {},
    onCompassClick: () -> Unit = {},
    onFoodItemClick: (FoodItem) -> Unit = {},
    openContributeRequest: Boolean = false,
    onOpenContributeHandled: () -> Unit = {},
    openFoodIdRequest: String? = null,
    onOpenFoodHandled: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isAdmin = uiState.isAdmin
    val volunteerState by volunteerViewModel.uiState.collectAsState()
    val session by AppContainer.sessionRepository.state.collectAsState()
    val currentUser = (session as? SessionState.LoggedIn)?.user
    var ktpPreviewTarget by remember { mutableStateOf<Volunteer?>(null) }
    var helpTopic by remember { mutableStateOf<HelpTopic?>(null) }
    val greetingName = currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser?.name.orEmpty()
    val greetingKey = currentUser?.email?.takeIf { it.isNotBlank() } ?: currentUser?.name

    var selectedTab by remember { mutableIntStateOf(TAB_EXPLORE) }
    var sheetOffsetFraction by remember { mutableFloatStateOf(0f) }
    var editingListingId by remember { mutableStateOf<String?>(null) }
    var isSheetExpanded by remember { mutableStateOf(false) }
    var pickingLocation by remember { mutableStateOf(false) }
    var pickedLocation by remember { mutableStateOf<PickedLocation?>(null) }
    var formDirty by remember { mutableStateOf(false) }
    var pendingLeave by remember { mutableStateOf<(() -> Unit)?>(null) }
    val guardLeave: (() -> Unit) -> Unit = { action ->
        if (formDirty) pendingLeave = action else action()
    }

    LaunchedEffect(isAdmin) {
        if (isAdmin && (selectedTab == TAB_CONTRIBUTE || selectedTab == TAB_JOIN)) {
            selectedTab = TAB_EXPLORE
            isSheetExpanded = false
        }
    }

    LaunchedEffect(openContributeRequest, isAdmin) {
        if (openContributeRequest) {
            if (!isAdmin) {
                viewModel.clearSelection()
                editingListingId = null
                selectedTab = TAB_CONTRIBUTE
                isSheetExpanded = true
            }
            onOpenContributeHandled()
        }
    }

    LaunchedEffect(openFoodIdRequest) {
        val foodId = openFoodIdRequest ?: return@LaunchedEffect
        selectedTab = TAB_EXPLORE
        isSheetExpanded = true
        editingListingId = null
        viewModel.openFoodFromNotification(foodId)
        onOpenFoodHandled()
    }

    val foodList = uiState.listings
    val searchQuery = uiState.searchQuery
    val exploreListings = uiState.exploreListings
    val filteredListings = uiState.filteredListings
    val isSearching = uiState.isSearching
    val selectedFoodItem = uiState.selectedFoodItem

    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val bottomBarHeight = maxOf(
        with(LocalDensity.current) { bottomBarHeightPx.toDp() },
        BOTTOM_BAR_MIN_HEIGHT,
    )
    val formSheetBottomPadding = if (imeVisible) 0.dp else bottomBarHeight

    val showPins = selectedTab != TAB_CONTRIBUTE && selectedTab != TAB_JOIN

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

    LaunchedEffect(Unit) {
        viewModel.saveNotificationLocation(INITIAL_LATITUDE, INITIAL_LONGITUDE)
    }
    LaunchedEffect(mapViewportState.cameraState) {
        mapViewportState.cameraState?.center?.let { center ->
            viewModel.saveNotificationLocation(center.latitude(), center.longitude())
        }
    }

    LaunchedEffect(pinnedListings) {
        delay(CAMERA_FIT_DEBOUNCE_MS)

        if (pickingLocation) return@LaunchedEffect

        val allPoints = pinnedListings.mapNotNull { item ->
            val latitude = item.latitude ?: return@mapNotNull null
            val longitude = item.longitude ?: return@mapNotNull null
            Point.fromLngLat(longitude, latitude)
        }
        val points = allPoints
            .filter { distanceMeters(it.latitude(), it.longitude(), INITIAL_LATITUDE, INITIAL_LONGITUDE) <= NEARBY_RADIUS_METERS }
            .ifEmpty { allPoints }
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

    val startPickingLocation: (Double?, Double?) -> Unit = { latitude, longitude ->
        if (latitude != null && longitude != null) {
            mapViewportState.easeTo(
                CameraOptions.Builder()
                    .center(Point.fromLngLat(longitude, latitude))
                    .zoom(PICK_LOCATION_ZOOM)
                    .bearing(0.0)
                    .pitch(0.0)
                    .build(),
                MapAnimationOptions.Builder().duration(CAMERA_ANIMATION_MS).build(),
            )
        }
        pickingLocation = true
    }

    when {
        editingListingId != null -> BackHandler { guardLeave { editingListingId = null } }

        selectedFoodItem != null -> BackHandler { viewModel.clearSelection() }

        isSheetExpanded -> BackHandler {
            guardLeave {
                isSheetExpanded = false
                if (selectedTab == TAB_CONTRIBUTE || selectedTab == TAB_JOIN) {
                    selectedTab = TAB_EXPLORE
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        MapBoxView(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = mapViewportState,
        ) {
            if (showPins) {
                FoodMapPins(
                    foodItems = pinnedListings,
                    selectedFoodId = uiState.selectedFoodId,
                    onPinClick = { food ->
                        viewModel.selectFoodItem(food)
                        isSheetExpanded = true
                        selectedTab = TAB_EXPLORE
                        onFoodItemClick(food)
                    },
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Surface(
                modifier = Modifier.padding(start = 6.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 6.dp,
            ) {
                BrandMark(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
                    logoSize = 26.dp,
                    textSize = 17.sp,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TopSearchBar(
                searchQuery = searchQuery,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onProfileClick = onProfileClick,
                avatarUrl = uiState.userAvatarUrl,
            )
        }

        val errorMessage = uiState.errorMessage

        LaunchedEffect(selectedTab, isAdmin) {
            if (
                selectedTab == TAB_DONATIONS ||
                selectedTab == TAB_CONTRIBUTE ||
                selectedTab == TAB_JOIN ||
                selectedTab == ADMIN_NGO_TAB
            ) {
                isSheetExpanded = true
            }

            if (selectedTab == TAB_DONATIONS) {
                if (isAdmin) {
                    viewModel.refreshPendingListings()
                } else {
                    viewModel.refreshMyListings()
                }
            }

            if (selectedTab == TAB_JOIN) {
                volunteerViewModel.refreshMine()
            }
            if (selectedTab == ADMIN_NGO_TAB && isAdmin) {
                volunteerViewModel.refreshQueue()
            }
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { bottomSheetSwitchTransition() },
            contentAlignment = Alignment.BottomCenter,
            label = "BottomSheetSwitchAnimation",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset { IntOffset(0, if (pickingLocation) OFF_SCREEN_OFFSET_PX else 0) },
        ) { targetTab ->
            when (targetTab) {
                TAB_CONTRIBUTE -> {
                    val cameraCenter = mapViewportState.cameraState?.center

                    FoodListingFormBottomSheet(
                        expanded = isSheetExpanded,
                        onExpandedChange = { expanded ->
                            if (expanded) {
                                isSheetExpanded = true
                            } else {
                                guardLeave {
                                    isSheetExpanded = false
                                    selectedTab = TAB_EXPLORE
                                }
                            }
                        },
                        onDirtyChange = { formDirty = it },
                        latitude = cameraCenter?.latitude() ?: INITIAL_LATITUDE,
                        longitude = cameraCenter?.longitude() ?: INITIAL_LONGITUDE,
                        onInfoClick = { helpTopic = HelpTopics.Contribute },
                        onPickOnMap = startPickingLocation,
                        pickedLocation = pickedLocation,
                        onPickedLocationConsumed = { pickedLocation = null },
                        onSubmit = { draft ->
                            viewModel.createListing(draft) { result ->
                                when (result) {
                                    is FoodSyncResult.Success -> {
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
                            .padding(bottom = formSheetBottomPadding),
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
                        state = volunteerState,
                        initialName = currentUser?.name.orEmpty(),
                        initialEmail = currentUser?.email.orEmpty(),
                        initialPhone = currentUser?.phone.orEmpty(),
                        onInfoClick = { helpTopic = HelpTopics.Join },
                        onRetry = volunteerViewModel::refreshMine,
                        onSubmit = { fullName, whatsapp, email, ktpUri ->
                            volunteerViewModel.submit(fullName, whatsapp, email, ktpUri) { success ->
                                if (success) {
                                    Toast.makeText(
                                        context,
                                        "Pendaftaran terkirim. Menunggu verifikasi admin.",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }
                        },
                        onFormChanged = volunteerViewModel::clearFormError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.85f)
                            .padding(bottom = formSheetBottomPadding),
                    )
                }

                ADMIN_NGO_TAB -> {
                    HomeBottomSheet(
                        expanded = isSheetExpanded,
                        onExpandedChange = { isSheetExpanded = it },
                        title = "Verifikasi Volunteer",
                        subtitle = "Tinjau pendaftaran volunteer NGO",
                        onInfoClick = { helpTopic = HelpTopics.NgoAdmin },
                        onDragOffsetFractionChanged = { sheetOffsetFraction = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = bottomBarHeight),
                    ) {
                        AdminNgoSheetContent(
                            queue = volunteerState.queue,
                            summary = volunteerState.summary,
                            isLoading = volunteerState.isLoading,
                            errorMessage = volunteerState.queueError,
                            onRefresh = volunteerViewModel::refreshQueue,
                            onViewKtp = { volunteer -> ktpPreviewTarget = volunteer },
                            onApprove = { volunteer ->
                                volunteerViewModel.review(volunteer.id, approved = true) { error ->
                                    Toast.makeText(
                                        context,
                                        error ?: "${volunteer.fullName} disetujui",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            },
                            onReject = { volunteer, reason ->
                                volunteerViewModel.review(
                                    id = volunteer.id,
                                    approved = false,
                                    reason = reason,
                                ) { error ->
                                    Toast.makeText(
                                        context,
                                        error ?: "${volunteer.fullName} ditolak",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            },
                        )
                    }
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
                            isDonationsTab && isAdmin -> "Antrean Verifikasi"
                            isDonationsTab -> "Donasi Saya"
                            else -> EXPLORE_TITLE
                        },
                        subtitle = when {
                            selectedFoodItem != null -> ""
                            isDonationsTab && isAdmin -> "Donasi menunggu persetujuanmu"
                            isDonationsTab -> "Yang kamu bagikan dan statusnya"
                            uiState.isLoading -> "Memuat donasi…"
                            errorMessage != null && exploreListings.isEmpty() -> "Gagal memuat donasi"
                            isSearching -> searchResultSubtitle(filteredListings.size, searchQuery)
                            else -> "${exploreListings.size} donasi di sekitar Malang"
                        },
                        onInfoClick = {
                            helpTopic = when {
                                isDonationsTab && isAdmin -> HelpTopics.DonationsAdmin
                                isDonationsTab -> HelpTopics.DonationsUser
                                else -> HelpTopics.Explore
                            }
                        },
                        onDragOffsetFractionChanged = { sheetOffsetFraction = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = bottomBarHeight),
                    ) {
                        AnimatedContent(
                            targetState = Pair(uiState.selectedFoodId, isDonationsTab),
                            transitionSpec = {
                                fadeIn(animationSpec = SHEET_ENTER_SPEC)
                                    .togetherWith(fadeOut(animationSpec = tween(durationMillis = 150)))
                            },
                            label = "HomeBottomSheetContentAnimation",
                        ) { (selectedId, isDonations) ->
                            val detailItem =
                                selectedId?.let { id ->
                                    foodList.firstOrNull { it.id == id }
                                        ?: uiState.pendingListings.firstOrNull { it.id == id }
                                }

                            when {
                                detailItem != null -> FoodDetailView(
                                    foodItem = detailItem,
                                )

                                isDonations && isAdmin -> AdminDonationsSheetContent(
                                    listings = uiState.pendingListings,
                                    errorMessage = uiState.pendingListingsError,
                                    onRefresh = viewModel::refreshPendingListings,
                                    onOpen = { food ->
                                        viewModel.selectFoodItem(food)
                                        isSheetExpanded = true
                                        onFoodItemClick(food)
                                    },
                                    onApprove = { food ->
                                        viewModel.verifyListing(food.id, approved = true) { result ->
                                            toastError(context, result)
                                        }
                                    },
                                    onReject = { food, reason ->
                                        viewModel.verifyListing(
                                            foodId = food.id,
                                            approved = false,
                                            rejectionReason = reason,
                                        ) { result ->
                                            toastError(context, result)
                                        }
                                    },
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

        val editingItem = editingListingId?.let { id -> foodList.firstOrNull { it.id == id } }
        if (editingItem != null) {
            FoodListingFormBottomSheet(
                expanded = true,
                onExpandedChange = { expanded ->
                    if (!expanded) guardLeave { editingListingId = null }
                },
                onDirtyChange = { formDirty = it },
                latitude = editingItem.latitude ?: INITIAL_LATITUDE,
                longitude = editingItem.longitude ?: INITIAL_LONGITUDE,
                seed = editingItem.toFormSeed(),
                showPhotoPicker = false,
                submitLabel = "Simpan perubahan",
                onPickOnMap = startPickingLocation,
                pickedLocation = pickedLocation,
                onPickedLocationConsumed = { pickedLocation = null },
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
                    .offset { IntOffset(0, if (pickingLocation) OFF_SCREEN_OFFSET_PX else 0) }
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(bottom = formSheetBottomPadding),
            )
        }

        ktpPreviewTarget?.let { target ->
            val ktpUrl = resolveApiUrl(target.ktpUrl)
            if (ktpUrl != null) {
                KtpPreviewDialog(
                    title = target.fullName,
                    imageUrl = ktpUrl,
                    bearerToken = AppContainer.tokenStore.token(),
                    onDismiss = { ktpPreviewTarget = null },
                )
            }
        }

        WelcomeGreeting(
            userKey = greetingKey,
            name = greetingName,
            isAdmin = isAdmin,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 124.dp),
        )

        helpTopic?.let { topic ->
            HelpDialog(topic = topic, onDismiss = { helpTopic = null })
        }

        HomeFloatingActions(
            sheetOffsetFraction = sheetOffsetFraction,
            bottomInset = bottomBarHeight,
            onCompassClick = {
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

        BottomNavigationBar(
            selectedTab = selectedTab,
            isAdmin = isAdmin,
            onTabSelected = { tab ->
                val navigate: () -> Unit = {
                when (tab) {
                    TAB_EXPLORE -> {
                        selectedTab = TAB_EXPLORE
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    TAB_DONATIONS -> {
                        selectedTab = TAB_DONATIONS
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    TAB_CONTRIBUTE -> {
                        selectedTab = TAB_CONTRIBUTE
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    TAB_JOIN -> {
                        selectedTab = TAB_JOIN
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    ADMIN_NGO_TAB -> {
                        selectedTab = ADMIN_NGO_TAB
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    else -> Unit
                }
                }

                if (tab == selectedTab && editingListingId == null) navigate() else guardLeave(navigate)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { bottomBarHeightPx = it.height },
        )

        pendingLeave?.let { leave ->
            DiscardChangesDialog(
                onKeepEditing = { pendingLeave = null },
                onDiscard = {
                    pendingLeave = null
                    formDirty = false
                    leave()
                },
            )
        }

        if (pickingLocation) {
            val pickCenter = mapViewportState.cameraState?.center

            MapLocationPickOverlay(
                latitude = pickCenter?.latitude(),
                longitude = pickCenter?.longitude(),
                onConfirm = {
                    mapViewportState.cameraState?.center?.let { center ->
                        pickedLocation = PickedLocation(center.latitude(), center.longitude())
                    }
                    pickingLocation = false
                },
                onCancel = { pickingLocation = false },
                searchPlaces = { query ->
                    val center = mapViewportState.cameraState?.center
                    AppContainer.placeSearchClient.search(
                        query = query,
                        nearLatitude = center?.latitude(),
                        nearLongitude = center?.longitude(),
                    )
                },
                onPlaceSelected = { place ->
                    mapViewportState.easeTo(
                        CameraOptions.Builder()
                            .center(Point.fromLngLat(place.longitude, place.latitude))
                            .zoom(PICK_LOCATION_ZOOM)
                            .bearing(0.0)
                            .pitch(0.0)
                            .build(),
                        MapAnimationOptions.Builder().duration(CAMERA_ANIMATION_MS).build(),
                    )
                },
            )

            BackHandler { pickingLocation = false }
        }
    }
}

private fun toastError(context: Context, result: FoodSyncResult) {
    if (result is FoodSyncResult.Error) {
        Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
    }
}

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

private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dy = (lat2 - lat1) * 110_540.0
    val dx = (lon2 - lon1) * 111_320.0 * cos(Math.toRadians((lat1 + lat2) / 2.0))
    return sqrt(dx * dx + dy * dy)
}

private fun searchResultSubtitle(count: Int, query: String): String =
    "$count hasil untuk \"${query.trim()}\""

private fun bottomSheetSwitchTransition(): ContentTransform {
    val exitFadeSpec = tween<Float>(
        durationMillis = SHEET_EXIT_FADE_MS,
        delayMillis = SHEET_EXIT_FADE_DELAY_MS,
    )
    val drift: (fullHeight: Int) -> Int = { height -> height / SHEET_DRIFT_DIVISOR }

    return ContentTransform(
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
