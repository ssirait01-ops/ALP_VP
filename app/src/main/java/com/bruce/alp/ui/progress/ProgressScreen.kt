package com.bruce.alp.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.data.model.CompletedWorkout
import com.bruce.alp.domain.ProgressSummary
import com.bruce.alp.domain.WeeklyProgress
import com.bruce.alp.ui.components.SummaryStatCard
import com.bruce.alp.ui.components.formatCount
import com.bruce.alp.ui.components.fullDateLabel
import com.bruce.alp.ui.theme.ALPTheme
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

@Composable
fun ProgressRoute(
    onBack: () -> Unit,
    viewModel: ProgressViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ProgressScreen(
        state = state,
        onBack = onBack,
        onRangeSelected = viewModel::onRangeSelected,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    state: ProgressUiState,
    onBack: () -> Unit,
    onRangeSelected: (ProgressRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.progress_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                RangeSelector(
                    selected = state.range,
                    onRangeSelected = onRangeSelected,
                )
            }

            if (!state.hasData) {
                item { EmptyProgressCard() }
            } else {
                item { SummaryGrid(state.summary) }
                item {
                    ChartCard(
                        title = stringResource(R.string.progress_chart_sessions_title),
                        subtitle = stringResource(
                            R.string.progress_chart_sessions_subtitle,
                            state.range.weeks,
                        ),
                    ) {
                        WeeklySessionsChart(data = state.weekly)
                    }
                }
                item {
                    ChartCard(
                        title = stringResource(R.string.progress_chart_volume_title),
                        subtitle = stringResource(R.string.progress_chart_volume_subtitle),
                    ) {
                        WeeklyVolumeChart(data = state.weekly)
                        val peak = state.weekly.maxOfOrNull { it.volumeKg } ?: 0
                        Text(
                            text = stringResource(
                                R.string.progress_chart_peak,
                                formatCount(peak),
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.progress_history_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(
                                R.string.progress_history_count,
                                state.recentWorkouts.size,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(state.recentWorkouts, key = { it.id }) { workout ->
                    WorkoutHistoryRow(workout)
                }
            }
        }
    }
}

@Composable
private fun RangeSelector(
    selected: ProgressRange,
    onRangeSelected: (ProgressRange) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProgressRange.entries.forEach { range ->
            FilterChip(
                selected = selected == range,
                onClick = { onRangeSelected(range) },
                label = { Text(stringResource(range.labelRes())) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SummaryGrid(summary: ProgressSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryStatCard(
                label = stringResource(R.string.progress_summary_sessions),
                value = formatCount(summary.totalSessions),
                modifier = Modifier.weight(1f),
            )
            SummaryStatCard(
                label = stringResource(R.string.progress_summary_hours),
                value = stringResource(
                    R.string.progress_value_hours,
                    formatDecimal(summary.totalMinutes / 60f),
                ),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryStatCard(
                label = stringResource(R.string.progress_summary_volume),
                value = stringResource(
                    R.string.progress_value_volume,
                    formatCount(summary.totalVolumeKg),
                ),
                modifier = Modifier.weight(1f),
            )
            SummaryStatCard(
                label = stringResource(R.string.progress_summary_average),
                value = stringResource(
                    R.string.progress_value_sessions,
                    formatDecimal(summary.averageSessionsPerWeek),
                ),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}

@Composable
private fun WorkoutHistoryRow(workout: CompletedWorkout) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceVariant)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.FitnessCenter,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.onPrimaryContainer,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = workout.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 2,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = fullDateLabel(workout.date),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.progress_session_duration,
                        workout.durationMinutes,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Text(
            text = stringResource(R.string.progress_points_earned, workout.pointsEarned),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
        )
    }
}

@Composable
private fun EmptyProgressCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceVariant,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.BarChart,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.progress_history_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.progress_history_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun ProgressRange.labelRes(): Int = when (this) {
    ProgressRange.FOUR_WEEKS -> R.string.progress_range_4
    ProgressRange.EIGHT_WEEKS -> R.string.progress_range_8
    ProgressRange.TWELVE_WEEKS -> R.string.progress_range_12
}

private fun formatDecimal(value: Float): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).apply {
        maximumFractionDigits = 1
        minimumFractionDigits = 0
    }.format(value)

@Preview(showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390, heightDp = 1000)
@Composable
private fun ProgressScreenDarkPreview() {
    ALPTheme(darkTheme = true) {
        ProgressScreen(
            state = previewProgressState(),
            onBack = {},
            onRangeSelected = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F2, widthDp = 390, heightDp = 1000)
@Composable
private fun ProgressScreenLightPreview() {
    ALPTheme(darkTheme = false) {
        ProgressScreen(
            state = previewProgressState(),
            onBack = {},
            onRangeSelected = {},
        )
    }
}

private fun previewProgressState(): ProgressUiState {
    val monday = LocalDate.of(2026, 10, 19)
    val sessions = listOf(4, 5, 3, 6, 5, 4, 6, 5)
    val volumes = listOf(21_000, 26_500, 18_400, 31_200, 28_000, 23_600, 32_100, 27_400)
    val weekly = sessions.indices.map { index ->
        WeeklyProgress(
            weekStart = monday.plusWeeks(index.toLong()),
            sessions = sessions[index],
            volumeKg = volumes[index],
        )
    }
    val names = listOf(
        "Push Day (Chest, Shoulders, Triceps)",
        "Pull Day (Back, Biceps)",
        "Leg Day",
        "Push Day (Chest, Shoulders, Triceps)",
        "Pull Day (Back, Biceps)",
    )
    val recent = names.mapIndexed { index, name ->
        CompletedWorkout(
            id = "preview-$index",
            date = LocalDate.of(2026, 12, 7).minusDays(index.toLong()),
            scheduleId = (index % 3 + 1).toString(),
            name = name,
            durationMinutes = 60 + index * 3,
            volumeKg = 6_400 - index * 300,
            pointsEarned = 10,
        )
    }
    return ProgressUiState(
        range = ProgressRange.EIGHT_WEEKS,
        summary = ProgressSummary(
            totalSessions = 64,
            totalMinutes = 3_920,
            totalVolumeKg = 384_000,
            averageSessionsPerWeek = 5.3f,
        ),
        weekly = weekly,
        recentWorkouts = recent,
    )
}
