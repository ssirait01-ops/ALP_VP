package com.bruce.alp.data.model

import java.time.DayOfWeek

/**
 * Satu gerakan dalam template. [queries] dicoba berurutan terhadap panduan gerakan
 * (ExerciseRepository.resolve); yang pertama ketemu dipakai. [label] dipakai kalau
 * tidak ada yang ketemu, jadi gerakan tetap masuk jadwal hanya tanpa tutorial.
 */
data class TemplateExercise(
    val label: String,
    val queries: List<String>,
    val sets: Int,
    val reps: Int,
)

/** Satu hari latihan dalam program, misalnya "Push" atau "Full Body A". */
data class TemplateSession(
    val name: String,
    val exercises: List<TemplateExercise>,
)

/**
 * Template program latihan 1–7 hari per minggu. Rekomendasi hanya berdasarkan jumlah hari
 * (bukan level/tujuan), sesuai PRD.
 */
object ProgramTemplates {

    val dayCounts: List<Int> = (1..7).toList()

    private fun ex(label: String, sets: Int, reps: Int, vararg queries: String) =
        TemplateExercise(label, queries.toList().ifEmpty { listOf(label) }, sets, reps)

    private val fullBodyA = TemplateSession(
        "Full Body A",
        listOf(
            ex("Barbell Squat", 3, 8, "barbell full squat", "barbell squat", "squat"),
            ex("Barbell Bench Press", 3, 8, "barbell bench press", "bench press"),
            ex("Barbell Bent Over Row", 3, 8, "barbell bent over row", "bent over row"),
            ex("Dumbbell Shoulder Press", 3, 10, "dumbbell seated shoulder press", "dumbbell shoulder press"),
            ex("Plank", 3, 30, "plank"),
        ),
    )

    private val fullBodyB = TemplateSession(
        "Full Body B",
        listOf(
            ex("Romanian Deadlift", 3, 8, "barbell romanian deadlift", "romanian deadlift"),
            ex("Incline Dumbbell Press", 3, 10, "dumbbell incline bench press", "incline bench press"),
            ex("Lat Pulldown", 3, 10, "cable pulldown", "lat pulldown", "pulldown"),
            ex("Walking Lunge", 3, 10, "dumbbell lunge", "walking lunge", "lunge"),
            ex("Dumbbell Bicep Curl", 3, 12, "dumbbell biceps curl", "dumbbell curl", "biceps curl"),
        ),
    )

    private val fullBodyC = TemplateSession(
        "Full Body C",
        listOf(
            ex("Leg Press", 3, 10, "sled 45 leg press", "leg press"),
            ex("Push-up", 3, 12, "push-up"),
            ex("Seated Cable Row", 3, 10, "cable seated row", "seated row"),
            ex("Lateral Raise", 3, 12, "dumbbell lateral raise", "lateral raise"),
            ex("Triceps Pushdown", 3, 12, "cable pushdown", "triceps pushdown"),
        ),
    )

    private val upper = TemplateSession(
        "Upper Body (Atas)",
        listOf(
            ex("Barbell Bench Press", 3, 8, "barbell bench press", "bench press"),
            ex("Barbell Bent Over Row", 3, 8, "barbell bent over row", "bent over row"),
            ex("Dumbbell Shoulder Press", 3, 10, "dumbbell seated shoulder press", "dumbbell shoulder press"),
            ex("Lat Pulldown", 3, 10, "cable pulldown", "lat pulldown", "pulldown"),
            ex("Dumbbell Bicep Curl", 3, 12, "dumbbell biceps curl", "dumbbell curl", "biceps curl"),
            ex("Triceps Pushdown", 3, 12, "cable pushdown", "triceps pushdown"),
        ),
    )

    private val lower = TemplateSession(
        "Lower Body (Bawah)",
        listOf(
            ex("Barbell Squat", 4, 8, "barbell full squat", "barbell squat", "squat"),
            ex("Romanian Deadlift", 3, 8, "barbell romanian deadlift", "romanian deadlift"),
            ex("Dumbbell Lunge", 3, 10, "dumbbell lunge", "lunge"),
            ex("Leg Curl", 3, 12, "lever lying leg curl", "leg curl"),
            ex("Calf Raise", 3, 15, "calf raise", "standing calf raise"),
            ex("Plank", 3, 30, "plank"),
        ),
    )

