package com.bruce.alp.ui.points

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.data.model.PointEntry
import com.bruce.alp.data.model.PointReason
import com.bruce.alp.data.model.StreakInfo
import com.bruce.alp.domain.DayStatus
import com.bruce.alp.domain.PointLevel
import com.bruce.alp.domain.PointsCalculator
import com.bruce.alp.ui.components.InfoChip
import com.bruce.alp.ui.components.formatCount
import com.bruce.alp.ui.components.fullDateLabel
import com.bruce.alp.ui.components.labelRes
import com.bruce.alp.ui.schedule.shortLabel
import com.bruce.alp.ui.theme.ALPTheme
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun PointsStreakRoute(
    onBack: () -> Unit,
    viewModel: PointsStreakViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PointsStreakScreen(state = state, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointsStreakScreen(
    state: PointsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.points_title)) },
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
            item { StreakCard(state) }
            item { PointsCard(state) }
            item { SectionTitle(stringResource(R.string.points_how_title)) }
            item { HowToGetPointsCard() }
            item { SectionTitle(stringResource(R.string.points_milestones_title)) }
            item { MilestoneRow(state.milestones) }
            item { SectionTitle(stringResource(R.string.points_history_title)) }
            if (state.pointEntries.isEmpty()) {
                item { EmptyPointsCard() }
            } else {
                items(state.pointEntries) { entry -> PointHistoryRow(entry) }
            }
        }
    }
}

