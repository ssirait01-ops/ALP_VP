package com.bruce.alp.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.ui.components.SummaryStatCard
import com.bruce.alp.ui.components.formatCount
import com.bruce.alp.ui.theme.ALPTheme

@Composable
fun DashboardRoute(
    onOpenProgress: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPoints: () -> Unit,
    viewModel: DashboardViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScreen(
        state = state,
        onOpenProgress = onOpenProgress,
        onOpenCalendar = onOpenCalendar,
        onOpenPoints = onOpenPoints,
    )
}

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onOpenProgress: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPoints: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { DashboardHeader(state) }

        item { SummaryRow(state) }

        item {
            Text(
                text = stringResource(R.string.home_menu_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
        }

        item {
            FeatureCard(
                title = stringResource(R.string.home_progress_title),
                summary = stringResource(R.string.home_progress_summary, state.totalSessions),
                caption = stringResource(R.string.home_progress_caption),
                icon = Icons.Filled.Insights,
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                onClick = onOpenProgress,
            )
        }

        item {
            FeatureCard(
                title = stringResource(R.string.home_calendar_title),
                summary = stringResource(R.string.home_calendar_summary, state.monthlySessions),
                caption = stringResource(R.string.home_calendar_caption),
                icon = Icons.Filled.CalendarMonth,
                containerColor = colors.surfaceVariant,
                contentColor = colors.onSurface,
                onClick = onOpenCalendar,
            )
        }

        item {
            FeatureCard(
                title = stringResource(R.string.home_points_title),
                summary = stringResource(
                    R.string.home_points_summary,
                    state.currentStreak,
                    formatCount(state.totalPoints),
                ),
                caption = stringResource(R.string.home_points_caption),
                icon = Icons.Filled.LocalFireDepartment,
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                onClick = onOpenPoints,
            )
        }
    }
}

@Composable
private fun DashboardHeader(state: DashboardUiState) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = if (state.username.isNotBlank()) {
                stringResource(R.string.home_greeting, state.username)
            } else {
                stringResource(R.string.home_title)
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun SummaryRow(state: DashboardUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SummaryStatCard(
            label = stringResource(R.string.home_stat_sessions),
            value = formatCount(state.totalSessions),
            modifier = Modifier.weight(1f),
        )
        SummaryStatCard(
            label = stringResource(R.string.home_stat_streak),
            value = stringResource(R.string.points_streak_days, state.currentStreak),
            modifier = Modifier.weight(1f),
        )
        SummaryStatCard(
            label = stringResource(R.string.home_stat_points),
            value = formatCount(state.totalPoints),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun FeatureCard(
    title: String,
    summary: String,
    caption: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(contentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = contentColor,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.9f),
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.65f),
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = stringResource(R.string.cd_open_feature, title),
                tint = contentColor.copy(alpha = 0.8f),
            )
        }
    }
}

/** Layar sementara untuk tab yang belum dikerjakan (mis. Teman). */
@Composable
fun PlaceholderScreen(
    title: String,
    message: String = "Segera hadir.",
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390, heightDp = 800)
@Composable
private fun DashboardScreenDarkPreview() {
    ALPTheme(darkTheme = true) {
        DashboardScreen(
            state = DashboardUiState(
                username = "steven_lifts",
                totalSessions = 64,
                currentStreak = 6,
                totalPoints = 890,
                monthlySessions = 18,
            ),
            onOpenProgress = {},
            onOpenCalendar = {},
            onOpenPoints = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F2, widthDp = 390, heightDp = 800)
@Composable
private fun DashboardScreenLightPreview() {
    ALPTheme(darkTheme = false) {
        DashboardScreen(
            state = DashboardUiState(
                username = "steven_lifts",
                totalSessions = 64,
                currentStreak = 6,
                totalPoints = 890,
                monthlySessions = 18,
            ),
            onOpenProgress = {},
            onOpenCalendar = {},
            onOpenPoints = {},
        )
    }
}
