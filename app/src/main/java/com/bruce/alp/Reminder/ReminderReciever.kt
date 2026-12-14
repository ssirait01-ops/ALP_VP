package com.bruce.alp.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bruce.alp.data.repository.ScheduleRepository
import java.time.DayOfWeek

/** Dipanggil AlarmManager saat waktunya pengingat. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(EXTRA_SCHEDULE_ID) ?: return
        val day = intent.getStringExtra(EXTRA_DAY)?.let(DayOfWeek::valueOf) ?: return
        val type = intent.getStringExtra(EXTRA_TYPE)?.let(ReminderType::valueOf) ?: return
        val sessionStart = intent.getLongExtra(EXTRA_SESSION_START, 0L)

        // Repository sudah dimuat dari penyimpanan oleh AlpApp.onCreate.
        val schedule = ScheduleRepository.findSchedule(id) ?: return
        if (!schedule.isActive) return

        val settings = ScheduleRepository.settings.value
        val now = System.currentTimeMillis()
        val shouldNotify = when (type) {
            ReminderType.BEFORE_WORKOUT ->
                settings.beforeWorkoutEnabled &&
                        schedule.reminderEnabled &&
                        now < sessionStart

            // Alarm yang terlambat lebih dari 30 menit (HP mati, dsb.) dibuang.
            ReminderType.AT_START ->
                settings.startWorkoutEnabled &&
                        schedule.reminderEnabled &&
                        now - sessionStart <= STALE_LIMIT_MS

            // Dianggap hadir jika ada sesi selesai sejak 1 jam sebelum jam mulai.
            ReminderType.MISSED_WORKOUT ->
                settings.missedWorkoutEnabled &&
                        sessionStart >= schedule.updatedAtMillis &&
                        !ScheduleRepository.hasCompletionBetween(sessionStart - ONE_HOUR_MS, now)
        }
        if (shouldNotify) {
            ReminderNotifier.show(context, schedule, type, settings.messageStyle)
        }

        // Pasang alarm untuk minggu berikutnya.
        ReminderScheduler(context).scheduleNext(schedule, day, type)
    }

    companion object {
        const val EXTRA_SCHEDULE_ID = "schedule_id"
        const val EXTRA_DAY = "day"
        const val EXTRA_TYPE = "type"
        const val EXTRA_SESSION_START = "session_start"

        private const val ONE_HOUR_MS = 60L * 60L * 1000L
        private const val STALE_LIMIT_MS = 30L * 60L * 1000L
    }
}
