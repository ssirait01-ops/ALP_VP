package com.bruce.alp.data.repository

import com.bruce.alp.data.model.Exercise
import com.bruce.alp.data.model.ExerciseLevel
import com.bruce.alp.data.model.MuscleGroup

object DummyExerciseRepository {

    private val exercises = listOf(
        Exercise(
            id = "bench-press",
            name = "Bench Press",
            muscle = MuscleGroup.DADA,
            equipment = "Barbell",
            level = ExerciseLevel.MENENGAH,
            steps = listOf(
                "Berbaring di bangku, kaki menapak lantai, punggung bawah tetap natural.",
                "Pegang barbel sedikit lebih lebar dari bahu.",
                "Turunkan barbel perlahan sampai menyentuh bagian tengah dada.",
                "Dorong ke atas sampai lengan lurus tanpa mengunci siku keras.",
            ),
        ),
        Exercise(
            id = "incline-dumbbell-press",
            name = "Incline Dumbbell Press",
            muscle = MuscleGroup.DADA,
            equipment = "Dumbbell",
            level = ExerciseLevel.MENENGAH,
            steps = listOf(
                "Atur bangku miring sekitar 30 derajat dan duduk bersandar.",
                "Angkat dumbbell sejajar dada dengan telapak menghadap depan.",
                "Dorong ke atas sampai lengan hampir lurus.",
                "Turunkan perlahan sampai dumbbell sejajar dada.",
            ),
        ),
        Exercise(
            id = "push-up",
            name = "Push Up",
            muscle = MuscleGroup.DADA,
            equipment = "Berat badan",
            level = ExerciseLevel.PEMULA,
            steps = listOf(
                "Posisi plank, tangan sedikit lebih lebar dari bahu.",
                "Jaga badan lurus dari kepala sampai tumit.",
                "Turunkan dada mendekati lantai.",
                "Dorong badan kembali ke posisi awal.",
            ),
        ),
        Exercise(
            id = "lat-pulldown",
            name = "Lat Pulldown",
            muscle = MuscleGroup.PUNGGUNG,
            equipment = "Mesin kabel",
            level = ExerciseLevel.PEMULA,
            steps = listOf(
                "Duduk dan kunci paha di bawah bantalan.",
                "Pegang bar lebih lebar dari bahu.",
                "Tarik bar ke arah dada bagian atas sambil menarik siku ke bawah.",
                "Kembalikan bar perlahan sampai lengan lurus.",
            ),
        ),
        Exercise(
            id = "barbell-row",
            name = "Barbell Row",
            muscle = MuscleGroup.PUNGGUNG,
            equipment = "Barbell",
            level = ExerciseLevel.MENENGAH,
            steps = listOf(
                "Berdiri, condongkan badan ke depan dengan punggung lurus.",
                "Pegang barbel selebar bahu.",
                "Tarik barbel ke arah perut bagian bawah.",
                "Turunkan perlahan tanpa membungkukkan punggung.",
            ),
        ),
        Exercise(
            id = "squat",
            name = "Squat",
            muscle = MuscleGroup.KAKI,
            equipment = "Barbell",
            level = ExerciseLevel.MENENGAH,
            steps = listOf(
                "Letakkan barbel di punggung atas, kaki selebar bahu.",
                "Turunkan pinggul ke belakang dan ke bawah seperti duduk.",
                "Jaga lutut searah ujung kaki dan dada tetap tegak.",
                "Dorong lantai dengan tumit untuk berdiri kembali.",
            ),
        ),
        Exercise(
            id = "leg-press",
            name = "Leg Press",
            muscle = MuscleGroup.KAKI,
            equipment = "Mesin",
            level = ExerciseLevel.PEMULA,
            steps = listOf(
                "Duduk bersandar, kaki selebar bahu di platform.",
                "Lepas pengunci lalu turunkan platform sampai lutut sekitar 90 derajat.",
                "Dorong platform ke atas tanpa mengunci lutut.",
            ),
        ),
        Exercise(
            id = "shoulder-press",
            name = "Shoulder Press",
            muscle = MuscleGroup.BAHU,
            equipment = "Dumbbell",
            level = ExerciseLevel.MENENGAH,
            steps = listOf(
                "Duduk tegak, dumbbell setinggi bahu.",
                "Dorong dumbbell ke atas sampai lengan hampir lurus.",
                "Turunkan perlahan kembali ke setinggi bahu.",
            ),
        ),
        Exercise(
            id = "lateral-raise",
            name = "Lateral Raise",
            muscle = MuscleGroup.BAHU,
            equipment = "Dumbbell",
            level = ExerciseLevel.PEMULA,
            steps = listOf(
                "Berdiri tegak, dumbbell di samping badan.",
                "Angkat kedua lengan ke samping sampai sejajar bahu.",
                "Turunkan perlahan tanpa mengayun badan.",
            ),
        ),
        Exercise(
            id = "bicep-curl",
            name = "Bicep Curl",
            muscle = MuscleGroup.LENGAN,
            equipment = "Dumbbell",
            level = ExerciseLevel.PEMULA,
            steps = listOf(
                "Berdiri tegak, siku menempel di sisi badan.",
                "Tekuk siku dan angkat dumbbell ke arah bahu.",
                "Turunkan perlahan sampai lengan lurus.",
            ),
        ),
    )

    fun getAll(): List<Exercise> = exercises

    fun getById(id: String): Exercise? = exercises.firstOrNull { it.id == id }
}