@Composable
private fun StreakCard(state: PointsUiState) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = stringResource(R.string.points_cd_fire),
                    modifier = Modifier.size(44.dp),
                    tint = colors.secondary,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.points_streak_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = state.streakInfo.current.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.secondary,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.points_streak_unit),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.points_longest_streak),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(
                            R.string.points_longest_streak_value,
                            state.streakInfo.longest,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                state.weekDays.forEach { day ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = day.date.dayOfWeek.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        StreakDayCircle(
                            status = day.status,
                            isToday = day.date == LocalDate.now(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakDayCircle(status: DayStatus, isToday: Boolean) {
    val colors = MaterialTheme.colorScheme
    val container = when (status) {
        DayStatus.COMPLETED -> colors.secondaryContainer
        DayStatus.MISSED -> colors.errorContainer
        DayStatus.REST -> colors.surface
        DayStatus.SCHEDULED -> colors.surface
    }
    val content = when (status) {
        DayStatus.COMPLETED -> colors.onSecondaryContainer
        DayStatus.MISSED -> colors.onErrorContainer
        DayStatus.REST -> colors.onSurfaceVariant
        DayStatus.SCHEDULED -> colors.primary
    }
    val icon = when (status) {
        DayStatus.COMPLETED -> Icons.Filled.CheckCircle
        DayStatus.MISSED -> Icons.Filled.Close
        DayStatus.REST -> Icons.Filled.Remove
        DayStatus.SCHEDULED -> Icons.Filled.Schedule
    }
    val border = if (status == DayStatus.REST || status == DayStatus.SCHEDULED) {
        BorderStroke(1.dp, colors.outlineVariant)
    } else {
        null
    }

    Surface(
        modifier = Modifier.size(36.dp),
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = border,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = status.label(isToday),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun PointsCard(state: PointsUiState) {
    val colors = MaterialTheme.colorScheme
    val nextLevel = PointLevel.entries.getOrNull(state.levelInfo.level.ordinal + 1)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.points_total_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = formatCount(state.totalPoints),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary,
                    )
                }
                InfoChip(
                    text = stringResource(
                        R.string.points_level_badge,
                        stringResource(state.levelInfo.level.labelRes()),
                    ),
                    icon = Icons.Filled.EmojiEvents,
                )
            }

            LinearProgressIndicator(
                progress = { state.levelInfo.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = colors.primary,
                trackColor = colors.outlineVariant.copy(alpha = 0.45f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = nextLevel?.let {
                        stringResource(R.string.points_level_next, stringResource(it.labelRes()))
                    } ?: stringResource(R.string.points_level_max),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                if (nextLevel != null) {
                    Text(
                        text = stringResource(
                            R.string.points_level_progress,
                            state.totalPoints,
                            nextLevel.minPoints,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private data class PointRule(
    @StringRes val titleRes: Int,
    val points: Int,
    val icon: ImageVector,
)

private val pointRules = listOf(
    PointRule(R.string.points_how_workout, 10, Icons.Filled.FitnessCenter),
    PointRule(R.string.points_how_streak, 50, Icons.Filled.LocalFireDepartment),
    PointRule(R.string.points_how_milestone, 100, Icons.Filled.EmojiEvents),
    PointRule(R.string.points_how_extra, 5, Icons.Filled.AddCircle),
)

@Composable
private fun HowToGetPointsCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            pointRules.forEach { rule ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = rule.icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = colors.onPrimaryContainer,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(rule.titleRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.points_plus_format, rule.points),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneRow(milestones: List<StreakMilestone>) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        milestones.forEach { milestone ->
            val container = if (milestone.unlocked) colors.primaryContainer else colors.surfaceVariant
            val content = if (milestone.unlocked) colors.onPrimaryContainer else colors.onSurfaceVariant
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = container,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (milestone.unlocked) {
                            Icons.Filled.EmojiEvents
                        } else {
                            Icons.Filled.Lock
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = content,
                    )
                    Text(
                        text = stringResource(R.string.points_milestone_value, milestone.days),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = content,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(
                            if (milestone.unlocked) {
                                R.string.points_milestone_unlocked
                            } else {
                                R.string.points_milestone_locked
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = content,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PointHistoryRow(entry: PointEntry) {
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
                .background(
                    if (entry.reason == PointReason.STREAK_BONUS_7) {
                        colors.secondaryContainer
                    } else {
                        colors.primaryContainer
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (entry.reason == PointReason.STREAK_BONUS_7) {
                    Icons.Filled.LocalFireDepartment
                } else {
                    Icons.Filled.FitnessCenter
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (entry.reason == PointReason.STREAK_BONUS_7) {
                    colors.onSecondaryContainer
                } else {
                    colors.onPrimaryContainer
                },
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(entry.reason.labelRes()),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
            )
            Text(
                text = fullDateLabel(entry.date),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(R.string.points_plus_format, entry.points),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
        )
    }
}

@Composable
private fun EmptyPointsCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.points_history_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun DayStatus.label(isToday: Boolean): String = stringResource(
    when (this) {
        DayStatus.COMPLETED -> R.string.points_week_completed
        DayStatus.MISSED -> R.string.points_week_missed
        DayStatus.REST -> R.string.points_week_rest
        DayStatus.SCHEDULED -> if (isToday) {
            R.string.points_week_pending
        } else {
            R.string.points_week_scheduled
        }
    },
)

@Preview(showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390, heightDp = 1000)
@Composable
private fun PointsStreakScreenDarkPreview() {
    ALPTheme(darkTheme = true) {
        PointsStreakScreen(state = previewPointsState(), onBack = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F2, widthDp = 390, heightDp = 1000)
@Composable
private fun PointsStreakScreenLightPreview() {
    ALPTheme(darkTheme = false) {
        PointsStreakScreen(state = previewPointsState(), onBack = {})
    }
}

private fun previewPointsState(): PointsUiState {
    val today = LocalDate.of(2026, 12, 7)
    val monday = today.with(DayOfWeek.MONDAY)
    val statuses = listOf(
        DayStatus.COMPLETED,
        DayStatus.COMPLETED,
        DayStatus.REST,
        DayStatus.COMPLETED,
        DayStatus.MISSED,
        DayStatus.COMPLETED,
        DayStatus.COMPLETED,
    )
    val points = listOf(
        PointEntry(today, PointReason.WORKOUT_ON_SCHEDULE, 10),
        PointEntry(today.minusDays(1), PointReason.WORKOUT_ON_SCHEDULE, 10),
        PointEntry(today.minusDays(3), PointReason.STREAK_BONUS_7, 50),
        PointEntry(today.minusDays(4), PointReason.WORKOUT_ON_SCHEDULE, 10),
    )
    return PointsUiState(
        streakInfo = StreakInfo(current = 6, longest = 18),
        weekDays = statuses.mapIndexed { index, status ->
            StreakDayUi(monday.plusDays(index.toLong()), status)
        },
        totalPoints = 890,
        levelInfo = PointsCalculator.levelInfo(890),
        pointEntries = points,
        milestones = listOf(
            StreakMilestone(3, true),
            StreakMilestone(7, true),
            StreakMilestone(14, true),
            StreakMilestone(30, false),
        ),
    )
}
