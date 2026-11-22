package com.example.mapboxtestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import com.example.mapboxtestapp.data.model.matchesQuery
import com.example.mapboxtestapp.data.repository.FoodRepository
import com.example.mapboxtestapp.data.repository.FoodSyncResult
import com.example.mapboxtestapp.data.repository.MyListingsResult
import com.example.mapboxtestapp.data.repository.NewListingDraft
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

/**
 * UI State for the Home screen.
 *
 * [listings] is the whole cached feed (Room); [filteredListings] is what the map and the
 * sheet render after the search text is applied locally.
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
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()

    /**
     * Explore hides rejected/cancelled rows, matching the backend feed. They stay in Room
     * for the owner's Donations tab.
     */
    val exploreListings: List<FoodItem>
        get() = listings.filterNot {
            it.verificationStatus == "rejected" || it.status == "cancelled"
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
        get() = selectedFoodId?.let { id -> listings.firstOrNull { it.id == id } }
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
                .mapNotNull { (it as? SessionState.LoggedIn)?.user?.userId }
                .distinctUntilChanged()
                .collectLatest { userId ->
                    _uiState.update { it.copy(contributorId = userId) }

                    foodRepository.observeOwnedListings(userId).collect { owned ->
                        _uiState.update { it.copy(ownedListings = owned) }
                    }
                }
        }

        refresh()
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

    /**
     * Saves the Contribute draft locally (photo copy + outbox row) and starts the upload.
     * Returns as soon as the local row exists, so this works with no connection.
     */
    fun createListing(draft: NewListingDraft, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch {
            val contributorId = (AppContainer.sessionRepository.state.value as? SessionState.LoggedIn)
                ?.user?.userId
                .orEmpty()

            onResult(foodRepository.createListing(draft, contributorId))
        }
    }

    /** Clears the failed marker on a listing's queued writes and retries them. */
    fun retrySync(foodId: String) {
        viewModelScope.launch { foodRepository.retryListing(foodId) }
    }

    /** Pulls `/api/me/listings`; the cache and badges update through Room. */
    fun refreshMyListings() {
        val contributorId = _uiState.value.contributorId
        if (contributorId.isBlank()) return

        viewModelScope.launch {
            when (val result = foodRepository.syncMyListings(contributorId)) {
                is MyListingsResult.Success -> _uiState.update { it.copy(myListingsError = null) }
                is MyListingsResult.Error -> _uiState.update { it.copy(myListingsError = result.message) }
            }
        }
    }

    /** Owner action: `available → reserved/picked_up/cancelled`, queued when offline. */
    fun setListingStatus(foodId: String, status: String, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch { onResult(foodRepository.updateStatus(foodId, status)) }
    }

    /** Owner action: delete (queued as a tombstone until the server confirms). */
    fun removeListing(foodId: String, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch { onResult(foodRepository.deleteListing(foodId)) }
    }

    /** Owner action: edit content; queued as `PATCH /api/foods/:id`. */
    fun editListing(
        foodId: String,
        draft: NewListingDraft,
        onResult: (FoodSyncResult) -> Unit,
    ) {
        viewModelScope.launch { onResult(foodRepository.updateListing(foodId, draft)) }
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
