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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    val isSubmitting: Boolean = false,
    /** Pesan error dari server (mis. "Email atau password salah."). */
    val submitError: String? = null,
)

sealed interface LoginEvent {
    data object Success : LoginEvent
}

class LoginViewModel : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, submitError = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, submitError = null)
    }

    fun onLoginClicked() {
        if (uiState.isSubmitting) return

        val emailError = AuthValidator.emailError(uiState.email)
        val passwordError = AuthValidator.passwordError(uiState.password)
        if (emailError != null || passwordError != null) {
            uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
            return
        }

        uiState = uiState.copy(isSubmitting = true, submitError = null)
        viewModelScope.launch {
            try {
                AuthRepository.login(uiState.email, uiState.password)
                _events.send(LoginEvent.Success)
            } catch (e: ApiException) {
                uiState = uiState.copy(isSubmitting = false, submitError = e.message)
            }
        }
    }
}
