package com.bruce.alp.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.bruce.alp.R
import java.time.LocalDate

/** "7 Desember 2026" memakai nama bulan dari strings.xml (selalu Indonesia). */
@Composable
fun fullDateLabel(date: LocalDate): String {
    val months = stringArrayResource(R.array.calendar_month_names)
    return stringResource(
        R.string.date_label_format,
        date.dayOfMonth,
        months[date.monthValue - 1],
        date.year,
    )
}

/** Label ringkas untuk sumbu grafik, mis. "7/12". */
@Composable
fun shortDateLabel(date: LocalDate): String =
    stringResource(R.string.date_short_format, date.dayOfMonth, date.monthValue)
