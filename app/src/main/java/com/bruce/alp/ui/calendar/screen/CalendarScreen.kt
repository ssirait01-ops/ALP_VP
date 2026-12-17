package com.bruce.alp.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.R
import com.bruce.alp.domain.DayStatus
import com.bruce.alp.ui.components.InfoChip
import com.bruce.alp.ui.components.SummaryStatCard
import com.bruce.alp.ui.components.fullDateLabel
import com.bruce.alp.ui.schedule.toDisplay
import com.bruce.alp.ui.theme.ALPTheme
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import kotlin.math.roundToInt

@Composable
fun CalendarRoute(
    onBack: () -> Unit,
    viewModel: CalendarViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarScreen(
        state = state,
        onBack = onBack,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onDateSelected = viewModel::onDateSelected,
        onDismissDetail = viewModel::onDismissDetail,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onDismissDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.calendar_title)) },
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
            item { MonthSummaryRow(state) }
            item {
                CalendarCard(
                    state = state,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onDateSelected = onDateSelected,
                )
            }
            item { LegendCard() }
        }
    }

    state.selectedDate?.let { date ->
        CalendarDetailSheet(
            date = date,
            sessions = state.sessions,
            onDismiss = onDismissDetail,
        )
    }
}

@Composable
private fun MonthSummaryRow(state: CalendarUiState) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SummaryStatCard(
            label = stringResource(R.string.calendar_summary_completed),
            value = stringResource(
                R.string.calendar_summary_sessions_value,
                state.completedSessions,
            ),
            valueColor = colors.primary,
            modifier = Modifier.weight(1f),
        )
        SummaryStatCard(
            label = stringResource(R.string.calendar_summary_missed),
            value = stringResource(
                R.string.calendar_summary_sessions_value,
                state.missedSessions,
            ),
            valueColor = colors.error,
            modifier = Modifier.weight(1f),
        )
        SummaryStatCard(
            label = stringResource(R.string.calendar_summary_compliance),
            value = stringResource(
                R.string.calendar_summary_percent,
                (state.compliance * 100).roundToInt(),
            ),
            valueColor = colors.secondary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CalendarCard(
    state: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val monthNames = stringArrayResource(R.array.calendar_month_names)
    val dayNames = stringArrayResource(R.array.calendar_day_names)
    val monthLabel = stringResource(
        R.string.calendar_month_year,
        monthNames[state.displayedMonth.monthValue - 1],
        state.displayedMonth.year,
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceVariant,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(
                        Icons.Filled.ChevronLeft,
                        contentDescription = stringResource(R.string.calendar_prev_month),
                    )
                }
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onNextMonth) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = stringResource(R.string.calendar_next_month),
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                dayNames.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            CalendarGrid(
                state = state,
                onDateSelected = onDateSelected,
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    state: CalendarUiState,
    onDateSelected: (LocalDate) -> Unit,
) {
    val leadingBlanks = state.displayedMonth.atDay(1).dayOfWeek.value - 1
    val cells: List<CalendarDay?> = List(leadingBlanks) { null } + state.days

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    } else {
                        CalendarDayCell(
                            day = day,
                            onClick = { onDateSelected(day.date) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    }
                }
                repeat(7 - week.size) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDay,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)

    val container = when (day.status) {
        DayStatus.COMPLETED -> colors.primary
        DayStatus.MISSED -> colors.errorContainer
        DayStatus.SCHEDULED, DayStatus.REST -> Color.Transparent
    }
    val content = when (day.status) {
        DayStatus.COMPLETED -> colors.onPrimary
        DayStatus.MISSED -> colors.onErrorContainer
        DayStatus.SCHEDULED -> colors.onSurface
        DayStatus.REST -> colors.onSurfaceVariant
    }

    var cellModifier = modifier
        .padding(4.dp)
        .clip(shape)
        .background(container)
        .clickable(onClick = onClick)

    cellModifier = when {
        day.isToday -> cellModifier.border(2.dp, colors.secondary, shape)
        day.status == DayStatus.SCHEDULED -> cellModifier.border(1.dp, colors.outlineVariant, shape)
        else -> cellModifier
    }

    Box(
        modifier = cellModifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = content,
        )
        if (day.isToday) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(
                        if (day.status == DayStatus.COMPLETED) {
                            colors.onPrimary
                        } else {
                            colors.secondary
                        },
                    ),
            )
        }
    }
}

