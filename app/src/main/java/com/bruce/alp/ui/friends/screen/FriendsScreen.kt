package com.bruce.alp.ui.friends

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.data.repository.FeedItem
import com.bruce.alp.data.repository.FriendStat
import com.bruce.alp.data.repository.LeaderboardRow
import com.bruce.alp.data.repository.SearchUser
import com.bruce.alp.ui.components.UserAvatar
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun FriendsRoute(
    onOpenUser: (String) -> Unit,
    viewModel: FriendsViewModel = viewModel(),
) {
    // Dijalankan setiap layar tampil lagi (mis. kembali dari profil teman setelah follow/unfollow).
    LaunchedEffect(Unit) { viewModel.refresh() }

    FriendsScreen(
        state = viewModel.uiState,
        onRefresh = viewModel::refresh,
        onQueryChange = viewModel::onQueryChange,
        onToggleFollow = viewModel::onToggleFollow,
        onOpenUser = onOpenUser,
    )
}

@Composable
fun FriendsScreen(
    state: FriendsUiState,
    onRefresh: () -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleFollow: (String, Boolean) -> Unit,
    onOpenUser: (String) -> Unit,
) {
    val dashboard = state.dashboard

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Teman", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${dashboard.followingCount} mengikuti · ${dashboard.followersCount} pengikut",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                }
            }
        }

        state.error?.let { message ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        message,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                label = { Text("Cari username teman") },
            )
        }

        if (state.query.isNotBlank()) {
            searchSection(state, onToggleFollow, onOpenUser)
        } else {
            dashboardSection(state, onOpenUser)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.searchSection(
    state: FriendsUiState,
    onToggleFollow: (String, Boolean) -> Unit,
    onOpenUser: (String) -> Unit,
) {
    item { SectionTitle("Hasil pencarian") }
    when {
        state.isSearching -> item { Text("Mencari…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        state.searchError != null -> item {
            Text(state.searchError, color = MaterialTheme.colorScheme.error)
        }
        state.searchResults.isEmpty() -> item {
            Text("Tidak ada akun yang cocok.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> items(state.searchResults, key = { it.username }) { user ->
            SearchRow(
                user = user,
                busy = user.username in state.busyUsernames,
                onToggleFollow = { onToggleFollow(user.username, !user.isFollowing) },
                onOpen = { onOpenUser(user.username) },
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.dashboardSection(
    state: FriendsUiState,
    onOpenUser: (String) -> Unit,
) {
    val dashboard = state.dashboard

    if (state.hasLoaded && dashboard.friends.isEmpty()) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Belum ada teman", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Cari username temanmu di kolom atas lalu tekan Ikuti. Peringkat mingguan dan aktivitas latihan mereka akan muncul di sini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (dashboard.leaderboard.size > 1) {
        item { SectionTitle("Peringkat minggu ini") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    dashboard.leaderboard.forEachIndexed { index, row ->
                        LeaderboardItem(row, onOpen = { if (!row.isMe) onOpenUser(row.username) })
                        if (index < dashboard.leaderboard.lastIndex) HorizontalDivider()
                    }
                }
            }
        }
    }

    if (dashboard.friends.isNotEmpty()) {
        item { SectionTitle("Teman yang diikuti") }
        items(dashboard.friends, key = { it.username }) { friend ->
            FriendCard(friend, onOpen = { onOpenUser(friend.username) })
        }
    }

    if (dashboard.feed.isNotEmpty()) {
        item { SectionTitle("Aktivitas terbaru") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    dashboard.feed.forEachIndexed { index, item ->
                        FeedRow(item, onOpen = { onOpenUser(item.username) })
                        if (index < dashboard.feed.lastIndex) HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun LeaderboardItem(row: LeaderboardRow, onOpen: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "#${row.rank}",
            modifier = Modifier.width(36.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (row.rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        UserAvatar(photoUrl = row.photoUrl, username = row.username, size = 40.dp, borderWidth = 0.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (row.isMe) "${row.username} (kamu)" else row.username,
                fontWeight = if (row.isMe) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${row.sessionsThisWeek} sesi · streak ${row.currentStreak}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text("${row.weekPoints} poin", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FriendCard(friend: FriendStat, onOpen: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(photoUrl = friend.photoUrl, username = friend.username, size = 52.dp, borderWidth = 0.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(friend.username, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "Streak ${friend.currentStreak} · Level ${friend.pointsLevel} · ${friend.totalPoints} poin",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${friend.sessionsThisWeek} sesi minggu ini · ${lastWorkoutLabel(friend.lastWorkoutDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FeedRow(item: FeedItem, onOpen: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserAvatar(photoUrl = item.photoUrl, username = item.username, size = 36.dp, borderWidth = 0.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "${item.username} menyelesaikan ${item.workoutName}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${dateLabel(item.date)} · ${item.durationMinutes} menit · +${item.pointsEarned} poin",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SearchRow(
    user: SearchUser,
    busy: Boolean,
    onToggleFollow: () -> Unit,
    onOpen: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(photoUrl = user.photoUrl, username = user.username, size = 44.dp, borderWidth = 0.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.username, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (user.bio.isNotBlank()) {
                    Text(
                        user.bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (user.isFollowing) {
                OutlinedButton(onClick = onToggleFollow, enabled = !busy) { Text("Mengikuti") }
            } else {
                Button(onClick = onToggleFollow, enabled = !busy) { Text("Ikuti") }
            }
        }
    }
}

private fun daysAgo(date: String?): Long? {
    if (date.isNullOrBlank()) return null
    val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return null
    return ChronoUnit.DAYS.between(parsed, LocalDate.now())
}

private fun dateLabel(date: String): String = when (val days = daysAgo(date)) {
    null -> date
    0L -> "Hari ini"
    1L -> "Kemarin"
    else -> if (days != null && days > 1) "$days hari lalu" else date
}

private fun lastWorkoutLabel(date: String?): String =
    if (daysAgo(date) == null) "belum pernah latihan" else "terakhir ${dateLabel(date.orEmpty()).replaceFirstChar { it.lowercase() }}"
