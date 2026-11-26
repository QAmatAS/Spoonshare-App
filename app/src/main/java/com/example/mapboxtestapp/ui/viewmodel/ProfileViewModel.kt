package com.example.mapboxtestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.local.NotificationSettingsStore
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.data.repository.FoodRepository
import com.example.mapboxtestapp.data.session.SessionRepository
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.data.sync.NotificationScheduler
import com.example.mapboxtestapp.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state for the Profile screen.
 *
 * @property user Cached/latest `/api/me` profile (null until the first read).
 * @property activeListings Own listings whose status is `available` or `reserved`.
 */
data class ProfileUiState(
    val user: User? = null,
    val activeListings: List<FoodItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    /** Persisted Account → Notification switch state. */
    val notificationsEnabled: Boolean = false,
)

/**
 * Feeds the Profile screen from the session cache and Room.
 *
 * Opening the screen refreshes `/api/me` (stats, role, personal info) and the owner
 * listing count, so the numbers are never hardcoded.
 */
class ProfileViewModel(
    private val sessionRepository: SessionRepository = AppContainer.sessionRepository,
    private val foodRepository: FoodRepository = AppContainer.foodRepository,
    private val notificationSettingsStore: NotificationSettingsStore =
        AppContainer.notificationSettingsStore,
    private val notificationScheduler: NotificationScheduler = AppContainer.notificationScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            notificationsEnabled = notificationSettingsStore.settings().enabled,
        )
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionRepository.state
                .mapNotNull { (it as? SessionState.LoggedIn)?.user }
                .distinctUntilChanged()
                .collectLatest { user ->
                    _uiState.update { it.copy(user = user, isLoading = false) }

                    foodRepository.observeOwnedListings(user.userId).collect { owned ->
                        _uiState.update {
                            it.copy(
                                activeListings = owned.filter { listing ->
                                    listing.status == "available" || listing.status == "reserved"
                                },
                            )
                        }
                    }
                }
        }

        refresh()
    }

    /** Persists the Account → Notification switch and starts/stops the poll worker. */
    fun setNotificationsEnabled(enabled: Boolean) {
        notificationSettingsStore.setEnabled(enabled)
        if (enabled) {
            notificationScheduler.schedule()
            notificationScheduler.runNow()
        } else {
            notificationScheduler.cancel()
        }
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    /** Re-reads `/api/me` and the owner listings; failures keep the cache visible. */
    fun refresh() {
        viewModelScope.launch {
            sessionRepository.refreshProfile()

            // Resolve the id after the refresh: on the first open the session may still
            // have been loading when this method started.
            val user = (sessionRepository.state.value as? SessionState.LoggedIn)?.user
            if (user == null) {
                _uiState.update { it.copy(errorMessage = "Sesi berakhir. Silakan login ulang.") }
                return@launch
            }

            if (user.userId.isNotBlank()) {
                foodRepository.syncMyListings(user.userId)
            }
        }
    }
}
