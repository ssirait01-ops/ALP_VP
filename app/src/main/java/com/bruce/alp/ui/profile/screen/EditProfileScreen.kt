package com.bruce.alp.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.data.model.FitnessLevel
import com.bruce.alp.data.model.GymGoal
import com.bruce.alp.data.repository.DummyUserRepository
import com.bruce.alp.ui.components.AppDropdownField
import com.bruce.alp.ui.components.AppTextField
import com.bruce.alp.ui.components.PrimaryButton
import com.bruce.alp.ui.components.SecondaryButton
import com.bruce.alp.ui.components.UserAvatar
import com.bruce.alp.ui.components.labelRes
import com.bruce.alp.ui.theme.ALPTheme
import kotlinx.coroutines.flow.collect

@Composable
fun EditProfileRoute(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditProfileViewModel = viewModel(),
) {
    val state = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    val photoPickerMessage = stringResource(R.string.photo_picker_soon)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                EditProfileEvent.Saved -> onSaved()
                EditProfileEvent.PhotoPickerUnavailable -> {
                    snackbarHostState.showSnackbar(photoPickerMessage)
                }
                is EditProfileEvent.Error -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    EditProfileScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onUsernameChange = viewModel::onUsernameChange,
        onBioChange = viewModel::onBioChange,
        onGoalSelected = viewModel::onGoalSelected,
        onLevelSelected = viewModel::onLevelSelected,
        onFavoriteGymChange = viewModel::onFavoriteGymChange,
        onChangePhoto = viewModel::onChangePhotoClicked,
        onSaveClick = viewModel::onSaveClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    state: EditProfileUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onGoalSelected: (GymGoal) -> Unit,
    onLevelSelected: (FitnessLevel) -> Unit,
    onFavoriteGymChange: (String) -> Unit,
    onChangePhoto: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.edit_profile_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            UserAvatar(
                photoUrl = state.photoUrl,
                username = state.username,
                size = 108.dp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            SecondaryButton(
                text = stringResource(R.string.action_change_photo),
                onClick = onChangePhoto,
                leadingIcon = Icons.Filled.PhotoCamera,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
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
                        value = state.bio,
                        onValueChange = onBioChange,
                        label = stringResource(R.string.label_bio),
                        placeholder = stringResource(R.string.placeholder_bio),
                        singleLine = false,
                        minLines = 3,
                        imeAction = ImeAction.Default,
                    )

                    Text(
                        text = stringResource(
                            R.string.bio_counter_format,
                            state.bio.length,
                            EditProfileViewModel.BIO_MAX_LENGTH,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    AppDropdownField(
                        label = stringResource(R.string.label_goal),
                        selected = state.goal,
                        options = GymGoal.entries,
                        optionLabel = { stringResource(it.labelRes()) },
                        onOptionSelected = onGoalSelected,
                    )

                    AppDropdownField(
                        label = stringResource(R.string.label_level),
                        selected = state.level,
                        options = FitnessLevel.entries,
                        optionLabel = { stringResource(it.labelRes()) },
                        onOptionSelected = onLevelSelected,
                    )

                    AppTextField(
                        value = state.favoriteGym,
                        onValueChange = onFavoriteGymChange,
                        label = stringResource(R.string.label_favorite_gym),
                        placeholder = stringResource(R.string.placeholder_favorite_gym),
                        leadingIcon = Icons.Filled.Place,
                        imeAction = ImeAction.Done,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = onSaveClick,
                enabled = !state.isLoading,
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390, heightDp = 1000)
@Composable
private fun EditProfileScreenPreview() {
    val user = DummyUserRepository.findUser("steven_lifts")
    ALPTheme(darkTheme = true) {
        EditProfileScreen(
            state = EditProfileUiState(
                photoUrl = user?.photoUrl,
                username = user?.username.orEmpty(),
                bio = user?.bio.orEmpty(),
                goal = user?.goal ?: GymGoal.MAINTAIN,
                level = user?.level ?: FitnessLevel.BEGINNER,
                favoriteGym = user?.favoriteGym.orEmpty(),
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onUsernameChange = {},
            onBioChange = {},
            onGoalSelected = {},
            onLevelSelected = {},
            onFavoriteGymChange = {},
            onChangePhoto = {},
            onSaveClick = {},
        )
    }
}
