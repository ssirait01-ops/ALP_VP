package com.bruce.alp.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.data.translation.StepTranslator
import com.bruce.alp.ui.components.InfoChip

@Composable
fun ExerciseDetailRoute(
    exerciseId: String,
    onBack: () -> Unit,
) {
    val exercises by ExerciseRepository.exercises.collectAsStateWithLifecycle()
    val exercise = remember(exercises, exerciseId) {
        exercises.firstOrNull { it.id == exerciseId }
    }
    ExerciseDetailScreen(exercise = exercise, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exercise: Exercise?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(exercise?.name ?: "Detail Gerakan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (exercise == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text("Gerakan tidak ditemukan.")
            }
            return@Scaffold
        }

        ExerciseGuideContent(
            exercise = exercise,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        )
    }
}

/** Isi panduan gerakan (GIF, otot, langkah). Dipakai layar detail dan lembar tutorial di jadwal/sesi. */
@Composable
fun ExerciseGuideContent(
    exercise: Exercise,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ExerciseMedia(exercise = exercise)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoChip(text = exercise.muscle.label, icon = Icons.Filled.FitnessCenter)
            InfoChip(
                text = exercise.equipment,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            exercise.level?.let { level ->
                InfoChip(
                    text = level.label,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (exercise.targetMuscles.isNotEmpty()) {
            MuscleInfo(label = "Otot target", muscles = exercise.targetMuscles)
        }
        if (exercise.secondaryMuscles.isNotEmpty()) {
            MuscleInfo(label = "Otot pendukung", muscles = exercise.secondaryMuscles)
        }

        Text(
            text = "Cara melakukan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        // Data API berbahasa Inggris: diterjemahkan ke Indonesia saat gerakan dibuka.
        // Data contoh (tanpa imageUrl) sudah berbahasa Indonesia.
        val context = LocalContext.current
        var steps by remember(exercise.id) { mutableStateOf(exercise.steps) }
        var translating by remember(exercise.id) { mutableStateOf(false) }
        var translated by remember(exercise.id) { mutableStateOf(false) }
        LaunchedEffect(exercise.id) {
            if (exercise.imageUrl != null) {
                translating = true
                StepTranslator.translate(context, exercise.id, exercise.steps)?.let {
                    steps = it
                    translated = true
                }
                translating = false
            }
        }
        if (translating) {
            Text(
                text = "Menerjemahkan ke bahasa Indonesia… (pertama kali perlu unduh model bahasa, sekali saja)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${index + 1}.",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = step,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (translated) {
            Text(
                text = "Diterjemahkan otomatis, bisa kurang tepat.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Wajib: syarat pemakaian ExerciseDB gratis.
        if (exercise.imageUrl != null) {
            Text(
                text = "Data dan GIF gerakan: ExerciseDB oleh AscendAPI (ascendapi.com)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Lembar bawah berisi tutorial gerakan, supaya pengguna tidak perlu meninggalkan layar jadwal atau sesi. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseGuideSheet(
    exercise: Exercise,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            ExerciseGuideContent(exercise = exercise)
        }
    }
}

@Composable
private fun MuscleInfo(label: String, muscles: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = muscles.joinToString(", "),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun ExerciseMedia(
    exercise: Exercise,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    val context = LocalContext.current
    // ImageLoader dengan decoder GIF supaya GIF bergerak (tanpa ini hanya frame pertama).
    val gifLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(ImageDecoderDecoder.Factory()) }
            .build()
    }

    if (exercise.imageUrl != null) {
        AsyncImage(
            model = exercise.imageUrl,
            imageLoader = gifLoader,
            contentDescription = exercise.name,
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Fit,
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.FitnessCenter,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
