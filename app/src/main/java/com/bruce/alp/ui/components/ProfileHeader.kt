package com.bruce.alp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bruce.alp.R
import com.bruce.alp.data.model.UserProfile

/**
 * Header profil yang dipakai bersama oleh ProfileScreen dan
 * OtherUserProfileScreen. Tombol aksi diisi lewat slot [actions].
 */
@Composable
fun ProfileHeader(
    user: UserProfile,
    modifier: Modifier = Modifier,
    onFollowersClick: (() -> Unit)? = null,
    onFollowingClick: (() -> Unit)? = null,
    onStreakClick: (() -> Unit)? = null,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.surface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(colorScheme.primary, colorScheme.secondary),
                        ),
                    ),
            ) {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                        .size(136.dp)
                        .rotate(-14f),
                    tint = colorScheme.background.copy(alpha = 0.22f),
                )
            }

            UserAvatar(
                photoUrl = user.photoUrl,
                username = user.username,
                size = 96.dp,
                borderColor = colorScheme.surface,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp),
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.profile_username_format, user.username),
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = user.bio.ifBlank { stringResource(R.string.profile_bio_empty) },
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(
                    text = stringResource(user.goal.labelRes()),
                    icon = Icons.Filled.FitnessCenter,
                )
                InfoChip(
                    text = stringResource(user.level.labelRes()),
                    icon = Icons.Filled.Bolt,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = user.favoriteGym.ifBlank {
                        stringResource(R.string.profile_gym_not_set)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileStatItem(
                        value = formatCount(user.postsCount),
                        label = stringResource(R.string.stat_posts),
                        modifier = Modifier.weight(1f),
                    )
                    StatDivider()
                    ProfileStatItem(
                        value = formatCount(user.followersCount),
                        label = stringResource(R.string.stat_followers),
                        modifier = Modifier.weight(1f),
                        onClick = onFollowersClick,
                    )
                    StatDivider()
                    ProfileStatItem(
                        value = formatCount(user.followingCount),
                        label = stringResource(R.string.stat_following),
                        modifier = Modifier.weight(1f),
                        onClick = onFollowingClick,
                    )
                    StatDivider()
                    ProfileStatItem(
                        value = formatCount(user.currentStreak),
                        label = stringResource(R.string.stat_streak),
                        modifier = Modifier.weight(1f),
                        onClick = onStreakClick,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            actions()

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}
