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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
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

// Fallback camera: Malang, East Java.
// The map opens on the Universitas Brawijaya campus (around FILKOM, Jl. Veteran), where the
// demo donations are. Pins far outside NEARBY_RADIUS_METERS do not pull the camera away.
private const val INITIAL_LATITUDE = -7.9523
private const val INITIAL_LONGITUDE = 112.6137
private const val INITIAL_ZOOM = 15.2
private const val NEARBY_RADIUS_METERS = 3000.0
private const val FIT_PIN_ZOOM = 13.5
private const val MAX_FIT_ZOOM = 16.0
private const val CAMERA_ANIMATION_MS = 700L

// Zoom used when choosing a location on the map (street level).
private const val PICK_LOCATION_ZOOM = 16.5

// Far enough below the screen to hide a sheet completely.
private const val OFF_SCREEN_OFFSET_PX = 6000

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

// Sheet titles are kept short (22 sp, one line) next to the round "i" button.
private const val EXPLORE_TITLE = "Jelajah Donasi"

// Fallback until the bottom bar has been measured.
private val BOTTOM_BAR_MIN_HEIGHT = 68.dp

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
 * @param volunteerViewModel ViewModel of the NGO / Volunteer tabs (Join for users, NGO for admins).
 * @param onProfileClick Callback when the profile avatar is tapped.
 * @param onCompassClick Callback when the compass button is tapped.
 * @param onFoodItemClick Callback when a listing is opened (pin or card).
 * @param openContributeRequest One-shot request (e.g. from Profile) to open the Contribute tab.
 * @param onOpenContributeHandled Called after [openContributeRequest] has been applied.
 * @param openFoodIdRequest Food id from a tapped notification, opened in the detail sheet.
 * @param onOpenFoodHandled Called once [openFoodIdRequest] has been applied.
 */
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
    // Applicant whose ID card the admin is looking at.
    var ktpPreviewTarget by remember { mutableStateOf<Volunteer?>(null) }
    // Help dialog ("i" button) currently open, if any.
    var helpTopic by remember { mutableStateOf<HelpTopic?>(null) }
    val greetingName = currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser?.name.orEmpty()
    val greetingKey = currentUser?.email?.takeIf { it.isNotBlank() } ?: currentUser?.name

    var selectedTab by remember { mutableIntStateOf(TAB_EXPLORE) }
    var sheetOffsetFraction by remember { mutableFloatStateOf(0f) } // 0f = expanded, 1f = collapsed
    var editingListingId by remember { mutableStateOf<String?>(null) }
    // Start collapsed (Explore) so the map and its pins are visible.
    var isSheetExpanded by remember { mutableStateOf(false) }
    // "Pilih di peta": the form sheets slide out of the way while the user moves the map under a
    // fixed pin; the chosen point is handed back to the form that asked for it.
    var pickingLocation by remember { mutableStateOf(false) }
    var pickedLocation by remember { mutableStateOf<PickedLocation?>(null) }
    // Unsaved-changes guard: the open form reports `formDirty`; leaving it then asks first.
    var formDirty by remember { mutableStateOf(false) }
    var pendingLeave by remember { mutableStateOf<(() -> Unit)?>(null) }
    val guardLeave: (() -> Unit) -> Unit = { action ->
        if (formDirty) pendingLeave = action else action()
    }

    // Admins only have Explore/Donations/NGO; leave contributor-only tabs if the role
    // changes while the screen is alive.
    LaunchedEffect(isAdmin) {
        if (isAdmin && (selectedTab == TAB_CONTRIBUTE || selectedTab == TAB_JOIN)) {
            selectedTab = TAB_EXPLORE
            isSheetExpanded = false
        }
    }

    // Profile's "Create a listing" button pops back here with this flag: switch straight
    // to the expanded Contribute form, then consume the request. Contributors only; admins
    // do not have a Contribute tab.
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

    // Notification deep link: open the requested listing in the Explore detail sheet.
    LaunchedEffect(openFoodIdRequest) {
        val foodId = openFoodIdRequest ?: return@LaunchedEffect
        selectedTab = TAB_EXPLORE
        isSheetExpanded = true
        editingListingId = null
        viewModel.openFoodFromNotification(foodId)
        onOpenFoodHandled()
    }

    val foodList = uiState.listings
    // Search is applied locally over the whole cached feed; the ViewModel also asks the
    // backend for a text search in the background (no new screen-level state).
    val searchQuery = uiState.searchQuery
    val exploreListings = uiState.exploreListings
    val filteredListings = uiState.filteredListings
    val isSearching = uiState.isSearching
    // Resolved from the cache, so a detail refresh (contact/verification) updates live.
    val selectedFoodItem = uiState.selectedFoodItem

    // The bottom navigation sits under the form when the keyboard is closed. While the
    // keyboard is open it covers that nav bar, so drop the extra gap and let the sheet
    // rest directly on top of the IME.
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // Real height of the bottom navigation bar (it grows with the system navigation bar:
    // 3-button navigation is taller than gesture navigation). Every sheet rests on top of
    // it, so measuring it keeps the bottom of each sheet from being hidden behind the bar.
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val bottomBarHeight = maxOf(
        with(LocalDensity.current) { bottomBarHeightPx.toDp() },
        BOTTOM_BAR_MIN_HEIGHT,
    )
    val formSheetBottomPadding = if (imeVisible) 0.dp else bottomBarHeight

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

    // Cache a foreground location for the background notification poll. The map center is
    // used instead of requiring background location permission.
    LaunchedEffect(Unit) {
        viewModel.saveNotificationLocation(INITIAL_LATITUDE, INITIAL_LONGITUDE)
    }
    LaunchedEffect(mapViewportState.cameraState) {
        mapViewportState.cameraState?.center?.let { center ->
            viewModel.saveNotificationLocation(center.latitude(), center.longitude())
        }
    }

    // The visible pin set changes on load and on every search edit: fit the camera to it.
    LaunchedEffect(pinnedListings) {
        // Debounce so a fast typist doesn't make the camera flap on every keystroke.
        delay(CAMERA_FIT_DEBOUNCE_MS)

        // Never move the map under the user's finger while they choose a location.
        if (pickingLocation) return@LaunchedEffect

        val allPoints = pinnedListings.mapNotNull { item ->
            val latitude = item.latitude ?: return@mapNotNull null
            val longitude = item.longitude ?: return@mapNotNull null
            Point.fromLngLat(longitude, latitude)
        }
        // Keep the view on the campus cluster; one far-away listing must not zoom the map out
        // to the whole city. If nothing is nearby (e.g. a search hit elsewhere), fit them all.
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

    // Starts "Pilih di peta": move the map to the typed point (if any) and hide the sheets.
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

    // Back button: close the topmost sheet layer first instead of leaving the screen.
    when {
        // Edit form sits above the donations sheet.
        editingListingId != null -> BackHandler { guardLeave { editingListingId = null } }

        // A listing detail is shown inside the sheet.
        selectedFoodItem != null -> BackHandler { viewModel.clearSelection() }

        // Any expanded bottom sheet collapses to its peek state.
        isSheetExpanded -> BackHandler {
            guardLeave {
                isSheetExpanded = false
                // The Contribute/Join forms only exist while expanded, so return to Explore.
                if (selectedTab == TAB_CONTRIBUTE || selectedTab == TAB_JOIN) {
                    selectedTab = TAB_EXPLORE
                }
            }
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

        // FLOATING CONTROLS: Top Search Bar (Stacked under the Bottom Sheet layer)
        TopSearchBar(
            searchQuery = searchQuery,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onProfileClick = onProfileClick,
            avatarUrl = uiState.userAvatarUrl,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        // LAYER 2: Freely Draggable Bottom Sheet Stacked Above Map & Search Bar
        val errorMessage = uiState.errorMessage

        // Ensure form sheets expand when switching to Donations, Contribute, Join or NGO.
        LaunchedEffect(selectedTab, isAdmin) {
            if (
                selectedTab == TAB_DONATIONS ||
                selectedTab == TAB_CONTRIBUTE ||
                selectedTab == TAB_JOIN ||
                selectedTab == ADMIN_NGO_TAB
            ) {
                isSheetExpanded = true
            }

            // Owner listings live behind an authenticated endpoint; refresh when opened.
            // Admins use the moderation queue instead of their own listings.
            if (selectedTab == TAB_DONATIONS) {
                if (isAdmin) {
                    viewModel.refreshPendingListings()
                } else {
                    viewModel.refreshMyListings()
                }
            }

            // NGO data is online-only: reload whenever its tab opens.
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
                // While a map point is being chosen the sheet is moved off screen (not removed),
                // so everything typed into the form is still there afterwards.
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
                                    // Stay on the tab: it now shows "Menunggu verifikasi".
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
                        // The header (and so the button) is hidden while a detail is open.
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
                            // Resolve the row from the cache so a detail refresh (contact,
                            // verification) updates the open sheet in place.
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

        // EDIT SHEET: reuses the Contribute form, pre-filled, photos preserved.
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

        // Admin: ID card of the applicant being reviewed (private, needs the Bearer token).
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

        // Welcome banner after signing in / signing up (once per sign-in).
        WelcomeGreeting(
            userKey = greetingKey,
            name = greetingName,
            isAdmin = isAdmin,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 84.dp),
        )

        helpTopic?.let { topic ->
            HelpDialog(topic = topic, onDismiss = { helpTopic = null })
        }

        // FLOATING CONTROLS: Bottom-Right Action Buttons (filter + compass)
        HomeFloatingActions(
            sheetOffsetFraction = sheetOffsetFraction,
            bottomInset = bottomBarHeight,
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
            isAdmin = isAdmin,
            onTabSelected = { tab ->
                // Tapping the tab you are already on never asks; leaving a half-filled form does.
                val navigate: () -> Unit = {
                when (tab) {
                    // Explore: expand the sheet to display the list of food listings.
                    TAB_EXPLORE -> {
                        selectedTab = TAB_EXPLORE
                        viewModel.clearSelection()
                        isSheetExpanded = true
                    }

                    // Donations: show active listing (contributor) or pending queue (admin).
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

                    // Admin-only NGO tab: empty bottom sheet.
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

        // "Pilih di peta": fixed pin + confirm bar above everything, including the bottom bar.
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
            )

            // Back leaves the picker (the sheets come back with the form intact).
            BackHandler { pickingLocation = false }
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

/** Rough ground distance in metres between two coordinates (fine for a few km). */
private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dy = (lat2 - lat1) * 110_540.0
    val dx = (lon2 - lon1) * 111_320.0 * cos(Math.toRadians((lat1 + lat2) / 2.0))
    return sqrt(dx * dx + dy * dy)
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