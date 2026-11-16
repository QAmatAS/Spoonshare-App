package com.example.mapboxtestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.repository.FoodListResult
import com.example.mapboxtestapp.data.repository.FoodRepository
import com.example.mapboxtestapp.data.repository.FoodRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State for the Home screen.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val listings: List<FoodItem> = emptyList(),
    val errorMessage: String? = null,
)

/**
 * ViewModel managing the food listings shown on the Home screen.
 *
 * Talks to the backend through [FoodRepository] (`GET /api/foods`).
 */
class HomeViewModel(
    private val foodRepository: FoodRepository = FoodRepositoryImpl(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    /** Reloads the listings; also used by the retry button on the error state. */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = foodRepository.getFoodListings()) {
                is FoodListResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            listings = result.listings,
                            errorMessage = null,
                        )
                    }
                }

                is FoodListResult.Error -> {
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

    companion object {
        fun provideFactory(
            repository: FoodRepository = FoodRepositoryImpl(),
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(repository) as T
            }
        }
    }
}
