package com.bruce.alp.ui.friends

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.remote.ApiException
import com.bruce.alp.data.repository.FriendsDashboard
import com.bruce.alp.data.repository.FriendsRepository
import com.bruce.alp.data.repository.SearchUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class FriendsUiState(
    val isLoading: Boolean = false,
    /** Pesan error dari server / jaringan; null kalau tidak ada. */
    val error: String? = null,
    val dashboard: FriendsDashboard = FriendsDashboard(),
    val hasLoaded: Boolean = false,
    val query: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<SearchUser> = emptyList(),
    val searchError: String? = null,
    /** Username yang sedang diproses follow/unfollow-nya (tombol dinonaktifkan). */
    val busyUsernames: Set<String> = emptySet(),
)

class FriendsViewModel : ViewModel() {

    var uiState by mutableStateOf(FriendsUiState())
        private set

    private var searchJob: Job? = null

    /** Dipanggil setiap layar tampil (termasuk kembali dari profil teman). */
    fun refresh() {
        if (uiState.isLoading) return
        uiState = uiState.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val dashboard = FriendsRepository.dashboard()
                uiState = uiState.copy(isLoading = false, dashboard = dashboard, hasLoaded = true)
            } catch (e: ApiException) {
                uiState = uiState.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun onQueryChange(value: String) {
        uiState = uiState.copy(query = value, searchError = null)
        searchJob?.cancel()
        if (value.isBlank()) {
            uiState = uiState.copy(searchResults = emptyList(), isSearching = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(350) // tunggu user selesai mengetik
            uiState = uiState.copy(isSearching = true)
            try {
                val results = FriendsRepository.search(value)
                uiState = uiState.copy(isSearching = false, searchResults = results)
            } catch (e: ApiException) {
                uiState = uiState.copy(isSearching = false, searchError = e.message)
            }
        }
    }

    fun onToggleFollow(username: String, follow: Boolean) {
        if (username in uiState.busyUsernames) return
        uiState = uiState.copy(busyUsernames = uiState.busyUsernames + username, error = null)
        viewModelScope.launch {
            try {
                FriendsRepository.setFollowing(username, follow)
                uiState = uiState.copy(
                    searchResults = uiState.searchResults.map {
                        if (it.username == username) it.copy(isFollowing = follow) else it
                    },
                )
                val dashboard = FriendsRepository.dashboard()
                uiState = uiState.copy(dashboard = dashboard, hasLoaded = true)
            } catch (e: ApiException) {
                uiState = uiState.copy(error = e.message)
            } finally {
                uiState = uiState.copy(busyUsernames = uiState.busyUsernames - username)
            }
        }
    }
}
