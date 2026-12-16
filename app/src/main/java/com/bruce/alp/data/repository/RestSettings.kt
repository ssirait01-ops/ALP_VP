package com.bruce.alp.data.repository

import android.content.Context
import androidx.core.content.edit

/** Lama istirahat antar set. Pilihan terakhir pengguna diingat untuk sesi berikutnya. */
object RestSettings {

    const val DEFAULT_SECONDS = 90
    val OPTIONS = listOf(30, 60, 90, 120, 180)

    private const val PREFS = "rest_timer"
    private const val KEY_SECONDS = "rest_seconds"

    fun get(context: Context): Int =
        prefs(context).getInt(KEY_SECONDS, DEFAULT_SECONDS)

    fun set(context: Context, seconds: Int) {
        prefs(context).edit { putInt(KEY_SECONDS, seconds) }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
