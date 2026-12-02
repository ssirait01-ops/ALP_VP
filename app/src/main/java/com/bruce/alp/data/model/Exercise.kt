package com.bruce.alp.data.model

enum class MuscleGroup(val label: String) {
    DADA("Dada"),
    PUNGGUNG("Punggung"),
    KAKI("Kaki"),
    BAHU("Bahu"),
    LENGAN("Lengan"),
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
    val level: ExerciseLevel,
    val steps: List<String>,
    val imageUrl: String? = null,
)
