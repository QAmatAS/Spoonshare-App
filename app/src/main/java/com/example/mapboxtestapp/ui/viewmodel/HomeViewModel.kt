package com.example.mapboxtestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.mapper.parseIsoUtc
import com.example.mapboxtestapp.data.local.NotificationLocationStore
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import com.example.mapboxtestapp.data.model.matchesQuery
import com.example.mapboxtestapp.data.repository.FoodRepository
import com.example.mapboxtestapp.data.repository.FoodSyncResult
import com.example.mapboxtestapp.data.repository.MyListingsResult
import com.example.mapboxtestapp.data.repository.NewListingDraft
import com.example.mapboxtestapp.data.repository.PendingListingsResult
import com.example.mapboxtestapp.data.session.SessionRepository
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.di.AppContainer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val APPROVED_STATUS = "approved"
private const val CANCELLED_STATUS = "cancelled"
private const val EXPIRED_STATUS = "expired"

/** True when the listing carries an expiry timestamp that is already in the past. */
private fun FoodItem.isExpiredAt(nowMillis: Long): Boolean {
    val expiryMillis = expiryTimestamp?.let(::parseIsoUtc)?.time ?: return false
    return expiryMillis <= nowMillis
}

/**
 * UI State for the Home screen.
 *
 * [listings] is the whole cached feed (Room); [exploreListings] keeps only admin-approved
 * rows, and [filteredListings] then applies the local search. Both the map pins and the
 * Explore sheet render [filteredListings].
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val listings: List<FoodItem> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val lastSyncedAt: Long? = null,
    /** `food_id` of the listing shown in the detail sheet, or `null` for the list. */
    val selectedFoodId: String? = null,
    /** Signed-in `user_id`, used to scope the owner listing query. */
    val contributorId: String = "",
    /** The signed-in user's listings (Donations tab), including rejected ones. */
    val ownedListings: List<FoodItem> = emptyList(),
    val myListingsError: String? = null,
    /** True when the signed-in account has the `admin` role. */
    val isAdmin: Boolean = false,
    /** Avatar URL of the signed-in user, shown in the top search bar. */
    val userAvatarUrl: String = "",
    /** Admin moderation queue from `GET /api/foods?verification_status=pending`. */
    val pendingListings: List<FoodItem> = emptyList(),
    val pendingListingsError: String? = null,
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()

    /**
     * Explore only exposes admin-approved listings that are still usable, so both the
     * sheet cards ("chips") and the map pins stay clean. Rejected, pending, cancelled and
     * expired rows remain in Room for the owner's Donations tab.
     */
    val exploreListings: List<FoodItem>
        get() {
            val now = System.currentTimeMillis()
            return listings.filter { listing ->
                listing.verificationStatus.equals(APPROVED_STATUS, ignoreCase = true) &&
                    !listing.status.equals(CANCELLED_STATUS, ignoreCase = true) &&
                    !listing.status.equals(EXPIRED_STATUS, ignoreCase = true) &&
                    !listing.isExpiredAt(now)
            }
        }

    val filteredListings: List<FoodItem>
        get() = if (isSearching) exploreListings.filter { it.matchesQuery(searchQuery) } else exploreListings

    /**
     * Counts for the Donations header. Derived from the cached owner rows, which include
     * rejected listings, so they match the server `summary` after a sync.
     */
    val ownedCounts: OwnedListingsSummary
        get() = if (ownedListings.isEmpty()) {
            OwnedListingsSummary()
        } else {
            OwnedListingsSummary(
                total = ownedListings.size,
                pending = ownedListings.count { it.verificationStatus == "pending" },
                approved = ownedListings.count { it.verificationStatus == "approved" },
                rejected = ownedListings.count { it.verificationStatus == "rejected" },
            )
        }

    /**
     * The selected listing resolved from the cache, so a detail refresh (contact block,
     * verification, status) updates the open sheet without extra UI state.
     */
    val selectedFoodItem: FoodItem?
        get() = selectedFoodId?.let { id ->
            listings.firstOrNull { it.id == id }
                ?: pendingListings.firstOrNull { it.id == id }
        }
}

/**
 * ViewModel managing the food listings shown on the Home screen.
 *
 * Reads come from Room through [FoodRepository]; [refresh] pulls the API into the cache.
 * Typing filters the cached list instantly and, after a debounce, also asks the backend
 * for a text search so listings outside the cached pages can be discovered.
 */
