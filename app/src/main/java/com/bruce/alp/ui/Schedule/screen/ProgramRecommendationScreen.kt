package com.bruce.alp.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.data.model.ProgramTemplates
import com.bruce.alp.data.model.ScheduleExercise
import com.bruce.alp.data.model.TemplateSession
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.ui.components.PrimaryButton
import com.bruce.alp.ui.components.SecondaryButton
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

data class ProgramUiState(
    val dayCount: Int = 3,
    val days: Set<DayOfWeek> = ProgramTemplates.suggestedDays(3),
    val time: LocalTime = LocalTime.of(18, 0),
) {
    val sessions: List<TemplateSession> get() = ProgramTemplates.sessionsFor(dayCount)

    /** Sesi dibagikan ke hari terpilih berurutan Senin sampai Minggu. */
    val plan: List<Pair<DayOfWeek, TemplateSession>>
        get() = days.sorted().zip(sessions)

    val isValid: Boolean get() = days.size == dayCount
}

class ProgramRecommendationViewModel : ViewModel() {

    var uiState by mutableStateOf(ProgramUiState())
        private set

    fun onDayCountChange(count: Int) {
        // Ganti jumlah hari = kembali ke hari yang disarankan untuk jumlah itu.
        uiState = uiState.copy(dayCount = count, days = ProgramTemplates.suggestedDays(count))
    }

    fun onDayToggle(day: DayOfWeek) {
        val days = if (day in uiState.days) uiState.days - day else uiState.days + day
        uiState = uiState.copy(days = days)
    }

    fun onTimeChange(time: LocalTime) {
        uiState = uiState.copy(time = time)
    }

    /** Membuat satu jadwal per hari latihan. @return jumlah jadwal yang dibuat. */
    fun create(): Int {
        val state = uiState
        if (!state.isValid) return 0
        state.plan.forEach { (day, session) ->
            ScheduleRepository.save(
                WorkoutSchedule(
                    id = UUID.randomUUID().toString(),
                    name = session.name,
                    days = setOf(day),
                    time = state.time,
                    exercises = session.exercises.map { template ->
                        // Cocokkan ke panduan gerakan supaya tutorial dan GIF tersedia.
                        val found = template.queries.firstNotNullOfOrNull { query ->
                            ExerciseRepository.resolve(null, query)
                        }
                        ScheduleExercise(
                            name = found?.name ?: template.label,
                            sets = template.sets,
                            reps = template.reps,
                            exerciseId = found?.id,
                        )
                    },
                ),
            )
        }
        return state.plan.size
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProgramRecommendationRoute(
    onBack: () -> Unit,
    viewModel: ProgramRecommendationViewModel = viewModel(),
) {
    val state = viewModel.uiState
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var createdCount by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rekomendasi Program") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Berapa hari seminggu kamu bisa latihan?", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProgramTemplates.dayCounts.forEach { count ->
                    FilterChip(
                        selected = state.dayCount == count,
                        onClick = { viewModel.onDayCountChange(count) },
                        label = { Text("$count hari") },
                    )
                }
            }
            Text(
                text = ProgramTemplates.description(state.dayCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text("Pilih hari latihan", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = day in state.days,
                        onClick = { viewModel.onDayToggle(day) },
                        label = { Text(day.shortLabel) },
                    )
                }
            }
            if (!state.isValid) {
                Text(
                    text = "Pilih tepat ${state.dayCount} hari (sekarang ${state.days.size}).",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            SecondaryButton(
                text = "Jam mulai: ${state.time.toDisplay()}",
                onClick = { showTimePicker = true },
            )

            if (state.isValid) {
                Text("Pratinjau program", style = MaterialTheme.typography.titleMedium)
                state.plan.forEach { (day, session) ->
                    PlanCard(day = day, session = session)
                }
            }

            Text(
                text = "Jadwal baru ditambahkan ke daftar jadwalmu. Jadwal yang sudah ada tidak dihapus, " +
                    "dan semuanya bisa diubah lagi setelahnya.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            PrimaryButton(
                text = "Buat ${state.dayCount} jadwal",
                enabled = state.isValid,
                onClick = { createdCount = viewModel.create() },
            )
        }
    }

    if (showTimePicker) {
        ProgramTimeDialog(
            initial = state.time,
            onDismiss = { showTimePicker = false },
            onConfirm = {
                viewModel.onTimeChange(it)
                showTimePicker = false
            },
        )
    }

    if (createdCount > 0) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Program dibuat") },
            text = { Text("$createdCount jadwal ditambahkan. Buka salah satu untuk melihat gerakan dan memulai latihan.") },
            confirmButton = {
                TextButton(onClick = onBack) { Text("OK") }
            },
        )
    }
}

@Composable
private fun PlanCard(day: DayOfWeek, session: TemplateSession) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(
                text = day.shortLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(48.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(session.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = session.exercises.joinToString(", ") { it.label },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProgramTimeDialog(
    initial: LocalTime,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
) {
    val pickerState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { TimePicker(state = pickerState) },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(pickerState.hour, pickerState.minute)) }) {
                Text("OK")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}
