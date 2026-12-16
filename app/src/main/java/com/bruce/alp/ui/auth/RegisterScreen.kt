package com.bruce.alp.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.ui.components.AppPasswordField
import com.bruce.alp.ui.components.AppTextField
import com.bruce.alp.ui.components.AuthCard
import com.bruce.alp.ui.components.AuthFooterPrompt
import com.bruce.alp.ui.components.AuthScaffold
import com.bruce.alp.ui.components.PrimaryButton
import com.bruce.alp.ui.theme.ALPTheme
import kotlinx.coroutines.flow.collect

@Composable
fun RegisterRoute(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: RegisterViewModel = viewModel(),
) {
    val state = viewModel.uiState

    LaunchedEffect(viewModel) {
        viewModel.events.collect { onRegisterSuccess() }
    }

    RegisterScreen(
        state = state,
        onUsernameChange = viewModel::onUsernameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onRegisterClick = viewModel::onRegisterClicked,
        onLoginClick = onNavigateToLogin,
    )
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthScaffold(
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        modifier = modifier,
    ) {
        AuthCard {
            AppTextField(
                value = state.username,
                onValueChange = onUsernameChange,
                label = stringResource(R.string.label_username),
                placeholder = stringResource(R.string.placeholder_username),
                leadingIcon = Icons.Filled.Person,
                errorMessage = state.usernameError?.let { stringResource(it) },
                imeAction = ImeAction.Next,
            )
            AppTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.label_email),
                placeholder = stringResource(R.string.placeholder_email),
                leadingIcon = Icons.Filled.Email,
                errorMessage = state.emailError?.let { stringResource(it) },
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            )
            AppPasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.label_password),
                placeholder = stringResource(R.string.placeholder_password),
                leadingIcon = Icons.Filled.Lock,
                errorMessage = state.passwordError?.let { stringResource(it) },
                imeAction = ImeAction.Next,
            )
            AppPasswordField(
                value = state.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = stringResource(R.string.label_confirm_password),
                placeholder = stringResource(R.string.placeholder_confirm_password),
                leadingIcon = Icons.Filled.Lock,
                errorMessage = state.confirmPasswordError?.let { stringResource(it) },
                imeAction = ImeAction.Done,
            )
            state.submitError?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            PrimaryButton(
                text = stringResource(R.string.action_register),
                onClick = onRegisterClick,
                enabled = !state.isSubmitting,
            )
        }

        AuthFooterPrompt(
            text = stringResource(R.string.register_have_account),
            actionText = stringResource(R.string.action_login_link),
            onClick = onLoginClick,
        )

        Text(
            text = stringResource(R.string.demo_note),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390, heightDp = 880)
@Composable
private fun RegisterScreenPreview() {
    ALPTheme(darkTheme = true) {
        RegisterScreen(
            state = RegisterUiState(
                username = "steven_lifts",
                email = "steven@gym.id",
                password = "gym12345",
                confirmPassword = "gym12345",
            ),
            onUsernameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onRegisterClick = {},
            onLoginClick = {},
        )
    }
}