    private val push = TemplateSession(
        "Push (Dorong)",
        listOf(
            ex("Barbell Bench Press", 4, 8, "barbell bench press", "bench press"),
            ex("Incline Dumbbell Press", 3, 10, "dumbbell incline bench press", "incline bench press"),
            ex("Dumbbell Shoulder Press", 3, 10, "dumbbell seated shoulder press", "dumbbell shoulder press"),
            ex("Lateral Raise", 3, 12, "dumbbell lateral raise", "lateral raise"),
            ex("Triceps Pushdown", 3, 12, "cable pushdown", "triceps pushdown"),
        ),
    )

    private val pull = TemplateSession(
        "Pull (Tarik)",
        listOf(
            ex("Lat Pulldown", 4, 10, "cable pulldown", "lat pulldown", "pulldown"),
            ex("Barbell Bent Over Row", 3, 8, "barbell bent over row", "bent over row"),
            ex("Seated Cable Row", 3, 10, "cable seated row", "seated row"),
            ex("Face Pull", 3, 12, "cable face pull", "face pull", "rear delt"),
            ex("Dumbbell Bicep Curl", 3, 12, "dumbbell biceps curl", "dumbbell curl", "biceps curl"),
        ),
    )

    private val legs = TemplateSession(
        "Legs (Kaki)",
        listOf(
            ex("Barbell Squat", 4, 8, "barbell full squat", "barbell squat", "squat"),
            ex("Romanian Deadlift", 3, 8, "barbell romanian deadlift", "romanian deadlift"),
            ex("Leg Press", 3, 10, "sled 45 leg press", "leg press"),
            ex("Leg Curl", 3, 12, "lever lying leg curl", "leg curl"),
            ex("Calf Raise", 3, 15, "calf raise", "standing calf raise"),
        ),
    )

    private val light = TemplateSession(
        "Hari Ringan",
        listOf(
            ex("Crunch", 3, 15, "crunch"),
            ex("Jumping Jack", 3, 20, "jumping jack"),
            ex("Mountain Climber", 3, 20, "mountain climber"),
            ex("Plank", 3, 30, "plank"),
        ),
    )

    /** Urutan sesi untuk program [days] hari per minggu (1–7). */
    fun sessionsFor(days: Int): List<TemplateSession> = when (days) {
        1 -> listOf(fullBodyA)
        2 -> listOf(fullBodyA, fullBodyB)
        3 -> listOf(fullBodyA, fullBodyB, fullBodyC)
        4 -> listOf(upper, lower, upper.copy(name = "Upper Body (Atas) 2"), lower.copy(name = "Lower Body (Bawah) 2"))
        5 -> listOf(push, pull, legs, upper, lower)
        6 -> listOf(
            push, pull, legs,
            push.copy(name = "Push (Dorong) 2"),
            pull.copy(name = "Pull (Tarik) 2"),
            legs.copy(name = "Legs (Kaki) 2"),
        )
        else -> sessionsFor(6) + light
    }

    /** Hari yang disarankan untuk program [days] hari; pengguna boleh menggantinya. */
    fun suggestedDays(days: Int): Set<DayOfWeek> = when (days) {
        1 -> setOf(DayOfWeek.SATURDAY)
        2 -> setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
        3 -> setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        4 -> setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
        5 -> setOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
        )
        6 -> DayOfWeek.entries.filter { it != DayOfWeek.SUNDAY }.toSet()
        else -> DayOfWeek.entries.toSet()
    }

    fun description(days: Int): String = when (days) {
        1 -> "1 hari: satu sesi Full Body untuk seluruh tubuh."
        2 -> "2 hari: Full Body A dan B bergantian."
        3 -> "3 hari: Full Body A, B, dan C."
        4 -> "4 hari: Atas dan Bawah, masing-masing dua kali."
        5 -> "5 hari: Push, Pull, Legs, lalu Atas dan Bawah."
        6 -> "6 hari: Push, Pull, Legs dua putaran."
        else -> "7 hari: Push, Pull, Legs dua putaran ditambah satu hari ringan."
    }
}
