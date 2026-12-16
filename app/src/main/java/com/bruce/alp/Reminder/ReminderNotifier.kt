package com.bruce.alp.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bruce.alp.MainActivity
import com.bruce.alp.R
import com.bruce.alp.data.model.MessageStyle
import com.bruce.alp.data.model.WorkoutSchedule
import java.time.format.DateTimeFormatter

object ReminderNotifier {

    private const val CHANNEL_ID = "workout_reminder"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canNotify(context: Context): Boolean {
        val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        return permitted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun show(context: Context, schedule: WorkoutSchedule, type: ReminderType, style: MessageStyle) {
        if (!canNotify(context)) return

        val title: Int
        val body: Int
        when (type) {
            ReminderType.BEFORE_WORKOUT -> {
                title = R.string.reminder_before_title
                body = when (style) {
                    MessageStyle.SANTAI -> R.string.reminder_before_santai
                    MessageStyle.TEGAS -> R.string.reminder_before_tegas
                    MessageStyle.LUCU -> R.string.reminder_before_lucu
                }
            }

            ReminderType.AT_START -> {
                title = R.string.reminder_start_title
                body = when (style) {
                    MessageStyle.SANTAI -> R.string.reminder_start_santai
                    MessageStyle.TEGAS -> R.string.reminder_start_tegas
                    MessageStyle.LUCU -> R.string.reminder_start_lucu
                }
            }

            ReminderType.MISSED_WORKOUT -> {
                title = R.string.reminder_missed_title
                body = when (style) {
                    MessageStyle.SANTAI -> R.string.reminder_missed_santai
                    MessageStyle.TEGAS -> R.string.reminder_missed_tegas
                    MessageStyle.LUCU -> R.string.reminder_missed_lucu
                }
            }
        }

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val time = schedule.time.format(DateTimeFormatter.ofPattern("HH.mm"))
        val text = context.getString(body, schedule.name, time)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify("${schedule.id}-${type.name}".hashCode(), notification)
        } catch (_: SecurityException) {
            // Izin dicabut tepat sebelum notifikasi dikirim.
        }
    }
}
