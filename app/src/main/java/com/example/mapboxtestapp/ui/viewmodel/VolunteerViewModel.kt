package com.example.mapboxtestapp.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapboxtestapp.data.local.PhotoStore
import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.repository.VolunteerRepository
import com.example.mapboxtestapp.data.repository.VolunteerResult
import com.example.mapboxtestapp.data.session.SessionRepository
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.di.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class VolunteerViewModel(
    private val repository: VolunteerRepository = AppContainer.volunteerRepository,
    private val sessionRepository: SessionRepository = AppContainer.sessionRepository,
    private val photoStore: PhotoStore = AppContainer.photoStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(VolunteerUiState())
    val uiState: StateFlow<VolunteerUiState> = _uiState.asStateFlow()

    private var lastUserId: String? = null

    init {
        viewModelScope.launch {
            sessionRepository.state.collect { session ->
                val userId = (session as? SessionState.LoggedIn)?.user?.userId
                if (shouldResetFor(lastUserId, userId)) {
                    _uiState.value = VolunteerUiState()
                }
                lastUserId = userId
            }
        }
    }

    fun refreshMine() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, mineError = null) }

            when (val result = repository.getMine()) {
                is VolunteerResult.Success -> _uiState.update {
                    it.copy(isLoading = false, mine = result.value, mineLoaded = true)
                }

                is VolunteerResult.Error -> _uiState.update {
                    it.copy(isLoading = false, mineError = result.message)
                }
            }
        }
    }

    fun submit(
        fullName: String,
        whatsapp: String,
        email: String,
        ktpUri: Uri?,
        onDone: (Boolean) -> Unit = {},
    ) {
        if (_uiState.value.isSubmitting) return

        val problem = validateVolunteerForm(fullName, whatsapp, email, hasKtp = ktpUri != null)
        if (problem != null || ktpUri == null) {
            _uiState.update { it.copy(formError = problem ?: "Foto KTP wajib dipilih") }
            onDone(false)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, formError = null) }

            var savedPaths: List<String> = emptyList()
            val outcome: VolunteerResult<Volunteer> = try {
                savedPaths = withContext(Dispatchers.IO) {
                    photoStore.importPhotos(listOf(ktpUri), KTP_PHOTO_ID)
                }
                repository.apply(fullName, whatsapp, email, File(savedPaths.first()))
            } catch (e: IllegalArgumentException) {
                VolunteerResult.Error(e.message ?: "Foto KTP tidak dapat dibaca. Coba pilih foto lain.")
            } finally {
                photoStore.delete(savedPaths)
            }

            when (outcome) {
                is VolunteerResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            mine = outcome.value,
                            mineLoaded = true,
                            mineError = null,
                            formError = null,
                        )
                    }
                    onDone(true)
                }

                is VolunteerResult.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, formError = outcome.message) }
                    if (outcome.code == 409) refreshMine()
                    onDone(false)
                }
            }
        }
    }

    fun clearFormError() {
        _uiState.update { it.copy(formError = null) }
    }

    fun refreshQueue() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, queueError = null) }

            when (val result = repository.list(status = Volunteer.STATUS_PENDING)) {
                is VolunteerResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        queue = result.value.items,
                        summary = result.value.summary,
                    )
                }

                is VolunteerResult.Error -> _uiState.update {
                    it.copy(isLoading = false, queueError = result.message)
                }
            }
        }
    }

    fun review(
        id: String,
        approved: Boolean,
        reason: String? = null,
        onResult: (String?) -> Unit = {},
    ) {
        if (!approved && reason.isNullOrBlank()) {
            onResult("Alasan penolakan wajib diisi")
            return
        }

        viewModelScope.launch {
            when (val result = repository.review(id, approved, reason)) {
                is VolunteerResult.Success -> {
                    _uiState.update { state ->
                        val wasPending = state.queue.any { it.id == id }
                        state.copy(
                            queue = state.queue.filterNot { it.id == id },
                            summary = if (wasPending) state.summary.afterReview(approved) else state.summary,
                        )
                    }
                    onResult(null)
                }

                is VolunteerResult.Error -> {
                    if (result.code == 409 || result.code == 404) refreshQueue()
                    onResult(result.message)
                }
            }
        }
    }

    private companion object {
        const val KTP_PHOTO_ID = "ktp_upload"
    }
}
