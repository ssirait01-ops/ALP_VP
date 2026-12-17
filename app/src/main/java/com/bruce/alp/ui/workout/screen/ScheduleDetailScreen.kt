package com.bruce.alp.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.ScheduleExercise
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.data.repository.RestSettings
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.ui.components.InfoChip
import com.bruce.alp.ui.components.PrimaryButton
import com.bruce.alp.ui.exercise.ExerciseGuideSheet
import com.bruce.alp.ui.schedule.shortLabel
import com.bruce.alp.ui.schedule.toDisplay
import com.bruce.alp.ui.settings.RequestNotificationPermission

/** Satu baris di Detail Jadwal: item jadwal + gerakan panduan yang cocok (null kalau tidak ketemu). */
private data class ScheduleExerciseRow(
    val item: ScheduleExercise,
    val exercise: Exercise?,
)

@Composable
fun ScheduleDetailRoute(
    scheduleId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onStart: (String) -> Unit,
) {
    // Notifikasi istirahat butuh izin notifikasi; diminta di sini sebelum sesi dimulai.
    RequestNotificationPermission()

    val schedules by ScheduleRepository.schedules.collectAsStateWithLifecycle()
    // Daftar gerakan panduan dipantau supaya tutorial muncul begitu datanya selesai diunduh.
    val library by ExerciseRepository.exercises.collectAsStateWithLifecycle()

    val schedule = schedules.firstOrNull { it.id == scheduleId }
    val rows = remember(schedule, library) {
        schedule?.exercises.orEmpty().map { item ->
            ScheduleExerciseRow(item, ExerciseRepository.resolve(item.exerciseId, item.name))
        }
    }

    ScheduleDetailScreen(
        schedule = schedule,
        rows = rows,
        onBack = onBack,
        onEdit = { onEdit(scheduleId) },
        onStart = { onStart(scheduleId) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleDetailScreen(
    schedule: WorkoutSchedule?,
    rows: List<ScheduleExerciseRow>,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onStart: () -> Unit,
) {
    // Gerakan yang tutorialnya sedang dibuka (null = lembar tutorial tertutup).
    var guide by remember { mutableStateOf<Exercise?>(null) }

    // Lama istirahat: pilihan terakhir diingat, dan dikunci saat sesi dimulai.
    val context = LocalContext.current
    var restSeconds by remember { mutableStateOf(RestSettings.get(context)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(schedule?.name ?: "Detail Jadwal") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (schedule != null) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Filled.Edit, contentDescription = "Ubah jadwal")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (schedule == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Jadwal tidak ditemukan.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${schedule.time.toDisplay()} · " +
                                schedule.days.sorted().joinToString(" · ") { it.shortLabel },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Timer baru berjalan setelah kamu menekan Mulai Latihan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Waktu istirahat antar set",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(RestSettings.OPTIONS) { seconds ->
                                FilterChip(
                                    selected = restSeconds == seconds,
                                    onClick = {
                                        restSeconds = seconds
                                        RestSettings.set(context, seconds)
                                    },
                                    label = { Text(restLabel(seconds)) },
                                )
                            }
                        }
                    }
                }

                if (rows.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada gerakan di jadwal ini. Tambahkan lewat tombol ubah (pensil) di kanan atas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                itemsIndexed(rows, key = { index, row -> "$index-${row.item.name}" }) { _, row ->
                    ScheduleExerciseCard(
                        row = row,
                        onShowGuide = { row.exercise?.let { guide = it } },
                    )
                }
            }

            PrimaryButton(
                text = "Mulai Latihan",
                onClick = onStart,
                enabled = rows.isNotEmpty(),
                leadingIcon = Icons.Filled.PlayArrow,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }

    guide?.let { exercise ->
        ExerciseGuideSheet(exercise = exercise, onDismiss = { guide = null })
    }
}

@Composable
private fun ScheduleExerciseCard(
    row: ScheduleExerciseRow,
    onShowGuide: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = row.item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${row.item.sets} set × ${row.item.reps} repetisi",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (row.exercise != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    InfoChip(text = row.exercise.muscle.label, icon = Icons.Filled.FitnessCenter)
                    TextButton(onClick = onShowGuide) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text("Lihat tutorial")
                    }
                }
            } else {
                Text(
                    text = "Tutorial belum tersedia untuk gerakan ini.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** 30 -> "30 dtk", 60 -> "1 mnt", 90 -> "1,5 mnt". */
private fun restLabel(seconds: Int): String = when {
    seconds < 60 -> "$seconds dtk"
    seconds % 60 == 0 -> "${seconds / 60} mnt"
    else -> "${seconds / 60},5 mnt"
}
