package com.bruce.alp.ui.profile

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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

@Composable
fun OtherUserProfileRoute(
    username: String,
    onBack: () -> Unit,
    viewModel: OtherUserProfileViewModel = viewModel(
        factory = OtherUserProfileViewModel.factory(username),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    OtherUserProfileScreen(
        state = state,
        onBack = onBack,
        onToggleFollow = viewModel::onToggleFollow,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherUserProfileScreen(
    state: OtherUserProfileUiState,
    onBack: () -> Unit,
    onToggleFollow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.other_profile_title),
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
        val user = state.user
        if (user == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.profile_not_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
                    ProfileHeader(user = user) {
                        if (user.isFollowing) {
                            SecondaryButton(
                                text = stringResource(R.string.action_unfollow),
                                onClick = onToggleFollow,
                                leadingIcon = Icons.Filled.PersonRemove,
                            )
                        } else {
                            PrimaryButton(
                                text = stringResource(R.string.action_follow),
                                onClick = onToggleFollow,
                                leadingIcon = Icons.Filled.PersonAdd,
                            )
                        }
                    }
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
private fun OtherUserProfileScreenPreview() {
    ALPTheme(darkTheme = true) {
        OtherUserProfileScreen(
            state = OtherUserProfileUiState(
                user = DummyUserRepository.findUser("rizky_pratama"),
            ),
            onBack = {},
            onToggleFollow = {},
        )
    }
}
