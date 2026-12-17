package com.bruce.alp.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
    onOpenStreak: () -> Unit,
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
        onOpenStreak = onOpenStreak,
        onFollowersClick = {
            state.previewUsername?.let(onOpenUser)
        },
        onFollowingClick = {
            state.previewUsername?.let(onOpenUser)
        },
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onFollowersClick: () -> Unit = {},
    onFollowingClick: () -> Unit = {},
    onOpenSchedule: () -> Unit = {},
    onOpenStreak: () -> Unit = {},
) {
    val user = state.user

    if (user == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.profile_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.profile_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = onLogout,
                    modifier = Modifier.padding(start = 8.dp),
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
            }
        }

        item {
            ProfileHeader(
                user = user,
                onFollowersClick = onFollowersClick,
                onFollowingClick = onFollowingClick,
                onStreakClick = onOpenStreak,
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
            SecondaryButton(
                text = stringResource(R.string.profile_open_streak),
                onClick = onOpenStreak,
                leadingIcon = Icons.Filled.LocalFireDepartment,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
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
