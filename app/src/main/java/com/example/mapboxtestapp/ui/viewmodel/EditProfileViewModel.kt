package com.example.mapboxtestapp.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.local.AvatarStore
import com.example.mapboxtestapp.data.session.SessionRepository
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.di.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Editable profile fields for the "Ubah profil" screen.
 *
 * @property saved Set once the edit has been applied, so the screen can navigate back.
 */
data class EditProfileUiState(
    val displayName: String = "",
    val bio: String = "",
    val phone: String = "",
    val avatarUrl: String = "",
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * Backs the edit-profile screen with the cached session profile.
 *
 * The backend does not expose a profile update endpoint yet, so saving writes the new
 * values to the local session cache; the Profile screen picks them up immediately.
 */
class EditProfileViewModel(
    private val sessionRepository: SessionRepository = AppContainer.sessionRepository,
    private val avatarStore: AvatarStore = AppContainer.avatarStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed the form once; later session updates (e.g. a profile refresh) must not
            // overwrite what the user is editing.
            val user = sessionRepository.state
                .mapNotNull { (it as? SessionState.LoggedIn)?.user }
                .first()

            _uiState.update {
                it.copy(
                    displayName = user.displayName.ifBlank { user.name },
                    bio = user.bio,
                    phone = user.phone,
                    avatarUrl = user.avatarUrl,
                    errorMessage = null,
                )
            }
        }
    }

    fun onDisplayNameChange(value: String) {
        _uiState.update { it.copy(displayName = value, errorMessage = null) }
    }

    fun onBioChange(value: String) {
        _uiState.update { it.copy(bio = value, errorMessage = null) }
    }

    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phone = value, errorMessage = null) }
    }

    fun onAvatarPicked(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { avatarStore.save(uri) }
            }.onSuccess { url ->
                _uiState.update { it.copy(avatarUrl = url, errorMessage = null) }
            }.onFailure {
                _uiState.update {
                    it.copy(errorMessage = "Foto tidak dapat dibaca. Coba pilih foto lain.")
                }
            }
        }
    }

    fun onRemoveAvatar() {
        _uiState.update { it.copy(avatarUrl = "", errorMessage = null) }
    }

    /** Validates the form and stores the changes in the local session cache. */
    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.saved) return

        if (state.displayName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama tampilan wajib diisi") }
            return
        }

        val phone = state.phone.trim()
        if (phone.isNotEmpty() && phone.none { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Nomor telepon tidak valid") }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            val avatarUrl = state.avatarUrl.trim()

            sessionRepository.updateLocalProfile(
                displayName = state.displayName.trim(),
                bio = state.bio.trim(),
                phone = phone,
                avatarUrl = avatarUrl,
            )

            withContext(Dispatchers.IO) { avatarStore.cleanup(avatarUrl) }

            _uiState.update { it.copy(isSaving = false, saved = true) }
        }
    }
}
