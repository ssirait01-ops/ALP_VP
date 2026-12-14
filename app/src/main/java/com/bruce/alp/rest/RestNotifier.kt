package com.bruce.alp.rest

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.bruce.alp.MainActivity
import com.bruce.alp.R
import com.bruce.alp.reminder.ReminderNotifier

/** Notifikasi "istirahat selesai". Channel dibuat saat dibutuhkan (aman dipanggil berulang). */
object RestNotifier {

    private const val CHANNEL_ID = "rest_timer"
    private const val NOTIFICATION_ID = 7001

    fun showFinished(context: Context) {
        val app = context.applicationContext
        if (!ReminderNotifier.canNotify(app)) return
        createChannel(app)

        val openApp = PendingIntent.getActivity(
            app,
            1,
            Intent(app, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(app, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Istirahat selesai")
            .setContentText("Waktunya lanjut ke set berikutnya!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(app).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Izin dicabut tepat sebelum notifikasi dikirim.
        }
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
    }

    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Timer istirahat",
            NotificationManager.IMPORTANCE_HIGH,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
