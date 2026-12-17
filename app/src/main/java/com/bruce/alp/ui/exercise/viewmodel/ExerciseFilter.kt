package com.bruce.alp.ui.exercise

import com.bruce.alp.data.model.EquipmentFilter
import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.MuscleGroup

/**
 * Menyaring daftar gerakan berdasarkan kata pencarian, kelompok otot, dan alat.
 * Dipakai bersama oleh layar daftar gerakan dan pemilih gerakan di form jadwal,
 * supaya keduanya selalu berperilaku sama. Filter yang null/kosong dianggap cocok semua.
 */
fun filterExercises(
    all: List<Exercise>,
    query: String,
    muscle: MuscleGroup?,
    equipment: EquipmentFilter?,
): List<Exercise> {
    val keyword = query.trim()
    return all.filter { exercise ->
        val matchesMuscle = muscle == null || exercise.muscle == muscle
        val matchesQuery = keyword.isEmpty() ||
            exercise.name.contains(keyword, ignoreCase = true) ||
            exercise.equipment.contains(keyword, ignoreCase = true) ||
            exercise.targetMuscles.any { it.contains(keyword, ignoreCase = true) }
        val matchesEquipment = equipment == null || equipment.matches(exercise.equipment)
        matchesMuscle && matchesQuery && matchesEquipment
    }
}
