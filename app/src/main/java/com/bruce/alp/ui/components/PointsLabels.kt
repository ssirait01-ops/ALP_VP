package com.bruce.alp.ui.components

import androidx.annotation.StringRes
import com.bruce.alp.R
import com.bruce.alp.data.model.PointReason
import com.bruce.alp.domain.PointLevel

@StringRes
fun PointLevel.labelRes(): Int = when (this) {
    PointLevel.PEMULA -> R.string.points_level_pemula
    PointLevel.KONSISTEN -> R.string.points_level_konsisten
    PointLevel.ATLET -> R.string.points_level_atlet
    PointLevel.LEGENDA -> R.string.points_level_legenda
}

@StringRes
fun PointReason.labelRes(): Int = when (this) {
    PointReason.WORKOUT_ON_SCHEDULE -> R.string.points_reason_workout
    PointReason.STREAK_BONUS_7 -> R.string.points_reason_streak7
    PointReason.MILESTONE_30 -> R.string.points_reason_milestone30
    PointReason.EXTRA_WORKOUT -> R.string.points_reason_extra
}
