package com.bruce.alp.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.ui.components.PrimaryButton
import com.bruce.alp.ui.exercise.ExerciseGuideSheet

@Composable
fun WorkoutSessionRoute(
    onClose: () -> Unit,
    viewModel: WorkoutSessionViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    WorkoutSessionScreen(
        state = state,
        onSetClick = viewModel::onSetClick,
        onFinish = viewModel::finishSession,
        onSkipRest = viewModel::skipRest,
        onAddRest = { viewModel.addRestTime(30) },
        onClose = onClose,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionScreen(
    state: WorkoutSessionUiState,
    onSetClick: (key: String, setNumber: Int) -> Unit,
    onFinish: () -> Unit,
    onSkipRest: () -> Unit,
    onAddRest: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Gerakan yang tutorialnya sedang dibuka; sesi dan timernya tetap berjalan di belakang.
    var guide by remember { mutableStateOf<Exercise?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.title) },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup sesi")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SessionHeader(state = state)

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.exercises, key = { it.key }) { item ->
                        SessionExerciseCard(
                            item = item,
                            onSetClick = onSetClick,
                            onShowGuide = { guide = item.exercise },
                        )
                    }
                }

                PrimaryButton(
                    text = "Selesai",
                    onClick = onFinish,
                    enabled = !state.isFinished,
                )
            }

            // Pop up istirahat: muncul di atas tombol Selesai setelah satu set dicentang.
            state.rest?.let { rest ->
                RestPopup(
                    rest = rest,
                    onSkip = onSkipRest,
                    onAdd = onAddRest,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 84.dp),
                )
            }
        }
    }

    guide?.let { exercise ->
        ExerciseGuideSheet(exercise = exercise, onDismiss = { guide = null })
    }

    if (state.isFinished) {
        AlertDialog(
            onDismissRequest = onClose,
            title = { Text("Sesi selesai") },
            text = {
                Text(
                    "Durasi ${formatDuration(state.elapsedSeconds)}\n" +
                        "Set selesai ${state.completedSets} dari ${state.totalSets}",
                )
            },
            confirmButton = {
                TextButton(onClick = onClose) { Text("OK") }
            },
        )
    }
}

@Composable
private fun RestPopup(
    rest: RestUiState,
    onSkip: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (rest.finished) {
                Text(
                    text = "Istirahat selesai",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Waktunya lanjut ke set berikutnya!",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onSkip) { Text("OK") }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Waktu istirahat",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = formatDuration(rest.remainingSeconds.toLong()),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row {
                        TextButton(onClick = onAdd) { Text("+30 dtk") }
                        TextButton(onClick = onSkip) { Text("Lewati") }
                    }
                }
                LinearProgressIndicator(
                    progress = { rest.progress },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SessionHeader(state: WorkoutSessionUiState) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = formatDuration(state.elapsedSeconds),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
        )
        LinearProgressIndicator(
            progress = { state.progress },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "${state.completedSets} / ${state.totalSets} set",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SessionExerciseCard(
    item: SessionExercise,
    onSetClick: (key: String, setNumber: Int) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    item.targetReps?.let { reps ->
                        Text(
                            text = "${item.targetSets} set × $reps repetisi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (item.hasGuide) {
                    TextButton(onClick = onShowGuide) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text("Tutorial")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (setNumber in 1..item.targetSets) {
                    SetCircle(
                        number = setNumber,
                        done = setNumber <= item.completedSets,
                        onClick = { onSetClick(item.key, setNumber) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SetCircle(
    number: Int,
    done: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        contentColor = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (done) {
                Icon(Icons.Filled.Check, contentDescription = "Set $number selesai")
            } else {
                Text(text = "$number", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
