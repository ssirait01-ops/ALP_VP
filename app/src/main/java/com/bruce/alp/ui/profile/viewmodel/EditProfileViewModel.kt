package com.bruce.alp.ui.profile

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.FitnessLevel
import com.bruce.alp.data.model.GymGoal
import com.bruce.alp.data.remote.ApiClient
import com.bruce.alp.data.remote.ApiException
import com.bruce.alp.data.remote.TokenStore
import com.bruce.alp.data.repository.AuthRepository
import com.bruce.alp.data.repository.DummyUserRepository
import com.bruce.alp.ui.auth.AuthValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

data class EditProfileUiState(
    val photoUrl: String? = null,
    val username: String = "",
    val bio: String = "",
    val goal: GymGoal = GymGoal.MAINTAIN,
    val level: FitnessLevel = FitnessLevel.BEGINNER,
    val favoriteGym: String = "",
    @param:StringRes val usernameError: Int? = null,
    val isLoading: Boolean = true,
)

sealed interface EditProfileEvent {
    data object Saved : EditProfileEvent
    data object PhotoPickerUnavailable : EditProfileEvent
    /** Server menolak perubahan (mis. username sudah dipakai); [message] boleh langsung ditampilkan. */
    data class Error(val message: String) : EditProfileEvent
}

class EditProfileViewModel : ViewModel() {

    var uiState by mutableStateOf(EditProfileUiState())
        private set

    private val _events = Channel<EditProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        val user = DummyUserRepository.currentUser.value
        uiState = EditProfileUiState(
            photoUrl = user.photoUrl,
            username = user.username,
            bio = user.bio,
            goal = user.goal,
            level = user.level,
            favoriteGym = user.favoriteGym,
            isLoading = false,
        )
    }

    fun onUsernameChange(value: String) {
        uiState = uiState.copy(username = value, usernameError = null)
    }

    fun onBioChange(value: String) {
        uiState = uiState.copy(bio = value.take(BIO_MAX_LENGTH))
    }

    fun onGoalSelected(value: GymGoal) {
        uiState = uiState.copy(goal = value)
    }

    fun onLevelSelected(value: FitnessLevel) {
        uiState = uiState.copy(level = value)
    }

    fun onFavoriteGymChange(value: String) {
        uiState = uiState.copy(favoriteGym = value)
    }

    fun onChangePhotoClicked() {
        // Placeholder: nanti diganti dengan image picker.
        viewModelScope.launch {
            _events.send(EditProfileEvent.PhotoPickerUnavailable)
        }
    }

    fun onSaveClicked() {
        val usernameError = AuthValidator.usernameError(uiState.username)
        if (usernameError != null) {
            uiState = uiState.copy(usernameError = usernameError)
            return
        }

        val currentUser = DummyUserRepository.currentUser.value
        val edited = currentUser.copy(
            username = uiState.username.trim(),
            bio = uiState.bio.trim(),
            photoUrl = uiState.photoUrl,
            goal = uiState.goal,
            level = uiState.level,
            favoriteGym = uiState.favoriteGym.trim(),
        )

        viewModelScope.launch {
            // Tanpa token (belum login ke server) perubahan hanya disimpan di HP.
            if (TokenStore.get() == null) {
                DummyUserRepository.updateCurrentUser(edited)
                _events.send(EditProfileEvent.Saved)
                return@launch
            }
            try {
                val body = JSONObject()
                    .put("username", edited.username)
                    .put("bio", edited.bio)
                    .put("goal", edited.goal.name)
                    .put("level", edited.level.name)
                    .put("favoriteGym", edited.favoriteGym)
                val json = ApiClient.request("PATCH", "me", body)
                val saved = json?.optJSONObject("user")?.let(AuthRepository::parseUser) ?: edited
                // Foto belum disimpan ke server (belum ada upload), jadi foto lokal dipertahankan.
                DummyUserRepository.updateCurrentUser(saved.copy(photoUrl = edited.photoUrl ?: saved.photoUrl))
                _events.send(EditProfileEvent.Saved)
            } catch (e: ApiException) {
                _events.send(EditProfileEvent.Error(e.message ?: "Gagal menyimpan profil."))
            }
        }
    }

    companion object {
        const val BIO_MAX_LENGTH = 150
    }
}
