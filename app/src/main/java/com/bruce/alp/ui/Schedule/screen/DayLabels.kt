package com.bruce.alp.ui.schedule

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

val DayOfWeek.shortLabel: String
    get() = when (this) {
        DayOfWeek.MONDAY -> "Sen"
        DayOfWeek.TUESDAY -> "Sel"
        DayOfWeek.WEDNESDAY -> "Rab"
        DayOfWeek.THURSDAY -> "Kam"
        DayOfWeek.FRIDAY -> "Jum"
        DayOfWeek.SATURDAY -> "Sab"
        DayOfWeek.SUNDAY -> "Min"
    }

fun LocalTime.toDisplay(): String = format(DateTimeFormatter.ofPattern("HH.mm"))
