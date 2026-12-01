package com.bruce.alp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bruce.alp.data.model.UserProfile
import com.bruce.alp.data.repository.DummyUserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class OtherUserProfileUiState(
    val user: UserProfile? = null,
)

class OtherUserProfileViewModel(
    private val username: String,
) : ViewModel() {

    val uiState: StateFlow<OtherUserProfileUiState> = DummyUserRepository.users
        .map { users -> OtherUserProfileUiState(user = users[username]) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = OtherUserProfileUiState(
                user = DummyUserRepository.findUser(username),
            ),
        )

    fun onToggleFollow() {
        DummyUserRepository.toggleFollow(username)
    }

    companion object {
        fun factory(username: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { OtherUserProfileViewModel(username) }
        }
    }
}
