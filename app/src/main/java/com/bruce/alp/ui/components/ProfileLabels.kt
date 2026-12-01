package com.bruce.alp.ui.components

import androidx.annotation.StringRes
import com.bruce.alp.R
import com.bruce.alp.data.model.FitnessLevel
import com.bruce.alp.data.model.GymGoal
import java.text.NumberFormat
import java.util.Locale

@StringRes
fun GymGoal.labelRes(): Int = when (this) {
    GymGoal.BULKING -> R.string.goal_bulking
    GymGoal.CUTTING -> R.string.goal_cutting
    GymGoal.MAINTAIN -> R.string.goal_maintain
}

@StringRes
fun FitnessLevel.labelRes(): Int = when (this) {
    FitnessLevel.BEGINNER -> R.string.level_beginner
    FitnessLevel.INTERMEDIATE -> R.string.level_intermediate
    FitnessLevel.ADVANCED -> R.string.level_advanced
}

/** 1248 -> "1.248" (format Indonesia), tanpa perlu string tambahan. */
fun formatCount(value: Int): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(value)
