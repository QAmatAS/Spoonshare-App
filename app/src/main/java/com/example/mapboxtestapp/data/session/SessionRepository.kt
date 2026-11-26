package com.example.mapboxtestapp.data.session

import com.example.mapboxtestapp.data.local.TokenStore
import com.example.mapboxtestapp.data.local.dao.UserDao
import com.example.mapboxtestapp.data.mapper.toEntity
import com.example.mapboxtestapp.data.mapper.toUser
import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.data.repository.AuthRepository
import com.example.mapboxtestapp.data.repository.AuthResult
import com.example.mapboxtestapp.data.sync.NotificationLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What the UI needs to know about the signed-in user. */
sealed interface SessionState {
    /** Stored token is being validated against `GET /api/me`. */
    data object Loading : SessionState

    data object LoggedOut : SessionState

    data class LoggedIn(val user: User) : SessionState
}

/**
 * Owns the authentication lifecycle: login, sign-up + automatic login, restoring the
 * stored token on start, `/api/me` bootstrap, and logout on an explicit request or a
 * `401` from the backend.
 *
 * The profile is cached in Room so an offline start keeps the user signed in with the
 * last known identity; only a real `401` invalidates the session.
 */
class SessionRepository(
    private val authRepository: AuthRepository,
    private val tokenStore: TokenStore,
    private val userDao: UserDao? = null,
    private val notificationLifecycle: NotificationLifecycle? = null,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    /** Called once on app start (see `AppContainer`). */
    suspend fun restore() {
        if (tokenStore.token().isNullOrBlank()) {
            _state.value = SessionState.LoggedOut
            return
        }

        _state.value = SessionState.Loading
        val cachedUser = userDao?.current()?.toUser()

        when (val result = authRepository.getCurrentUser()) {
            is AuthResult.Success -> {
                // Keep local profile edits until the backend has an update endpoint.
                val merged = mergeLocalProfile(result.user, cachedUser)
                userDao?.upsert(merged.toEntity())
                _state.value = SessionState.LoggedIn(merged)
                notificationLifecycle?.onLoggedIn()
            }

            is AuthResult.Error -> when {
                // The token is genuinely invalid: clear it and the cached profile.
                result.code == 401 -> {
                    tokenStore.clear()
                    userDao?.clear()
                    _state.value = SessionState.LoggedOut
                }

                // Network failure with a usable cache: stay signed in offline.
                cachedUser != null -> _state.value = SessionState.LoggedIn(cachedUser)

                else -> _state.value = SessionState.LoggedOut
            }
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val result = authRepository.login(email, password)

        if (result is AuthResult.Success) {
            val token = result.token
            if (token.isNullOrBlank()) {
                return AuthResult.Error("Respons server tidak berisi token login")
            }

            tokenStore.save(token)
            userDao?.upsert(result.user.toEntity())
            _state.value = SessionState.LoggedIn(result.user)
            notificationLifecycle?.onLoggedIn()
        }

        return result
    }

    /**
     * Registration returns no token, so it is followed by a login with the same
     * credentials. The caller only sees one result.
     */
    suspend fun register(name: String, email: String, password: String): AuthResult {
        when (val registered = authRepository.register(name, email, password)) {
            is AuthResult.Error -> return registered
            is AuthResult.Success -> Unit
        }

        return login(email, password)
    }

    fun logout() {
        tokenStore.clear()
        _state.value = SessionState.LoggedOut
        scope.launch {
            userDao?.clear()
            notificationLifecycle?.onLoggedOut()
        }
    }

    /**
     * Updates the profile fields cached on this device and publishes the new user to the
     * session. The backend has no profile update endpoint yet, so this keeps the edit
     * available offline and applies immediately across the UI.
     *
     * The name is kept when the caller sends a blank display name, matching the
     * `/api/login` fallback (`personal_info.display_name` -> `name`).
     */
    suspend fun updateLocalProfile(
        displayName: String,
        bio: String,
        phone: String,
        avatarUrl: String,
    ) {
        val current = (_state.value as? SessionState.LoggedIn)?.user ?: return

        val updated = current.copy(
            displayName = displayName.takeIf { it.isNotBlank() } ?: current.name,
            bio = bio,
            phone = phone,
            avatarUrl = avatarUrl,
        )

        userDao?.upsert(updated.toEntity())
        tokenStore.markProfileEdited()
        _state.value = SessionState.LoggedIn(updated)
    }

    /**
     * Overlays locally edited personal info onto a server profile while the backend has no
     * profile update endpoint. Applies only to the same user and only after a local edit.
     */
    private fun mergeLocalProfile(server: User, cached: User?): User {
        if (cached == null || !tokenStore.hasProfileEdits() || cached.userId != server.userId) {
            return server
        }

        return server.copy(
            displayName = cached.displayName,
            avatarUrl = cached.avatarUrl,
            bio = cached.bio,
            phone = cached.phone,
        )
    }

    /**
     * Re-reads `GET /api/me` (e.g. when the Profile screen opens), refreshing the cached
     * profile and stats. A `401` signs the user out; network failures keep the cache.
     */
    suspend fun refreshProfile() {
        if (_state.value !is SessionState.LoggedIn) return

        when (val result = authRepository.getCurrentUser()) {
            is AuthResult.Success -> {
                // A refresh must not undo edits the server cannot accept yet.
                val merged = mergeLocalProfile(result.user, userDao?.current()?.toUser())
                userDao?.upsert(merged.toEntity())
                _state.value = SessionState.LoggedIn(merged)
            }

            is AuthResult.Error -> if (result.code == 401) logout()
        }
    }

    /** Invoked by [com.example.mapboxtestapp.data.remote.AuthInterceptor] on a 401. */
    fun onUnauthorized() {
        if (_state.value is SessionState.LoggedIn) {
            logout()
        }
    }
}
