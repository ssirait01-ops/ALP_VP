package com.bruce.alp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.UserProfile
import com.bruce.alp.data.repository.AuthRepository
import com.bruce.alp.data.repository.DummyUserRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile? = null,
    val previewUsername: String? = null,
)

sealed interface ProfileEvent {
    data object LoggedOut : ProfileEvent
}

class ProfileViewModel : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = DummyUserRepository.currentUser
        .map { user ->
            ProfileUiState(
                user = user,
                previewUsername = DummyUserRepository.previewUsernameFor(user.username),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState(user = DummyUserRepository.currentUser.value),
        )

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onLogoutClicked() {
        // Hapus token supaya sesi login berikutnya tidak memakai akun lama.
        AuthRepository.logout()
        viewModelScope.launch {
            _events.send(ProfileEvent.LoggedOut)
        }
    }
}
