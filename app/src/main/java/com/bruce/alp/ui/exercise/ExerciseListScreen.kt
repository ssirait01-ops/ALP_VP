package com.bruce.alp.ui.exercise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.data.model.EquipmentFilter
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup
import com.bruce.alp.data.repository.ExerciseLoadState
import com.bruce.alp.ui.components.InfoChip
import com.bruce.alp.ui.components.PrimaryButton

@Composable
fun ExerciseListRoute(
    onOpenExercise: (String) -> Unit,
    onStartSession: () -> Unit,
    viewModel: ExerciseListViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ExerciseListScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onMuscleSelected = viewModel::onMuscleSelected,
        onEquipmentSelected = viewModel::onEquipmentSelected,
        onOpenExercise = onOpenExercise,
        onStartSession = onStartSession,
        onRetry = viewModel::onRetry,
    )
}

@Composable
fun ExerciseListScreen(
    state: ExerciseListUiState,
    onQueryChange: (String) -> Unit,
    onMuscleSelected: (MuscleGroup?) -> Unit,
    onEquipmentSelected: (EquipmentFilter?) -> Unit,
    onOpenExercise: (String) -> Unit,
    onStartSession: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Panduan Gerakan",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Pilih gerakan untuk melihat langkah dan otot targetnya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { LoadStatusBanner(state = state, onRetry = onRetry) }

        item {
            PrimaryButton(
                text = "Mulai latihan (demo)",
                onClick = onStartSession,
                leadingIcon = Icons.Filled.PlayArrow,
            )
        }

        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Cari gerakan, alat, atau otot") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Otot",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.selectedMuscle == null,
                            onClick = { onMuscleSelected(null) },
                            label = { Text("Semua") },
                        )
                    }
                    items(MuscleGroup.entries) { muscle ->
                        FilterChip(
                            selected = state.selectedMuscle == muscle,
                            onClick = { onMuscleSelected(muscle) },
                            label = { Text(muscle.label) },
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Alat",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.selectedEquipment == null,
                            onClick = { onEquipmentSelected(null) },
                            label = { Text("Semua") },
                        )
                    }
                    items(EquipmentFilter.entries) { equipment ->
                        FilterChip(
                            selected = state.selectedEquipment == equipment,
                            onClick = { onEquipmentSelected(equipment) },
                            label = { Text(equipment.label) },
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "${state.exercises.size} gerakan",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (state.exercises.isEmpty()) {
            item {
                Text(
                    text = "Gerakan tidak ditemukan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(state.exercises, key = { it.id }) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    onClick = { onOpenExercise(exercise.id) },
                )
            }
        }
    }
}

@Composable
private fun LoadStatusBanner(
    state: ExerciseListUiState,
    onRetry: () -> Unit,
) {
    when (state.loadState) {
        ExerciseLoadState.LOADING -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(
                        text = if (state.total > 0) {
                            "Mengunduh gerakan ${state.downloaded} / ${state.total} (hanya pertama kali)"
                        } else {
                            "Menyiapkan unduhan gerakan…"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (state.total > 0) {
                    LinearProgressIndicator(
                        progress = { state.downloaded.toFloat() / state.total },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        ExerciseLoadState.FAILED -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (state.downloaded > 0) {
                        "Terunduh ${state.downloaded} dari ${state.total}. Cek internet, lalu lanjutkan."
                    } else {
                        "Gagal mengunduh. Menampilkan data contoh."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onRetry) { Text("Coba lagi") }
            }
        }

        else -> Unit
    }
}

@Composable
private fun ExerciseCard(
    exercise: Exercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip(text = exercise.muscle.label, icon = Icons.Filled.FitnessCenter)
                InfoChip(
                    text = exercise.equipment,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
                exercise.level?.let { level ->
                    InfoChip(
                        text = level.label,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
