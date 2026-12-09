package com.bruce.alp.data.model

enum class MuscleGroup(val label: String) {
    DADA("Dada"),
    PUNGGUNG("Punggung"),
    KAKI("Kaki"),
    BAHU("Bahu"),
    LENGAN("Lengan"),
    PERUT("Perut"),
    LAINNYA("Lainnya"),
}

enum class ExerciseLevel(val label: String) {
    PEMULA("Pemula"),
    MENENGAH("Menengah"),
    LANJUT("Lanjut"),
}

data class Exercise(
    val id: String,
    val name: String,
    val muscle: MuscleGroup,
    val equipment: String,
    // Null = data tidak punya level (ExerciseDB tidak menyediakannya).
    val level: ExerciseLevel? = null,
    val steps: List<String>,
    val imageUrl: String? = null,
    val targetMuscles: List<String> = emptyList(),
    val secondaryMuscles: List<String> = emptyList(),
)
