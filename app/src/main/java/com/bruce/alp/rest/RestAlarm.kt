package com.bruce.alp.rest

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Alarm sistem untuk akhir waktu istirahat. Memakai AlarmManager (bukan timer di dalam aplikasi)
 * karena timer aplikasi ikut mati saat aplikasi ditutup, sedangkan alarm sistem tetap berbunyi.
 */
object RestAlarm {

    private const val REQUEST_CODE = 7001
    private const val ACTION = "com.bruce.alp.REST_FINISHED"

    fun schedule(context: Context, triggerAtMillis: Long) {
        val app = context.applicationContext
        val alarmManager = app.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = pendingIntent(app, PendingIntent.FLAG_UPDATE_CURRENT) ?: return

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                // Tanpa izin alarm presisi, sistem boleh menunda notifikasi beberapa menit.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            // Izin alarm presisi dicabut tepat saat dipasang.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val app = context.applicationContext
        val alarmManager = app.getSystemService(AlarmManager::class.java) ?: return
        pendingIntent(app, PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    private fun pendingIntent(context: Context, flag: Int): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, RestReceiver::class.java).setAction(ACTION),
            flag or PendingIntent.FLAG_IMMUTABLE,
        )
}
