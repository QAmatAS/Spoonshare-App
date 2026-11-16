package com.example.mapboxtestapp.ui.viewmodel

import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.data.repository.AuthRepository
import com.example.mapboxtestapp.data.repository.AuthRepositoryImpl
import com.example.mapboxtestapp.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State for the SignUp screen.
 */
data class SignUpUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registeredUser: User? = null,
    val isRegistered: Boolean = false,
)

/**
 * ViewModel managing UI state and registration flow for Sign Up.
 *
 * Talks to the backend through [AuthRepository] (`POST /api/users`).
 */
class SignUpViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }
    }

    fun signUp() {
        val state = _uiState.value
        val name = state.name.trim()
        val email = state.email.trim()

        val validationError = when {
            name.isEmpty() -> "Username tidak boleh kosong"
            email.isEmpty() -> "Email tidak boleh kosong"
            !EMAIL_REGEX.matches(email) -> "Format email tidak valid"
            state.password.isEmpty() -> "Password tidak boleh kosong"
            state.password.length < 6 -> "Password minimal 6 karakter"
            state.password != state.confirmPassword -> "Password dan konfirmasi tidak sama"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = authRepository.register(name, email, state.password)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRegistered = true,
                            registeredUser = result.user,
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

//    fun resetSignUpState() {
//        _uiState.update { SignUpUiState() }
//    }

    companion object {
        private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

//        fun provideFactory(
//            repository: AuthRepository = AuthRepositoryImpl(),
//        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
//            @Suppress("UNCHECKED_CAST")
//            override fun <T : ViewModel> create(modelClass: Class<T>): T {
//                return SignUpViewModel(repository) as T
//            }
//        }
    }
}
