package com.bruce.alp.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.data.repository.DummyUserRepository
import com.bruce.alp.ui.components.PostGrid
import com.bruce.alp.ui.components.PrimaryButton
import com.bruce.alp.ui.components.ProfileHeader
import com.bruce.alp.ui.components.SecondaryButton
import com.bruce.alp.ui.theme.ALPTheme
import kotlinx.coroutines.flow.collect

@Composable
fun ProfileRoute(
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    onOpenUser: (String) -> Unit,
    onOpenSchedule: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { onLogout() }
    }

    ProfileScreen(
        state = state,
        onEditProfile = onEditProfile,
        onLogout = viewModel::onLogoutClicked,
        onOpenSchedule = onOpenSchedule,
        onFollowersClick = {
            state.previewUsername?.let(onOpenUser)
        },
        onFollowingClick = {
            state.previewUsername?.let(onOpenUser)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onFollowersClick: () -> Unit = {},
    onFollowingClick: () -> Unit = {},
    onOpenSchedule: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.profile_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                actions = {
                    FilledTonalButton(
                        onClick = onLogout,
                        modifier = Modifier.padding(end = 12.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.action_logout),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        val user = state.user
        if (user == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                item {
                    ProfileHeader(
                        user = user,
                        onFollowersClick = onFollowersClick,
                        onFollowingClick = onFollowingClick,
                    ) {
                        PrimaryButton(
                            text = stringResource(R.string.action_edit_profile),
                            onClick = onEditProfile,
                            leadingIcon = Icons.Filled.Edit,
                        )
                    }
                }

                item {
                    // Sementara, sampai ada bottom navigation.
                    SecondaryButton(
                        text = stringResource(R.string.schedule_title),
                        onClick = onOpenSchedule,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.profile_posts_section),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = pluralStringResource(
                                R.plurals.profile_posts_total,
                                user.postsCount,
                                user.postsCount,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item {
                    PostGrid(
                        postCount = user.postsCount,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390, heightDp = 900)
@Composable
private fun ProfileScreenPreview() {
    ALPTheme(darkTheme = true) {
        ProfileScreen(
            state = ProfileUiState(user = DummyUserRepository.findUser("steven_lifts")),
            onEditProfile = {},
            onLogout = {},
        )
    }
}