@Composable
private fun LegendCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.calendar_legend_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendItem(
                    label = stringResource(R.string.calendar_legend_completed),
                    container = colors.primary,
                    modifier = Modifier.weight(1f),
                )
                LegendItem(
                    label = stringResource(R.string.calendar_legend_scheduled),
                    container = Color.Transparent,
                    borderColor = colors.outline,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendItem(
                    label = stringResource(R.string.calendar_legend_missed),
                    container = colors.errorContainer,
                    modifier = Modifier.weight(1f),
                )
                LegendItem(
                    label = stringResource(R.string.calendar_legend_rest),
                    container = colors.surface,
                    borderColor = colors.outlineVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LegendItem(
    label: String,
    container: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        var dot = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(container)
        borderColor?.let {
            dot = dot.border(1.dp, it, CircleShape)
        }
        Box(modifier = dot)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarDetailSheet(
    date: LocalDate,
    sessions: List<CalendarSession>,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = fullDateLabel(date),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.calendar_detail_sessions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (sessions.isEmpty()) {
                RestDayCard()
            } else {
                sessions.forEach { session ->
                    CalendarSessionRow(session)
                }
            }
        }
    }
}

@Composable
private fun RestDayCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceVariant,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Bedtime,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.calendar_detail_rest_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.calendar_detail_rest_message),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CalendarSessionRow(session: CalendarSession) {
    val colors = MaterialTheme.colorScheme
    val chipContainer = when (session.status) {
        DayStatus.COMPLETED -> colors.primaryContainer
        DayStatus.MISSED -> colors.errorContainer
        else -> colors.surface
    }
    val chipContent = when (session.status) {
        DayStatus.COMPLETED -> colors.onPrimaryContainer
        DayStatus.MISSED -> colors.onErrorContainer
        else -> colors.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = colors.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = session.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                InfoChip(
                    text = session.status.label(),
                    containerColor = chipContainer,
                    contentColor = chipContent,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = session.time.toDisplay(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                )
                session.durationMinutes?.let { duration ->
                    Text(
                        text = stringResource(R.string.calendar_session_duration, duration),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayStatus.label(): String = stringResource(
    when (this) {
        DayStatus.COMPLETED -> R.string.calendar_status_completed
        DayStatus.MISSED -> R.string.calendar_status_missed
        DayStatus.SCHEDULED, DayStatus.REST -> R.string.calendar_status_scheduled
    },
)

@Preview(showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390, heightDp = 900)
@Composable
private fun CalendarScreenDarkPreview() {
    ALPTheme(darkTheme = true) {
        CalendarScreen(
            state = previewCalendarState(),
            onBack = {},
            onPreviousMonth = {},
            onNextMonth = {},
            onDateSelected = {},
            onDismissDetail = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F2, widthDp = 390, heightDp = 900)
@Composable
private fun CalendarScreenLightPreview() {
    ALPTheme(darkTheme = false) {
        CalendarScreen(
            state = previewCalendarState(),
            onBack = {},
            onPreviousMonth = {},
            onNextMonth = {},
            onDateSelected = {},
            onDismissDetail = {},
        )
    }
}

private fun previewCalendarState(): CalendarUiState {
    val month = YearMonth.of(2026, 12)
    val today = LocalDate.of(2026, 12, 7)
    val days = (1..month.lengthOfMonth()).map { day ->
        val date = month.atDay(day)
        val status = when {
            date == today || day % 9 == 0 -> DayStatus.COMPLETED
            day % 7 == 0 -> DayStatus.MISSED
            day % 5 == 0 -> DayStatus.REST
            else -> DayStatus.SCHEDULED
        }
        CalendarDay(date = date, status = status, isToday = date == today)
    }
    return CalendarUiState(
        displayedMonth = month,
        selectedDate = today,
        days = days,
        sessions = listOf(
            CalendarSession(
                scheduleId = "1",
                name = "Push Day (Chest, Shoulders, Triceps)",
                time = LocalTime.of(18, 0),
                durationMinutes = 62,
                status = DayStatus.COMPLETED,
            ),
            CalendarSession(
                scheduleId = "2",
                name = "Pull Day (Back, Biceps)",
                time = LocalTime.of(19, 30),
                durationMinutes = null,
                status = DayStatus.SCHEDULED,
            ),
        ),
        completedSessions = 18,
        missedSessions = 3,
        compliance = 0.82f,
    )
}
