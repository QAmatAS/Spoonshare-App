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

private fun FoodItem.isExpiredAt(nowMillis: Long): Boolean {
    val expiryMillis = expiryTimestamp?.let(::parseIsoUtc)?.time ?: return false
    return expiryMillis <= nowMillis
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val listings: List<FoodItem> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val lastSyncedAt: Long? = null,
    val selectedFoodId: String? = null,
    val contributorId: String = "",
    val ownedListings: List<FoodItem> = emptyList(),
    val myListingsError: String? = null,
    val isAdmin: Boolean = false,
    val userAvatarUrl: String = "",
    val pendingListings: List<FoodItem> = emptyList(),
    val pendingListingsError: String? = null,
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()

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

    val selectedFoodItem: FoodItem?
        get() = selectedFoodId?.let { id ->
            listings.firstOrNull { it.id == id }
                ?: pendingListings.firstOrNull { it.id == id }
        }
}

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
                        isLoading = state.isLoading && listings.isEmpty(),
                    )
                }
            }
        }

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

        viewModelScope.launch { sessionRepository.refreshProfile() }
    }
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
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }

        searchSyncJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < MIN_SERVER_SEARCH_LENGTH) return

        searchSyncJob = viewModelScope.launch {
            delay(SEARCH_SYNC_DEBOUNCE_MS)
            if (foodRepository.syncFeed(query = trimmed) is FoodSyncResult.Success) {
                _uiState.update { it.copy(lastSyncedAt = foodRepository.lastSyncedAt()) }
            }
        }
    }

    fun selectFoodItem(food: FoodItem) {
        _uiState.update { it.copy(selectedFoodId = food.id) }

        viewModelScope.launch {
            foodRepository.refreshListing(food.id)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedFoodId = null) }
    }

    fun openFoodFromNotification(foodId: String) {
        _uiState.update { it.copy(selectedFoodId = foodId) }
        viewModelScope.launch { foodRepository.refreshListing(foodId) }
    }

    fun saveNotificationLocation(latitude: Double, longitude: Double) {
        notificationLocationStore.save(latitude, longitude)
    }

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

    fun retrySync(foodId: String) {
        viewModelScope.launch {
            val result = foodRepository.retryListing(foodId)
            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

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
                refresh()
            }
        }
    }

    fun setListingStatus(foodId: String, status: String, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch {
            val result = foodRepository.updateStatus(foodId, status)
            onResult(result)
            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

    fun removeListing(foodId: String, onResult: (FoodSyncResult) -> Unit) {
        viewModelScope.launch {
            val result = foodRepository.deleteListing(foodId)
            onResult(result)
            if (result is FoodSyncResult.Success) {
                refreshMyListings()
            }
        }
    }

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
