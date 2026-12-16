package com.bruce.alp.ui.workout

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup
import com.bruce.alp.data.remote.RemoteSync
import com.bruce.alp.data.repository.ActiveSessionStore
import com.bruce.alp.data.repository.ExerciseRepository
import com.bruce.alp.data.repository.RestSettings
import com.bruce.alp.data.repository.SavedSession
import com.bruce.alp.data.repository.ScheduleRepository
import com.bruce.alp.navigation.Routes
import com.bruce.alp.rest.RestAlarm
import com.bruce.alp.rest.RestNotifier
import com.bruce.alp.rest.RestSessionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.max

data class SessionExercise(
    /** Kunci unik di sesi ini; gerakan yang sama boleh muncul dua kali di satu jadwal. */
    val key: String,
    val exercise: Exercise,
    val targetSets: Int,
    val targetReps: Int? = null,
    val completedSets: Int = 0,
) {
    /** Tutorial hanya ada untuk gerakan dari panduan (punya GIF atau langkah). */
    val hasGuide: Boolean get() = exercise.imageUrl != null || exercise.steps.isNotEmpty()
}

/** Keadaan istirahat yang sedang tampil di layar sesi. */
data class RestUiState(
    val remainingSeconds: Int,
    val totalSeconds: Int,
    /** True = waktu habis; pop up menampilkan "istirahat selesai" beberapa detik lalu hilang. */
    val finished: Boolean = false,
) {
    val progress: Float
        get() = if (totalSeconds == 0) 0f else remainingSeconds.toFloat() / totalSeconds
}

data class WorkoutSessionUiState(
    val title: String = "Sesi Latihan",
    val exercises: List<SessionExercise> = emptyList(),
    val elapsedSeconds: Long = 0L,
    val isFinished: Boolean = false,
    val rest: RestUiState? = null,
) {
    val totalSets: Int get() = exercises.sumOf { it.targetSets }
    val completedSets: Int get() = exercises.sumOf { it.completedSets }
    val progress: Float
        get() = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets
}

/**
 * Sesi dimulai dari Detail Jadwal (rute membawa scheduleId). Tanpa scheduleId
 * (tombol demo di tab Gerakan) sesi memakai tiga gerakan contoh.
 *
 * Semua waktu memakai jam dinding (epoch ms), bukan jam sejak boot, supaya sesi dan
 * istirahat bisa dipulihkan dengan benar bila proses aplikasi sempat dimatikan sistem.
 */
class WorkoutSessionViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val app: Application get() = getApplication()

    private val scheduleId = savedStateHandle.get<String>(Routes.ARG_SCHEDULE_ID)
    private val schedule = scheduleId?.let(ScheduleRepository::findSchedule)
    private val scheduleKey = scheduleId ?: ActiveSessionStore.DEMO_KEY

    // Sesi tersimpan (kalau ada) dilanjutkan; kalau tidak, sesi baru dimulai sekarang.
    private val restored: SavedSession? = ActiveSessionStore.load(app, scheduleKey)
    private val startMillis: Long = restored?.startMillis ?: System.currentTimeMillis()

    // Lama istirahat dikunci saat sesi mulai, jadi selalu sama selama sesi ini.
    private val restSeconds: Int = restored?.restSeconds ?: RestSettings.get(app)

    private var restEndMillis: Long = restored?.restEndMillis ?: 0L
    private var restTotalSeconds: Int = restored?.restTotalSeconds ?: 0

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<WorkoutSessionUiState> = _uiState.asStateFlow()

    init {
        RestSessionState.sessionOpen = true
        persist()

        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                if (_uiState.value.isFinished) break
                val now = System.currentTimeMillis()
                if (restEndMillis > 0L && now - restEndMillis > FINISHED_SHOW_MS) {
                    restEndMillis = 0L
                    persist()
                }
                _uiState.update {
                    it.copy(
                        elapsedSeconds = (now - startMillis) / 1_000L,
                        rest = restFor(now),
                    )
                }
            }
        }
    }

    /** Tap set ke-[setNumber]: kalau sudah selesai, mundur satu langkah; kalau belum, selesaikan sampai set itu. */
    fun onSetClick(key: String, setNumber: Int) {
        val current = _uiState.value
        if (current.isFinished) return
        val target = current.exercises.firstOrNull { it.key == key } ?: return

        val newCompleted = (if (setNumber <= target.completedSets) setNumber - 1 else setNumber)
            .coerceIn(0, target.targetSets)
        val next = current.copy(
            exercises = current.exercises.map {
                if (it.key == key) it.copy(completedSets = newCompleted) else it
            },
        )
        _uiState.value = next

        // Istirahat mulai setelah set selesai, kecuali set terakhir dari seluruh sesi.
        val completedAnotherSet = newCompleted > target.completedSets
        if (completedAnotherSet && next.completedSets < next.totalSets) {
            startRest()
        } else {
            persist()
        }
    }

    fun skipRest() {
        RestAlarm.cancel(app)
        RestNotifier.cancel(app)
        restEndMillis = 0L
        restTotalSeconds = 0
        _uiState.update { it.copy(rest = null) }
        persist()
    }

    fun addRestTime(seconds: Int) {
        if (restEndMillis <= 0L) return
        val now = System.currentTimeMillis()
        if (restEndMillis <= now) return // sudah habis; tombol tidak ditampilkan lagi
        restEndMillis += seconds * 1_000L
        restTotalSeconds += seconds
        RestAlarm.schedule(app, restEndMillis)
        _uiState.update { it.copy(rest = restFor(now)) }
        persist()
    }

    fun finishSession() {
        if (_uiState.value.isFinished) return
        // Dicatat supaya pengingat "bolos" tidak berbunyi untuk latihan yang sudah dilakukan.
        ScheduleRepository.markWorkoutCompleted()
        // Kirim ke backend: server menghitung poin & streak, lalu Progres/Kalender/Poin ikut diperbarui.
        val finished = _uiState.value
        RemoteSync.submitWorkout(
            scheduleId = scheduleId?.takeIf { schedule != null },
            name = schedule?.name ?: "Sesi Latihan",
            elapsedSeconds = (System.currentTimeMillis() - startMillis) / 1_000L,
            completedSets = finished.completedSets,
            totalSets = finished.totalSets,
        )
        RestAlarm.cancel(app)
        RestNotifier.cancel(app)
        restEndMillis = 0L
        ActiveSessionStore.clear(app)
        _uiState.update {
            it.copy(
                elapsedSeconds = (System.currentTimeMillis() - startMillis) / 1_000L,
                isFinished = true,
                rest = null,
            )
        }
    }

    override fun onCleared() {
        // Layar sesi ditinggalkan (tombol tutup / kembali): sesi dibuang beserta alarm istirahatnya.
        // Kalau proses dimatikan sistem, onCleared tidak dipanggil dan sesi tersimpan untuk dilanjutkan.
        RestSessionState.sessionOpen = false
        RestAlarm.cancel(app)
        RestNotifier.cancel(app)
        ActiveSessionStore.clear(app)
        super.onCleared()
    }

    private fun startRest() {
        val now = System.currentTimeMillis()
        restTotalSeconds = restSeconds
        restEndMillis = now + restSeconds * 1_000L
        RestNotifier.cancel(app)
        RestAlarm.schedule(app, restEndMillis)
        _uiState.update { it.copy(rest = restFor(now)) }
        persist()
    }

    /** Keadaan pop up istirahat pada waktu [now]; null kalau tidak sedang/baru selesai istirahat. */
    private fun restFor(now: Long): RestUiState? {
        if (restEndMillis <= 0L) return null
        val remainingMs = restEndMillis - now
        return when {
            remainingMs > 0L -> RestUiState(
                remainingSeconds = ceil(remainingMs / 1_000.0).toInt(),
                totalSeconds = max(restTotalSeconds, 1),
            )

            now - restEndMillis <= FINISHED_SHOW_MS -> RestUiState(
                remainingSeconds = 0,
                totalSeconds = max(restTotalSeconds, 1),
                finished = true,
            )

            else -> null
        }
    }

    private fun persist() {
        val state = _uiState.value
        if (state.isFinished) return
        ActiveSessionStore.save(
            app,
            SavedSession(
                scheduleKey = scheduleKey,
                startMillis = startMillis,
                restSeconds = restSeconds,
                completed = state.exercises.associate { it.key to it.completedSets },
                restEndMillis = restEndMillis,
                restTotalSeconds = restTotalSeconds,
            ),
        )
    }

    private fun initialState(): WorkoutSessionUiState {
        val now = System.currentTimeMillis()
        val exercises = buildSessionExercises().map { item ->
            val saved = restored?.completed?.get(item.key)
            if (saved != null) item.copy(completedSets = saved.coerceIn(0, item.targetSets)) else item
        }
        return WorkoutSessionUiState(
            title = schedule?.name ?: "Sesi Latihan",
            exercises = exercises,
            elapsedSeconds = (now - startMillis) / 1_000L,
            rest = restFor(now),
        )
    }

    private fun buildSessionExercises(): List<SessionExercise> {
        val fromSchedule = schedule?.exercises.orEmpty().mapIndexed { index, item ->
            // Gerakan yang tidak ketemu di panduan tetap ikut sesi, hanya tanpa tutorial.
            val exercise = ExerciseRepository.resolve(item.exerciseId, item.name)
                ?: Exercise(
                    id = "custom-$index",
                    name = item.name,
                    muscle = MuscleGroup.LAINNYA,
                    equipment = "-",
                    steps = emptyList(),
                )
            SessionExercise(
                key = "$index-${exercise.id}",
                exercise = exercise,
                targetSets = item.sets.coerceAtLeast(1),
                targetReps = item.reps,
            )
        }
        if (fromSchedule.isNotEmpty()) return fromSchedule

        // Sesi demo: satu gerakan dada, punggung, dan kaki, masing-masing 3 set.
        return pickDemoExercises().map {
            SessionExercise(key = it.id, exercise = it, targetSets = 3)
        }
    }

    private fun pickDemoExercises(): List<Exercise> {
        val all = ExerciseRepository.getAll()
        val picked = listOf(MuscleGroup.DADA, MuscleGroup.PUNGGUNG, MuscleGroup.KAKI)
            .mapNotNull { muscle -> all.firstOrNull { it.muscle == muscle } }
        return picked.ifEmpty { all.take(3) }
    }

    private companion object {
        // Pop up "istirahat selesai" tampil sebentar sebelum hilang sendiri.
        const val FINISHED_SHOW_MS = 4_000L
    }
}
