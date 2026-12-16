package com.bruce.alp.ui.exercise

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bruce.alp.data.model.EquipmentFilter
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup
import com.bruce.alp.data.model.ScheduleExercise
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.ui.components.PrimaryButton

/**
 * Pemilih gerakan layar penuh untuk form jadwal: cari, saring otot/alat, ketuk gerakan,
 * atur set dan repetisi. Hasilnya membawa exerciseId, jadi tutorial di jadwal dan sesi
 * pasti ketemu tanpa pencocokan nama.
 */
@Composable
fun ExercisePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (ScheduleExercise) -> Unit,
) {
    val library by ExerciseRepository.exercises.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var equipment by remember { mutableStateOf<EquipmentFilter?>(null) }
    var selected by remember { mutableStateOf<Exercise?>(null) }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }

    val results = remember(library, query, muscle, equipment) {
        filterExercises(library, query, muscle, equipment)
    }
    val setCount = sets.toIntOrNull()?.takeIf { it > 0 }
    val repCount = reps.toIntOrNull()?.takeIf { it > 0 }
    val numberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 16.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup")
                    }
                    Text(
                        text = "Pilih gerakan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Cari gerakan, alat, atau otot") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        shape = RoundedCornerShape(16.dp),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = muscle == null,
                                onClick = { muscle = null },
                                label = { Text("Semua otot") },
                            )
                        }
                        items(MuscleGroup.entries) { group ->
                            FilterChip(
                                selected = muscle == group,
                                onClick = { muscle = group },
                                label = { Text(group.label) },
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = equipment == null,
                                onClick = { equipment = null },
                                label = { Text("Semua alat") },
                            )
                        }
                        items(EquipmentFilter.entries) { filter ->
                            FilterChip(
                                selected = equipment == filter,
                                onClick = { equipment = filter },
                                label = { Text(filter.label) },
                            )
                        }
                    }
                    Text(
                        text = "${results.size} gerakan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (results.isEmpty()) {
                        item {
                            Text(
                                text = "Gerakan tidak ditemukan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp),
                            )
                        }
                    }
                    items(results, key = { it.id }) { exercise ->
                        val isSelected = exercise.id == selected?.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected = exercise },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${exercise.muscle.label} · ${exercise.equipment}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                Surface(tonalElevation = 3.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = selected?.name ?: "Ketuk satu gerakan di atas untuk memilihnya.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = sets,
                                onValueChange = { sets = it.filter(Char::isDigit).take(2) },
                                modifier = Modifier.weight(1f),
                                label = { Text("Set") },
                                keyboardOptions = numberKeyboard,
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = reps,
                                onValueChange = { reps = it.filter(Char::isDigit).take(3) },
                                modifier = Modifier.weight(1f),
                                label = { Text("Repetisi") },
                                keyboardOptions = numberKeyboard,
                                singleLine = true,
                            )
                        }
                        PrimaryButton(
                            text = "Tambah ke jadwal",
                            enabled = selected != null && setCount != null && repCount != null,
                            onClick = {
                                val exercise = selected ?: return@PrimaryButton
                                onConfirm(
                                    ScheduleExercise(
                                        name = exercise.name,
                                        sets = setCount ?: return@PrimaryButton,
                                        reps = repCount ?: return@PrimaryButton,
                                        exerciseId = exercise.id,
                                    ),
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}
