package com.bruce.alp.ui.auth

import androidx.annotation.StringRes
import com.bruce.alp.R

/**
 * Validasi form sisi UI. Mengembalikan resource id pesan error, atau null
 * kalau valid. Dipakai oleh ViewModel supaya layar tetap bebas logika.
 */
object AuthValidator {

    private val emailPattern = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    @StringRes
    fun emailError(value: String): Int? = when {
        value.isBlank() -> R.string.error_email_required
        !emailPattern.matches(value.trim()) -> R.string.error_email_invalid
        else -> null
    }

    @StringRes
    fun passwordError(value: String): Int? = when {
        value.isEmpty() -> R.string.error_password_required
        value.length < 6 -> R.string.error_password_short
        else -> null
    }

    @StringRes
    fun usernameError(value: String): Int? =
        if (value.isBlank()) R.string.error_username_required else null

    @StringRes
    fun confirmPasswordError(password: String, confirmPassword: String): Int? = when {
        confirmPassword.isEmpty() -> R.string.error_confirm_required
        confirmPassword != password -> R.string.error_confirm_mismatch
        else -> null
    }
}
