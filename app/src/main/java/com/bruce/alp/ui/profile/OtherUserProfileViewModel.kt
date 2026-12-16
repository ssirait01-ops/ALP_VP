package com.bruce.alp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bruce.alp.data.model.UserProfile
import com.bruce.alp.data.remote.ApiClient
import com.bruce.alp.data.remote.TokenStore
import com.bruce.alp.data.repository.AuthRepository
import com.bruce.alp.data.repository.FriendsRepository
import com.bruce.alp.data.repository.DummyUserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    init {
        refresh()
    }

    /** Ambil profil terbaru (jumlah pengikut, streak, status follow) dari server. */
    private fun refresh() {
        if (TokenStore.get() == null) return
        viewModelScope.launch {
            runCatching {
                ApiClient.request("GET", "users/${java.net.URLEncoder.encode(username, "UTF-8")}")
                    ?.optJSONObject("user")
                    ?.let { DummyUserRepository.upsertUser(AuthRepository.parseUser(it)) }
            }
        }
    }

    fun onToggleFollow() {
        if (TokenStore.get() == null) {
            DummyUserRepository.toggleFollow(username)
            return
        }
        val follow = DummyUserRepository.findUser(username)?.isFollowing != true
        viewModelScope.launch {
            runCatching { FriendsRepository.setFollowing(username, follow) }
        }
    }

    companion object {
        fun factory(username: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { OtherUserProfileViewModel(username) }
        }
    }
}