class HomeViewModel(
    private val foodRepository: FoodRepository = AppContainer.foodRepository,
    private val sessionRepository: SessionRepository = AppContainer.sessionRepository,
    private val notificationLocationStore: NotificationLocationStore =
        AppContainer.notificationLocationStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var searchSyncJob: Job? = null

    init {
        viewModelScope.launch {
            foodRepository.observeListings().collect { listings ->
                _uiState.update { state ->
                    state.copy(
                        listings = listings,
                        // Keep the spinner only while there is nothing cached to show.
                        isLoading = state.isLoading && listings.isEmpty(),
                    )
                }
            }
        }

        // Own listings are scoped by `user_id` once the session has a user.
        viewModelScope.launch {
            sessionRepository.state
                .mapNotNull { it as? SessionState.LoggedIn }
                .distinctUntilChanged()
                .collectLatest { session ->
                    val user = session.user
                    _uiState.update {
                        it.copy(
                            contributorId = user.userId,
                            isAdmin = user.isAdmin,
                            userAvatarUrl = user.avatarUrl,
                            ownedListings = emptyList(),
                            myListingsError = null,
                            pendingListings = emptyList(),
                            pendingListingsError = null,
                        )
                    }

                    foodRepository.observeOwnedListings(user.userId).collect { owned ->
                        _uiState.update { it.copy(ownedListings = owned) }
                    }
                }
        }

        refresh()

        // Re-read `/api/me` so a role change (e.g. promoted to admin) is reflected in the
        // bottom navigation without requiring a re-login.
        viewModelScope.launch { sessionRepository.refreshProfile() }
    }
    /** Reloads the feed from the API; also used by the retry button on the error state. */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.listings.isEmpty(),
                    errorMessage = null,
                )
            }

            when (val result = foodRepository.syncFeed()) {
                is FoodSyncResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            lastSyncedAt = foodRepository.lastSyncedAt(),
                        )
                    }
                }

                is FoodSyncResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            // Cached listings stay visible; the message is only shown
                            // when the cache is empty (see HomeScreen).
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    /**
     * Updates the instant local filter and, for queries of at least two characters,
     * syncs the server-side search into the cache after a short debounce.
     */
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }

        searchSyncJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < MIN_SERVER_SEARCH_LENGTH) return

        searchSyncJob = viewModelScope.launch {
            delay(SEARCH_SYNC_DEBOUNCE_MS)
            // A failing search sync is silent: the local filter already shows results.
            if (foodRepository.syncFeed(query = trimmed) is FoodSyncResult.Success) {
                _uiState.update { it.copy(lastSyncedAt = foodRepository.lastSyncedAt()) }
            }
        }
    }

    /**
     * Opens a listing in the detail sheet and refreshes it from `GET /api/foods/:id`
     * so the WhatsApp button uses the contributor's real phone number.
     */
    fun selectFoodItem(food: FoodItem) {
        _uiState.update { it.copy(selectedFoodId = food.id) }

        viewModelScope.launch {
            // A failure keeps the cached row; the sheet simply shows what it already has.
            foodRepository.refreshListing(food.id)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedFoodId = null) }
    }

    /** Opens a listing from a notification, fetching it when it is not cached yet. */
    fun openFoodFromNotification(foodId: String) {
        _uiState.update { it.copy(selectedFoodId = foodId) }
        viewModelScope.launch { foodRepository.refreshListing(foodId) }
    }

    /** Caches the map center so the notification worker does not need background GPS. */
    fun saveNotificationLocation(latitude: Double, longitude: Double) {
        notificationLocationStore.save(latitude, longitude)
    }

    /**
     * Saves the Contribute draft locally (photo copy + outbox row) and starts the upload.
     * Returns as soon as the local row exists, so this works with no connection.
     */
    fun createListing(draft: NewListingDraft, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch {
            val contributorId = (AppContainer.sessionRepository.state.value as? SessionState.LoggedIn)
                ?.user?.userId
                .orEmpty()

            val result = foodRepository.createListing(draft, contributorId)
            onResult(result)

            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

    /** Clears the failed marker on a listing's queued writes and retries them. */
    fun retrySync(foodId: String) {
        viewModelScope.launch {
            val result = foodRepository.retryListing(foodId)
            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

    /**
     * Pulls `/api/me/listings` and makes that response the Donations list. The Room
     * observer still supplies the offline cache and optimistic rows, but once the request
     * succeeds the displayed rows are exactly what the API returned.
     */
    fun refreshMyListings() {
        val contributorId = _uiState.value.contributorId
        if (contributorId.isBlank()) return

        viewModelScope.launch {
            when (val result = foodRepository.syncMyListings(contributorId)) {
                is MyListingsResult.Success -> _uiState.update {
                    it.copy(
                        ownedListings = result.listings,
                        myListingsError = null,
                    )
                }

                is MyListingsResult.Error -> _uiState.update {
                    it.copy(myListingsError = result.message)
                }
            }
        }
    }

    /** Admin moderation list: `GET /api/foods?verification_status=pending`. */
    fun refreshPendingListings() {
        if (!_uiState.value.isAdmin) return

        viewModelScope.launch {
            when (val result = foodRepository.fetchPendingListings()) {
                is PendingListingsResult.Success -> _uiState.update {
                    it.copy(
                        pendingListings = result.listings,
                        pendingListingsError = null,
                    )
                }

                is PendingListingsResult.Error -> _uiState.update {
                    it.copy(pendingListingsError = result.message)
                }
            }
        }
    }

    /** Admin decision: approve or reject a pending listing, then refresh the queue. */
    fun verifyListing(
        foodId: String,
        approved: Boolean,
        rejectionReason: String? = null,
        onResult: (FoodSyncResult) -> Unit,
    ) {
        viewModelScope.launch {
            val result = foodRepository.verifyListing(foodId, approved, rejectionReason)
            onResult(result)

            if (result is FoodSyncResult.Success) {
                refreshPendingListings()
                // A newly approved listing should also become visible in Explore.
                refresh()
            }
        }
    }

    /** Owner action: `available → reserved/picked_up/cancelled`, queued when offline. */
    fun setListingStatus(foodId: String, status: String, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch {
            val result = foodRepository.updateStatus(foodId, status)
            onResult(result)
            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

    /** Owner action: delete (queued as a tombstone until the server confirms). */
    fun removeListing(foodId: String, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch {
            val result = foodRepository.deleteListing(foodId)
            onResult(result)
            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

    /** Owner action: edit content; queued as `PATCH /api/foods/:id`. */
    fun editListing(
        foodId: String,
        draft: NewListingDraft,
        onResult: (FoodSyncResult) -> Unit,
    ) {
        viewModelScope.launch {
            val result = foodRepository.updateListing(foodId, draft)
            onResult(result)
            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

    companion object {
        private const val MIN_SERVER_SEARCH_LENGTH = 2
        private const val SEARCH_SYNC_DEBOUNCE_MS = 400L

        fun provideFactory(
            repository: FoodRepository = AppContainer.foodRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(repository) as T
            }
        }
    }
}
