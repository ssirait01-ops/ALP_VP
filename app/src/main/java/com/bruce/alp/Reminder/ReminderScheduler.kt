package com.bruce.alp.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.edit
import androidx.core.net.toUri
import com.bruce.alp.data.model.WorkoutSchedule
import com.bruce.alp.data.repository.ScheduleRepository
import java.time.DayOfWeek
import java.time.ZonedDateTime

/** Memasang dan membatalkan alarm sistem untuk semua jadwal. */
class ReminderScheduler(context: Context) {

    private val context = context.applicationContext
    private val alarmManager = this.context.getSystemService(AlarmManager::class.java)
    private val prefs = this.context.getSharedPreferences("reminder_alarms", Context.MODE_PRIVATE)

    fun canScheduleExact(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /** Batalkan semua alarm lama, lalu pasang ulang sesuai data terbaru. */
    fun syncAll() {
        val schedules = ScheduleRepository.schedules.value
        val oldIds = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty()
        (oldIds + schedules.map { it.id }).forEach(::cancel)

        schedules.forEach { schedule ->
            schedule.days.forEach { day ->
                ReminderType.entries.forEach { type -> scheduleNext(schedule, day, type) }
            }
        }
        prefs.edit { putStringSet(KEY_IDS, schedules.map { it.id }.toSet()) }
    }

    /** Pasang satu alarm berikutnya, jika jadwal dan pengaturannya aktif. */
    fun scheduleNext(schedule: WorkoutSchedule, day: DayOfWeek, type: ReminderType) {
        val settings = ScheduleRepository.settings.value
        val enabled = schedule.isActive && when (type) {
            ReminderType.BEFORE_WORKOUT ->
                settings.beforeWorkoutEnabled && schedule.reminderEnabled
            ReminderType.AT_START ->
                settings.startWorkoutEnabled && schedule.reminderEnabled
            ReminderType.MISSED_WORKOUT -> settings.missedWorkoutEnabled
        }
        if (!enabled) return

        val next = ReminderTimes.next(day, schedule.time, type, ZonedDateTime.now())
        val intent = alarmIntent(schedule.id, day, type)
            .putExtra(ReminderReceiver.EXTRA_SESSION_START, next.sessionStart.toInstant().toEpochMilli())
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerMillis = next.triggerAt.toInstant().toEpochMilli()

        try {
            if (canScheduleExact()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            } else {
                // Tanpa izin alarm presisi, sistem boleh menunda notifikasi beberapa menit.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            // Izin alarm presisi dicabut tepat saat dipasang.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }
    }

    private fun cancel(scheduleId: String) {
        DayOfWeek.entries.forEach { day ->
            ReminderType.entries.forEach { type ->
                PendingIntent.getBroadcast(
                    context,
                    0,
                    alarmIntent(scheduleId, day, type),
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                )?.let {
                    alarmManager.cancel(it)
                    it.cancel()
                }
            }
        }
    }

    /** Data URI yang unik membuat tiap alarm punya PendingIntent sendiri. */
    private fun alarmIntent(scheduleId: String, day: DayOfWeek, type: ReminderType): Intent =
        Intent(context, ReminderReceiver::class.java)
            .setData("alp://reminder/$scheduleId/${day.name}/${type.name}".toUri())
            .putExtra(ReminderReceiver.EXTRA_SCHEDULE_ID, scheduleId)
            .putExtra(ReminderReceiver.EXTRA_DAY, day.name)
            .putExtra(ReminderReceiver.EXTRA_TYPE, type.name)

    private companion object {
        const val KEY_IDS = "scheduled_ids"
    }
}
