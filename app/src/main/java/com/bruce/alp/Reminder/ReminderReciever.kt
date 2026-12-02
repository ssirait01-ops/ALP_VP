package com.bruce.alp.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bruce.alp.data.repository.ScheduleRepository
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

/** Dipanggil AlarmManager saat waktunya pengingat. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(EXTRA_SCHEDULE_ID) ?: return
        val day = intent.getStringExtra(EXTRA_DAY)?.let(DayOfWeek::valueOf) ?: return
        val type = intent.getStringExtra(EXTRA_TYPE)?.let(ReminderType::valueOf) ?: return
        val sessionStart = intent.getLongExtra(EXTRA_SESSION_START, 0L)
        val schedule = ScheduleRepository.findSchedule(id) ?: return
        if (!schedule.isActive) return

        val settings = ScheduleRepository.settings.value
        val now = System.currentTimeMillis()
        val shouldNotify = when (type) {
            ReminderType.BEFORE_WORKOUT ->
                settings.beforeWorkoutEnabled &&
                        schedule.reminderEnabled &&
                        now < sessionStart

            ReminderType.MISSED_WORKOUT -> {
                val startOfDay = Instant.ofEpochMilli(sessionStart)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()
                settings.missedWorkoutEnabled &&
                        sessionStart >= schedule.updatedAtMillis &&
                        !ScheduleRepository.hasCompletionBetween(startOfDay, now)
            }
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
    }
}
