package com.bruce.alp.ui.auth

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.remote.ApiException
import com.bruce.alp.data.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    @param:StringRes val usernameError: Int? = null,
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val confirmPasswordError: Int? = null,
    val isSubmitting: Boolean = false,
    /** Pesan error dari server (mis. "Email sudah terdaftar."). */
    val submitError: String? = null,
)

sealed interface RegisterEvent {
    data object Success : RegisterEvent
}

class RegisterViewModel : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onUsernameChange(value: String) {
        uiState = uiState.copy(username = value, usernameError = null)
    }

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(
            password = value,
            passwordError = null,
            confirmPasswordError = null,
        )
    }

    fun onConfirmPasswordChange(value: String) {
        uiState = uiState.copy(confirmPassword = value, confirmPasswordError = null)
    }

    fun onRegisterClicked() {
        if (uiState.isSubmitting) return

        val usernameError = AuthValidator.usernameError(uiState.username)
        val emailError = AuthValidator.emailError(uiState.email)
        val passwordError = AuthValidator.passwordError(uiState.password)
        val confirmPasswordError =
            AuthValidator.confirmPasswordError(uiState.password, uiState.confirmPassword)

        if (usernameError != null || emailError != null || passwordError != null || confirmPasswordError != null) {
            uiState = uiState.copy(
                usernameError = usernameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError,
            )
            return
        }

        uiState = uiState.copy(isSubmitting = true, submitError = null)
        viewModelScope.launch {
            try {
                AuthRepository.register(
                    email = uiState.email,
                    username = uiState.username,
                    password = uiState.password,
                )
                _events.send(RegisterEvent.Success)
            } catch (e: ApiException) {
                uiState = uiState.copy(isSubmitting = false, submitError = e.message)
            }
        }
    }
}
