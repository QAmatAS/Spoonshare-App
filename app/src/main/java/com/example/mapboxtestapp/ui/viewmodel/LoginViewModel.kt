package com.example.mapboxtestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.data.repository.AuthResult
import com.example.mapboxtestapp.data.session.SessionRepository
import com.example.mapboxtestapp.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State for the Login screen.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedInUser: User? = null,
    val isLoggedIn: Boolean = false,
)

/**
 * ViewModel managing UI state and authentication flow for Login.
 *
 * Talks to the backend through [AuthRepository] (`POST /api/login`).
 */
class LoginViewModel(
    private val sessionRepository: SessionRepository = AppContainer.sessionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                errorMessage = null,
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                errorMessage = null,
            )
        }
    }

    fun login() {
        val currentEmail = _uiState.value.email.trim()
        val currentPassword = _uiState.value.password

        val validationError = when {
            currentEmail.isEmpty() -> "Email tidak boleh kosong"
            !EMAIL_REGEX.matches(currentEmail) -> "Format email tidak valid"
            currentPassword.isEmpty() -> "Password tidak boleh kosong"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = sessionRepository.login(currentEmail, currentPassword)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            loggedInUser = result.user,
                            errorMessage = null,
                        )
                    }
                }

                is AuthResult.Error -> {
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

    fun resetLoginState() {
        _uiState.update {
            LoginUiState()
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

        fun provideFactory(
            repository: SessionRepository = AppContainer.sessionRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LoginViewModel(repository) as T
            }
        }
    }
}
